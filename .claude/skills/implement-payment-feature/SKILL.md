---
name: implement-payment-feature
description: Implements an approved PayGate payment feature. Use after the feature has been analyzed and an implementation plan has been approved.
---

# Implement approved payment feature

## Workspace before implementation

!`git status --short`

!`git diff --stat HEAD`

## Instructions

Follow the project instructions from `CLAUDE.md`, applicable rules from
`.claude/rules/`, and relevant business context from `docs/context/`.

Use the approved implementation plan from the current conversation as the
scope of work.

1. Briefly restate:
   - the feature;
   - affected lifecycle transitions;
   - expected files to change.

2. Stop before implementation if:
   - the approved plan conflicts with project instructions;
   - an important business decision is undefined;
   - implementation requires an unapproved API or architecture change.

3. Implement the smallest coherent change from the approved plan.

4. Add or update the tests identified in the plan.

5. Run the most focused relevant tests first.

6. Run:

   ```bash
   mvn test