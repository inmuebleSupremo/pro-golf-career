# strategic-hole-routing Specification

## Purpose
TBD - created by archiving change strategic-hole-routing-and-green-complexes. Update Purpose after archive.
## Requirements
### Requirement: Constrained deterministic route

A V3 generated hole SHALL own a deterministic semantic `HoleRoute` generated from its brief and seed before canonical geometry compilation. The route SHALL contain a tee origin, a green/approach anchor, and zero or one intermediate anchor. Zero anchors SHALL represent a straight route and one anchor MAY represent a single dogleg. V3 SHALL NOT generate a double dogleg or a branching route.

#### Scenario: Same V3 input reproduces its route

- **WHEN** a V3 hole is generated twice from the same supported version, seed, classification, and design inputs
- **THEN** its route and all anchor coordinates SHALL be identical

#### Scenario: V3 rejects unsupported route complexity

- **WHEN** a V3 route candidate contains two intermediate anchors or a branching route
- **THEN** it SHALL be rejected before canonical terrain is compiled

### Requirement: Route feasibility precedes terrain compilation

Before V3 terrain is emitted, the generator SHALL validate route connectivity, increasing progression, bounded segment displacement and turn angle, non-self-intersection, route length appropriate to the brief, landing-zone reachability, and a valid final approach corridor. Candidate retries, if needed, SHALL be deterministic and bounded; exhaustion SHALL fail explicitly.

#### Scenario: Invalid route cannot produce a hole

- **WHEN** a route candidate crosses itself or cannot progress from tee to approach anchor
- **THEN** it SHALL not produce `CourseGeometry`

#### Scenario: Landing zone supports final approach

- **WHEN** a V3 landing zone is accepted for a hole
- **THEN** it SHALL have a route-ordered reachable position and a valid preferred approach corridor to the green entry

### Requirement: Landing zones express internal strategic intent

Every V3 `LandingZone` SHALL define a route-relative role, route distance, signed centre offset, depth, half width, preferred approach side, and abstract `ReferenceCarryBand`. V3 SHALL support `PRIMARY`, `SAFE`, and `AGGRESSIVE`; `LAYUP` MAY be represented only as an optional/future role. Zones SHALL not identify clubs, player attributes, player-controlled aim points, or new shot physics.

#### Scenario: Risk/reward offers a real spatial trade-off

- **WHEN** an eligible risk/reward brief receives safe and aggressive zones
- **THEN** the aggressive zone SHALL be shorter to the approach and/or have a more favourable approach relationship than the safe zone, rather than differing solely by hazard probability

#### Scenario: Zone does not create a player control

- **WHEN** a landing zone is available on a V3 hole
- **THEN** it SHALL remain generator metadata and SHALL not by itself expose a club-specific or free-aim player control

### Requirement: Archetypes map to bounded spatial intent

V3 SHALL spatially express the existing `POSITIONAL`, `BALANCED`, and `RISK_REWARD` hole archetypes. Positional holes SHALL prefer controlled primary geometry plus a safer spatially inferior alternative where applicable; balanced holes SHALL retain a neutral primary/approach relationship; eligible risk/reward holes SHALL use safe/aggressive spatial alternatives. These mappings SHALL compose with, not replace, profile and biome constraints.

#### Scenario: Positional preferred side is meaningful

- **WHEN** a positional V3 hole has a preferred approach side
- **THEN** its primary and safer alternatives SHALL encode different approach relationships in the route/zone plan

#### Scenario: Balanced does not fabricate a trade-off

- **WHEN** a balanced V3 hole is generated
- **THEN** it SHALL not be required to introduce an aggressive alternative or artificial forced narrowness

### Requirement: Green complex describes orientation without replacing terrain authority

A V3 `GreenComplexPlan` SHALL define green-centre offset from the approach anchor, major and minor dimensions, rotation, approach direction, open/protected/bailout sides, and optional run-up opening. Its surround meanings SHALL use only `OPEN_ENTRY`, `PROTECTED_SIDE`, `BAILOUT_SIDE`, `SHORT_MISS`, `LONG_MISS`, and `RECOVERY_SIDE`. The plan SHALL be compiled to a rotated ellipse or another simple convex canonical polygon with a valid approach relationship; it SHALL not add new terrain surface types, contours, elevation, or spatial putting.

#### Scenario: Green orientation matches approach

- **WHEN** a V3 green complex is compiled
- **THEN** its orientation, entry/open side, and final approach direction SHALL be geometrically consistent

