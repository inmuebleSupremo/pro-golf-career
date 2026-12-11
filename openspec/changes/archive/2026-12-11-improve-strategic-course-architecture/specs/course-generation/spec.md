## REMOVED Requirements

### Requirement: Generator 9 is the default for new worlds and preserves historical provenance

**Reason**: Generator 10 becomes the default for newly created worlds. Generator 9 remains a supported, exact historical implementation and is not removed.

**Migration**: No existing world or save is migrated. The recorded generator pin continues to select Generator 9 for its existing courses and historical venues; only ordinary new-world creation selects Generator 10.

## ADDED Requirements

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
