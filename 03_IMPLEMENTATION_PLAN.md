# UPI Expense Tracker: Implementation Plan with Trial and Retry Protocol

Companion files: `01_DESIGN.md` (what it looks like), `02_ARCHITECTURE_DATA_SERVICES.md` (what it is made of).
This file is the build order. Each unit is built, tried, checked, and retried until it is solid, before the next unit starts.

---

## 1. The trial protocol

Every unit goes through **passes**. A pass is: change the code, run the checks, record the result.

| Pass | Name | What happens | Applies to |
|---|---|---|---|
| 1 | Make it work | Implement the unit. Happy-path tests and the build are green | All units |
| 2 | Break it | Write the unit's "break list" tests (edge cases, bad input, hostile input). Fix what fails. Re-run the whole unit plus the regression suite | All units |
| 3 | Prove it | Run the unit's check in the real environment (real device, real redacted SMS, real data volume). Fix what fails. Re-run everything | Units marked ★ (critical) |

### Retry rules

1. **Up to 3 attempts per pass.** If a check fails: write one line saying expected versus actual and the suspected cause, fix, re-run. That is one retry.
2. **After 3 failed attempts in the same pass, stop.** Write a blocker note (what was tried, what you now suspect) and ask the human. Do not keep changing code.
3. **Never weaken a test to make it pass.** Change a test only if the test itself is wrong, and record why in the log.
4. **Regression gate.** After a unit finishes a pass, run the full test suite. If an earlier unit breaks, that counts as a failed attempt for the current unit.
5. **No skipping ahead.** A unit is Done only when its last required pass is fully green: all tests pass, the build is green, and lint has no new warnings.
6. **Fix the cause, not the symptom.** If the same kind of failure appears twice, find the shared cause before the third attempt.

### Attempt log (copy this per unit)

```
Unit: U2.2 MessageClassifier ★
Pass 1  attempt 1: FAIL  expected Otp, got Other for "use 482913 to verify"   cause: keyword list missing "verify"
Pass 1  attempt 2: PASS
Pass 2  attempt 1: FAIL  3 of 14 break cases                                   cause: mandate check ran after debit check
Pass 2  attempt 2: PASS
Pass 3  attempt 1: FAIL  2 real messages misclassified (see fixtures 07, 11)   cause: bank uses "Sent Rs" wording
Pass 3  attempt 2: PASS
Result: DONE (6 attempts total)
```

### Global definition of done (every unit)

- Build, unit tests, and lint are green.
- New behavior has tests, including at least one negative case.
- No hard-coded colors, sizes, or strings in UI units (tokens and string resources only).
- No message text or amounts in release logs.
- The attempt log is filled in.

---

## 2. Before you start

1. Install the toolchain (current stable Android Studio, JDK as required by the Android Gradle Plugin) and create an emulator on API 34 or newer, plus one on API 28 for the blur fallback.
2. Collect **real redacted SMS samples** for each of your banks: at least 5 per bank, including debits, credits, OTPs, a failed payment, an autopay notice, and a promo. Remove names, full account numbers, and balances. Put them in a folder to be used as fixtures in phase 2.
3. Have a physical Android phone ready for ★ units (receiver, backfill, background reliability).
4. Confirm current versions and API names for Compose, Room, Hilt, Haze, and Vico when creating the version catalog.

Build order rationale: the risky part is reading SMS correctly, so logic comes first (phases 1 to 3), then presentation (phases 4 to 6).

---

## Phase 0: Project foundation

### U0.1 Project skeleton
- **Build:** Kotlin + Compose + Hilt + Room + DataStore + WorkManager project, version catalog, empty themed `MainActivity`.
- **Check:** `./gradlew assembleDebug testDebugUnitTest lint` all succeed. App launches on the emulator to a blank screen.
- **Break list:** rotate the device, switch dark/light, kill and restart the process. No crashes.

### U0.2 Manifest and permissions
- **Build:** declare `RECEIVE_SMS` and `READ_SMS`, the `SmsReceiver` stub with the `BROADCAST_SMS` guard, `allowBackup=false`, data extraction rules.
- **Check:** inspect the merged manifest or run `aapt2 dump permissions app-debug.apk`. `INTERNET` must **not** appear.
- **Break list:** add a library and confirm it did not pull in `INTERNET` through manifest merging. Rebuild after each dependency added.

---

## Phase 1: Data foundation

### U1.1 Money and formatting ★
- **Build:** `Money` value class, `parse`, Indian-grouped `format`.
- **Pass 1 tests:**

