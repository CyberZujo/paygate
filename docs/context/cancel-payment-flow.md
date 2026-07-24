# Cancel Payment Flow

## Purpose

Allow an eligible payment to be cancelled before capture.

## Allowed transitions

- CREATED → CANCELLED
- AUTHORIZED → CANCELLED

## Rejected states

Cancellation must be rejected for payments in:

- CAPTURED
- REFUNDED
- FAILED
- CANCELLED

## Request rules

- A cancellation reason is required.
- The reason must not be blank.
- The reason may contain at most 200 characters.

## Persistence

Store:

- cancellationReason
- cancelledAt

## API behavior

Expose:

POST /payments/{paymentId}/cancel

Use existing DTO, validation and API error-handling conventions.

## Domain behavior

- CANCELLED is a terminal state.
- A cancelled payment cannot be authorized, captured, refunded or cancelled again.
- The cancellation operation must be traceable and transactional.