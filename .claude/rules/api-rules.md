# API Design Rules

These rules apply to every REST endpoint.

---

## REST Principles

Use REST conventions.

Prefer nouns over verbs.

Examples:

Good:

/payments

/payments/{id}

/payments/{id}/refund

Bad:

/createPayment

/refundPayment

---

## HTTP Methods

Use:

- GET → read
- POST → create or state-changing actions

Examples:

POST /payments

POST /payments/{id}/authorize

POST /payments/{id}/capture

POST /payments/{id}/refund

---

## Request rules

Request body is always validated.
Clear error message for required fields is returned.

---

## Response Format

All responses must use:

ApiResponse DTO

Structure:

```json
{
  "success": true,
  "data": {},
  "error": null
}