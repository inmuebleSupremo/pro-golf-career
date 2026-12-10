## MODIFIED Requirements

### Requirement: Event Course Setup

Every competitive event SHALL select one deterministic course preparation when it begins and SHALL use that preparation through regulation rounds, cuts, playoffs and saved between-round reviews. Newly started tournaments in existing and new careers SHALL use their generated permanent course geometry without lateral compression: effective width scale SHALL equal `1.0`, and the active tee, route frame, fairway, green, hazards, rough, recovery territory and playable boundary SHALL have the same coordinates and polygons as the base course. No selective fairway mowing or replacement narrowing SHALL be applied by this policy. The event wind multiplier SHALL equal `1.0`; weather and venue exposure SHALL continue to affect play through their existing mechanisms. Configured pin aggression and deterministic pin placement SHALL remain in effect.

A tournament already started under the retained legacy lateral preparation SHALL continue with its original exact setup until it completes. Its effective canonical geometry SHALL retain the existing width transform, with corresponding strategic coordinates, pins and projected terrain. For every active round or playoff under either mode, one setup-specific `HoleModel` geometry SHALL govern surface classification, shot contact and settlement, pin placement, strategy and gameplay presentation. A neutral setup SHALL retain the generated baseline behaviour. Tournament challenge SHALL not be defined by a required increase in field scoring average.

#### Scenario: New event preserves permanent terrain

- **WHEN** a newly started tournament binds a generated course under the new preparation
- **THEN** its effective width and wind multipliers SHALL both be `1.0`
- **AND THEN** its effective terrain polygons, playable boundary and base strategic coordinate frame SHALL equal the generated course's permanent values.

#### Scenario: Started legacy event retains its setup

- **WHEN** a tournament begun under legacy lateral preparation resumes after a review
- **THEN** its remaining rounds and any playoff SHALL use the exact legacy factors and matching effective terrain selected for that tournament, rather than the new-event mapping.

#### Scenario: Neutral setup is baseline

- **WHEN** a hole is resolved under a neutral course setup
- **THEN** the outcome and its canonical geometry SHALL match the course's baseline behaviour.

#### Scenario: Setup geometry is shared by resolution and presentation

- **WHEN** a player event uses either the new uncompressed or retained legacy non-neutral setup
- **THEN** a position's surface in the projected active hole geometry SHALL equal the surface used by gameplay classification and settlement.

### Requirement: Setup Derived From Tier and Prestige

For a newly started tournament, the tier/prestige mapping SHALL retain the existing deterministic pin-aggression formula and outputs for every supported pair, while assigning width scale and event wind multiplier `1.0`. The configured Development and Pro category outputs, rounded to three decimal places, are:

| Category | Development pin aggression | Pro pin aggression |
| --- | ---: | ---: |
| Regular | 1.697 | 2.041 |
| Signature | 1.891 | 2.235 |
| Tour Championship | 2.041 | 2.385 |
| Major | Not configured | 2.557 |

The exact existing formula, including values with more than three decimal places, SHALL remain authoritative; the table SHALL NOT round implementation values. Prestige rewards and situational pressure remain governed by their own requirements. The setup policy SHALL NOT require tier-by-tier near-even field averages, narrower geometry, amplified wind or monotonic scoring averages as consequences of greater prestige. A retained legacy event SHALL use its frozen original mapping or explicitly recorded exact factors for continuation, not this new-event policy.

#### Scenario: Configured categories retain pin values

- **WHEN** a newly started configured Development or Pro event selects preparation
- **THEN** its pin aggression SHALL equal the prior formula's exact value for that tier and prestige
- **AND THEN** its width and wind multipliers SHALL both equal `1.0`.

#### Scenario: Unsupported category is not invented

- **WHEN** the current catalogue contains no Development Major
- **THEN** Package B SHALL NOT add one or change catalogue or calendar identity to fill the table.

#### Scenario: Prestige does not dictate a score

- **WHEN** events of the same tour tier but different prestige are compared
- **THEN** the configured pin-aggression relationship MAY create more demanding valid pin choices
- **AND THEN** neither a higher field-scoring average nor a narrower or windier permanent course SHALL be required.

### Requirement: Setup-Specific Pin Authority

Course preparation SHALL affect pin derivation and surface settlement through one identical active canonical geometry. The existing deterministic pin draws and retained pin-placement policies SHALL remain. For a V5 pin, the GREEN polygon used to validate the cup SHALL be the exact polygon returned by the active hole model for contact classification and presentation: the permanent uncompressed polygon under new preparation, or the retained setup-specific polygon under legacy preparation. Pin aggression MAY increase the frequency and degree of valid tucked locations, but a V5 cup SHALL never be outside GREEN or inside the 2.0-yard excluded edge region. New preparation SHALL retain the configured pin-aggression values without retuning them.

#### Scenario: Four-round new-event pins remain valid

- **WHEN** each round's cup is derived for a newly prepared event on a supported generated course
- **THEN** the deterministic draws and resolved cups SHALL repeat for the same course, event and round inputs
- **AND THEN** each V5 cup SHALL satisfy the active uncompressed GREEN containment and 2.0-yard inset requirements.

#### Scenario: Legacy pin policy continues

- **WHEN** a started legacy event resumes with its retained setup and pin-placement policy
- **THEN** its future cups SHALL derive from those original factors and the matching effective green, without reinterpreting earlier completed rounds.

#### Scenario: Presentation and settlement share cup authority

- **WHEN** a current playable hole is projected under either supported preparation mode
- **THEN** its displayed cup and effective GREEN geometry SHALL be the same values used by authoritative shot settlement.
