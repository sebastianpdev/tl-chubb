# Requirements and acceptance criteria

"Today" comes from the server clock (see `03-assumptions.md`). Amounts are EUR with 2 decimals.

## R01 Quote
An agent creates a quote from business name, business type, insured value and start date.

Annual premium = insured value / 1000 x rate, then +10% if insured value > 500,000, then at least 150.00. Rates: Office 1.20, Retail shop 2.10, Restaurant 3.40, Workshop 4.50.

| Business type | Insured value | Premium | Shows |
|---|---:|---:|---|
| Office | 100,000.00 | 150.00 | minimum (raw 120.00) |
| Retail shop | 250,000.00 | 525.00 | base rate |
| Office | 500,000.00 | 600.00 | no loading at exactly 500,000 |
| Office | 500,001.00 | 660.00 | loading above 500,000 (660.00132) |
| Restaurant | 600,000.00 | 2,244.00 | loading |
| Workshop | 2,000,000.00 | 9,900.00 | maximum value |

- Insured value 10,000.00 and 2,000,000.00 are accepted; 9,999.99 and 2,000,000.01 are rejected.
- Start date today and today+60 are accepted; yesterday and today+61 are rejected.
- A quote created on day D is valid through D+30 and expired from D+31.

## R02 Issue
- A valid quote that is ready or approved produces one policy with the quote's premium and one `ISSUE` movement of +premium.
- Term: start 2027-01-15 gives end 2028-01-14.
- Rejected: expired quote, quote pending review, rejected quote, start date already past, second issue of the same quote (also under concurrent requests).

## R03 Endorsement
- Allowed on an active policy. Effective date must be >= today, within the term, and >= the latest version's effective date.
- Creates a new version and one `ENDORSEMENT` movement = (new annual - old annual) x remaining days / term days.
- Example: Retail 250,000 (525.00), term 2027-01-15 to 2028-01-14 (365 days). To 400,000 (840.00) effective 2027-07-15: 184 days remain, movement = 315.00 x 184 / 365 = **+158.79**.
- The reverse change (840.00 to 525.00) on that date gives **-158.79**.
- If both premiums are 150.00 (minimum), a 0.00 movement is still recorded.
- Rejected: unchanged insured value, value out of range, date before today / outside the term / before the latest version, policy cancelled or expired.

## R04 Cancellation
- Allowed on an active policy, with the same date rules as R03.
- One `CANCELLATION` movement = -(annual premium of the version effective on that date x remaining days / term days).
- Example (continuing R03): cancel effective 2027-10-15: 92 days remain, movement = -(840.00 x 92 / 365) = **-211.73**.
- Cancel effective on the start date refunds 100% of the annual premium.
- After cancellation the policy cannot be endorsed or cancelled again.

## R05 History
Opening a policy shows: number, business, status, term, premium in force, all versions (number, insured value, annual premium, effective date) and all movements (type, effective date, signed amount, who, when, why).

- After the R03 example, viewed before 2027-07-15: premium in force 525.00. From that date: 840.00.
- From the cancellation effective date, or after the term ends: premium in force 0.00.

## R06 Search
- Text matches part of the policy number or business name, ignoring case.
- Status filter: `ACTIVE`, `CANCELLED`, `EXPIRED` (defined in `03-assumptions.md`).
- Paginated: default 20, maximum 100, newest first. With 25 matches: page 0 has 20, page 1 has 5, total 25.

## R07 Review of quotes
**Rule.** A quote needs review if insured value > 1,000,000, **or** the type is Restaurant or Workshop and insured value > 500,000.

**Why.** Large sums concentrate exposure; restaurants and workshops have the highest rates (higher fire and damage risk), so they get a lower threshold.

| Type | Insured value | Review? |
|---|---:|---|
| Office | 1,000,000.00 | no |
| Office | 1,000,000.01 | yes |
| Workshop | 500,000.00 | no |
| Restaurant | 500,000.01 | yes |

- The quote shows its status and the reason in words.
- A different agent from the creator approves or rejects it, with a required reason. The decision is final.
- Review does not extend the 30-day validity.

**How to change it.** Thresholds and high-risk types are in `application.yml`; edit and restart:

```yaml
review:
  max-insured-value: 1000000
  high-risk-types: [RESTAURANT, WORKSHOP]
  high-risk-max-insured-value: 500000
```
A new kind of criterion is a change in the single review-rule class and its tests. The result and reason are stored on the quote, so changing the rule does not alter existing quotes.

## NFR1 Traceability
- Every movement stores agent name, timestamp and reason (issue: generated "Issued from quote Q-..."; endorsement and cancellation: required text).
- Movements are insert-only: no API or application code updates or deletes them; a test shows earlier movements unchanged after later operations.
- Limit: agent names are not verified, and direct database access is not prevented.

## NFR2 Errors
- Every validation and business-rule failure uses the format in `04-api-contract.md`, with a stable `code`; integration tests assert it.
- The frontend shows field errors next to the field and other errors as a readable message. No raw JSON or stack traces.
