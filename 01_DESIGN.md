# UPI Expense Tracker: Design Spec

Platform: Android (Kotlin, Jetpack Compose)
Direction: minimalist, iPhone-style glassmorphism, dark first with a light variant
Companion files: `02_ARCHITECTURE_DATA_SERVICES.md`, `03_IMPLEMENTATION_PLAN.md`

---

## 1. Design intent

A quiet daily-spend tracker. The day's total comes first and everything else supports it.

**Principles**

1. **One hero.** The single bold element in the whole app is the day's total: large, light weight, tabular numerals. Everything around it stays restrained.
2. **Glass is structure, not decoration.** Frosted glass marks things that float above content or can be interacted with (cards, tab bar, sheets). Content that only informs sits directly on the background.
3. **Few colors, lots of light.** A deep ink background with a soft aurora glow behind the glass. Accent colors carry meaning (interactive, positive, needs attention) and are never decorative.
4. **Calm motion.** Springs, short durations, and motion only in response to a person's action or a new payment arriving.
5. **Never silently lose a payment.** Anything the parser is unsure about is visible in a review queue, not hidden.

Avoid: ALL-CAPS labels, numbered or dotted meta strings, arrows in button text, gradient washes on every card, identical shadows everywhere, glass stacked more than two layers deep.

---

## 2. Visual language

### 2.1 Color tokens

| Token | Dark (primary) | Light (Frost) |
|---|---|---|
| `bg.base` | Ink `#0C1226` | `#EDF1FA` |
| `aurora.blue` | `#4F7CFF` | `#8FB0FF` |
| `aurora.mint` | `#3DDBB5` | `#7BE8CF` |
| `aurora.rose` | `#FF8FB1` | `#FFB8CF` |
| `glass.fill` | `#FFFFFF` at 10% | `#FFFFFF` at 58% |
| `glass.fillStrong` (tab bar, sheets) | `#FFFFFF` at 16% | `#FFFFFF` at 72% |
| `glass.borderTop` | `#FFFFFF` at 40% | `#FFFFFF` at 90% |
| `glass.borderBottom` | `#FFFFFF` at 6% | `#1B2440` at 8% |
| `glass.solidFallback` | `#1A2142` at 92% | `#FFFFFF` at 90% |
| `text.primary` | `#FFFFFF` at 94% | `#0F1730` |
| `text.secondary` | `#FFFFFF` at 64% | `#0F1730` at 64% |
| `text.tertiary` (hints only) | `#FFFFFF` at 40% | `#0F1730` at 42% |
| `accent` (interactive) | `#4F7CFF` | `#3560E8` |
| `positive` (credits) | `#3DDBB5` | `#0E9F7E` |
| `attention` (review queue) | `#FFB454` | `#C77700` |

Category colors (used for the small category dot and the ring chart only):
Food `#FF9F6B`, Transport `#6BC4FF`, Shopping `#B48CFF`, Bills `#5EE0C0`, Entertainment `#FF8FB1`, Health `#7BE495`, Groceries `#F5D76E`, Other `#A3ACC2`.

Rules:
- Debit amounts use `text.primary`, never red. Spending is the normal state of this app, not an alarm.
- Credits use `positive` with a `+` sign. Debits use a true minus sign `−`.
- `text.tertiary` is for non-essential hints only. Anything a person needs to read uses primary or secondary.

### 2.2 Background (aurora)

Base `bg.base` with three soft radial glows, drawn once on a Canvas and static (no looping animation):

| Glow | Center (x, y) | Radius (of screen width) | Alpha dark / light |
|---|---|---|---|
| `aurora.blue` | 15%, 10% | 70% | 55% / 40% |
| `aurora.mint` | 90%, 35% | 55% | 35% / 30% |
| `aurora.rose` | 30%, 95% | 60% | 28% / 28% |

Add 2 to 3% noise over the whole background to prevent gradient banding. The hero number sits over the blue glow, so contrast must be checked against the brightest part of it.

