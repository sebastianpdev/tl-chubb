# Scope

## Goal
One working web app for Northgate agents to quote, issue, endorse, cancel and find small business policies, with one authoritative calculation of every amount. Angular SPA + Spring Boot API + database. No mocked data.

## In scope
- R01-R07, NFR1, NFR2 (see `02-requirements.md`).
- Modular monolith. Rating, proration and review rules in plain Java, independent of HTTP and JPA.
- `BigDecimal` for money, injected `Clock` for dates.

## Out of scope
- Authentication and authorization. The agent name is typed and not verified.
- Payments, documents, notifications.
- Endorsements other than insured value; reinstatement; renewal.
- Editing or deleting quotes; premium preview before an endorsement or cancellation.
- Editing rates or review thresholds from the UI.
- Production deployment, internationalisation.

## What to cut first (in this order)
1. Visual polish.
2. Frontend tests beyond the critical forms and error display.
3. List of quotes pending review (the reviewer opens the quote by its link).
4. Pagination controls beyond previous/next.

Never cut: rating and proration tests, the R01-R04 flow end to end, the error format.

## Persistence
H2 in file mode, schema managed by Flyway.

- Why: runs from a clean checkout with nothing to install; data survives restarts; relational constraints and transactions protect the "one quote, one policy" and history rules.
- Limit: not a production database (single process, limited operations tooling).
- Moving to PostgreSQL: change the datasource and verify the migrations. Domain code is unaffected.
