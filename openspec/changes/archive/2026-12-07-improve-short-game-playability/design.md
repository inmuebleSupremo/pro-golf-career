# Design: Short-Game Playability and Sporting Differentiation

## Context and evidence boundary

`BallStrikeIntent` supplies club, family, shape, and literal first-contact `AimPoint`. Manual and simulated shots share `ShotResolver`; family profiles alter reach and dispersion, and the resolver derives contact, ground response, and final settlement. Preserve those seams. No player timing, spin, launch, or final-position control is introduced.

The accepted diagnostic used the authoritative resolver with 600 fixed seed coordinates per row, a gap wedge, first-cut lie, flat physical green, neutral state/equipment, and family-specific landing targets calculated *before sampling* with nominal ground release. It used synthetic rectangular geometry, so it is directional baseline evidence rather than a course-wide balance target:

| Ball to cup | CONTROLLED mean finish | PITCH mean finish | CHIP mean finish | Interpretation |
| --- | ---: | ---: | ---: | --- |
| 5 yd | 0.42 yd | 0.44 yd | 0.47 yd | Very similar; controlled slightly ahead. |
| 15 yd | 1.07 yd | 1.11 yd | 1.09 yd | Near parity with release-aware aim. |
| 30 yd | 2.04 yd | 2.13 yd | 1.70 yd | Running chip can be advantageous with green available. |

At 15 yards, aiming every family to *land* at the hole instead produced mean finish distances of 1.19 yd controlled, 1.27 yd pitch, and 9.45 yd chip. The chip's mean rollout was 9.35 yd in that comparison. With release-aware targets, chip rollout averaged 5.83 yd and lateral standard deviation grew from 0.56 yd at contact to 0.90 yd at rest. Firmness 0.20 versus 0.95 changed same-target 15-yard chip rollout from 5.11 to 10.80 yd; fixed-condition rollout variability was modest. A 2.5% cross slope moved the release-aware chip's mean final lateral position about 0.13 yd; 2.5% downhill increased its roll about 0.27 yd. In an approximately 8 mph angled wind, release-aware mean finish at 5 yards rose from 0.42 to 1.24 yd controlled, 0.44 to 1.25 yd pitch, and 0.47 to 1.93 yd chip. Holding every other permanent attribute at 75, increasing `WEDGES` from 55 to 95 improved 15-yard mean finish from 1.41 to 0.81 yd controlled, 1.47 to 0.84 yd pitch, and 1.45 to 0.83 yd chip. These are measured fixture outcomes, not approved gameplay thresholds.

## Decisions and planned technical approach

### D1 — Continuous short-range wind treatment

Use the existing aim-relative wind vector and separate deterministic displacement from wind uncertainty. Introduce a continuous distance-sensitive exposure in the shared non-putting calculation so the same wind does not remove nearly the same absolute carry from a five-yard shot and a materially longer shot. Evaluate both head/tail carry adjustment and signed crosswind displacement; include crosswind uncertainty where the existing channel would otherwise remain disproportionate. The exposure must be finite near zero, monotonic with relevant travel, and join smoothly to the accepted longer-shot response. It may account for family characteristics already available in the resolver. Do not add a new random draw or alter putting. Select the function, calibration range, and constants only after paired fixed-seed measurements and longer-shot preservation checks. A hard shot-distance switch or unexamined universal multiplier is not the design.

### D2 — Pitch as a short-carry, soft-release option

Retain PITCH's wedge eligibility and existing first-contact aim contract. Examine `ShotExecutionProfile` lateral/distance multipliers and the existing `ShotResolver` spin, landing, bounce, and roll calculations for a bounded pitch-specific adjustment. Establish a practical advantage in representative carry-required, limited-release situations using the same wedge and independently planned finish-oriented aim, while retaining cases in which CHIP or CONTROLLED is appropriate. Keep controlled-shot profile and reach intact except for the common short-range wind correction. The diagnostic did not identify a single approved numerical adjustment; select calibration only after comparison of contact, final proximity, final surface, and variance across ability and conditions. Do not fabricate airborne obstacle collision or alter eligibility to create the niche.

### D3 — Chip remains a running shot; calibration is conditional

Retain CHIP's materially longer release, iron/wedge mapping, and existing physical-green response. Diagnose firmness, surface, slope, and lateral amplification on representative situations before changing its carry-to-roll relationship, cap, friction, or ground direction. Fixed calm/flat release was consistent, so there is no evidence for adding random rollout variance or simply shortening every chip. Any calibration must improve reasonable landing-target outcomes without erasing the useful open-green chip advantage or soft-versus-firm distinction. The current bounded settlement and next-shot final `BallState` remain authoritative.

