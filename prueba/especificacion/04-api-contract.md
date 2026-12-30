# API contract

Base path `/api`, JSON. Dates `YYYY-MM-DD`, timestamps ISO-8601 UTC, money as numbers with 2 decimals. The frontend calculates no amounts.

Writes require the header `X-Agent-Name` (URL-encoded UTF-8, 2-50 characters once decoded).

Enums: `businessType` = `OFFICE | RETAIL_SHOP | RESTAURANT | WORKSHOP`.

## Endpoints

| Method and path | Purpose | Success |
|---|---|---|
| `POST /quotes` | Create quote | 201 `Quote` |
| `GET /quotes?status=&page=&size=` | List quotes (review queue) | 200 `Page<Quote>` |
| `GET /quotes/{id}` | Quote detail | 200 `Quote` |
| `POST /quotes/{id}/review` | Approve or reject | 200 `Quote` |
| `POST /policies` | Issue from quote | 201 `PolicyDetail` |
| `GET /policies?q=&status=&page=&size=` | Search | 200 `Page<PolicySummary>` |
| `GET /policies/{id}` | Detail and history | 200 `PolicyDetail` |
| `POST /policies/{id}/endorsements` | Endorse | 201 `PolicyDetail` |
| `POST /policies/{id}/cancellation` | Cancel | 200 `PolicyDetail` |

## Request bodies

```json
// POST /quotes
{ "businessName": "Cafe Sol", "businessType": "RESTAURANT", "insuredValue": 600000.00, "startDate": "2027-01-15" }

// POST /quotes/{id}/review     decision: APPROVE | REJECT
{ "decision": "APPROVE", "reason": "Site survey checked" }

// POST /policies
{ "quoteId": 12 }

// POST /policies/{id}/endorsements
{ "insuredValue": 400000.00, "effectiveDate": "2027-07-15", "reason": "New equipment" }

// POST /policies/{id}/cancellation
{ "effectiveDate": "2027-10-15", "reason": "Business closed" }
```

## Responses

```json
// Quote      status: READY | PENDING_REVIEW | APPROVED | REJECTED | ISSUED | EXPIRED
{
  "id": 12, "quoteNumber": "Q-000012", "businessName": "Cafe Sol", "businessType": "RESTAURANT",
  "insuredValue": 600000.00, "startDate": "2027-01-15", "annualPremium": 2244.00,
  "status": "PENDING_REVIEW", "reviewReason": "RESTAURANT insured above 500,000.00",
  "review": null,            // or { "decision", "reason", "reviewedBy", "reviewedAt" }
  "validUntil": "2027-02-01", "createdBy": "Ana", "createdAt": "2027-01-02T10:00:00Z",
  "policyId": null
}

// PolicySummary      status: ACTIVE | CANCELLED | EXPIRED
{ "id": 3, "policyNumber": "POL-000003", "businessName": "Corner Shop", "businessType": "RETAIL_SHOP",
  "status": "ACTIVE", "startDate": "2027-01-15", "endDate": "2028-01-14", "premiumInForce": 840.00 }

// PolicyDetail = PolicySummary fields plus:
{
  "quoteId": 9, "cancellationDate": null,
  "versions": [
    { "number": 1, "insuredValue": 250000.00, "annualPremium": 525.00, "effectiveDate": "2027-01-15" },
    { "number": 2, "insuredValue": 400000.00, "annualPremium": 840.00, "effectiveDate": "2027-07-15" }
  ],
  "movements": [
    { "type": "ISSUE", "effectiveDate": "2027-01-15", "amount": 525.00,
      "recordedBy": "Ana", "recordedAt": "2027-01-02T10:00:00Z", "reason": "Issued from quote Q-000009" },
    { "type": "ENDORSEMENT", "effectiveDate": "2027-07-15", "amount": 158.79,
      "recordedBy": "Luis", "recordedAt": "2027-03-01T09:00:00Z", "reason": "New equipment" }
  ]
}

// Page<T>
{ "items": [], "page": 0, "size": 20, "totalItems": 0, "totalPages": 0 }
```

## Errors

`application/problem+json` (RFC 9457) with two extensions: `code` (stable, for the client) and `errors` (field errors, empty if none).

```json
{ "type": "about:blank", "title": "Bad Request", "status": 400,
  "detail": "Some fields are invalid.", "instance": "/api/quotes",
  "code": "VALIDATION_FAILED",
  "errors": [ { "field": "insuredValue", "message": "must be between 10000 and 2000000" } ] }
```

Status meaning: 400 malformed or invalid input; 404 not found; 409 the current state does not allow it; 422 valid input that breaks a business rule; 500 unexpected (no internal details).

| Status | `code` | When |
|---|---|---|
| 400 | `VALIDATION_FAILED` | Missing or malformed field or parameter; insured value or page size out of range |
| 400 | `AGENT_NAME_REQUIRED` | Missing or invalid `X-Agent-Name` |
| 404 | `NOT_FOUND` | Unknown quote, policy or path |
| 409 | `QUOTE_EXPIRED` | Issue or review of an expired quote |
| 409 | `QUOTE_REVIEW_REQUIRED` | Issue while pending review |
| 409 | `QUOTE_REJECTED` | Issue of a rejected quote |
| 409 | `QUOTE_ALREADY_ISSUED` | Second issue |
| 409 | `QUOTE_NOT_PENDING_REVIEW` | Review not applicable |
| 409 | `START_DATE_PASSED` | Issue after the quote's start date |
| 409 | `POLICY_NOT_ACTIVE` | Endorse or cancel a cancelled or expired policy |
| 409 | `CONCURRENT_UPDATE` | Policy changed by another request |
| 4xx | `REQUEST_NOT_SUPPORTED` | Wrong method or content type (the HTTP status says which) |
| 500 | `INTERNAL_ERROR` | Unexpected failure |
| 422 | `START_DATE_OUT_OF_RANGE` | Not within today to today+60 |
| 422 | `EFFECTIVE_DATE_OUT_OF_RANGE` | Before today or outside the term |
| 422 | `EFFECTIVE_DATE_BEFORE_LATEST_VERSION` | Breaks date order |
| 422 | `INSURED_VALUE_UNCHANGED` | Endorsement with the same value |
| 422 | `REVIEWER_IS_CREATOR` | Self-review |