| Input | Expected paise |
|---|---|
| `"250"` | 25000 |
| `"1,234.50"` | 123450 |
| `"0.50"` | 50 |
| `"1,00,000.00"` | 10000000 |

| Paise | `format()` | `format(showPaise = true)` |
|---|---|---|
| 124000 | `₹1,240` | `₹1,240.00` |
| 12345600 | `₹1,23,456` | `₹1,23,456.00` |
| 5 | `₹0` | `₹0.05` |

- **Break list:** `"Rs.5"`, `"5."`, `".5"`, `""`, `"abc"`, `"1,2,3"`, `"-5"`, `"99999999999.99"`, three decimals `"1.234"`. Invalid input returns null, never throws. No `Double` anywhere in the money path.
- **Pass 3:** formatting renders correctly in the emulator at 200% font scale.

### U1.2 Entities and DAOs
- **Build:** all entities and DAOs from the architecture file, database class, default categories and bank seed data.
- **Pass 1 tests (in-memory Room):** insert and read each entity. Inserting two transactions with the same `upiRef` leaves one row and the second insert returns `-1`. Two rows with `upiRef = null` are both accepted. Deleting a category sets `categoryId` to null on its transactions.
- **Break list:** insert 1,000 rows in one transaction. Duplicate `dedupeKey` with different `upiRef`. Foreign key to a deleted raw message.

### U1.3 Aggregation queries ★
- **Build:** daily totals, category breakdown, top payees, review count.
- **Pass 1 tests:** known set of rows gives the expected totals.
- **Break list:**
  - A payment at 23:59:59 and one at 00:00:00 land on different days (Asia/Kolkata).
  - Changing the device time zone changes the grouping and nothing crashes.
  - Credits are excluded from spend totals.
  - Empty range returns an empty list.
  - Missing days are zero-filled by the use case.
- **Pass 3:** 10,000 rows on the emulator. Target: each query completes in well under 100 ms. If not, add or fix indexes before moving on.

### U1.4 Settings store
- **Build:** DataStore wrapper for the settings in the architecture file.
- **Check:** values persist across process death. Defaults apply on first run.

---

## Phase 2: Filtering and parsing (the heart of the app)

All units in this phase are ★. Each runs all three passes.

### U2.1 BankSenderFilter ★
- **Pass 1 tests** (with `HDFCBK` and `SBIUPI` enabled):

| Sender | Expected bank code |
|---|---|
| `VM-HDFCBK-S` | `HDFCBK` |
| `AX-SBIUPI-T` | `SBIUPI` |
| `HDFCBK` | `HDFCBK` |
| `vm-hdfcbk-s` | `HDFCBK` |
| `+919876543210` | null |
| `JD-AMAZON-P` | null |
| `VM-HDFCBKX-S` | null |
| `VM-HDFCBK-S` with HDFCBK disabled | null |

- **Break list:** empty string, whitespace, a sender with five segments, unicode characters, a very long string.
- **Pass 3:** run against the sender column of your entire real inbox. List every distinct sender the filter accepts and confirm each is a bank you actually use. List every distinct sender it rejects that looks like a bank and fix the allowlist.

### U2.2 MessageClassifier ★
- **Pass 1 tests** (synthetic samples; replace with your real fixtures in Pass 3):

| Message (shortened) | Expected |
|---|---|
| `123456 is your OTP. Do not share.` | Otp |
| `Rs 250.00 debited from A/c XX1234 to VPA shop@upi. UPI Ref 123456789012` | UpiDebit |
| `Rs 500.00 credited to A/c XX1234 from VPA friend@upi. UPI Ref 123456789013` | UpiCredit |
| `Your UPI mandate of Rs 199 will be debited on 07-12-26` | Mandate |
| `UPI payment of Rs 250 failed. Amount not debited.` | Failed |
| `Collect request of Rs 300 from abc@upi. Approve in your UPI app.` | Request |
| `Get cashback of Rs 100 on your next UPI payment!` | Other |
| `Rs 80 debited from A/c XX1234. Not you? Call 1800...` | not a UPI message: expected Other |

- **Break list:** message with both `debited from` and `credited to` is a debit. A debit message that contains the word `OTP` in its fraud warning ("never share OTP") must **still** be a debit. This will fail on the first attempt if OTP is checked naively. Decide a rule (for example OTP only wins when no amount and debit word are present) and test it. Also test mixed case, extra whitespace, and a message with the amount before and after `Bal`.
- **Pass 3:** run over your real inbox. For every bank-sender message, the classification must be reviewed by eye on a sample of at least 100 messages. Zero false positives (non-payments classified as UpiDebit) is the target.

