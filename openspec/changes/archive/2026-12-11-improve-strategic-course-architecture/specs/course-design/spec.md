## ADDED Requirements

### Requirement: Generator 10 separates venue, family, course and hole architectural intent

Generator 10 SHALL derive compact deterministic permanent venue preferences separately from environment classification, course composition, individual hole intent, tournament `CourseSetup` and actual weather. Ordinary generated venues SHALL have seed-derived preferences. Catalogue hosts MAY have explicitly approved stable venue-key preferences without changing accepted catalogue identity, geography, host rotation or calendar. Greater prestige MAY encourage distinctive architecture but SHALL NOT mandate uniformly narrow holes, small greens or higher scores. The existing `CourseDesignProfile` meanings and retained generator outputs SHALL remain unchanged.

#### Scenario: Same-family hosts have stable architectural preferences

- **WHEN** two Generator 10 catalogue venues share a course family but have different stable venue identities
- **THEN** each SHALL regenerate the same permanent preferences from its pinned provenance
- **AND THEN** their compiled architecture MAY differ without changing their family or tournament setup; this does not assert that sporting individuality has been established for every host.

#### Scenario: Event preparation does not redesign a venue

- **WHEN** a fixed or rotating Generator 10 venue hosts events with different prestige or preparation
- **THEN** its permanent course plan, routing, greens, hazards and playable boundary SHALL remain the same.

### Requirement: Generator 10 uses compact hole intent and soft local variety

Generator 10 SHALL retain the existing deterministic 18-hole `CoursePlan` and derive compact per-hole drive, position, approach, recovery and scoring intent from each brief, venue preference and isolated seed. Several intentions MAY influence the same candidate. Bounded candidate selection SHALL use a soft comparison with the preceding selected hole's fairway span and green area to discourage immediate repetition, without fixed challenge quotas or a prescribed sequence. It SHALL preserve believable par-relative and whole-course yardage without lengthening holes solely to offset a long-hitting golfer. Retained V2–V9 plan and brief behavior SHALL remain unchanged. Intent and local similarity are planning inputs, not evidence that complete-course complementary sporting consequences have been demonstrated.

#### Scenario: V10 selection considers local variety

- **WHEN** a complete V10 course is generated from a fixed seed
- **THEN** its bounded candidate selection SHALL consider the preceding hole's measured width and green area alongside the current hole's compiled geometry and option availability
- **AND THEN** it SHALL NOT require an exact quota of named challenge types or mandated scoring averages.

#### Scenario: A brief contains multiple intentions

- **WHEN** a V10 hole derives more than one intent from its existing brief and seed
- **THEN** those values MAY influence candidate architecture, while compiled canonical terrain rather than intent labels determines actual play.

### Requirement: Generator 10 course families have distinct generation tendencies

Generator 10 SHALL use family tendencies as bounded influences on generated route, width, approach and environment character, not as exclusive templates. Heathland SHALL have a distinct V10 generation path capable of producing different architecture from Woodland under the same seed. Existing environmental classification, natural exposure, accepted geography and retained generator paths SHALL remain unchanged; no tree-collision, forced-carry or physical-slope mechanic is implied. A distinct generation path does not by itself establish a distinct sporting experience.

#### Scenario: V10 Heathland differs from Woodland

- **WHEN** the same supported seed is generated as V10 Heathland and Woodland
- **THEN** their permanent architectural geometry and environment character SHALL differ reproducibly beyond course-name or classification relabelling.

#### Scenario: Earlier Heathland remains historical

- **WHEN** a saved career pinned to a retained generator regenerates Heathland
- **THEN** it SHALL keep that generator's established Woodland-derived geometry and historical environmental semantics.
