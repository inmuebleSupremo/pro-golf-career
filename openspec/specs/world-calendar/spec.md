# world-calendar Specification

## Purpose
TBD - created by archiving change add-world-loop. Update Purpose after archive.
## Requirements
### Requirement: Persistent World

The simulation SHALL contain one persistent World that is the highest-level gameplay domain. The World SHALL own the calendar, the seasons, and the professional population, and SHALL coordinate the other domains without performing their work.

#### Scenario: World owns top-level state

- **WHEN** a World is created from a master seed
- **THEN** it SHALL own a calendar, a current season, and a professional population, and expose them

#### Scenario: World coordinates, it does not replace

- **WHEN** the World progresses
- **THEN** it SHALL invoke the owning domains (tournaments, ranking, tours, careers) rather than reimplementing shot resolution, rankings math, or finances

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

### Requirement: Player-Independent Progression

The World SHALL progress regardless of the human player's participation. Scheduled events SHALL still occur, winners SHALL be determined, rankings SHALL update, and history SHALL be recorded whether or not the player participates. The World SHALL NOT pause solely because the player is absent.

#### Scenario: The world runs without the player

- **WHEN** the World advances with no player action
- **THEN** events SHALL still be resolved and their winners, rankings, and history SHALL still be produced

### Requirement: Identical Rules For All

Automatic (AI) event resolution SHALL use the same gameplay engine and rules as any player-controlled participation. No participant SHALL receive a hidden advantage based on control type.

#### Scenario: No control-type advantage in world progression

- **WHEN** the World resolves an event automatically
- **THEN** every competitor SHALL be resolved through the same shared engine with no control-type-specific rule

### Requirement: Historical Continuity

The World SHALL preserve historical information permanently across progression. Completed seasons, results, rankings history, and career records SHALL NOT be discarded while the world is active.

#### Scenario: History persists across seasons

- **WHEN** multiple seasons have been advanced
- **THEN** each completed season's results and records SHALL remain retrievable

### Requirement: Deterministic World

Given the same master seed, the World SHALL reproduce the same progression. The same seed and the same number of advances SHALL yield the same events, results, rankings, and movements.

#### Scenario: Same seed reproduces the world

- **WHEN** two Worlds are created from the same master seed and advanced the same number of weeks
- **THEN** their schedules, results, rankings, and tour movements SHALL be identical

### Requirement: Deterministic Annual Playable Dates

The annual date policy SHALL use calendar year `2026 + season - 1`. For each playable week, its nominal month/day SHALL be the corresponding 2026 commencement anchor below. Its actual commencement SHALL be the nearest Thursday to that month/day in the target year, within the same year; every 2026 date SHALL match these anchors exactly. Dates SHALL be strictly increasing within a season, leap years SHALL preserve the same 30 week slots, and all schedule and result date consumers SHALL use the same policy-resolved date. A calendar date SHALL be transferred as a date-only value, without client timezone conversion changing its day.

| Playable weeks | Approved 2026 commencement anchors, in week order |
|---|---|
| 1–10 | Jan 15, Feb 12, Feb 26, Mar 5, Mar 19, Apr 2, Apr 9, Apr 23, May 7, May 14 |
| 11–20 | May 21, May 28, Jun 4, Jun 11, Jun 18, Jun 25, Jul 2, Jul 9, Jul 16, Jul 23 |
| 21–30 | Jul 30, Aug 13, Aug 20, Aug 27, Sep 17, Oct 1, Oct 8, Oct 15, Oct 22, Oct 29 |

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

