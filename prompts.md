---
## Initial prompt - Plan mode

Read all project context files before planning: CLAUDE.md, api-rules.md, payment-flow.md
Analyze current poject structure.
Goal: Implement the first payment feature in a way described in context files.
Before you write code, please summarize architecture, propose file structure, and a step by step implementation plan.
---
## Feature prompt
---
Proceed with implementation.

Feature:

Create payment endpoint.

Requirements:

POST /payments

Request:

{
  "amount": 100.00,
  "currency": "EUR",
  "merchantId":"test123"
}

Behavior:

- validate request
- create payment in CREATED status
- persist payment
- return ApiResponse<PaymentResponse>

Use project context and explain briefly which rules influenced important design decisions while coding.
---

