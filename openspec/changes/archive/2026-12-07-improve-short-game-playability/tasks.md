## 1. Baseline and calibration decisions

- [x] 1.1 Reproduce the accepted short-game diagnostic with current source-built Java 21 classes; retain its synthetic-fixture limitations and compare 5/15/30-yard open-green outcomes without adopting its proximity percentages as targets.
- [x] 1.2 Define representative carry-required, limited-release and physical-green fixtures. Record feasible pre-shot landing-target rules for identical-target and same-intended-finish comparisons; exclude per-outcome aim optimization.
- [x] 1.3 Measure head/tail and signed crosswind effects across relevant short-game families and a longer wedge/iron/driver preservation set. Select and document a continuous distance-aware wind treatment only after reviewing paired data.
- [x] 1.4 Compare pitch contact dispersion and release against same-wedge controlled and chip outcomes; select bounded pitch-specific parameters that create a contextual specialist advantage without weakening controlled shots.
- [x] 1.5 Review chip rollout magnitude, variability, firmness sensitivity, slope effect, and final lateral spread on representative conditions. Decide explicitly whether any chip calibration is justified; retain current behavior if evidence does not justify a change.

## 2. Shared resolver implementation — requires owner approval of this proposal

- [x] 2.1 Apply the approved short-range wind treatment in the pure shared resolver with coherent head/tail, crosswind drift, and uncertainty channels; preserve calm behavior and deterministic random consumption.
- [x] 2.2 Apply only the approved pitch-profile and ground-response calibration through existing `ShotExecutionProfile`/`ShotResolver` seams, retaining wedge attributes, eligibility, input contract, and controlled-shot behavior apart from common wind correction.
- [x] 2.3 Apply chip calibration only if task 1.5 establishes and records a specific need; preserve its running identity, existing slope response, bounded settlement, and human/AI parity.
- [x] 2.4 Confirm no API, UI, save-schema, or course-geometry change is required. Any material pre-shot release guidance or visual change needs a separate owner-approved scope.

## 3. Focused source-built verification — requires implementation authorization

- [x] 3.1 Add paired fixed-seed resolver checks for first-contact long/lateral error, rollout mean/spread, final long/lateral position, proximity, and final surface for identical landing targets and preplanned same-finish targets.
- [x] 3.2 Cover ~5, ~15, and ~30-yard open greenside situations, carry-required limited-release situations, soft/normal/firm ground, flat and representative sloped physical greens, and calm/modest wind.
- [x] 3.3 Isolate lower, intermediate, and developed `WEDGES` with other attributes held fixed; confirm existing contact and final-proximity development benefit for PITCH, CHIP, and same-wedge CONTROLLED.
- [x] 3.4 Guard satisfactory longer wedge, iron, and driver contact/settlement behavior and smooth wind transition using current source-built classes; run relevant focused shot, ground-response, deterministic-parity, save compatibility, and `ArchitecturePurityTest` checks, not a general scoring calibration.
- [x] 3.5 Review family differentiation and accepted tradeoffs with the owner. Owner interactive browser acceptance remains a separate required final gate; Codex does not initiate browser checks without explicit task authorization.

**Owner acceptance, 7 December 2026:** the owner reports that all 13 browser gameplay acceptance checks were satisfactory, including pitching, chipping, controlled shots, longer-distance play, existing-career compatibility, and general regression checks. The owner accepts the short-range wind correction, pitch calibration, and decision to retain chip physics. No further OBS-07 gameplay calibration is requested. Broader gameplay visual and shot-physics presentation improvements and optional pre-shot release guidance are deferred, unprioritised considerations outside this accepted scope. The unrelated WorldSnapshotRoundTripTest exception-message assertion mismatch remains an automated verification limitation, not an OBS-07 gameplay rejection.
