# Ensure Hole-Out Achievement Consistency

## Why

OBS-06 discovery confirmed that non-putting hole-outs are attainable and that ordinary hole completion and scoring use the authoritative `ShotOutcome.holed()` result. The on-course achievement detector instead repeats the legacy 0.35-yard proximity test. A physical putt can stop inside that distance without cup capture, so the detector can wrongly award the made-long-putt achievement for a miss.

## What Changes

- Use the resolved shot's authoritative hole-out result when detecting on-course feats.
- Preserve the existing ace, albatross, bunker-hole-out, and made-long-putt eligibility rules, including the 50-foot minimum for a long putt and legitimate legacy-putting results.
- Cover a physical near miss, a physical make, legacy putting, and non-putting feats with focused regression tests.
- Record OBS-06 discovery and its controlled-diagnostic limitations in project status.

## Capabilities

### New Capabilities

- `career-achievements`: formalizes the existing on-course feat detector's use of authoritative sporting outcomes.

## Impact

Pure achievement detection, its focused tests, and project documentation only. No change to shot resolution, physical or legacy putting, non-putting hole-out thresholds, stroke counting, tournament scoring, GraphQL, frontend presentation, or save format. Previously unlocked achievements are not revoked or migrated.

## Acceptance

Focused automated regression and strict OpenSpec validation establish the correction. The owner subsequently completed browser acceptance and confirmed that the application works as expected and desired. The accepted scope preserves hole-out mechanics, putting, sporting settlement and scoring, existing achievement thresholds, and historical unlocks.
