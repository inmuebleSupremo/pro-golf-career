## MODIFIED Requirements

### Requirement: Saved Games Query

The API SHALL list the stored saved games as DTOs, newest first, each carrying the save's metadata. It SHALL expose optional saved golfer name, current tour tier, and career lineage ID alongside the existing fields; absent historical values SHALL remain null.

#### Scenario: Saves are listed

- **WHEN** a client queries the list of saves
- **THEN** the API SHALL return each stored save's metadata as a DTO, including available golfer identity, tour, and lineage fields