### D4 — Aiming and feedback boundary

The ordinary [ball-strike dock](../../../frontend/src/components/play/ball-strike-dock.tsx) shows distance to pin, target distance, normal club reach, and `Landing target` wording for PITCH/CHIP. The [shot information HUD](../../../frontend/src/components/play/shot-information-hud.tsx) shows backend-authored wind. Completed shot feedback and trace show actual contact/release/final state. `StrategicTargetPlanner` uses nominal release when evaluating FULL route options, but `ShotGuidance`, GraphQL, and the ordinary dock do not project a family-specific pre-shot release amount comparable to the diagnostic planner's value. Therefore the player receives qualitative landing semantics but not the quantitative release estimate used to select diagnostic targets. This may contribute to perceived unpredictability, particularly across firmness conditions. No UI, API, or layout change is included here. If owner review calls for pre-shot release guidance, define its truthful uncertainty and presentation in a separate approved scope; the client must not calculate physics or imply a guaranteed resting point.

### D5 — Specification and compatibility

Modify only the contradictory `shot-resolution` family-rollout requirement: FULL and CONTROLLED are eligible for bounded authoritative post-contact response under current code and the later condition-sensitive requirement; BUNKER remains outside it. Preserve the existing one-ordinary-boundary/clamp and physical-green rules. No save schema change is proposed. Completed outcomes are not re-resolved; loaded careers apply any approved future-shot calibration through the current deterministic shared resolver.

## Verification design for later implementation

Use current **source-built** Java 21 classes, not an earlier `target/classes` cache. Start with fixed-seed paired fixtures using identical gap wedge, lie, geometry, state, and seed coordinates. Keep two analyses distinct: identical first-contact target, and family-specific landing targets computed from a declared pre-shot nominal response without optimizing per random outcome. Use proportionate seed counts sufficient for stable central metrics; treat rare-event rates cautiously.

| Situation | What to compare |
| --- | --- |
| Open green at ~5, ~15, ~30 yd | Contact long/lateral error, roll and its spread, final long/lateral dispersion, proximity, final surface, family ranking. |
| Carry required with limited release | Pitch versus controlled and chip with feasible targets; report contact and final surface as well as cup distance. |
| Soft, normal, firm ground | Preserve ordered release and assess magnitude, learnability, and chip lateral amplification. |
| Flat and representative physical slopes | Check chip/pitch ground path, final displacement, surface, and summary/trace parity. |
| Calm and modest angled/head/cross wind | Check proportional short-range effect, sign, continuity, seed reproducibility, and retained longer-shot behavior. |
| `WEDGES` low/intermediate/developed, other attributes fixed | Confirm contact benefit translates to final proximity without relying on altered attribute mappings. |

Add focused source-built regression protection for longer wedges, irons, and drivers under calm and wind, including near the transition between short and ordinary response. Verify shared human/AI and summary/trace outcomes for identical inputs, deterministic replay, applicable save/load future strokes, and no new persistent data. Use the existing focused shot, ground-response, and architecture tests as relevant gates. Do not initiate general tournament or AI scoring calibration. Owner interactive browser acceptance remains the final experience check and is outside this planning task.

## Implementation calibration and verification record

The approved product clarifications authorize the common short-wind correction and a targeted pitch benefit; they defer UI release guidance and retain the established attribute mapping. The implementation uses the effective intended carry after the existing reach cap. Wind exposure is 1 − exp(−carry / 15 yd), applied to the existing head/tail mean adjustment, signed crosswind drift, and crosswind spread. It is continuous, has zero effect at zero carry, and approaches the previous wind response without a distance switch: approximately 28% at 5 yd, 63% at 15 yd, 86% at 30 yd, and 99.75% at 90 yd. The 15-yard scale keeps environmental influence measurable in the short game while leaving ordinary full-shot wind effectively intact. The resolver uses no additional random sample.

PITCH keeps its existing wedge eligibility, reach cap, permanent attributes, and profile dispersion multipliers. Both contact sigma channels receive a pitch-only factor of 1 − 0.42 exp(−carry / 20 yd). The gain is strongest for short touch shots and decays smoothly with carry; it was reduced from an initially evaluated constant dispersion change because that made PITCH too broadly strong against CHIP at 30 yd. The existing pitch backspin multiplier changes from 0.80 to 1.05, giving softer authoritative ground release while retaining physical-green slope response. The legacy advisory roll value was left unchanged because it is not the authoritative settlement calculation. CONTROLLED and CHIP calibration did not change.

Paired source-built resolver diagnostics used the accepted 600 fixed seeds, gap wedge, first-cut lie, flat physical green, neutral state, and pre-sampled family-specific nominal-release targets. The geometry is synthetic; these are measured fixture outcomes, not approved balance targets. Mean final proximity (yd) before → after:

