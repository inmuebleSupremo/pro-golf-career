# course-persistence Specification

## Purpose
TBD - created by archiving change add-course-domain. Update Purpose after archive.
## Requirements
### Requirement: Courses Are Permanent Historical Assets

A Course generated during a career SHALL become a permanent historical asset. Historical tournament results SHALL always reference the exact Course used, and that Course SHALL remain reproducible from its seed, environment classification, and recorded generator version. For a V3 Course, deterministic regeneration SHALL reproduce its associated route, landing-zone, green-complex, and canonical geometry data under that recorded version. A generator version SHALL be retained or deliberately migrated under an explicitly approved compatibility policy for as long as supported saves/history can reference it.

#### Scenario: Historical V3 course regenerates its semantic identity

- **WHEN** a historical V3 Course is reconstructed from a saved career
- **THEN** it SHALL use its recorded V3 generator and reproduce the same spatial semantics and canonical geometry rather than the latest generator's interpretation

#### Scenario: Historical versions remain isolated

- **WHEN** a newer generator implementation changes
- **THEN** saved V1 and V2 course pools SHALL remain regenerated through their recorded historical implementations without fabricated V3 semantics

### Requirement: Course Revisions Do Not Invalidate History

Introducing a new generator version or new course-design profile behaviour SHALL NOT alter or invalidate Courses already recorded in history. New worlds MAY use the current version; existing worlds and legacy saves SHALL remain pinned to their historical version.

#### Scenario: New design generator does not rewrite an existing career

- **WHEN** a save created with an earlier course generator is loaded after a newer design-aware generator exists
- **THEN** the restored course pool and its historical venue geometry SHALL be regenerated through the earlier version

### Requirement: Persistence Carries No Tournament State

The persisted Course SHALL describe only the environment. It SHALL NOT carry tournament-specific data.

#### Scenario: Persisted course excludes competitive data

- **WHEN** a Course is persisted and later restored
- **THEN** it SHALL contain no leaderboards, prize money, rankings, competitors, or round scores

### Requirement: V4 course identity regenerates role-based hazard intent

A persisted V4 course/world SHALL regenerate its semantic hazard features and canonical hazard terrain deterministically from its established seed hierarchy, design inputs, and explicit V4 generator pin. Existing V1/V2/V3 persisted courses SHALL continue to regenerate through their historical pins without fabricated V4 feature metadata.

#### Scenario: Restored V4 course retains intentional hazards

- **WHEN** a V4 world is restored from its save provenance
- **THEN** its hazard features and canonical hazard polygons SHALL match the original generated world

### Requirement: Pin-Placement Policy Preserves Tournament History

Pin-placement policy provenance SHALL be retained independently of course-generator provenance wherever scheduled or archived tournament identity is persisted. A historical tournament's policy, course-generator version, and seed-derived course identity SHALL remain sufficient to reproduce its pin behaviour. Introducing V5 SHALL NOT reinterpret legacy V1–V4 policy events or alter their recorded results.

#### Scenario: Historical legacy event remains legacy

- **WHEN** an archived or completed tournament recorded with legacy pin policy is inspected or reproduced after V5 exists
- **THEN** it SHALL retain legacy pin behaviour and its course-generator provenance

### Requirement: Pro Host Venue Provenance

A new standard Pro schedule SHALL identify its selected venue by a stable event-scoped venue ID and pinned registry version. The venue's generated course SHALL be reproducible from world seed, venue key, classification and pinned course-generator version, without storing duplicate course geometry. Fixed hosts SHALL retain their same identity and layout across seasons; rotating hosts SHALL follow their pinned deterministic sequence. Existing shared-pool course indices, historical generator pins and legacy course classifications SHALL remain valid.

#### Scenario: Restored Pro venue is exact

- **WHEN** a new standard career is restored with a scheduled or archived Pro venue
- **THEN** the venue identity, region, classification and generated course layout SHALL match its original world

#### Scenario: Old course pool keeps its meaning

- **WHEN** a supported older career with a shared-pool Pro venue is restored
- **THEN** its historical course index, pool policy, generator version and Mountain/Coastal compatibility SHALL retain their prior meaning

### Requirement: Generator 10 permanent venue character is pinned and reproducible

A Generator 10 world's course pool and permanent or rotating host courses SHALL regenerate from its recorded generator version, world seed, existing pinned venue registry/course identity, environment classification and stable V10 architectural preference policy. Venue preference SHALL be permanent course-generation input, not a tournament-preparation or prestige modifier. The application SHALL continue to write V7 saves and read supported V2–V6 saves under the current save contract without persisting duplicate mutable course polygons or requiring bulk migration. Existing worlds SHALL retain their earlier generator outputs, venue identities, historical results and records. Saved between-round reviews SHALL retain their pinned course and Package B preparation provenance.

#### Scenario: New V10 rotating host is restored

- **WHEN** a V7 Generator 10 career with a rotating host is saved and restored
- **THEN** the selected host ID, family, permanent venue preference, 18-hole canonical geometry and semantic plans SHALL regenerate identically
- **AND THEN** its saved tournament preparation descriptor SHALL continue unchanged.

#### Scenario: Earlier career remains on its pinned course

- **WHEN** a supported V2–V7 save of a career pinned to an earlier generator is restored after V10 becomes current
- **THEN** its historical and future scheduled venues SHALL retain the established earlier-generator architecture and identities
- **AND THEN** completed results, standings and shot evidence SHALL not be recalculated.

#### Scenario: New creation and old restoration differ intentionally

- **WHEN** an ordinary new career and an earlier saved career use the same world seed
- **THEN** the new career MAY receive V10 architecture while the saved career continues with its explicit earlier generator pin, without changing save-envelope format or tournament setup policy.

