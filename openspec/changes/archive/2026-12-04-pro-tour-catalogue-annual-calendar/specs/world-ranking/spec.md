## MODIFIED Requirements

### Requirement: Rolling Decay

Ranking points SHALL decay over the existing approximately two-year rolling window and by the existing formula, measured between an award's ranking-effective date and a ranking as-of effective date. A golfer's ranking value SHALL remain the sum of their decayed points; older equivalent awards SHALL contribute less than recent awards. In an annual-policy World, ranking-effective dates SHALL be separated by seven days per playable simulation turn, independently of abstracted elapsed calendar gaps; public tournament and career dates SHALL remain the actual annual dates. In a legacy World, the ranking-effective date SHALL equal the historical tournament calendar date. Points older than the existing window in ranking-effective time SHALL contribute nothing. Ranking award weights, field-strength calculation, major qualification and ordering criteria SHALL remain unchanged.

#### Scenario: Older results contribute less

- **WHEN** a golfer's ranking value is computed as of a later ranking-effective date
- **THEN** points from older equivalent tournaments SHALL contribute less than points from recent tournaments

#### Scenario: Expired points drop out

- **WHEN** a tournament's points are older than the rolling window relative to the ranking-effective as-of date
- **THEN** they SHALL contribute nothing to the ranking value

#### Scenario: Playable-turn interval governs decay

- **WHEN** an annual-policy World progresses through adjacent playable turns separated by an abstracted calendar gap
- **THEN** ranking awards SHALL age by seven effective days, without extra decay for skipped dates

#### Scenario: Legacy ranking remains identical

- **WHEN** a supported existing World continues from a saved state
- **THEN** its ranking ledger and as-of dates SHALL retain the previous date and decay semantics
