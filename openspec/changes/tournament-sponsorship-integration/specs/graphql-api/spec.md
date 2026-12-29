## ADDED Requirements

### Requirement: Additive occurrence-owned commercial projections
Owned schedule/calendar, current/pending event, round-review, completion, result and history queries SHALL expose the same captured commercial identity for a given occurrence alongside existing sporting names, catalogue/occurrence/venue IDs and sporting facts. Existing name/tournamentName inputs used for event matching, scene selection or sporting history SHALL retain their meaning. Historical DTOs SHALL resolve retained occurrence identity rather than the newest source. Queries SHALL be side-effect-free, schema-first and isolated from engine framework types, with existing BFF/ownership boundaries preserved. No personal-sponsor association fields, attendance commands or calendar obligations SHALL be added in C.

#### Scenario: One occurrence across all event reads (C04, C08)
- **WHEN** an occurrence moves from entry/calendar to pending play, review, completion and historical result
- **THEN** each projection SHALL agree on the frozen headline/roles/revision while existing sporting fields and action IDs remain unchanged
- **AND** repeated or other-owner queries SHALL not mutate commercial state or bypass ownership
