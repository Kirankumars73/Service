# UPI Expense Tracker: Tech Stack, Data Structure and Services

Platform: Android only (SMS reading is not possible on iOS)
Language: Kotlin
Companion files: `01_DESIGN.md`, `03_IMPLEMENTATION_PLAN.md`

---

## 1. Goals and constraints

- Capture every UPI debit automatically from bank SMS, with no manual step.
- Everything runs and stays on the phone. The app declares **no INTERNET permission**, so data cannot leave the device even by mistake.
- Never silently drop a payment. Anything uncertain goes to a review queue.
- Money is stored as integer paise, never floating point.
- First distribution is a personal sideloaded APK. A Play Store release needs the SMS permissions declaration and review for "SMS-based money management" apps, which is a separate task.

---

## 2. Tech stack

Pin exact versions through a Gradle version catalog (`libs.versions.toml`) and use the latest stable release of each at project start. Verify current versions and APIs then; do not copy version numbers from memory.

| Area | Choice | Why |
|---|---|---|
| Language | Kotlin (current stable), Coroutines and Flow | Native SMS and notification APIs |
| UI | Jetpack Compose, Material 3 as a base with a fully custom glass theme | Matches the design spec |
| Backdrop blur | Haze (chrisbanes/haze) or equivalent | Real backdrop blur on API 31+ |
| Charts | Vico (Compose), or Canvas if Vico cannot meet the design | Lightweight, Compose-native |
| Navigation | Navigation Compose, single activity | Simple |
| DI | Hilt | Works with BroadcastReceiver and WorkManager |
| Database | Room (SQLite) | Typed queries, in-memory test support |
| Settings | Preferences DataStore | Small key-value settings |
| Background work | WorkManager | Inbox backfill, retry of failed ingestion |
| Font | Inter, bundled | Design spec |
| Testing | JUnit 4, Truth, MockK, Turbine, coroutines-test, Robolectric, Room testing, Compose UI test | Unit through UI |
| SDK levels | `minSdk` 26, `compileSdk` and `targetSdk` at the latest stable | Blur falls back to solid below API 31 |

---

## 3. Architecture

Single Gradle module, layered, unidirectional data flow.

```
UI (Compose screens, ViewModels)
        ↑ StateFlow
Domain (use cases, models, parsing rules)
        ↑
Data (Room DAOs, repositories, DataStore)
        ↑
Ingestion (SmsReceiver, services, workers)
```

Package layout:

```
com.yourname.upitracker
├── app/                    Application, MainActivity, navigation, Hilt modules
├── ingestion/
│   ├── SmsReceiver.kt
│   ├── SmsIngestionService.kt
│   ├── InboxBackfillWorker.kt
│   ├── IngestWorker.kt          (retry path for the receiver)
│   └── NotificationEnricher.kt  (optional, phase 7)
├── parsing/
│   ├── BankSenderFilter.kt
│   ├── MessageClassifier.kt
│   ├── FieldExtractors.kt
│   ├── ParserRegistry.kt
│   ├── banks/                   one parser per bank
│   └── GenericUpiParser.kt
├── domain/
│   ├── model/                   Money, Transaction, Category, results
│   ├── Categorizer.kt
│   ├── DuplicateResolver.kt
│   └── usecase/                 TodaySummary, DailySeries, CategoryBreakdown, TopPayees
├── data/
│   ├── db/                      Entities, DAOs, AppDatabase, converters
│   ├── repo/                    TransactionRepository, RawMessageRepository, ...
│   └── settings/                SettingsStore (DataStore)
├── ui/
│   ├── theme/                   Tokens, Aurora, GlassSurface, typography
│   ├── components/              AmountText, FloatingTabBar, charts, ...
│   └── screens/                 onboarding, today, insights, activity, detail, review, settings
└── util/                        Time, formatting, logging
```

---

## 4. Data model

### 4.1 Entities

