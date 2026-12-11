# course-generation Specification

## Purpose
TBD - created by archiving change add-course-domain. Update Purpose after archive.
## Requirements
### Requirement: Course Composition

A design-aware generator version SHALL create its eighteen-hole composition from its deterministic course plan before individual hole geometry is generated. V2 SHALL compile its brief-derived bounded scalar inputs through the existing canonical terrain path. V3 SHALL additionally derive constrained route, landing-zone, and green-complex semantics from each brief before compiling canonical terrain. `CourseGeometry` remains the authoritative surface representation for play in every version.

#### Scenario: V3 planned composition guides spatial holes

- **WHEN** a V3 design-aware course is generated
- **THEN** every generated hole SHALL correspond in order and par to its plan brief, have valid version-three spatial semantics, and retain valid canonical geometry

#### Scenario: Semantics do not replace spatial authority

- **WHEN** any generated hole is resolved during play
- **THEN** surface classification and settlement SHALL use canonical geometry rather than a profile, brief, route, zone, or green-complex plan

### Requirement: Hole Definition

Every Hole SHALL expose the information required for strategic play: hole number, par, length, tee location, green location, active pin position, surface layout, hazard layout, and elevation profile. Every playable location on a hole SHALL belong to exactly one Surface from the existing catalogue.

#### Scenario: Hole exposes required fields

- **WHEN** a generated Hole is inspected
- **THEN** its number, par, length, tee, green, pin, surface layout, hazard layout, and elevation SHALL all be present

#### Scenario: Every location maps to one catalogue surface

- **WHEN** any playable location on a hole is resolved
- **THEN** it SHALL map to exactly one Surface from the defined 13-surface catalogue, and no other surface source SHALL exist

### Requirement: Zone-Band Emission

Course generation SHALL express each hole's surface and hazard layout as the existing `ShotZoneProfile` / `ZoneBand` structures, and SHALL provide a `HoleModel` for each hole that yields the reachable zone profile for any remaining distance. Generated profiles SHALL satisfy the existing partition rules (contiguous, gap-free, every landing resolvable).

#### Scenario: Generated profile is a valid partition

- **WHEN** a hole's zone profile is produced for a shot context
- **THEN** it SHALL be a contiguous, gap-free partition of the reachable range in which every sampled landing resolves to exactly one surface

#### Scenario: Course emits the HoleModel the shot engine consumes

- **WHEN** the shot engine requests a hole's zone profile for a remaining distance
- **THEN** the Course SHALL supply it through the same `HoleModel` contract the resolver already depends on, requiring no change to the shot engine

### Requirement: Deterministic Generation

Course generation SHALL support retained V1, V2, V3, and V4 implementations selected only through an explicit generator version. V4 SHALL deterministically translate the existing course-design and V3 spatial inputs into a semantic hazard plan before compiling canonical hazard regions. V1/V2/V3 output and fixtures SHALL remain unchanged. New worlds SHALL select the configured current version, while restored worlds SHALL select their persisted pin; unsupported versions SHALL fail explicitly.

#### Scenario: Same V4 inputs reproduce hazard intent and terrain

- **WHEN** a V4 course is generated twice from the same seed, classification, design inputs, and version
- **THEN** its hazard features and canonical terrain regions SHALL be identical

#### Scenario: Historical generator output is isolated

- **WHEN** a V1, V2, or V3 fixture is generated after V4 exists
- **THEN** its historical output SHALL remain exact and SHALL not acquire V4 hazard features

### Requirement: Per-Round Pin Positions

Every Hole SHALL have exactly one active pin position, which SHALL remain fixed for the duration of a completed round. Pin positions MAY differ between rounds of the same tournament, derived deterministically per round. The pin-placement version selected for that tournament SHALL be an explicit input to derivation and SHALL remain fixed for the tournament, including playoffs.