### 2.3 Glass recipe

Every glass surface is the same five layers:

1. **Backdrop blur:** 28dp for cards, 40dp for the tab bar and sheets.
2. **Tint fill:** `glass.fill` (or `glass.fillStrong` for the tab bar and sheets).
3. **Border:** 1dp gradient from `glass.borderTop` (top-left) to `glass.borderBottom` (bottom-right). This edge highlight is what sells the glass look.
4. **Noise:** 3% to avoid banding.
5. **Shadow:** offset y 8dp, blur 32dp, black at 20% (dark) or `#1B2440` at 10% (light).

Rules:
- Surfaces inside a glass card are flat: `#FFFFFF` at 6% fill, no extra blur. Never more than two glass layers deep (for example a sheet over a card).
- Real backdrop blur is available from Android 12 (API 31). Implement it with Haze (chrisbanes/haze) or an equivalent library. Confirm the current API at project start, since modifier names have changed between versions.

**Fallback tiers**

| Tier | When | Rendering |
|---|---|---|
| A | API 31+ and "Reduce transparency" off | Full recipe above |
| B | API below 31, or "Reduce transparency" on | No blur. Fill is `glass.solidFallback`, same border and shadow |

### 2.4 Typography

Typeface: **Inter** (open license, bundled in the app). SF Pro is licensed for Apple platforms, so it is not used here. Inter is the closest match for the iPhone feel.

| Style | Size / line | Weight | Use |
|---|---|---|---|
| Display | 56 / 60 | 300 | Today's total only |
| Title | 28 / 34 | 600 | Screen titles, insight totals |
| Headline | 20 / 26 | 600 | Card titles |
| Body | 16 / 22 | 400 | Row titles, content |
| Callout | 14 / 20 | 500 | Secondary text, buttons |
| Caption | 12 / 16 | 500 | Timestamps, chart labels (sentence case) |

- Display letter-spacing −2%. All amounts use tabular numerals (`fontFeatureSettings = "tnum"`).
- Amounts use Indian grouping (₹1,23,456) via `Locale("en", "IN")`.
- Summaries show whole rupees. Lists show decimals only when non-zero. The detail sheet always shows exact paise.
- Layouts must survive 200% font scale. The Display number shrinks to fit rather than clipping.

### 2.5 Shape, spacing, icons

- 4dp base grid. Screen horizontal padding 20dp. Card padding 20dp. Gap between cards 12dp.
- Radii: card 28dp, inner tile 20dp, chip and pill full, bottom sheet top corners 32dp.
- Icons: Material Symbols Rounded, 24dp, weight 300, outlined. Filled variant only for the selected tab.
- Minimum touch target 48dp.

---

## 3. Components

| Component | Description | States |
|---|---|---|
| `AuroraBackground` | The Canvas background (2.2) | light, dark |
| `GlassCard` | Glass surface per 2.3, radius 28dp | default, pressed (scale 0.98), fallback tier B |
| `AmountText` | Indian-grouped rupee text with tabular numerals, sign-aware | debit, credit, hero (Display) |
| `FloatingTabBar` | Glass pill, 64dp high, 16dp above the bottom inset, 3 tabs: Today, Insights, Activity | selected, unselected |
| `SegmentedControl` | Glass pill with a sliding selection thumb (Day, Week, Month, Year) | selected, unselected |
| `TransactionRow` | Category dot, payee, time, amount. Flat inside a card | default, needs review (attention dot) |
| `CategoryChip` | Pill with category dot and name | default, selected |
| `GlassSheet` | Bottom sheet, `glass.fillStrong`, 40dp blur, drag handle | collapsed, expanded |
| `ReviewBanner` | Slim glass banner with `attention` dot, shown when messages need review | visible, hidden |
| `EmptyState` | Centered icon, one sentence, one action | per screen |
| Charts | Daily bars, category ring (section 5) | selected point, empty |

---

## 4. Screens

