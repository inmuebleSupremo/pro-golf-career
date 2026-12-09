# career-achievements Specification

## Purpose

Define how on-course achievements use settled shot and score outcomes while preserving existing eligibility and historical unlocks.

## Requirements

### Requirement: On-course feats consume authoritative hole-out outcomes

The on-course achievement detector SHALL use the resolved shot's authoritative holed result when an achievement requires a made shot. It SHALL NOT independently infer a hole-out from distance remaining. A physical putt that stops near the cup without capture SHALL remain a miss for achievement purposes. This recognition rule SHALL preserve the existing feat catalogue, the long-putt minimum distance, legitimate legacy putting and non-putting hole-outs, and score-derived achievement conditions. It SHALL NOT change shot resolution, hole completion, stroke counting, scoring, or previously unlocked achievements.

#### Scenario: Physical long-putt near miss

- **WHEN** a physical putt began at least 50 feet from the cup and finishes within the non-putting proximity threshold without physical cup capture
- **THEN** the shot SHALL NOT qualify for a made-long-putt achievement, even if a later short putt completes the hole.

#### Scenario: Captured physical long putt

- **WHEN** a physical putt began at least 50 feet from the cup and its authoritative outcome is holed
- **THEN** it SHALL qualify for the existing made-long-putt achievement.

#### Scenario: Long-putt distance requirement remains unchanged

- **WHEN** a genuinely holed putt began below the existing 50-foot minimum
- **THEN** it SHALL NOT qualify for the made-long-putt achievement.

#### Scenario: Legacy and non-putting outcomes retain their feats

- **WHEN** an eligible legacy putt, tee shot, or bunker shot has an authoritative holed result
- **THEN** the detector SHALL continue to recognise its existing applicable on-course feat without changing its eligibility conditions.

#### Scenario: Scoring and historical achievements remain unchanged

- **WHEN** an on-course feat is evaluated for a completed hole or an existing saved career is loaded
- **THEN** the detector SHALL read already-settled sporting outcomes without changing hole or tournament scores, and previously unlocked achievements SHALL not be revoked or migrated.

