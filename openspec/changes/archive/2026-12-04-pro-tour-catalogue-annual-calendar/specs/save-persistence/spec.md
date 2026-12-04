## MODIFIED Requirements

### Requirement: Versioned, Corruption-Detecting Save Format

Each save SHALL record a format version and a checksum of its payload. The application SHALL write new saves with a format version that protects Pro catalogue, selected venue and annual calendar provenance against older binaries silently dropping those fields. It SHALL continue to read supported older V2–V5 envelopes and preserve their historical policy defaults. Existing checksum validation, owner isolation, conditional writes and atomic replacement SHALL remain in effect. On load, an unsupported format SHALL fail with a version-mismatch error and a payload that does not match its checksum SHALL fail with a distinct corruption error; neither SHALL silently load a broken world.

#### Scenario: A corrupt save is rejected

- **WHEN** a saved file's payload is altered after it was written and the save is loaded
- **THEN** the load SHALL fail with a corruption error rather than returning a world

#### Scenario: An unsupported format version is rejected

- **WHEN** a save recorded with a format version the store does not support is loaded
- **THEN** the load SHALL fail with a version-mismatch error

#### Scenario: New provenance is not silently discarded

- **WHEN** a save containing the new Pro catalogue, venue and calendar provenance is opened by a binary without support for that format
- **THEN** it SHALL be rejected as an unsupported version instead of loading with missing policy fields

#### Scenario: Supported legacy save remains loadable

- **WHEN** a supported V2–V5 save is loaded and saved with the current binary
- **THEN** its historical catalogue, calendar, course, schedule, result and review-checkpoint meanings SHALL remain unchanged

## ADDED Requirements

### Requirement: Historical Pro Identity Preservation

Loading or saving a supported existing career SHALL NOT rewrite completed tournament result names, player career-record names and locations, achievement history, archived schedules, or dated transaction and career histories to match the new Pro catalogue. New Pro event and venue IDs SHALL apply only to worlds explicitly pinned to the new catalogue policy. A saved completed-round review SHALL retain the same event, host, date and policy provenance on restore.

#### Scenario: Legacy career continues without reinterpretation

- **WHEN** an existing career is loaded, progresses and saves again
- **THEN** its prior Pro naming, host-course and date policy SHALL continue, with historical results and records preserved

#### Scenario: Review checkpoint keeps event provenance

- **WHEN** a new-policy career is saved at an eligible completed-round review and restored
- **THEN** its pending event SHALL retain the same catalogue ID, venue, generated course, date, and round state