```kotlin
enum class Direction { DEBIT, CREDIT }
enum class Source { SMS, NOTIFICATION, MANUAL }
enum class RawStatus { PARSED, NEEDS_REVIEW, IGNORED }

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["upiRef"], unique = true),      // multiple NULLs are allowed by SQLite
        Index(value = ["dedupeKey"], unique = true),
        Index(value = ["occurredAt"]),
        Index(value = ["categoryId"])
    ],
    foreignKeys = [
        ForeignKey(CategoryEntity::class, ["id"], ["categoryId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(RawMessageEntity::class, ["id"], ["rawMessageId"], onDelete = ForeignKey.SET_NULL)
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val upiRef: String?,            // 12-digit UPI reference when the SMS has one
    val dedupeKey: String,          // see 4.3
    val amountPaise: Long,          // always positive; direction says which way
    val direction: Direction,
    val payeeName: String?,
    val payeeVpa: String?,
    val bankCode: String,           // e.g. "HDFCBK"
    val accountLast4: String?,
    val categoryId: Long?,
    val occurredAt: Long,           // epoch millis, see 4.3
    val source: Source,
    val rawMessageId: Long?,
    val note: String?,
    val userEdited: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "raw_messages",
    indices = [Index(value = ["bodyHash"], unique = true), Index(value = ["status"])]
)
data class RawMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val bankCode: String,
    val body: String?,              // null for IGNORED messages (see 11)
    val bodyHash: String,           // sha256(sender + "|" + receivedAt + "|" + normalizedBody)
    val receivedAt: Long,
    val status: RawStatus,
    val reason: String?             // why it was ignored or needs review
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorKey: String,
    val isDefault: Boolean
)

@Entity(
    tableName = "merchant_rules",
    indices = [Index(value = ["pattern"], unique = true)]
)
data class MerchantRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,            // lowercase "contains" match against the payee key
    val categoryId: Long,
    val priority: Int,              // user rules above built-in rules
    val isUserRule: Boolean
)

@Entity(tableName = "bank_senders")
data class BankSenderEntity(
    @PrimaryKey val code: String,   // "HDFCBK"
    val displayName: String,
    val enabled: Boolean
)
```

Settings in DataStore: `themeMode`, `reduceTransparency`, `onboardingDone`, `lastBackfillAt`, `backfillDays` (default 30), `showCredits` (default true).

### 4.2 Domain types

```kotlin
@JvmInline value class Money(val paise: Long) {
    companion object {
        fun parse(text: String): Money?        // "1,234.50" -> Money(123450); null if invalid
    }
    fun format(showPaise: Boolean = false): String   // Indian grouping, ₹ sign
}

data class ParsedTxn(
    val upiRef: String?,
    val amount: Money,
    val direction: Direction,
    val payeeName: String?,
    val payeeVpa: String?,
    val accountLast4: String?,
    val occurredAt: Long
)

sealed interface MessageKind { object UpiDebit; object UpiCredit; object Otp; object Mandate; object Failed; object Request; object Other }

sealed interface IngestResult {
    data class Saved(val transactionId: Long) : IngestResult
    object Duplicate : IngestResult
    data class Ignored(val reason: String) : IngestResult
    data class NeedsReview(val rawMessageId: Long, val reason: String) : IngestResult
    object NotBank : IngestResult
}
```

### 4.3 Time and de-duplication rules

- Bank SMS bodies usually carry a date but often no time. `occurredAt` is the SMS `receivedAt` timestamp from the device, unless the body has a full date and time that the bank parser extracted.
- `dedupeKey = sha256(bankCode | accountLast4 | amountPaise | occurredAt rounded to the minute | payeeKey)`, where `payeeKey` is the lowercase payee with the VPA domain and digits stripped.
- De-duplication order: `upiRef` match first (strongest), then `dedupeKey`.
- Known limitation: two genuinely separate payments of the same amount to the same payee in the same minute with no UPI reference would collapse into one. This is rare and acceptable; note it in the app's help text.

### 4.4 DAO queries (key ones)

