## ADDED Requirements

### Requirement: Commercial decoration preserves sporting schedule
Tournament commercial data SHALL decorate existing scheduled occurrences without changing permanent sporting names/IDs, occurrence IDs, tour/season/week, venue identity/rotation, eligibility, classification, field selection, prizes/costs, course generation/preparation or sporting/equipment RNG. Fresh supported standard careers SHALL receive approved identities from their first schedule. Loaded current and archived schedules SHALL retain their frozen identity; only future generation uses the active validated assignment revision. Resource lookup SHALL introduce no sporting RNG draws, dynamic sponsorship market or participant obligations.

#### Scenario: Matched sporting worlds remain identical (C07)
- **WHEN** the same seed/configuration/actions are compared with commercial decoration disabled/enabled in an isolated fixture
- **THEN** sporting schedule fields, tournament definitions/names, venue/course/preparation outputs, fields/results, prizes/costs and sporting RNG outcomes SHALL match, with only commercial presentation metadata differing

#### Scenario: Season rollover retains the prior edition
- **WHEN** a completed schedule is archived and the next season is generated using a later assignment revision
- **THEN** its historical occurrence metadata SHALL remain unchanged and new commercial identity SHALL attach without renaming or reseeding recurring sporting events