| Scene | CONTROLLED | PITCH | CHIP |
| --- | ---: | ---: | ---: |
| Open 5 yd, calm | 0.42 → 0.42 | 0.44 → 0.29 | 0.47 → 0.47 |
| Open 15 yd, calm | 1.07 → 1.07 | 1.11 → 0.89 | 1.09 → 1.09 |
| Open 30 yd, calm | 2.04 → 2.04 | 2.13 → 1.92 | 1.70 → 1.70 |
| Carry required, 15 yd | 1.07 → 1.07 | 1.11 → 0.89 | 4.01 → 4.01 |
| Open 5 yd, angled wind | 1.24 → 0.52 | 1.25 → 0.43 | 1.93 → 0.57 |
| Open 15 yd, angled wind | 1.59 → 1.30 | 1.63 → 1.15 | 2.13 → 1.38 |

At 15 yd calm/normal firmness, pitch first-contact mean absolute longitudinal/lateral errors are 0.56/0.54 yd versus controlled 0.67/0.64 yd. Pitch rollout changes from 0.58 to 0.39 yd; controlled remains 0.49 yd and chip remains 5.83 yd. On the 30-yard open green, CHIP remains the best mean proximity of the three. On the constrained carry-required fixture, PITCH finishes on green 99.5% and CHIP 0%; the latter's earliest feasible planned landing is 11.5 yd beyond the front bunker. These percentages describe only that synthetic fixture. CHIP's 15-yard release remains 3.85/5.83/7.11 yd on soft/normal/firm ground with release-aware targets; its slope sensitivity, lateral amplification, and low fixed-condition roll variance remain intact. This evidence does not justify changing CHIP physics.

With all other permanent attributes held at 75, WEDGES 55 → 75 → 95 gives 15-yard PITCH mean proximity 1.18 → 0.89 → 0.67 yd after calibration. Same-wedge CONTROLLED is 1.41 → 1.07 → 0.81 yd and CHIP is 1.45 → 1.09 → 0.83 yd. The existing attribute mapping continues to provide a clear benefit. A separate 300-seed, source-built, five-mph paired wind diagnostic measured headwind carry loss of 0.32/0.72/0.98 yd at 5/15/30 yd versus the prior 1.14 yd at each length; signed crosswind displacement likewise grows with carry. At 90 yd full wedge, 160 yd full seven iron, and 260 yd full driver, head/tail/crosswind changes stay within 0.01 yd of the previous fixed-seed calibration.

Focused source-built tests cover paired common-landing and preplanned same-finish comparisons, contact and final dispersion, rollout and final surface, 5/15/30 yd, carry constraints, firmness, physical-green slope, modest wind, attribute levels, longer club envelopes, summary/trace parity, safe career saves, and engine purity. The focused set passed. A separately attempted broader nine-case world snapshot round-trip class had one existing exception-message assertion mismatch (expected “pending”; current implementation says “pending outside review”); it is unrelated to the shot changes and is not claimed as a passing gate. No UI or save schema changed.

## Owner acceptance and deferred presentation

On 7 December 2026 the owner reported satisfactory browser gameplay results for all 13 acceptance checks, covering pitching, chipping, controlled and longer-distance shots, existing-career compatibility, and general regressions. The owner accepts the wind correction, pitch calibration, and unchanged chip physics as a satisfactory short-game experience for now. This completes OBS-07 at its agreed mechanics scope; it does not assert that every future gameplay presentation opportunity is complete.

Future visual and presentation work may improve the portrayal of shot physics, ball flight, first contact, bounce, rollout, and overall gameplay. Pre-shot nominal release guidance is a separate deferred, unprioritised candidate. Neither requires further calibration or blocks this change's acceptance. Any later UI or presentation scope needs its own owner decision.

## Residual risks and accepted tradeoffs

- The shared wind correction reaches all non-putting families. Fixed-seed longer wedge, iron and driver checks preserved their established calibration, and owner browser play found no related regression; other untested conditions still depend on the same resolver.
- PITCH is more accurate and releases less in the representative short game. The 30-yard open-green fixture retained a CHIP advantage, and the owner accepted the resulting family choices in browser play.
- CHIP's firmness and slope sensitivity, lateral amplification and running release remain. Players receive no numerical pre-shot release estimate; optional guidance is deferred to a separate, unprioritised UI decision.
- Future strokes in old saves may resolve differently after the gameplay update. Stored historical results and the save format remain untouched; existing-career compatibility was included in owner acceptance.
- The prior diagnostic proximity percentages are evidence from synthetic fixtures, not permanent balance targets.
