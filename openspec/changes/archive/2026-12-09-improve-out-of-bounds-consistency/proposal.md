# Improve Out-of-Bounds Consistency and Player Awareness

## Why

OBS-05 owner play found legitimate but unexpectedly tight out-of-bounds decisions. Technical discovery confirmed consistent first-contact classification and correct stroke-and-distance settlement, but the playable limit is not visible during play, the previous contact is lost behind the restored lie, and the live HUD numbers physical swings instead of sporting strokes. The player needs truthful risk and result information before and after a shot.

## What Changes

- Offer an optional `Course limits` analytical view that lightly tints and hatches visible out-of-bounds territory from the effective canonical `playableBoundary`. Ordinary course presentation retains its pre-OBS-05 appearance.
- Retain the authoritative previous out-of-bounds contact as a temporary on-course marker through settlement until another shot starts, only where that contact is visible.
- Number the next sporting stroke from accumulated strokes, including penalties.
- State out of bounds, the actual penalty, carry, and replay lie in the dock; distinguish contact from the restored legal ball in expanded details.

## Capabilities

### Modified Capabilities

- `web-hole-visualization`: optional canonical boundary inspection and temporary contact presentation.
- `web-play`: sporting stroke readout and explicit penalty/replay communication.

## Impact

Frontend gameplay presentation and focused tests only. Existing GraphQL geometry, settlement and saved-career fields were sufficient. No simulation, schema, persistence or scoring migration was needed. Owner Docker and browser review provided the visual acceptance gate, including final acceptance of the Full Hole-only control.

## Owner visual acceptance refinement

The first implementation's permanent white stakes, connecting contour and outside shading made the boundary visible and distinguishable, but the owner rejected their effect on foliage and premium course aesthetics after browser review. Those permanent marks are superseded by the optional analytical view. The owner accepted the temporary contact marker, sporting stroke number, dock result, replay explanation and ordinary gameplay behavior; they remain in this change.

The owner subsequently passed all eight renewed browser checks and accepted the analytical overlay's appearance and behavior. Final review identified that Course limits unnecessarily increased the Around the Green dock height beside Read green. Course limits is therefore limited to the existing Full Hole view; Around the Green and Putting retain their compact controls. The owner has accepted this final availability refinement. OBS-05 is complete within the accepted scope; repository commit, merge and push remain with the owner.

## Deferred course calibration

The OBS-05 quantitative assessment found that uniform lateral event scaling compresses fairways, greens, hazards, playable rough and playable boundaries, with substantial regular-to-major differences. This has a verified relationship to concerns about prestigious course proportions and OOB exposure. A separate future assessment should examine sporting difficulty, aesthetics, recovery opportunities and scoring credibility. Current evidence does not establish replacement values; this change does not alter geometry or prioritise that candidate.

## Non-goals

No change to classification, first-contact physics, dispersion, stroke-and-distance, restoration, course generation, `widthScale`, event difficulty, fairway or green dimensions, AI/human scoring, shot controls, OBS-07 mechanics, or broader gameplay interface. No probability forecast, dispersion overlay, strategic recommendation, permanent boundary marking, modal or notification system.
