# Improve Short-Game Playability

## Why

Owner play repeatedly favors controlled shots near the green because pitches feel unreliable and chips are difficult to judge. OBS-07 and a subsequent fixed-seed diagnostic established a narrower technical picture: comparable wedge families have similar first-contact dispersion; appropriate chip landing targets can produce good proximity; pitch has no demonstrated same-wedge advantage over controlled in the tested situations; and additive wind offsets become disproportionately influential as intended carry approaches a few yards. The shared resolver and existing golfer attributes are sound starting points. A targeted calibration and verification change is warranted, without a new shot engine or player control.

## What Changes

- Correct short-range wind response for non-putting ball strikes with a continuous, distance-aware treatment of headwind, crosswind displacement, and relevant uncertainty. Retain meaningful wind and preserve satisfactory longer-shot behavior.
- Establish a credible specialist PITCH profile for short carry and limited release. Calibrate its existing dispersion and ground-response seams against equivalent, appropriately aimed CONTROLLED and CHIP shots. Do not degrade controlled shots to create contrast.
- Preserve the CHIP running-shot identity. Evaluate release magnitude, firmness sensitivity, slope interaction, and amplified final lateral error across representative conditions; change chip calibration only where comparative evidence justifies it.
- Reconcile the contradictory canonical shot-resolution text about FULL and CONTROLLED rollout with the existing authoritative ground-response behavior.
- Add focused, source-built fixed-seed comparative regression coverage for contact, release, final position/surface, attribute benefit, family differentiation, wind, and longer-shot preservation when implementation is authorized.

## Intended Outcomes and Decision Gates

- A player can choose CHIP for available green and PITCH for suitable carry with restrained release, while CONTROLLED remains a useful option. No family must win every situation.
- Developed `WEDGES` continues to improve wedge-shot outcomes. Existing attribute mappings, eligibility, aim-as-first-contact semantics, and human/AI parity remain intact.
- Wind remains consequential without imposing nearly the same absolute carry or drift on a very short shot as on a materially longer one.
- Numerical wind and family parameters require paired resolver evidence, representative course checks, and owner review before adoption. Prior diagnostic percentages are observations, not balance targets.
- Existing play labels the landing target and displays wind, but does not present a comparable pre-shot nominal-release estimate. Any material release-guidance or UI change is a **separate owner decision**, not part of this proposal's implementation scope.

## Capabilities

### Modified Capabilities

- `shot-resolution`: proportionate short-range wind, credible specialist pitch behavior, preserved running-chip behavior, and accurate FULL/CONTROLLED rollout specification.

The existing `web-play` contract remains in force; this change does not add a UI requirement.

## Impact

- **Simulation:** targeted changes, if approved, remain inside the pure shared resolver and existing execution/ground-response profiles. No new input, shot family, randomness source, or separate human path.
- **Compatibility:** no new persisted fields or migration. Completed results remain untouched; future unresolved shots in loaded careers may use revised deterministic behavior under the existing compatibility policy.
- **Verification:** fixed-seed comparisons at approximately 5, 15, and 30 yards plus focused longer wedge, iron, and driver preservation. Later source-built tests and owner interactive acceptance are required.

## Non-Goals

No putting, hole-out, out-of-bounds, tournament difficulty, course geometry or generation, general scoring or AI calibration, training/fitness/equipment redesign, new shot type, timing/swing/mishit or spin control, comprehensive physics rewrite, gameplay visual redesign, or completed tournament-presentation work. No application or test implementation is authorized by preparing this proposal.