```sql
-- Daily totals for a range (debits only)
SELECT strftime('%Y-%m-%d', occurredAt/1000, 'unixepoch', 'localtime') AS day,
       SUM(amountPaise) AS totalPaise,
       COUNT(*)         AS count
FROM transactions
WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
GROUP BY day
ORDER BY day;

-- Category breakdown for a range
SELECT categoryId, SUM(amountPaise) AS totalPaise, COUNT(*) AS count
FROM transactions
WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
GROUP BY categoryId
ORDER BY totalPaise DESC;

-- Top payees for a range
SELECT COALESCE(payeeName, payeeVpa, 'Unknown') AS payee,
       SUM(amountPaise) AS totalPaise, COUNT(*) AS count
FROM transactions
WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
GROUP BY payee
ORDER BY totalPaise DESC
LIMIT :limit;

-- Review queue count
SELECT COUNT(*) FROM raw_messages WHERE status = 'NEEDS_REVIEW';
```

Insert with `OnConflictStrategy.IGNORE` and check the returned row id (`-1` means a duplicate). Day boundaries use the device's local time zone. Today's range is local midnight to the next local midnight, computed with `java.time`.

---

## 5. Ingestion pipeline

Every incoming SMS, and every message found during backfill, goes through the same service so live and backfilled data behave identically.

```
SMS received
  1. normalize body (trim, collapse whitespace, Unicode NFKC)
  2. BankSenderFilter: sender is an enabled bank?        no -> NotBank (nothing stored)
  3. hash lookup: already seen?                          yes -> Duplicate
  4. MessageClassifier: what kind of message is it?
        Otp / Mandate / Failed / Request / Other         -> store hash only -> Ignored
        UpiCredit                                         -> Ignored or saved as credit (setting)
        UpiDebit                                          -> continue
  5. ParserRegistry.parse(bankCode, body, receivedAt)
        null                                              -> store body, status NEEDS_REVIEW
  6. DuplicateResolver (upiRef, then dedupeKey)          duplicate -> Duplicate
  7. Categorizer assigns a category
  8. insert transaction + raw message (one database transaction) -> Saved
```

### 5.1 Service interfaces

```kotlin
interface SmsIngestionService {
    suspend fun ingest(sender: String, body: String, receivedAt: Long): IngestResult
}

interface BankSenderFilter {
    fun bankCodeOf(sender: String): String?     // null if not an enabled bank
}

interface MessageClassifier {
    fun classify(body: String): MessageKind
}

interface BankParser {
    val bankCodes: Set<String>
    fun parse(body: String, receivedAt: Long): ParsedTxn?
}

interface ParserRegistry {
    fun parse(bankCode: String, body: String, receivedAt: Long): ParsedTxn?   // bank parser first, then generic
}

interface DuplicateResolver {
    suspend fun isDuplicate(txn: ParsedTxn, bankCode: String): Boolean
}

interface Categorizer {
    suspend fun categoryFor(payeeName: String?, payeeVpa: String?): Long?   // null = uncategorized
    suspend fun learn(payeeKey: String, categoryId: Long)                   // creates a user rule
}
```

### 5.2 BankSenderFilter

Indian transactional senders look like `VM-HDFCBK-S`: an operator or circle prefix, a 6-character header, and an optional suffix. Match only the header against the enabled allowlist.

```kotlin
fun bankCodeOf(sender: String): String? {
    val parts = sender.trim().uppercase().split("-")
    val header = when (parts.size) {
        1 -> parts[0]                 // sender with no prefix
        else -> parts[1]              // "VM-HDFCBK-S" -> "HDFCBK"
    }
    return header.takeIf { it in enabledCodes }
}
```

- Exact match on the header only, so `HDFCBKX` does not match `HDFCBK`.
- Phone numbers (`+91…`) never match.
- Check the real sender IDs in your own inbox and seed the allowlist from them. Do not assume the codes in this document are complete or current.

### 5.3 MessageClassifier

Check in this order. The first match wins.

1. **Otp:** contains `otp`, `one time password`, or `do not share`.
2. **Mandate:** contains `will be debited`, `mandate`, `autopay`, or `standing instruction`.
3. **Failed:** contains `failed`, `declined`, `unsuccessful`, `reversed`, or `reversal`.
4. **Request:** contains `collect request`, `requested money`, or `payment request`.
5. **UpiDebit:** has an amount, contains `upi`, and matches `debited|sent|paid|transferred`.
6. **UpiCredit:** has an amount, contains `upi`, and matches `credited|received`.
7. **Other.**