`LEGACY_V1` SHALL preserve the historical pin-generation behaviour exactly. `V5_EFFECTIVE_GREEN` SHALL derive its intended signed depth and lateral placement from the existing deterministic pin draws, interpret that intent in the effective green's local approach/right frame, and resolve the cup against the same setup-specific canonical geometry used by shot settlement. A V5 cup SHALL classify as `GREEN` through `surfaceAt` and SHALL have a shortest Euclidean distance of at least 2.0 yards to every edge of the effective GREEN polygon. V5 SHALL use bounded, deterministic geometry-aware projection into that eligible inset when intent is invalid; it SHALL NOT use ambient randomness, unbounded rejection sampling, radial/rectangular proxies, nominal unscaled green geometry, or a clearance-reducing fallback.

The generator or setup validation boundary SHALL fail deterministically if its effective GREEN has no 2.0-yard eligible pin region. A V5 front pin SHALL retain a front signed intent and a back pin a back signed intent, so the existing asymmetric green-complex semantics remain meaningful; left/right tuck semantics shall likewise remain meaningful. A centre pin SHALL leave the green symmetric about it.

#### Scenario: V5 cup is valid in effective geometry

- **WHEN** a V5 tournament derives a hole's pin under a supported non-neutral setup
- **THEN** its active cup SHALL be GREEN in that hole's setup-specific canonical geometry
- **AND THEN** its true shortest polygon-edge clearance SHALL be at least 2.0 yards

#### Scenario: Pin is fixed within a round

- **WHEN** a round is in progress on a hole
- **THEN** that hole SHALL expose exactly one active pin position that does not change until the round completes

#### Scenario: Pins may vary across rounds deterministically

- **WHEN** pin positions are derived for two different rounds of the same tournament
- **THEN** they MAY differ, and each SHALL be reproducible from the course seed, course-generator version, pin-placement version, effective setup, round identity, and established canonical inputs

#### Scenario: A back pin brings the over-green trouble closer

- **WHEN** the green complex is emitted for a back pin versus a front pin
- **THEN** the back pin SHALL have less green behind it (over-green trouble nearer), and the front pin SHALL have less green in front of it (a shorter safe run-up)

#### Scenario: Unsupported effective inset fails explicitly

- **WHEN** a V5 setup-specific GREEN cannot contain any point with 2.0 yards polygon-edge clearance
- **THEN** pin placement SHALL fail deterministically rather than placing a closer, legacy, or non-GREEN cup

### Requirement: Tournament Immutability

Once a Course has been fixed for a tournament, its generated form SHALL NOT change for the duration of that tournament (aside from per-round pin variation defined above).

#### Scenario: Course is stable during a tournament

- **WHEN** a tournament is underway on a Course
- **THEN** the Course's holes, surfaces, hazards, lengths, and elevation SHALL remain unchanged until the tournament completes

### Requirement: Canonical Terrain Generation

Course generation SHALL generate authoritative canonical geometry for every hole from the existing seed hierarchy and generator version. The geometry SHALL include a tee/start position, playable boundary, cup/green frame, and terrain regions required by the current surface catalogue. Existing coarse dimensions and round-specific pin generation SHALL remain available as compatibility/read-model data while canonical geometry is introduced.

#### Scenario: Generated hole terrain is complete

- **WHEN** a course generates a hole
- **THEN** the hole SHALL include canonical geometry sufficient to determine the surface at every finite position and to identify tee and cup positions

#### Scenario: Existing generation remains deterministic

- **WHEN** two courses are generated from the same seed and generator version
- **THEN** their canonical geometry and their existing hole dimensions SHALL be identical

### Requirement: Deterministic Physical Green Surface

When an event uses `PHYSICAL_V1` putting, the course domain SHALL derive `GreenSurface V1` from the active effective canonical GREEN footprint, recorded hole provenance, active cup/approach frame, and the supported surface version. That surface SHALL be the single authority for elevation and gradient queries used by physical putting. It SHALL not be replaced by a client-authored height field or a separately mutable presentation mesh.

#### Scenario: Reconstructed physical green agrees with the solver

- **WHEN** the same supported event provenance and active hole are reconstructed
- **THEN** GreenSurface elevation and gradient queries, cup, and physical-putting inputs SHALL be identical

