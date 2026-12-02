## 1. Implement

- [x] 1.1 Add shared fresh CareerOverview reconciliation and compact recovery UI to both Finish Event controls.
- [x] 1.2 Preserve manual retry for an authoritatively still-pending event, and keep autosave uncertainty visible through a confirmed-completion handoff.

## 2. Verify

- [x] 2.1 Run focused tests for normal success, explicit unsaved completion, ambiguous outcomes, fresh reads and invalidation, season boundary, inconclusive/failed checks, in-flight blocking and manual retry.
- [x] 2.2 Run frontend typecheck, focused lint and strict OpenSpec validation.

## 3. Acceptance

- [x] 3.1 Owner browser-accepted normal event completion, Career Hub transition, saving and continuing the career.
- [x] 3.2 Owner reports the accepted implementation merged into `develop` and pushed. Exceptional lost-response scenarios were covered by focused automated tests, not reproduced in the browser.