### U2.3 Field extractors ★
- **Pass 1 tests:**

| Message | Amount | Ref | Account |
|---|---|---|---|
| `Rs 250.00 debited from A/c XX1234 ... UPI Ref 123456789012` | 25000 | `123456789012` | `1234` |
| `INR 1,250.50 sent from A/c **9876 ... Ref No 987654321098` | 125050 | `987654321098` | `9876` |
| `Rs 80 debited ... Avl Bal Rs 12,345.67` | **8000, not 1234567** | null | |

- **Break list:** two 12-digit numbers in one message (pick the one beside the label), amount with no decimals, amount with a trailing full stop (`Rs 250.`), `₹` symbol, no reference present, no account number present.
- **Pass 3:** run on all real debit messages. Print extracted fields next to the original and check them by eye.

### U2.4 Bank parsers ★ (one unit per bank)
- **Prerequisite:** the real redacted fixtures for that bank (section 2).
- **Build:** a `BankParser` for the bank, with fixtures and `.expected.json` files.
- **Pass 1:** all fixtures for that bank parse as expected.
- **Break list:** multi-line message, extra spaces, different wording for sent or paid, missing reference, payee given only as a VPA, payee name with special characters.
- **Pass 3 (the important one):** run the parser over your last 30 days of that bank's real messages. The acceptance rule is:
  - **Zero false positives:** no non-payment becomes a transaction.
  - **Zero silent drops:** every UPI debit message is either parsed correctly or lands in NEEDS_REVIEW.
  - Total parsed spend for the 30 days matches your bank statement to the rupee.
  Any mismatch means a new fixture, a parser fix, and a re-run of Pass 3.

### U2.5 GenericUpiParser ★
- **Build:** fallback parser for unknown formats.
- **Check:** for each fixture of each bank, delete the bank parser and confirm the generic parser either parses correctly or returns null. It must **never** return a wrong amount. A wrong amount is worse than a review item.

### U2.6 DuplicateResolver ★
- **Pass 1 tests:** same `upiRef` twice is a duplicate. Same `dedupeKey` with null `upiRef` is a duplicate. Different amounts are not.
- **Break list:** same payment delivered twice by the carrier, same payment arriving as SMS and later during backfill, two different payments of the same amount to the same payee on different days (not duplicates), same amount and payee within the same minute with different references (not duplicates), concurrent inserts from two coroutines (exactly one row survives).

### U2.7 Categorizer
- **Pass 1 tests:** built-in keywords map correctly. A user rule beats a built-in rule. Unknown payee is uncategorized. `learn()` creates a rule that applies to the next transaction.
- **Break list:** uppercase payee, VPA with digits, empty payee, payee matching two rules (priority decides).

---

## Phase 3: Ingestion

### U3.1 SmsIngestionService ★
- **Build:** the pipeline from the architecture file.
- **Pass 1 tests (fake repositories):** one test per `IngestResult` path: NotBank, Duplicate, Ignored (OTP, mandate, failed, request, other), credit handling per the setting, NeedsReview (parser returned null), Saved.
- **Break list:**
  - Same message ingested twice returns `Duplicate` the second time.
  - Parser throws: result is NeedsReview, the pipeline continues.
  - Database throws on the final insert: nothing is half-saved (single database transaction).
  - An OTP body is **never** present in the stored data (check the database rows).
  - Ingest 500 messages concurrently: no crash, no duplicates.

### U3.2 SmsReceiver ★
- **Build:** receiver, `goAsync()` handling, `IngestWorker` retry path.
- **Pass 1:** instrumented test calling the receiver with a constructed SMS intent, then assert the database row.
- **Pass 2 break list:**
  - Multi-part SMS arrives as several parts and produces **one** transaction.
  - A non-bank sender produces nothing stored.
  - Receiver finishes within the `goAsync()` limit (log elapsed time).
  - Simulated database failure falls back to `IngestWorker`, and the worker eventually saves it.
- **Pass 3 (real device):**
  1. Install, open the app once, grant SMS permission.
  2. Make a real ₹1 UPI payment. The transaction must appear in the database within a few seconds, once, with the correct amount, payee, and reference.
  3. Swipe the app away from recents, make another ₹1 payment: it must still be captured.
  4. Reboot the phone, make another ₹1 payment: still captured.
  5. Turn on battery saver, make another: still captured.
  6. If the emulator console supports sending SMS from an alphanumeric sender, also run `adb emu sms send` tests. If it does not, rely on the instrumented test and the real device.