#### Scenario: Legacy event has no implicit physical surface

- **WHEN** an event retains `LEGACY` putting policy
- **THEN** it SHALL not silently enable `PHYSICAL_V1` surface resolution or change legacy putting outcomes

### Requirement: Canonical Geometry Migration Compatibility

The course domain SHALL retain a compatibility path for existing `GeneratedHole` consumers and legacy zone-profile fixtures until generated production play has migrated to canonical terrain. New production terrain SHALL not be added exclusively through boolean hazard flags or `HoleZones` after canonical geometry is available.

#### Scenario: Existing fixture can be adapted

- **WHEN** a test supplies an existing one-dimensional hole fixture during migration
- **THEN** the system SHALL be able to resolve it through the documented legacy adapter without requiring a full canonical course generator

#### Scenario: Production holes do not need presentation synthesis

- **WHEN** a generated production hole exposes a bunker, water, tree, fairway, or green region
- **THEN** that gameplay terrain SHALL exist in its canonical geometry without requiring a frontend generator to invent its location

### Requirement: Migration terrain-exposure fidelity

For the current generated-course population, canonical terrain generation SHALL preserve a meaningful
calibration envelope from the legacy generated `ShotZoneProfile` model while using genuinely two-dimensional,
asymmetric landforms. In particular, fairway, green, fringe, bunker, water/tree recovery terrain, and the
playable boundary SHALL have reachable exposure consistent with the current calibrated shot distribution.
Canonical generation SHALL NOT silently replace legacy hazard/outer-boundary exposure with indefinitely safe
rough or a decorative polygon too small or remote to affect normal miss patterns. This requirement is a
migration compatibility constraint, not a permanent prescribed surface percentage for future course-design work.

#### Scenario: Generated hazards remain reachable

- **WHEN** a deterministic sample of current generated holes includes bunker, water, or tree flags
- **THEN** its canonical polygons SHALL occupy tactically meaningful miss or landing areas within the playable boundary rather than being only decorative or unreachable terrain

#### Scenario: Boundary retains meaningful risk

- **WHEN** a sampled landing travels beyond the generated fairway/cut/rough envelope on a hole without a flanking hazard at that location
- **THEN** canonical surface resolution SHALL eventually reach out of bounds rather than extending safe terrain indefinitely

### Requirement: V4 hazards compile into canonical terrain

V4 SHALL compile accepted semantic hazard features into existing canonical `TerrainRegion` polygons. The compiler SHALL use simple deterministic geometry, preserve the existing surface catalogue and canonical precedence contract, and avoid strategic-hazard overlap. Existing rotated ellipses SHALL remain sufficient by default; at most one narrow simple route-aligned polygon primitive MAY be added for a bounded lateral water feature.

#### Scenario: Canonical renderer needs no authored hazard placement

- **WHEN** a V4 hole has a role-based hazard
- **THEN** its gameplay polygon SHALL be present in `CourseGeometry` without a frontend placement generator

### Requirement: Experimental V5-derived architecture preserves retained generations
The experimental course-architecture refinement SHALL use a separate deterministic generator version while retained
V5 and older versions continue generating their historical layouts. It SHALL not become the default generator before
manual acceptance.

#### Scenario: Existing version-five world is restored
- **WHEN** a world pinned to generator version 5 requests a course
- **THEN** the retained V5 implementation SHALL generate it without the experimental route or terrain changes.

#### Scenario: Experimental Parkland or Links course is generated
- **WHEN** the same seed and environment request the experimental version
- **THEN** fairway, rough, boundary, green, recovery and hazards SHALL be backend-authored deterministic polygons
- **AND THEN** legal pins, surface lookup and human/AI rules SHALL use those same polygons.

### Requirement: Generator 8 strategic architecture remains canonical and deterministic

Generator 8 SHALL derive varied route geometry and candidate landing intent from deterministic continuous inputs rather than by selecting a fixed named hole template. It SHALL compile fairway, rough, boundary, green, recovery, hazards, and vegetation through backend-authoritative canonical geometry. Route-derived landing intent SHALL remain advisory: human and AI play, surface lookup, penalties, settlement, and target availability SHALL use the same emitted canonical geometry and existing shared target evaluation.

