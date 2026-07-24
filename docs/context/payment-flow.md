
---

# `docs/context/payment-flow.md`

```md
# Payment Flow Overview

Business context for PayGate.

Purpose:

Help Claude understand how payments behave in the domain.

This file describes payment meaning.

It is informational only.

---

## What is a Payment

A payment represents a request to transfer funds through an external provider.

A payment always belongs to a lifecycle.

Every lifecycle transition must be recorded.

---

## Main Lifecycle

1. Payment is created
2. Payment enters CREATED state
3. System validates request
4. Payment is authorized
5. Authorized payment may be captured
6. Captured payment may be refunded

---

## Failure Flow

Failures may happen during authorization.

Examples:

- invalid request
- provider rejection
- business rule failure

Result:

Payment becomes FAILED

FAILED is terminal.

---

## Refund Flow

Refund is allowed only after capture.

Rules:

- refund amount must be positive
- refund amount cannot exceed captured amount
- refunded payment cannot be captured again

---

## Important Domain Rules

- every payment must have status
- payment starts as CREATED
- FAILED payments cannot continue
- REFUNDED payments are final
- lifecycle transitions must be valid
- all money values use BigDecimal

---

## Why this file exists

This file gives domain meaning.

Claude should use it to:

- understand payment lifecycle
- generate realistic business logic
- avoid invalid transitions

This file provides context.

Rules are enforced by `.claude/rules/`.