### U3.3 InboxBackfillWorker ★
- **Build:** the worker from the architecture file.
- **Pass 1 tests:** a fake inbox cursor with bank, non-bank, and OTP messages gives the expected counts.
- **Break list:**
  - **Run it twice: the second run adds zero rows.**
  - Permission denied returns a clear result, no crash.
  - Cancel in the middle and restart: ends with the same total as an uninterrupted run.
  - Inbox with 10,000 messages completes without running out of memory (batches).
  - Messages older than `backfillDays` are skipped.
- **Pass 3 (real device):** run on your real inbox. Compare the count and total spend against your bank statement for the same 30 days.

---

## Phase 4: Domain state

### U4.1 Repositories and use cases
- **Build:** the use cases from section 6 of the architecture file.
- **Pass 1 tests (Turbine):** each use case emits the expected values from known data.
- **Break list:** empty database, a single transaction, a payment arriving while the flow is collected (the flow emits again), zero-filled days, average daily spend with fewer than 30 days of data (divide by days that have data since the first transaction, and document the rule).

### U4.2 ViewModels
- **Build:** one ViewModel per screen exposing `StateFlow<UiState>` with loading, empty, content, and error states.
- **Check:** state survives configuration change. Process death restores from the database, not from memory.

---

## Phase 5: Design system

### U5.1 Tokens, theme, typography
- **Build:** color tokens (dark and light), Inter font, type scale, shapes, spacing, from `01_DESIGN.md`.
- **Check:** a preview screen renders every token. Compare against the design file section by section.
- **Break list:** system font scale at 200%, dark and light switch at runtime.

### U5.2 AuroraBackground
- **Build:** static Canvas background per section 2.2 of the design.
- **Check:** looks correct in dark and light. No banding visible on the emulator. Static (no frame cost at idle).

### U5.3 GlassSurface ★
- **Build:** the five-layer glass recipe with tier A (blur) and tier B (solid fallback).
- **Pass 1:** renders on an API 31+ emulator with real blur.
- **Pass 2 break list:** "Reduce transparency" on gives tier B. API 28 emulator gives tier B. Glass inside glass stays within the two-layer limit. Scrolling content passes under a glass tab bar correctly. Fallback has the same border and shadow.
- **Pass 3 (real mid-range device):** scroll a 100-row list under the glass tab bar. Check janky frame percentage with `adb shell dumpsys gfxinfo <package>`; target is a low single-digit percentage. If blur causes jank, reduce blur radius or the number of simultaneous glass surfaces before moving on.
- **Contrast:** measure text contrast on glass against the brightest part of the aurora, in both themes.

### U5.4 Components
- **Build:** `AmountText`, `FloatingTabBar`, `SegmentedControl`, `TransactionRow`, `CategoryChip`, `GlassSheet`, `ReviewBanner`, `EmptyState`, charts.
- **Check per component:** previews for each state, TalkBack label, 48dp touch target.
- **Break list:** very long payee name (ellipsis), very large amount (`₹9,99,99,999`), 200% font scale, RTL layout does not crash.
- **Charts additionally:** zero data, one data point, all-equal values, one huge outlier, 31 bars on a narrow screen.

---

## Phase 6: Screens

Build in this order. For every screen: run the design acceptance checklist (section 9 of the design file), then a Compose UI test, then 2 passes.

### U6.1 Onboarding and permissions ★
- **Check:** bank selection saves the allowlist. Permission granted starts the backfill. Permission denied shows the explanation and still lets the user into the app.
- **Break list:** deny, then allow later in system settings and return to the app. "Don't ask again" path. Skip the import step.

### U6.2 Today
- **Check:** the hero total, count, and "usual day" comparison match the database. A payment arriving in the background updates the open screen live.
- **Break list:** no payments today, 100 payments today, midnight rollover while the screen is open (it moves to the new day), review banner appears and disappears correctly.

### U6.3 Activity
- **Check:** grouped by day with correct day totals, search, filters, swipe to delete with undo.
- **Break list:** 5,000 transactions scroll smoothly (lazy list, paging if needed), search with no results, delete then undo restores the same row.