#### Scenario: Generator 8 regenerates a course

- **WHEN** Generator 8 receives the same seed coordinate and environment classification twice
- **THEN** it SHALL emit equal route-derived strategy intent and equal canonical course geometry

#### Scenario: Generator 8 evaluates a strategic target during play

- **WHEN** a human or AI strategy evaluates a Generator 8 landing option
- **THEN** the option SHALL be actionable only when its aim point resolves to an ordinary canonical landing surface with a reachable existing club choice
- **AND THEN** shot resolution, hazards, recovery, and settlement SHALL use that same canonical geometry

#### Scenario: Strategy policy requests a Generator 8 decision

- **WHEN** an existing conservative, balanced, or aggressive strategy policy evaluates a Generator 8 hole with displayed options
- **THEN** it SHALL select its corresponding available shared-planner option or retain the established primary fallback

### Requirement: Generator 8 review evidence remains complete

The development review surface SHALL retain every hole from its documented fixed Parkland and Links seed corpus through the existing canonical playable-hole renderer. It SHALL label held-out seeds as unseen and MAY provide a decision-only filter, but that filter SHALL NOT replace access to the complete course corpus.

#### Scenario: A reviewer selects an unseen Generator 8 course

- **WHEN** a reviewer selects an unseen fixed-seed Parkland or Links Generator 8 course
- **THEN** the review surface SHALL provide that course's complete canonical 18-hole geometry in the playable-hole renderer

#### Scenario: A reviewer uses the decision-only view

- **WHEN** a reviewer enables the decision-only filter
- **THEN** the surface SHALL show only holes with more than one shared-planner strategic option while retaining a control to return to all 18 holes

### Requirement: Retained base architecture remains distinct from effective strategic play

V5/V7 architecture routes and V8/V9 architecture routes and landing intent SHALL remain deterministic base-course metadata under their existing generator versions. An active round or playoff using that metadata SHALL derive an immutable effective strategic view from it and its selected setup, but SHALL NOT rewrite the generated course, its base route or option provenance, its canonical polygons, or its generator version. Any derived route station, literal landing centre, fallback point, or spatial extent consumed during play SHALL correspond to the same effective lateral transform as the authoritative terrain. Derived strategy SHALL not be persisted as an independently mutable course copy.

#### Scenario: Retained course regenerates unchanged

- **WHEN** a V5, V7, V8, or V9 course is regenerated from the same pinned seed, classification and generator version before and after the strategic-coordinate correction
- **THEN** its base architecture plan and canonical geometry SHALL be identical.

#### Scenario: Dogleg option is mapped as a literal point

- **WHEN** a non-neutral setup derives a landing option from a route with a turn
- **THEN** its effective literal centre SHALL equal the setup transform of the base option's literal centre
- **AND THEN** any effective route-order value used for candidate filtering SHALL be derived on the effective route rather than reused from the base route's arc length.

#### Scenario: Sporting consequences remain authoritative

- **WHEN** a golfer aims at a valid effective strategic point but execution reaches bunker, water, rough or out of bounds
- **THEN** canonical contact and existing hazard, relief, lie and stroke rules SHALL determine the outcome without a strategy-specific safety exception.

### Requirement: Generator 10 is the default for new worlds and preserves historical provenance

Generator 10 SHALL be a separate deterministic course-generator version and the ordinary default for newly created careers, without a player-facing generator selector, development opt-in, GraphQL flag or event-prestige override. Generator 8 SHALL retain its principles-driven routing, and Generator 9 SHALL retain its coastal Links architecture, as exact supported historical implementations. Retained V1–V5 and V7–V9 paths SHALL continue to reproduce their established geometry, semantic plans, venue identities and seed-derived outputs; V6 SHALL remain unsupported. A restored world SHALL select its persisted generator version rather than the current default. Generator 10 SHALL NOT change permanent architecture in an existing career.

#### Scenario: New career uses Generator 10

