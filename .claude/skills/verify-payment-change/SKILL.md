---
name: verify-payment-change
description: Verifies completed PayGate code change after implementing, refactoring of fixing payment functionality.
---

# Verify PayGate Change

Verify the completed implementation against the approved plan, project instructions, relevant business context, and actual repository state.

Do not modify files during verification.

## Current workspace

### Changed and untracked files

!`git status --short`

### Complete tracked diff

!`git diff HEAD`

## Verification procedure

### 1. Confirm implementation scope

Compare the current diff with the approved implementation plan

Identify:
- missing planned changes
- changes that were not part of the plan
- unrelated refactoring
- flaky tests
- accidental API or database contract changes

Inspect changed tests for:

- disabled or removed tests;
- removed or weakened assertions;
- weakened exception expectations;
- tests changed only to hide failures;
- timing-sensitive or nondeterministic behavior.

### 2. Run tests

Identify the most relevant test class or test package for the change

Run focused tests first

Example:
```bash mvn test -Dtest=PaymentServiceTest