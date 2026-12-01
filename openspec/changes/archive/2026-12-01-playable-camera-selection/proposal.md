## Why

Tournament play currently ties the Around the Green camera to a narrow lie list and the Full Hole premium presentation classification. A playable ball beside the green can therefore remain in Full Hole despite valid short-game rendering geometry.

## What Changes

- Select Putting first for an eligible physical green lie.
- Select Around the Green for every playable off-green lie except tee box at no more than 40 yards from the canonical green boundary.
- Select Full Hole outside that area or when required short-game rendering geometry is unsupported or invalid.
- Keep the originating view through authoritative shot playback, then select from the settled ball state.
- Retain identifiable fallback reasons while leaving shot controls, simulation, view framing, and practice facilities unchanged.

## Capabilities

### Modified Capabilities

- `web-hole-visualization`: playable camera eligibility, precedence, transitions, and fallback.

## Impact

Frontend tournament view selection and focused regression coverage. No backend, GraphQL, save, shot-mechanics, or practice interaction change.