- **WHEN** a career is created through the ordinary world-creation path
- **THEN** its course pool and newly generated permanent hosts SHALL use Generator 10 and record that version as provenance.

#### Scenario: Pinned Generator 9 world is restored

- **WHEN** a Generator 9 world is restored after Generator 10 becomes current
- **THEN** its ordinary, permanent and rotating courses SHALL regenerate with exact Generator 9 geometry, plans and identity rather than Generator 10 architecture.

#### Scenario: Unsupported generator remains unsupported

- **WHEN** an unsupported version, including reserved V6, is requested
- **THEN** generation or restoration SHALL fail explicitly rather than substitute another version.

### Requirement: Generator 10 evaluates bounded compiled architectural candidates

Generator 10 SHALL reuse bounded deterministic route, fairway, green, environment and hazard generation to produce canonical permanent terrain. It SHALL compare a bounded set of fully compiled finalists using measured fairway span, green area and surrounds, route movement, ordinary landing centres, nearby trouble, and representative shared-planner option availability. An invalid primary centre or pin SHALL reject a finalist; a nonordinary optional centre SHALL be locally corrected or omitted, and the unchanged shared planner SHALL decide whether an optional choice is actually publishable for a golfer. Candidate retries SHALL be bounded and deterministic; if no finalist produces valid terrain, generation SHALL fail explicitly rather than silently mislabel a retained generator's output. No future shot random outcome SHALL influence generation. Candidate scores or intent labels SHALL NOT be treated as proof that positional or recovery consequences recur across complete courses.

#### Scenario: Risk/reward intent survives compilation

- **WHEN** a V10 hole offers safe and aggressive landing intent
- **THEN** the shared planner SHALL publish only options that meet its existing reachability, ordinary-surface and material-distinction criteria for the active golfer
- **AND THEN** human and simulated golfers SHALL evaluate published positions against the same authoritative canonical geometry.

#### Scenario: Unsupported advertised choice is rejected

- **WHEN** candidate compilation places an optional named landing centre on nonordinary terrain or the shared planner finds it unreachable or insufficiently distinct
- **THEN** generation SHALL correct or omit the nonordinary optional centre and the planner SHALL omit the unsupported choice without fabricating a viable alternative.

#### Scenario: Generation is reproducible and bounded

- **WHEN** the same V10 seed, family and stable venue intent are generated repeatedly
- **THEN** the selected course, candidate ordering, geometry and strategic semantics SHALL be equal, with a finite candidate budget and reproducible failure behavior.

### Requirement: Generator 10 measures permanent playing proportions in canonical terrain

Generator 10 SHALL vary actual fairway spans along generated routes and actual green polygon area and axes through V10-only parameters and compiled candidate selection. Local demanding and generous widths, and compact through large greens, MAY occur; neither a fixed width/area nor event-wide lateral compression SHALL define a permanent course. The generator SHALL retain believable individual and total course yardage and SHALL NOT lengthen holes solely to defeat a particular golfer's drive. A green SHALL retain a valid authoritative pinable inset and deterministic pin placement for supported rounds and setups. V10 public width/depth metadata SHALL describe measured compiled geometry, while retained generator metadata and pin draws remain unchanged. Measurements and validation SHALL use compiled canonical polygons, not solely coarse nominal fields. No universal approach-side or missed-green recovery advantage is implied.

#### Scenario: Measured landing area has intentional alternatives

- **WHEN** a V10 long hole has conservative and aggressive landing intent
- **THEN** actual fairway spans and canonical surrounding surfaces SHALL be available to the shared planner for evaluating each distinct landing area without making the entire hole uniformly narrow.

#### Scenario: Compact green remains playable

- **WHEN** V10 selects a compact green polygon
- **THEN** the authoritative green SHALL permit the supported deterministic four-round pins with required clearance and remain playable under existing shot and settlement rules.

#### Scenario: Length remains plausible

- **WHEN** a V10 course is inspected against its par-relative plan
- **THEN** its holes and total yardage SHALL remain within the approved believable length policy without requiring inflated length to offset elite driving.

