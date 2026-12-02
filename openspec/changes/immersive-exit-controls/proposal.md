## Why

Exit actions in immersive tournament and practice screens are inconsistent on small screens. In-progress career activities need deliberate, contextual confirmation without changing their underlying session behavior.

## What Changes

- Place labelled exit controls at the upper left of tournament play, Free Practice, Career Training overview and playable training.
- Confirm departure from an in-progress tournament or active, resumable training session with current status and accurate resumption limits.
- Present both confirmations with compact icon headers, structured status, concise session/save guidance and consistent actions.
- Keep Free Practice and inactive training exits immediate, and preserve the distinct Abandon Session action.
- Preserve existing shot, simulation, submission, save and recovery safeguards and playable viewport calculations.

## Capabilities

### Modified Capabilities

- `web-hole-visualization`: tournament exit presentation and confirmation.
- `web-career`: practice and training exit presentation and confirmation.

## Impact

Frontend components, focused tests and responsive layout checks only. No GraphQL, backend, gameplay, save format or session lifecycle change.