Navigation: single activity. Floating tab bar with Today, Insights, Activity. Settings opens from the gear icon on Today.

### 4.1 Onboarding and permissions (3 short steps, shown once)

```
┌──────────────────────────────┐
│                              │
│                              │
│   Your UPI spending,         │
│   tracked automatically.     │
│                              │
│   Bank alerts are read on    │
│   this phone only. Nothing   │
│   is ever uploaded.          │
│                              │
│   ┌────────────────────────┐ │
│   │ Choose your banks      │ │  step 1: banks (multi-select chips)
│   └────────────────────────┘ │
│            ● ○ ○             │
└──────────────────────────────┘
```

1. **Choose your banks.** Multi-select chips for the supported bank senders. This builds the sender allowlist.
2. **Allow SMS access.** One sentence explaining why, then the system permission prompt.
3. **Import the last 30 days.** Progress indicator, then straight to Today. Skippable.

### 4.2 Today

```
┌──────────────────────────────┐
│  Sat, 5 Dec               ⚙  │
│                              │
│  Spent today                 │
│  ₹1,240                      │  Display, over the blue glow
│  6 payments, ₹310 more than  │  Callout, text.secondary
│  your usual day              │
│                              │
│ ┌──────────────────────────┐ │
│ │ This week        ₹6,420  │ │  GlassCard with 7 daily bars
│ │  ▂  ▃  ▅  ▂  ▇  ▃  ▆     │ │
│ │  M  T  W  T  F  S  S     │ │
│ └──────────────────────────┘ │
│                              │
│ ┌──────────────────────────┐ │
│ │ ● Swiggy         −₹420   │ │  today's payments, newest first
│ │   1:42 pm                │ │
│ │ ● Uber           −₹186   │ │
│ │   11:05 am               │ │
│ │ ● Chai Point      −₹90   │ │
│ │   9:12 am                │ │
│ └──────────────────────────┘ │
│  ┌ 2 payments need review ┐  │  ReviewBanner, only when needed
│    ┌────────────────────┐    │
│    │  Today Insights Act│    │  FloatingTabBar
│    └────────────────────┘    │
└──────────────────────────────┘
```

"Usual day" is the average daily spend over the last 30 days. Tapping a row opens the detail sheet. Tapping the week card opens Insights.

### 4.3 Insights

```
┌──────────────────────────────┐
│  Insights                    │
│  ┌──[ Day Week Month Year ]┐ │  SegmentedControl
│                              │
│  ₹38,540                     │  Title
│  Spent in December           │
│ ┌──────────────────────────┐ │
│ │   ▂▃▂▅▂▇▃▂▆▃▂▅▂▃▇▂▃      │ │  daily bars, tap a bar for a tooltip
│ └──────────────────────────┘ │
│ ┌──────────────────────────┐ │
│ │   ◜‾‾◝   Food     ₹12,300│ │  category ring + legend
│ │   ◟__◞   Transport ₹6,120│ │
│ │          Shopping  ₹5,980│ │
│ └──────────────────────────┘ │
│ ┌──────────────────────────┐ │
│ │ Top payees               │ │
│ │ Swiggy              ₹4,820│ │
│ │ Uber                ₹3,110│ │
│ └──────────────────────────┘ │
└──────────────────────────────┘
```

### 4.4 Activity

Search field (glass pill) at the top, then all transactions grouped by day with a sticky glass day header showing that day's total. Filter chips: All, Debits, Credits, Needs review. Swipe left to delete, with an undo snackbar.

### 4.5 Transaction detail (GlassSheet)

Large amount, payee, category chip (tap to change), date and time, bank and account last 4, UPI reference (tap to copy), note field. Actions: Change category, Edit amount or payee, Delete. After changing a category, offer "Always use this category for Swiggy" as a toggle.

### 4.6 Review queue

Opened from the ReviewBanner or the Needs review filter. Each item shows the bank message text and the fields the parser could find, with the missing ones highlighted in `attention`. Actions: Save as payment (fill in the missing fields) or Not a payment (ignore). Saving or ignoring removes it from the queue.

