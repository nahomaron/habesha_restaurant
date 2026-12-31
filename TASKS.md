# Tracker

The one list of work for people and agents. Take tasks with the `work-on-task` skill.

**Status:** `Todo`, `Doing`, `Review` (waiting for a person), `Blocked` (say why in Notes), `Done`.
**Owner:** who is on it now: `Claude`, `Codex` or `Person`. `Person` tasks are not for agents.
**Needs:** tasks that must be `Done` first.
⚠ marks payments, authentication and refunds: a person must review these.

This file is public while the repository is public. Keep names, prices and account details out of it.

## 1. Foundation

| ID | Task | Status | Owner | Needs | Done when | Notes |
|---|---|---|---|---|---|---|
| T-001 | Repository, API contract and CI | Review | Person | – | The Backend run is green on GitHub | Spring code not compiled yet |
| T-002 | Branches, menu and basket pricing | Review | Person | T-001 | CI is green and a person has read the pricing rules | |
| T-003 | Tracker and shared agent skills | Review | Person | – | Claude Code and Codex both list the four skills | |
| T-004 | Choose sign-in: email code or SMS code | Todo | Person | – | The choice is written in Notes | Email suggested for the pilot |
| T-005 | Company domain, email and one-page website | Todo | Person | – | Site is live with a privacy policy | |
| T-006 | Apple Developer organisation account | Todo | Person | T-005 | Developer can create app IDs | Needs a D-U-N-S number, which can be requested now |
| T-007 | Payment provider account | Todo | Person | – | Sandbox access works | |

## 2. Orders and staff (backend)

| ID | Task | Status | Owner | Needs | Done when | Notes |
|---|---|---|---|---|---|---|
| T-010 | Customer sign-in with a one-time code ⚠ | Todo | – | T-002, T-004 | Codes expire, work once and are rate limited; tests prove it | |
| T-011 | Place an order | Todo | – | T-010 | Server reprices the basket; repeating a request creates one order; state changes are logged | |
| T-012 | Order status and history | Todo | – | T-011 | A customer sees only their own orders | |
| T-013 | Opening hours and delivery area per branch | Todo | – | T-002 | Closed branches and out-of-area addresses are refused | |
| T-014 | Staff sign-in and roles ⚠ | Todo | – | T-010 | Staff reach only their branch; the owner reaches all | |
| T-015 | Staff order queue: accept, reject, update | Todo | – | T-011, T-014 | Only allowed state changes succeed | |
| T-016 | Sold-out items and pause switches | Todo | – | T-014 | Changes show in the menu and quotes at once | |
| T-017 | Table codes for dine-in | Todo | – | T-011 | An order carries a valid branch and table | |

## 3. Payments (backend)

| ID | Task | Status | Owner | Needs | Done when | Notes |
|---|---|---|---|---|---|---|
| T-020 | Provider interface and sandbox checkout ⚠ | Todo | – | T-007, T-011 | A sandbox card payment starts for an order | |
| T-021 | Verified payment notifications ⚠ | Todo | – | T-020 | Forged, repeated and wrong-amount notifications never mark an order paid | |
| T-022 | Refunds ⚠ | Todo | – | T-014, T-015, T-021 | Rejecting a paid order refunds it once; manual refunds need a manager | |
| T-023 | Instant EFT ⚠ | Todo | – | T-021 | A sandbox EFT payment completes | First to cut if time is short |

## 4. iPhone and iPad apps

| ID | Task | Status | Owner | Needs | Done when | Notes |
|---|---|---|---|---|---|---|
| T-030 | Shared Swift package: models and API client | Todo | – | T-001 | Reads branches and a menu from the local backend | Needs a Mac |
| T-031 | Customer app: branch picker and menu | Todo | – | T-002, T-030 | Prices, sold-out items, fasting filter and stories show | |
| T-032 | Basket and total | Todo | – | T-031 | The total always comes from the server | |
| T-033 | Sign-in, checkout and Apple Pay ⚠ | Todo | – | T-006, T-010, T-020, T-032 | A sandbox order is paid on a real iPhone | |
| T-034 | Order status, history and reorder | Todo | – | T-012, T-033 | Status updates without restarting the app | |
| T-035 | Staff iPad app: order queue | Todo | – | T-015, T-030 | New orders keep sounding until someone responds | |
| T-036 | Staff iPad app: sold out, pause, refunds ⚠ | Todo | – | T-016, T-022, T-035 | Each action works from the iPad | |
| T-037 | Table QR scanning | Todo | – | T-017, T-032 | Scanning sets the branch and table | |
| T-038 | Push notifications | Todo | – | T-006, T-034 | Status changes reach a locked iPhone | |
| T-039 | Delete account in the app ⚠ | Todo | – | T-033 | Personal data is removed; records required by law remain | |

## 5. Pilot and launch

| ID | Task | Status | Owner | Needs | Done when | Notes |
|---|---|---|---|---|---|---|
| T-040 | Hosting, backups and deployment | Todo | – | T-001 | A test environment deploys from `main`; a backup has been restored | |
| T-041 | Real menu, photos and allergens | Todo | Person | – | The restaurant has approved every item | |
| T-042 | Security review ⚠ | Todo | Person | T-022, T-033, T-036, T-039 | No serious finding is open | |
| T-043 | Failure testing | Todo | – | T-034, T-036, T-040 | Lost connection, late payment and unanswered orders are handled | |
| T-044 | Pilot at one branch | Todo | Person | T-041, T-042, T-043 | Orders match the money received | |
| T-045 | App Store submission | Todo | Person | T-044 | Approved | |

## Later

Not ready to take. Give an item an ID and a "Done when" first.

- Loyalty points and offers
- Coffee ceremony and event booking
- Shared platter builder
- Android app
- More restaurants and countries
