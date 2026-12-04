## Why

Forty owner-approved permanent tournament emblems are ready for use, but the application still shows text or generic icons in its main tournament identity areas. The production package and source-verified catalogue associations are recorded in `docs/project-status.md`.

## What Changes

- Import the supplied 120 transparent WebP variants unchanged and map all 40 permanent catalogue IDs explicitly.
- Reuse a small frontend resolver and image component in the Central Hub Next Event, Schedule cards, Career Records event cards, and accepted between-round review branding area. Keep names, status indicators, photographs, layout hierarchy, and text or generic-icon fallback.
- Project the already-stored permanent `catalogueId` in Career Records event history. Do not infer identity from a historical name, venue, or occurrence ID.
- Preserve older and non-standard careers with no known catalogue ID and leave gameplay, save format, and other presentation surfaces unchanged.

## Capabilities

### New Capabilities

- None.

### Modified Capabilities

- `web-career`: approved tournament marks in Hub, Schedule and Career Records.
- `web-play`: approved tournament mark in the existing between-round identity area.
- `graphql-api`: nullable permanent identity in Career Records history.

## Impact

Frontend static assets, a shared resolver/component and four existing views change. The Career Records app-layer DTO, GraphQL schema and typed operation gain one nullable field. No simulation or persistence changes are proposed. Owner browser acceptance remains required; the approved review design and accepted screenshot govern visual preservation.
