# Assumptions

| # | Assumption | Reason |
|---|---|---|
| A1 | Remaining days = effective date to term end, both inclusive. The effective date is the first day under the new terms (or without cover). | A change on the start date then affects 100% of the premium. |
| A2 | Term days are the actual days in the term (365 or 366). | A full-term refund equals exactly the annual premium, also across 29 February. |
| A3 | Round HALF_UP to cents, once, at the end: annual premium, and each proration (computed from rounded annual premiums). | Common commercial rounding, symmetric for negative amounts; no accumulated intermediate error. |
| A4 | Order of rating: rate, then loading, then minimum. | Follows the numbered rules in the statement. |
| A5 | The minimum premium applies to annual premiums, not to prorated movements. | A movement is a fraction of an annual premium. |
| A6 | A term starting 29 February ends on 28 February of the next year. | "Same date one year later" does not exist; 1 March is used, keeping full 12 months. |
| A7 | Endorsement and cancellation dates cannot be earlier than the latest version's effective date. The same date is allowed; the later version wins. | Keeps history linear and avoids recalculating past movements. |
| A8 | Premium in force = annual premium of the version effective today (or on the start date, if the term has not begun). It is 0.00 once the cancellation takes effect or the term ends. | Matches what the customer is currently covered for. |
| A9 | Status: `CANCELLED` as soon as a cancellation is recorded, even if future-dated; else `EXPIRED` if today is after the term end; else `ACTIVE` (including not yet started). | The statement forbids endorsing a cancelled policy; only three statuses are requested. |
| A10 | A quote whose start date has passed cannot be issued. | Issuing would backdate cover. |
| A11 | Quotes are reviewed by another agent: the reviewer's name must differ from the creator's (ignoring case and surrounding spaces). | Single agent role, but a second pair of eyes. Not secure without login. |
| A12 | The review rule applies to quotes only, **not to endorsements**. Known gap: a policy can be endorsed above a threshold without review. | R07 is about issuing; reviewing endorsements needs a pending-change workflow that does not fit the time budget. |
| A13 | "Today" uses the time zone `Europe/Madrid` (configurable). Timestamps are stored in UTC. | Euro market; one business date for all agents. |
| A14 | Business name: required, 1-120 characters, duplicates allowed. Insured value: at most 2 decimals. | No business identifier is given. |
