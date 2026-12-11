## ADDED Requirements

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
