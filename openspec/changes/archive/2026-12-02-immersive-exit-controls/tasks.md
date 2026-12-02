## Implementation

- [x] Reuse the native application dialog style for tournament and training exit confirmation.
- [x] Align upper-left exit controls and mobile labels across immersive activities.
- [x] Preserve existing route destinations, session state and busy guards.
- [x] Refine both confirmations with a shared icon header, accessible close control, concise resumption guidance and responsive actions.
- [x] Show tournament statistics and session-derived segmented training progress.

## Verification

- [x] Cover confirmation, cancellation, immediate exits, session preservation, accessibility and busy guards with focused frontend tests.
- [x] Run TypeScript, focused lint, directly relevant tests and strict OpenSpec validation.
- [x] Compare header padding/row structure and unchanged stage viewport calculations with the pre-task baseline. Browser-rendered fixture capture was unavailable because the in-app browser could not reach localhost.
- [x] Owner accepts desktop and mobile exit behavior in the browser.
- [x] Owner accepts the final dialog presentation on desktop and mobile. The earlier Codex browser-rendered comparison was not completed; owner browser acceptance supplies the final visual evidence.
