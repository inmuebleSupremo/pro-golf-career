## Why

Tournament prestige currently narrows every lateral coordinate of effective terrain, including greens, hazards, rough and playable boundaries, while also amplifying venue wind. Package A corrected strategic coordinate consistency but deliberately retained that preparation. The approved Package B direction is to let permanent course architecture remain physically recognisable and let golfing choices and consequences provide challenge. The owner-observed +22 Seaside Open winning score remains an unresolved sporting observation, not a calibration target for this change.

## What Changes

- Newly started tournaments in existing and new careers use their permanent, uncompressed course geometry (`widthScale = 1.0`) and natural weather and venue exposure (`windScale = 1.0`). Existing deterministic pin placement and configured tier/prestige pin aggression remain unchanged.
- Preserve the current lateral setup and Package A's matching strategic-coordinate transformation for an already-started legacy tournament until it finishes. At every active hole, authoritative terrain, cup, settlement, strategy, guidance and projected geometry remain aligned.
- Pin an immutable interpretation mode and exact preparation factors to each saved between-round review. An older V2–V6 checkpoint without this descriptor resumes under the retained legacy mapping; a V7 checkpoint must contain a valid descriptor. New saves use envelope V7, and V2–V6 remain readable.
- Preserve existing generated courses, generator versions, fixed and rotating venues, historical results and completed-round evidence. No selective mowing, permanent architecture change, new shot mechanic or scoring calibration is included.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `course-setup`: uncompressed new-event preparation, natural wind, retained pins and legacy event continuity.
- `event-prestige`: prestige retains rewards, career significance and situational pressure without requiring narrower terrain, stronger wind or a higher scoring average.
- `canonical-course-geometry`: permanent terrain and the active effective playing model have one shared gameplay/presentation authority.
- `save-persistence`: V7 writes, V2–V6 reads and explicit pending-review preparation provenance.

## Impact

- **Simulation:** event preparation selection, `CourseSetup` use at the active hole, and the world review-checkpoint capture/restore seam. Retained course generation and the shot resolver do not change.
- **Persistence:** V7 envelope rejection by pre-Package-B binaries, historical reads, and review continuation validation. No bulk migration or persisted polygon copy.
- **API/UI:** existing effective hole geometry, pin and guidance projections remain authoritative; no new player control or visual redesign is proposed.
- **Boundary:** Package C's permanent architecture and later scoring credibility work remain separate. Package A and OBS-05/06/07 stay closed.
