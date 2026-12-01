## Implementation

- [x] Separate short-game rendering capability from Full Hole premium classification and include playable off-green lies.
- [x] Select the camera and HUD context from the displayed ball state while preserving playback timing.
- [x] Retain explicit fallback reasons and safe geometry checks.

## Verification

- [x] Cover eligibility, boundary, precedence, geometry, transitions, viewport consistency, and presentation preservation with focused frontend tests.
- [x] Run focused frontend tests, TypeScript, focused lint, and strict OpenSpec validation.
- [x] Owner accepts desktop and mobile tournament visuals in the browser; the owner reports no related issues during manual gameplay and confirms the implementation was merged into `develop`.
