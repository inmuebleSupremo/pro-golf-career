## MODIFIED Requirements

### Requirement: Weekly Calendar Progression

The World SHALL advance through a shared calendar in discrete playable weekly turns. A season SHALL consist of a fixed number of weeks, and advancing its final week SHALL trigger the seasonal transition. Standard seasons SHALL retain exactly 30 playable turns. In new standard worlds these turns SHALL be distributed across one calendar year using the pinned annual date policy; intervening calendar periods and the off-season SHALL be abstracted and SHALL create no extra simulation turns. Advancing Week 30 SHALL perform the existing single season transition and enter Week 1 of the following calendar year. Worlds pinned to the historical calendar policy and non-standard configurations SHALL retain their previous consecutive-week date calculation, advancing the public date by exactly seven days per playable turn.

#### Scenario: A playable week advances

- **WHEN** a new standard world advances one turn
- **THEN** the playable week SHALL increment once and only that week's scheduled events and established once-per-week effects SHALL resolve
- **AND THEN** elapsed calendar days between mapped dates SHALL trigger no extra training, recovery, income, charges or events

#### Scenario: Annual season boundary

- **WHEN** Week 30 of a new standard season is advanced
- **THEN** the existing season-end review SHALL occur once and the next playable state SHALL be Week 1 in the next calendar year

#### Scenario: Historical clock is unchanged

- **WHEN** a supported existing or non-standard world is restored or advanced
- **THEN** its pinned legacy consecutive-week calendar SHALL remain in effect, moving the public date forward by exactly seven days for each playable turn and resolving that week's scheduled events

## ADDED Requirements

### Requirement: Deterministic Annual Playable Dates

The annual date policy SHALL use calendar year `2026 + season - 1`. For each playable week, its nominal month/day SHALL be the approved 2026 commencement date in the change design. Its actual commencement SHALL be the nearest Thursday to that month/day in the target year, within the same year; every 2026 date SHALL match the approved table exactly. Dates SHALL be strictly increasing within a season, leap years SHALL preserve the same 30 week slots, and all schedule and result date consumers SHALL use the same policy-resolved date. A calendar date SHALL be transferred as a date-only value, without client timezone conversion changing its day.

#### Scenario: Inaugural season matches approved dates

- **WHEN** the dates for Season 1 Weeks 1 through 30 are requested
- **THEN** they SHALL equal the 30 approved 2026 dates, from Thursday January 15 through Thursday October 29

#### Scenario: Later and leap-year seasons recur

- **WHEN** dates are generated for subsequent ordinary and leap years
- **THEN** each slot SHALL fall on its nearest Thursday to the approved month/day anchor, remain in the correct calendar year, and preserve strict week order without adding a playable slot

### Requirement: Ranking Effective Time Is Playable Time

For new annual-policy worlds, the World SHALL use a separate ranking-effective date that advances exactly seven days per playable turn, from the historical 2026 January 1 base, including across season transitions. Every World ranking award, as-of lookup and season-end ranking snapshot SHALL use that effective date, while the actual tournament, transaction and career dates use the policy-resolved annual date. Legacy worlds SHALL retain their existing identical calendar and ranking dates. This SHALL preserve the existing day-based ranking decay formula, award weights, window and qualification criteria without counting abstracted calendar gaps as additional ranking time.

#### Scenario: Off-season does not accelerate ranking decay

- **WHEN** a new annual world advances from Week 30 to the next season's Week 1
- **THEN** the public calendar SHALL move to the next annual January date while the ranking-effective date advances by seven days only

#### Scenario: Major qualification reads the same ranking clock

- **WHEN** a major field and its field strength are evaluated
- **THEN** their ranking lookups SHALL use the same effective date as the ranking awards and current ranking, with unchanged eligibility and ordering rules
