## ADDED Requirements

### Requirement: Saved Career Display Metadata

Newly written saves SHALL capture the assigned golfer's actual saved name, current tour tier when available, and existing career lineage identifier as optional listing metadata. Supported older saves lacking those fields SHALL remain listable and loadable without being rewritten for presentation. Save listing SHALL NOT add per-save payload reads. Missing identity, tour, or lineage SHALL remain absent rather than being inferred from name, seed, or progress. Existing ownership, recovery, overwrite, and conflict protections SHALL remain in force.

#### Scenario: New player save

- **WHEN** a player career is saved
- **THEN** its listing metadata SHALL carry that golfer's saved name, current tour when available, season, week, timestamp, save ID, and existing lineage ID

#### Scenario: Historical save

- **WHEN** a supported save has no display metadata
- **THEN** it SHALL remain readable and listable with absent optional values, without a presentation-only rewrite or additional listing payload read

#### Scenario: Recovery provenance

- **WHEN** recovery and named saves belong to the same recorded lineage
- **THEN** they SHALL retain that lineage for presentation without changing autosave overwrite or conflict rules