#### Scenario: Surround semantics stay internal

- **WHEN** a surround role is generated
- **THEN** it MAY guide placement of existing canonical surfaces but SHALL not become a new `Surface` value or a putting mechanic

### Requirement: Canonical compilation retains one terrain authority

V3 SHALL compile route, zones, green complex, and minimal compatible hazard placement into one simple canonical `CourseGeometry`. The fairway corridor SHALL follow the route and may vary width for zones, pinch/widen, bailout, and approach behavior, but SHALL NOT create a multi-route network. Gameplay settlement and SVG rendering SHALL continue to use canonical geometry rather than the semantic records.

#### Scenario: Route semantics compile into canonical fairway

- **WHEN** a V3 one-dogleg route is generated
- **THEN** the playable fairway corridor SHALL follow the valid route while canonical geometry remains the source of surface lookup

#### Scenario: Semantics are not a second terrain model

- **WHEN** a shot settles on a V3 hole
- **THEN** its surface and playability SHALL be resolved from `CourseGeometry`, not from landing-zone or surround labels

### Requirement: Existing decision flows receive compatible progression targets

V3 SHALL derive deterministic internal progression targets from its route and zones. Existing AI targeting and an
initial human/default aim MAY use the appropriate generated progress target when available; the human may replace that
initial point within the legal aim envelope. V1/V2 and absent-target callers SHALL use the deterministic green-centre
fallback. Route roles remain internal architectural and policy facts, not mandatory human shot-control choices.

#### Scenario: Dogleg default avoids an inside cut

- **WHEN** an existing default shot flow plays a V3 dogleg before the final approach
- **THEN** it SHALL receive the generator-provided progression target rather than being forced to aim directly at green centre

#### Scenario: Legacy hole remains compatible

- **WHEN** a V1 or V2 hole is played through the same target-selection seam
- **THEN** it SHALL retain the deterministic legacy green-centre behavior

### Requirement: V3 quality contract is separate from historical equality

The V3 implementation SHALL use a committed deterministic corpus and locked pre-tuning calibration contract covering route feasibility, canonical validity, repeatability, target behavior, playable resolution, and scoring envelopes. Existing V1/V2 fixtures SHALL remain exact historical compatibility assertions; V3 SHALL not be required to have byte-identical V2 geometry or scores.

#### Scenario: V3 calibration distinguishes intent from regression

- **WHEN** a V3 corpus or scoring diagnostic changes
- **THEN** V1/V2 fixture drift SHALL fail as a historical regression, while valid V3 output SHALL be assessed against the committed V3 geometry and scoring envelope

### Requirement: V4 hazards preserve route-target compatibility

V4 hazard planning SHALL validate the existing deterministic route-progression/default target cores against compiled canonical terrain. PRIMARY and SAFE default guidance points SHALL remain hazard-free at their selected target points; AGGRESSIVE guidance MAY carry bounded surrounding exposure but SHALL not direct existing AI or initial human guidance into a hazard. This generator requirement SHALL NOT add hazard-management AI or new player controls.

#### Scenario: Current default play does not target water

- **WHEN** a V4 dogleg or landing-zone route target is selected by the current compatibility bridge
- **THEN** the target position SHALL not resolve to water, bunker, trees, or recovery terrain

### Requirement: Guidance points are literal spatial suggestions
Strategic routing SHALL expose SAFE, PRIMARY, and AGGRESSIVE guidance as literal canonical `AimPoint` suggestions where applicable. Guidance SHALL remain advisory and SHALL not limit free target selection within the aim envelope.

#### Scenario: Guidance point has no special execution status
- **WHEN** a human submits a canonical point that coincides with SAFE guidance
- **THEN** the client submits its literal coordinates as `BallStrikeIntent.aimPoint`
- **AND THEN** the resolver grants it no special execution treatment.

### Requirement: ShotAim is policy and guidance only
`ShotAim` MAY support AI route selection and player guidance, but SHALL NOT be hidden human aiming authority.

#### Scenario: Submitted human point differs from route suggestion
- **WHEN** a human submits a point distinct from the suggested route point
- **THEN** resolution derives direction from the submitted point
- **AND THEN** it does not substitute the route suggestion.

### Requirement: Truthful V4 strategic landing options

