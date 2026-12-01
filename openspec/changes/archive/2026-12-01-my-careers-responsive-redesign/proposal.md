## Why

The saved-career screen identifies careers primarily by season and week, and its tall list does not fit common desktop or mobile viewports. The owner approved a photographic, compact My Careers composition and career identity improvements.

## What Changes

- Present the approved responsive header, recovery card, named-career cards, overflow management, and pagination with the established design tokens and supplied photographs.
- Store the golfer's saved display name, current tour, and existing lineage ID in new save metadata and expose them in the save-list GraphQL projection. Supported historical saves keep truthful unavailable fallbacks.
- Determine card count from available width and height, retaining scrolling when accessibility zoom or exceptional viewport constraints make a readable fit impossible.

## Impact

- My Careers frontend only, plus additive application-layer save metadata and GraphQL fields.
- Existing save envelopes, ownership, loading, deletion, recovery protection, and career mechanics remain governed by their current requirements.

## Acceptance status

The owner accepted the desktop and mobile design, including the mobile width correction and historical-save fallback, and confirms that manual checks of newly written metadata and save/recovery interactions passed. The owner also confirms the implementation was merged and pushed to `develop`; no commit identifier was supplied. Focused frontend/backend and integrated-shell browser checks are recorded in `docs/project-status.md`. Canonical requirements were synchronized before archive.
