# course-setup Specification

## Purpose
Tournament preparation selects deterministic effective playing conditions while preserving permanent course architecture for new events and the original setup of an already-started legacy event. Tour tier and prestige retain their configured pin-aggression relationship without prescribing field scores.
## Requirements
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

### Requirement: Setup Applied Consistently Across Resolution Paths

The event's course setup SHALL be applied identically wherever the event is resolved — the automatic field resolver and the interactive playable path — so that a fully-simmed event remains identical to the played one for the same inputs and seed.

#### Scenario: Simmed and played events agree under a setup

- **WHEN** an event with a non-neutral setup is resolved automatically versus played (then simmed) interactively, for the same field, seed, and setup
- **THEN** the results SHALL be identical competitor-for-competitor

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

### Requirement: Effective strategic coordinates share setup-specific terrain authority

When a generated hole has route-derived strategy or progression metadata, every spatial point used for active shot planning, option evaluation, simulated targeting, or human guidance SHALL be expressed in the same local yard coordinates as that hole's setup-specific canonical geometry. The effective strategic view SHALL be derived deterministically from the retained base architecture and the event's selected lateral setup exactly once. Base-course architecture, canonical terrain, cup placement, hazard and boundary rules, and setup factors SHALL remain unchanged by this derivation. A neutral width SHALL preserve the established base strategic values and behavior.

#### Scenario: Non-neutral architecture option is evaluated on effective terrain

- **WHEN** a V8 or V9 hole with a non-neutral width exposes a route-derived landing option
- **THEN** the option's literal aim point and route progress SHALL represent the effective route and the intended base option transformed into the effective coordinate space
- **AND THEN** viability and exposure SHALL be evaluated against the same effective canonical surface used by shot settlement, without a second coordinate transform.

#### Scenario: Effective fallback retains route intent

- **WHEN** a V5, V7, V8, or V9 hole needs a progression or ordinary fallback target under a non-neutral width
- **THEN** it SHALL preserve the established base architecture progression policy while returning a literal effective-coordinate target
- **AND THEN** the current club reach, surface rules and shot resolver SHALL still determine whether and where the shot contacts terrain.

#### Scenario: Neutral setup remains equivalent

- **WHEN** a retained generated hole uses width scale `1.0`
- **THEN** its route-derived target points, published options, policy choices and canonical geometry SHALL retain their established neutral behavior.

#### Scenario: Legacy spatial plans are not scaled twice

- **WHEN** V1/V2 has no architecture route or V3/V4 uses its existing setup-aware spatial-plan path
- **THEN** the new architecture derivation SHALL not invent a plan or apply another lateral transform to those paths.
