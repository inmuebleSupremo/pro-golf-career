## ADDED Requirements

### Requirement: Saved Career Display Metadata

Newly written saves SHALL capture the assigned golfer's actual saved name, current tour tier when available, and existing career lineage identifier as optional listing metadata. Supported older saves lacking those fields SHALL remain listable and loadable without being rewritten for presentation. Save listing SHALL NOT add per-save payload reads. A missing identity or tour SHALL be presented as unavailable, without inferring career identity from name, seed, or progress.

#### Scenario: New player save

- **WHEN** a player career is saved
- **THEN** its listing metadata SHALL carry that golfer's saved name, current tour, season, week, timestamp, save ID, and existing lineage ID

#### Scenario: Historical save

- **WHEN** a supported save has no display metadata
- **THEN** it SHALL remain readable and listable, and the UI SHALL identify absent details as unavailable

#### Scenario: Recovery provenance

- **WHEN** recovery and named saves belong to the same recorded lineage
- **THEN** they SHALL retain that lineage for presentation without changing autosave overwrite or conflict rules