### U6.4 Transaction detail and recategorize
- **Check:** changing a category updates all totals. "Always use this category" creates a rule that applies to the next matching payment.
- **Break list:** edit amount to zero (rejected), delete the open item from another place, rapid repeated edits.

### U6.5 Insights
- **Check:** every range (Day, Week, Month, Year) totals match direct database sums. Chart tooltip values match the list below.
- **Break list:** range with no data, range crossing a month or year boundary, a category with a single payment.

### U6.6 Review queue ★
- **Check:** saving a review item creates exactly one transaction and clears the item. "Not a payment" marks it ignored and it never returns.
- **Break list:** save the same item twice quickly, review item with a missing amount (cannot be saved until entered), 50 items in the queue.

### U6.7 Settings
- **Check:** bank toggles change the allowlist immediately for new messages. Reduce transparency switches the whole app to tier B instantly. Theme choice persists. Delete all data empties every screen.
- **Break list:** disable all banks (warning shown, no crash), delete all data while a backfill is running (backfill cancelled first).

---

## Phase 7: Export and optional enrichment

### U7.1 CSV export ★
- **Build:** user-initiated export through the system document picker.
- **Pass 1 tests:** header row, one row per transaction, amounts as plain decimals (`250.00`), ISO dates.
- **Break list:** payee with a comma, quote, or newline is escaped correctly. UTF-8 with the `₹` sign opens correctly in a spreadsheet app. 10,000 rows export without out-of-memory. User cancels the picker with no crash.
- **Pass 3:** open the exported file in a spreadsheet and confirm the sum equals the Insights total.

### U7.2 NotificationEnricher (optional)
- **Check:** with notification access granted, a real GPay payment fills in the payee name on the existing SMS-derived transaction. With access not granted, nothing breaks.
- **Break list:** notification arrives before the SMS (no match found; it must not create a transaction), notification text format changes (no crash, no change), two payments of the same amount within minutes (match the closest one).

---

## Phase 8: Hardening and release

### U8.1 Background reliability ★
- **Build:** an in-app help screen with per-brand steps (autostart, battery optimization, "sleeping apps" settings).
- **Pass 3 (real device, your own phone brand):** follow the in-app steps, then repeat the real ₹1 payment test after 24 hours idle, and again after a reboot.

### U8.2 Performance and process death
- **Check:** cold start time, scroll smoothness with 10,000 transactions, memory stays stable during a long backfill. Kill the process mid-ingestion and restart: no corrupt data.

### U8.3 Privacy audit ★
- **Checklist:**
  - [ ] Merged manifest has no `INTERNET`.
  - [ ] Release logs contain no message bodies or amounts (search the code and run a release build with logcat open during a payment).
  - [ ] IGNORED raw messages have a null body in the database (inspect the database).
  - [ ] Backup and device transfer exclude the database.
  - [ ] "Delete all data" leaves no rows and no DataStore values.

### U8.4 Release build
- **Check:** build a release variant with shrinking enabled (R8). Add keep rules for Room, Hilt, and the receiver if needed. Run the full test suite and the real ₹1 payment test on the **release** build, since minification bugs only appear there. Sign the APK.

---

## 3. Final acceptance scenarios

Run on a real device with the release build. All must pass.

| # | Scenario | Expected |
|---|---|---|
| E1 | Make a real ₹1 UPI payment | One transaction in a few seconds: correct amount, payee, reference |
| E2 | Receive an OTP from your bank | Nothing appears, nothing stored as text |
| E3 | Receive a UPI credit | Handled per the credits setting |
| E4 | Carrier redelivers the same SMS | Still one transaction |
| E5 | A bank message in an unknown format arrives | Appears in the review queue, is not lost |
| E6 | Swipe the app away, reboot, then pay | Payment still captured |
| E7 | 30-day backfill | Count and total match your bank statement exactly |
| E8 | Dark, light, and Reduce transparency | All screens pass the design checklist |
| E9 | Delete all data | App returns to the empty state, no residue |

---

## 4. Progress report format

After each phase, report this table:

| Unit | Passes used | Attempts total | Status | Notes |
|---|---|---|---|---|
| U2.1 BankSenderFilter ★ | 3 | 5 | Done | Allowlist extended with 2 senders found in the real inbox |
| U2.2 MessageClassifier ★ | 3 | 6 | Done | OTP rule changed, see log |
| U2.4 HDFC parser ★ | 2 | 3 | Blocked | Needs 2 more real samples |

Any unit with a total of 6 or more attempts gets a short note on the shared cause, so the same problem is not repeated in later units.
