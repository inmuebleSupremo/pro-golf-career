## Why

When Finish Event completes on the backend but its entire response is lost, the play and Hub controls retain an uncertain error and may still offer Finish Event against stale cached state. Backend locking prevents a duplicate result, but the player cannot readily confirm live progress or the correct Hub/Season Review destination. A fresh world read can confirm advancement while leaving autosave durability explicitly unknown.

## What Changes

- Give both Finish Event controls the same compact ambiguous-response state and a manual Check career status action.
- Read CareerOverview from the network and confirm live completion only for the same session when its season/week has advanced and no player event remains pending.
- Keep inconclusive or failed checks retryable; offer a manual Finish Event retry only after a fresh read still shows the original finished event pending.
- On confirmed live completion, refresh session-scoped career reads, show an autosave-unconfirmed warning through the Hub or Season Review handoff, and preserve the ordinary successful and explicit `COMPLETED_UNSAVED` paths.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `web-play`: reconcile an ambiguous Finish Event response from authoritative career state without automatic resubmission or a claim of durable saving.

## Impact

Frontend Finish Event controls, shared query/recovery presentation and focused tests only. No engine, GraphQL schema, backend operation management, save format or normal completion behavior changes.
