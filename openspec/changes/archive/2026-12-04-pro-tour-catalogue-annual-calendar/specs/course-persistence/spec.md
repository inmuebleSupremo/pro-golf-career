## ADDED Requirements

### Requirement: Pro Host Venue Provenance

A new standard Pro schedule SHALL identify its selected venue by a stable event-scoped venue ID and pinned registry version. The venue's generated course SHALL be reproducible from world seed, venue key, classification and pinned course-generator version, without storing duplicate course geometry. Fixed hosts SHALL retain their same identity and layout across seasons; rotating hosts SHALL follow their pinned deterministic sequence. Existing shared-pool course indices, historical generator pins and legacy course classifications SHALL remain valid.

#### Scenario: Restored Pro venue is exact

- **WHEN** a new standard career is restored with a scheduled or archived Pro venue
- **THEN** the venue identity, region, classification and generated course layout SHALL match its original world

#### Scenario: Old course pool keeps its meaning

- **WHEN** a supported older career with a shared-pool Pro venue is restored
- **THEN** its historical course index, pool policy, generator version and Mountain/Coastal compatibility SHALL retain their prior meaning