A message that contains both `debited from` and `credited to` (the debit and the payee credit in one sentence) is a **debit**. Promotional messages that mention an amount and UPI but no debit word fall through to Other. The exact word lists are kept in one file and extended from real messages during implementation.

### 5.4 Field extractors

| Field | Pattern (starting point) | Notes |
|---|---|---|
| Amount | `(?:Rs\.?|INR|₹)\s?([\d,]+(?:\.\d{1,2})?)` | Take the first amount that follows a debit word, not the balance amount that follows `Avl Bal` or `Bal` |
| UPI reference | `\b\d{12}\b` near `UPI Ref`, `Ref No`, or `RRN` | Prefer the number next to those labels, not any 12-digit number |
| Account last 4 | `(?:A/c|Acct|account)\s*(?:no\.?)?\s*[X*]*(\d{4})` | |
| Payee VPA | `[\w.\-]{2,}@[\w]{2,}` | |
| Payee name | Bank-specific, usually after `to` or `trf to` | Fall back to the VPA local part |
| Date | `\d{2}-\d{2}-\d{2,4}` and month-name variants | Used only when a full date and time is available, else `receivedAt` |

These are starting points. Each bank parser overrides them using the real message format.

### 5.5 Bank parsers and fixtures

- One `BankParser` per bank. A `GenericUpiParser` is the fallback so an unrecognized format still has a chance, and if it cannot find an amount it returns null (which goes to the review queue).
- Fixtures live in `src/test/resources/sms/<bankCode>/NN.txt` with a sibling `NN.expected.json` (kind, amountPaise, upiRef, payee, accountLast4).
- **Fixtures must be real messages from your own inbox with personal data redacted** (names, full account numbers, balances). Any sample SMS written in this document is synthetic and illustrative only. For example:
  `Rs 250.00 debited from A/c XX1234 on 05-12-26 to VPA shop@upi. UPI Ref 123456789012.`
  Real bank formats differ and change.

### 5.6 SmsReceiver

```kotlin
@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {
    @Inject lateinit var ingestion: SmsIngestionService
    @Inject lateinit var workScheduler: IngestWorkScheduler
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val sender = parts.firstOrNull()?.originatingAddress ?: return
        val body = parts.joinToString("") { it.messageBody.orEmpty() }   // multi-part messages
        val receivedAt = parts.first().timestampMillis
        val pending = goAsync()
        scope.launch {
            try {
                withTimeout(8_000) { ingestion.ingest(sender, body, receivedAt) }
            } catch (e: Exception) {
                workScheduler.enqueue(sender, body, receivedAt)   // retry path via WorkManager
            } finally {
                pending.finish()
            }
        }
    }
}
```

Manifest entry: declared in the manifest with `android:exported="true"` and `android:permission="android.permission.BROADCAST_SMS"`, with an intent filter for `android.provider.Telephony.SMS_RECEIVED`. Notes:

- After installation, the app must be opened once before Android delivers broadcasts to it. Onboarding covers this.
- `goAsync()` gives roughly 10 seconds. The 8 second timeout leaves headroom, with WorkManager as the fallback.
- `IngestWorker` takes sender, body, and timestamp as input data and calls the same `ingest()`.

### 5.7 InboxBackfillWorker

- Reads `Telephony.Sms.Inbox.CONTENT_URI` with columns `ADDRESS`, `BODY`, `DATE`, filtered by `DATE >= now - backfillDays`, ordered by date.
- Applies the bank sender filter in memory first, then calls `ingest()` for the rest. Nothing is stored for non-bank senders.
- **Idempotent:** the `bodyHash` unique index means running it twice produces no duplicates.
- Processes in batches (for example 200 rows), reports progress through WorkManager, and can be cancelled and resumed.
- Requires `READ_SMS`. If denied, the worker finishes with a clear "permission missing" result, not a crash.

### 5.8 Categorizer

Priority order:

1. User rules (`isUserRule = true`), highest priority first.
2. Built-in keyword rules (for example Swiggy and Zomato to Food, Uber, Ola, IRCTC, and RedBus to Transport, Amazon and Flipkart to Shopping, electricity, recharge, and broadband to Bills). Seed these in the first database creation.
3. Uncategorized (`categoryId = null`, shown as Other).

`payeeKey` normalization: lowercase, strip the VPA domain (`swiggy@icici` becomes `swiggy`), strip digits and extra whitespace. When the user changes a category and turns on "Always use this category for <payee>", `learn()` stores a user rule for that key.

### 5.9 NotificationEnricher (optional, implemented late)

A `NotificationListenerService` that watches the Google Pay notification (package name is expected to be `com.google.android.apps.nbu.paisa.user`; verify on your device). It reads a title like "Paid ₹X to Y", then finds an existing SMS-derived transaction with the same amount within a few minutes and fills in `payeeName` if it is missing. It never creates transactions on its own. SMS stays the source of truth. The user must grant notification access manually, so this feature is off by default.

---

## 6. Use cases and state

| Use case | Input | Output |
|---|---|---|
| `GetTodaySummary` | now | total paise, payment count, average daily spend (last 30 days), today's rows |
| `GetDailySeries` | range | list of (day, total), with zero-filled missing days |
| `GetCategoryBreakdown` | range | list of (category, total, share) |
| `GetTopPayees` | range, limit | list of (payee, total, count) |
| `GetReviewQueue` | none | list of raw messages needing review |
| `ResolveReviewItem` | raw message, fields or "ignore" | creates a transaction or marks ignored |

ViewModels expose `StateFlow<UiState>` built from repository `Flow`s, so a payment arriving in the background updates the open screen live.

---

## 7. Permissions and manifest

| Permission | Why |
|---|---|
| `RECEIVE_SMS` | Receive new bank SMS |
| `READ_SMS` | One-time inbox backfill |
| `POST_NOTIFICATIONS` | Only if a notification is added later |
| Notification listener access | Optional enricher, granted by the user in system settings |

Not declared: `INTERNET`, `READ_CONTACTS`, location, storage. CSV export uses the system document picker, which needs no storage permission.

---

## 8. Privacy and security

- No network permission and no analytics SDKs.
- `android:allowBackup="false"`, plus data extraction rules that exclude the database from cloud backup and device transfer.
- Non-bank messages are never stored. Ignored bank messages (OTPs, mandate notices, and so on) are stored as a hash only, never as text.
- Message bodies and amounts are never written to logs in release builds. Debug logs redact digits.
- "Delete all data" wipes the database and DataStore.
- Optional later: SQLCipher for the database, and a biometric app lock.

---

## 9. Error handling

| Situation | Behavior |
|---|---|
| Database write fails in the receiver | Retry through `IngestWorker` with backoff |
| Parser throws | Caught per message, message goes to NEEDS_REVIEW with the reason, ingestion continues |
| Permission revoked | Today screen shows the permission-denied message with a button to open settings |
| Backfill interrupted | Resumes safely, because it is idempotent |
| Unknown bank format | NEEDS_REVIEW, never dropped |

A small on-device debug screen (debug builds only) lists the last 50 ingestion results with their reasons, with message text redacted.

---

## 10. Testing strategy

| Layer | Tooling | Focus |
|---|---|---|
| Parsing units | JUnit, Truth, fixture files | Filter, classifier, extractors, bank parsers: positive and negative cases |
| Money and time | JUnit | Paise parsing, Indian formatting, day boundaries, time zone changes |
| Database | Room in-memory (Robolectric or instrumented) | Unique indexes, conflict handling, aggregation queries |
| Services | MockK, coroutines-test | Each `IngestResult` path, retry path |
| ViewModels | Turbine | State updates, empty states, live updates |
| UI | Compose UI tests | Screens, accessibility labels, 200% font scale |
| End to end | Real device | Real payment, backfill, reboot, battery restrictions |

---

## 11. Assumptions and open items

- You will provide real, redacted SMS samples for each of your banks. The parsers cannot be finished correctly without them.
- Sender header codes and notification package names above are starting points to verify on your device.
- Distribution starts as a sideloaded personal app. Play Store release is a later task with its own permission declaration.
