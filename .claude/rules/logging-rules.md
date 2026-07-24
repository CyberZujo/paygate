# Logging Rules

These rules apply to all payment operations.

---

## Required Logging

Log every payment operation at service layer.

Required fields:

- operation name
- payment id, when available
- merchant id
- payment status before operation, when relevant
- payment status after operation, when relevant
- operation result: success or failure

Examples of operations:

- create payment
- authorize payment
- capture payment
- refund payment

---

## Sensitive Data

Never log sensitive payment data.

Do not log:

- card numbers
- CVV
- full PAN
- expiry date
- raw request body
- authorization tokens
- customer personal data
- payment amount

## Logging Style

Use structured, parameterized logging.

Good:

```java
log.info(
    "Payment operation completed: operation={}, paymentId={}, merchantId={}, statusBefore={}, statusAfter={}",
    operation,
    paymentId,
    merchantId,
    statusBefore,
    statusAfter
);