### 4.7 Settings

Banks (toggle each sender), Categories and rules, Reduce transparency, Theme (System, Dark, Light), Export as CSV, Delete all data (confirmation required), Background reliability help (per-brand instructions, see implementation plan phase 8).

---

## 5. Charts

Built with Vico (or Compose Canvas if Vico cannot meet the spec).

- **Daily bars:** rounded top corners 6dp, 8dp wide. Unselected bars `#FFFFFF` at 28%, selected bar `accent`. No grid lines, only a hairline baseline. Axis labels only for the first and last points, plus the selected one.
- **Category ring:** 10dp stroke, rounded caps, 4 degree gaps between segments, category colors, total in the center. Tapping a segment highlights its legend row.
- **Tooltip:** a small glass pill above the selected bar with the date and amount.
- **Empty chart:** a flat hairline with the text "No payments in this period".
- Bars animate in once per screen visit with a short spring (under 400ms). Data updates from new payments animate the changed bar only.

---

## 6. Motion and haptics

| Moment | Motion |
|---|---|
| Screen open | No entrance animation on lists. The hero number counts up once (600ms) the first time Today appears in a session |
| New payment arrives | Row fades in with a 12dp rise, total updates with a short count change |
| Segmented control | Thumb slides with a spring (damping 0.8, medium-low stiffness), light haptic tick |
| Sheet | Drag with rubber-banding, spring settle |
| Tab change | Cross-fade, 150ms |
| Press feedback | Scale 0.98 on glass cards |

Respect the system "Remove animations" setting: replace all motion with instant changes or simple fades.

---

## 7. Accessibility and fallbacks

- Text contrast of at least 4.5:1 on glass (3:1 for Display and Title sizes). Verify against the brightest part of the aurora behind each text block, in both themes.
- "Reduce transparency" setting in the app (and automatic when the device blur is unavailable) switches to fallback tier B.
- TalkBack: every row reads as a sentence, for example "Swiggy, 420 rupees, 1:42 pm, Food". The hero reads "1,240 rupees spent today, 6 payments".
- Charts expose a text summary and the selected value as content descriptions.
- 48dp minimum touch targets. Works at 200% font scale. Visible focus indicator for keyboard and switch access.

---

## 8. Copy

Sentence case, plain verbs, no filler. Errors explain what happened and what to do.

| Place | Text |
|---|---|
| Today empty | "Nothing spent today." |
| Activity empty | "No payments yet. New UPI payments appear here automatically." |
| SMS permission rationale | "Allow SMS access so the app can read bank alerts on this phone. Messages never leave your device." |
| Permission denied | "SMS access is off, so payments can't be tracked automatically. Turn it on in Settings." |
| Review banner | "2 payments need review" |
| Review item | "Couldn't read the amount. Add it to save this payment." |
| Delete all data | "Delete all payments and settings from this phone? This can't be undone." |
| Delete action | "Delete everything" |
| Import progress | "Importing the last 30 days" |

The same action keeps the same name everywhere: a button that says "Delete" produces a message that says "Deleted".

---

## 9. Design acceptance checklist

Run this on every screen before it is marked done.

- [ ] Uses tokens only. No hard-coded colors, sizes, or radii.
- [ ] Glass surfaces follow the five-layer recipe and the two-layer depth limit.
- [ ] Hero number is the only Display-size text in the app.
- [ ] Dark, light, and Reduce transparency variants all checked.
- [ ] Contrast measured, not guessed, for all text on glass.
- [ ] Works at 200% font scale with no clipping.
- [ ] TalkBack reads each row and chart sensibly.
- [ ] Animations respect "Remove animations".
- [ ] Indian number grouping and the ₹ sign everywhere.
- [ ] Empty, loading, and error states exist and use the copy table.
- [ ] Scrolling a 100-row list on a mid-range device shows no visible jank.