For an eligible non-putting V4 hole, the simulation SHALL derive strategic landing options from the current ball, V4 route/landing-zone semantics, canonical terrain, legal club/family capability, and supported current ground-response facts. An option SHALL contain a literal canonical aim point and SHALL be publishable only when it is viable and materially distinct from the ordinary route.

#### Scenario: Strategic par 5 has a real safe/aggressive trade-off

- **WHEN** a deterministic V4 strategic par-5 fixture has reachable SAFE and AGGRESSIVE landing zones
- **THEN** the planner SHALL return valid distinct options using legal club/family choices
- **AND THEN** AGGRESSIVE SHALL improve the deterministic route/next-shot consequence while carrying greater supported canonical exposure than SAFE
- **AND THEN** SAFE SHALL retain its safer positional trade-off rather than being a duplicate marker.

### Requirement: No fabricated strategic choice

The simulation SHALL not expose SAFE, PRIMARY, or AGGRESSIVE as distinct choices merely because a generated plan contains zones. It SHALL reject unreachable, illegal, non-playable, redundant, or unsupported candidates and fall back to the established ordinary PRIMARY target when no real choice remains.

#### Scenario: Positional route can be the sole honest option

- **WHEN** a V4 positional par 4 has an approved route/landing target but no distinct viable alternative
- **THEN** the planner SHALL publish that route as the ordinary PRIMARY option
- **AND THEN** it SHALL not claim a direct green/pin attack or synthetic SAFE/AGGRESSIVE trade-off.

### Requirement: Deterministic shared strategy selection

AI strategy policy SHALL choose only from the same deterministic strategic option facts published in shot guidance.
The ordinary human dock need not display those route options. AI policy SHALL use current geometry, club/family, lie,
conditions, and qualitative exposure facts, and SHALL not inspect or consume a future random shot outcome.

#### Scenario: Disposition follows published candidates

- **WHEN** SAFE, PRIMARY, and AGGRESSIVE options are viable in a fixed V4 fixture
- **THEN** conservative AI SHALL prefer SAFE, balanced AI SHALL prefer PRIMARY, and aggressive AI SHALL prefer AGGRESSIVE
- **AND THEN** repeated planning SHALL return the same choice without altering the next resolver seed/result.

### Requirement: Legacy and non-eligible compatibility

V1/V2 holes and V4 situations without eligible distinct strategic options SHALL retain the existing target/policy path. Completed historical holes/events SHALL not be re-resolved; future unresolved V4 strokes MAY use the planner without a persisted strategy migration.

#### Scenario: Legacy generated hole retains prior aim path

- **WHEN** a V1 or V2 compatibility fixture requests an AI or ordinary guidance target
- **THEN** it SHALL retain its established target behaviour
- **AND THEN** no V4 strategic option SHALL be invented.

### Requirement: Generator 10 landing intentions are available only as truthful shared options

Generator 10 SHALL provide route-derived primary, safe and aggressive landing intent at varied distances, including forward opportunities on eligible long holes. Intent SHALL not itself publish an option. The established shared planner SHALL continue to require a reachable legal club, ordinary canonical landing centre and supported material difference before presenting a choice to human guidance or simulated strategy. Actual active effective terrain and Package A's one-time strategic coordinate mapping SHALL govern evaluation, progression, fallback and default aim. Manual aim SHALL remain advisory and freely overridable within existing controls. Ordinary dispersion, recovery, hazards and OOB outcomes SHALL remain possible. A preferred-side label alone SHALL NOT count as a demonstrated positional advantage.

#### Scenario: Longer drive is a valid advantage

- **WHEN** a V10 hole offers a reachable forward landing area with a shorter useful next shot and supported exposure
- **THEN** the shared planner MAY publish that aggressive option and its target SHALL agree with the active canonical terrain
- **AND THEN** actual shot resolution SHALL retain ordinary miss and hazard consequences.

#### Scenario: Shorter choice has a consequence

- **WHEN** a V10 hole offers a viable shorter ordinary landing area and a more exposed forward alternative with a materially shorter next shot
- **THEN** the shared planner SHALL publish only the supported distinct options and conservative/balanced/aggressive policy SHALL consume those same facts.

#### Scenario: Claimed choice does not survive golfer or setup facts

- **WHEN** a landing option is unreachable or ceases to be ordinary or distinct for a golfer's current lie, attributes, conditions or active setup
- **THEN** it SHALL be omitted and the established progression/primary fallback SHALL remain valid, without a strategy-specific safety exception or duplicate coordinate transform.
