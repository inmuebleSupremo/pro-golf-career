## ADDED Requirements

### Requirement: Career Records Permanent Tournament Identity

Career Records event history SHALL expose the nullable permanent catalogue ID already retained by its underlying grouped ledger records. Legacy and non-standard records without that identity SHALL expose null; the API SHALL NOT infer a permanent ID from a historical display name, occurrence or host venue.

#### Scenario: Catalogue history

- **WHEN** a Career Records event group is keyed by a permanent catalogue ID
- **THEN** its event-history projection SHALL expose that same ID

#### Scenario: Legacy history

- **WHEN** a historical event group has no recorded catalogue ID
- **THEN** its event-history projection SHALL expose null and preserve the original display history
