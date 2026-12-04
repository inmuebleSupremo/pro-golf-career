# world-schedule Specification

## Purpose
TBD - created by archiving change add-world-loop. Update Purpose after archive.
## Requirements
### Requirement: Season Schedule Generation

At the start of every season the World SHALL deterministically generate a competitive calendar: a schedule of tournaments, each allocated to exactly one tour, one course, one week, and **one event prestige (Regular, Signature, Tour Championship, or Major)**. The schedule SHALL include regular tour events, spotlighted **signature** events elevated within a tour, a per-tour season-finale **Tour Championship**, and a configurable number of cross-tour **majors**. At the standard season scale the placement of these events SHALL follow a structured, tier-specific cadence (see *Structured Season Cadence*); at smaller scales it SHALL fall back to a simple proportional placement (see *Small-Season Schedule Degradation*). The schedule SHALL be generated from the world seed so it is reproducible.

#### Scenario: A season has a generated schedule

- **WHEN** a season begins
- **THEN** the World SHALL produce a schedule of tournaments, each with a tour, a course, a week, and an event prestige

#### Scenario: The calendar includes signature events, a championship, and majors

- **WHEN** a season's schedule is generated at the standard scale
- **THEN** it SHALL contain regular tour events, spotlighted signature events, one Tour Championship per tour, and the configured number of majors

#### Scenario: A major draws a cross-tour field

- **WHEN** a major on the schedule is contested
- **THEN** its field SHALL be drawn from the strongest active golfers across all tiers, deterministically, rather than from a single tour's members

#### Scenario: Schedule is reproducible

- **WHEN** two Worlds with the same seed generate the same season's schedule
- **THEN** the two schedules SHALL be identical, including each event's week and prestige

### Requirement: Fixed and Archived Schedule

A season's schedule SHALL be fixed for the duration of that season and SHALL be archived when the season completes, remaining retrievable as history.

#### Scenario: Schedule does not change mid-season

- **WHEN** a season is in progress
- **THEN** its schedule SHALL not change

#### Scenario: Completed schedules are archived

- **WHEN** a season completes
- **THEN** its schedule and results SHALL be archived and remain accessible

### Requirement: Every Scheduled Tournament Belongs to a Tour and Course

Each scheduled tournament SHALL reference exactly one tour (determining its tier and eligible field) and exactly one course (its venue).

#### Scenario: Allocation is complete

- **WHEN** a scheduled tournament is inspected
- **THEN** it SHALL have exactly one tour and exactly one course

### Requirement: Structured Season Cadence

New standard worlds SHALL schedule exactly 20 Pro events (12 Regular, three Signature, four Major and one Tour Championship) and 20 Development events over exactly 30 playable weeks using the owner-approved placements below. Pro majors SHALL be in weeks 7, 14, 21 and 24. Pro weeks 6, 13, 20 and 23 SHALL have no Pro event before those majors. Development SHALL have no event in a major week. Week 17 SHALL have a Signature on both tours, and the Development and Pro finales SHALL occupy weeks 29 and 30 respectively. Each Pro occurrence SHALL resolve a permanent event ID independent of its seasonal tournament ID and selected venue. A run of Pro events SHALL contain no more than two consecutive events in the same canonical course family, with WOODLAND counted as PARKLAND.

The designed tier-specific cadence SHALL retain fixed, well-spaced major chapter weeks, signature spotlights distributed beyond the opening weeks, a shared mid-season signature week, and distinct Development signature weeks outside the majors. Event density SHALL remain moderate rather than placing an event for each tier every week. Supported existing standard worlds SHALL retain their pinned earlier cadence and week assignments.

| Week | Development event | Pro event |
|---:|---|---|
| 1 | Carolina Gateway Open | Baja Peninsula Open |
| 2 | Sandhills Classic | Lone Star Invitational |
| 3 | Lowcountry Coastal Open | — |
| 4 | Piedmont Challenge | Sunshine State Showdown |
| 5 | Southeastern Invitational | Palmetto Classic |
| 6 | — | — |
| 7 | — | The Grandmaster Invitational |
| 8 | Ohio Valley Open | Queen City Championship |
| 9 | Lake Michigan Dunes Classic | Great Lakes Classic |
| 10 | Pine Barrens Open | Prairie State Open |
| 11 | — | Canadian National Open |
| 12 | Hudson Valley Open | New England Invitational |
| 13 | Westchester Championship | — |
| 14 | — | The National Open |
| 15 | Ardennes Woodland Open | Irish Links Open |
| 16 | — | Berkshire Classic |
| 17 | Surrey Heath Invitational | Links of Britain Championship |
| 18 | Northumbria Links Classic | — |
| 19 | Irish Midlands Open | — |
| 20 | Fife Coast Championship | — |
| 21 | — | The Seaside Open |
| 22 | — | Low Countries Invitational |
| 23 | Pacific Coast Classic | — |
| 24 | — | The Continental Championship |
| 25 | — | — |
| 26 | Coachella Valley Classic | — |
| 27 | Sonoran Invitational | Desert Mountain Challenge |
| 28 | Rio Grande Valley Open | Blue Ridge Mountain Open |
| 29 | Development Tour Championship | — |
| 30 | — | Pro Tour Championship |

All Development event IDs, names, geography, classifications, prestige and host policies SHALL remain unchanged. A new Development catalogue schedule version SHALL move only Coachella Valley Classic, Sonoran Invitational and Rio Grande Valley Open from playable weeks 24/25/26 to 26/27/28, while preserving the previous version's week maps and venue-naming behavior for existing careers. Tournament format, field, cut, one-event-per-week participation, cross-tour major qualification, standings rewards and season-end progression rules SHALL remain unchanged.

#### Scenario: New standard schedule matches the approved template

- **WHEN** a new standard world generates a season
- **THEN** its two tours SHALL have exactly the placements and categories above, with 30 playable weeks, the stated major and preparation weeks, and stable Pro event IDs
- **AND THEN** its Pro course-family sequence SHALL never have three consecutive occurrences in the same canonical family

#### Scenario: Development catalogue is preserved

- **WHEN** a new standard season is generated
- **THEN** the only Development catalogue differences from the existing entries SHALL be the three specified playable weeks

#### Scenario: Earlier standard cadence remains pinned

- **WHEN** a supported existing standard world generates a later season
- **THEN** its historical major chapters, distributed signature spotlights, shared mid-season signature week and Development spotlight weeks SHALL follow its pinned cadence rather than the new template

### Requirement: Tour Championship Finale

Each tour's season SHALL end with a single Tour Championship — its season-finale event, one per tour. The Development tour SHALL hold its championship one week before the Elite tour's, so newly promoted players get a break week before their next season. A Tour Championship SHALL be a normal counted event whose rewards flow into the season standings that drive promotion and relegation.

#### Scenario: Each tour ends with a championship

- **WHEN** a standard-scale season is generated
- **THEN** each tour SHALL have exactly one Tour Championship event, placed at that tour's final scheduled week

#### Scenario: Development finishes before Elite

- **WHEN** a standard-scale season is generated
- **THEN** the Development Tour Championship SHALL be scheduled earlier than the Elite Tour Championship

### Requirement: Small-Season Schedule Degradation

When the configured season is too short to host the structured cadence, the World SHALL fall back to a simple proportional schedule that still satisfies the base schedule contract — each event allocated a tour, course, week, and prestige, with the configured signature and major counts — and remains seed-reproducible. This preserves valid schedules for small (e.g. test-scale) worlds.

#### Scenario: A short season still produces a valid schedule

- **WHEN** a season shorter than the structured-cadence minimum is generated
- **THEN** the World SHALL produce a valid, reproducible schedule via the proportional fallback, with each event carrying a tour, course, week, and prestige

### Requirement: Permanent Venues For Marquee Events

For new standard worlds, the Grandmaster Invitational and Pro Tour Championship SHALL each retain a distinct fixed host course throughout a career. The National Open, Seaside Open and Continental Championship SHALL rotate among geographically and environmentally eligible hosts. Development Tour fixed and rotating policies SHALL remain as already established. Existing worlds without the new Pro catalogue provenance SHALL retain their historical seed-fixed major and championship host policy: the same named marquee event SHALL return to the same course across seasons. Regular and signature events MAY continue to rotate. All selections SHALL be deterministic from pinned world seed and venue provenance.

#### Scenario: Two fixed Pro hosts are distinct and durable

- **WHEN** a new standard world generates multiple seasons
- **THEN** the Grandmaster and Pro Tour Championship SHALL each return to their own stable venue identity and generated course, distinct from one another

#### Scenario: Rotating majors use appropriate venues

- **WHEN** a new standard world generates successive National, Seaside or Continental majors
- **THEN** the same permanent tournament ID SHALL select rotating eligible venue IDs within its approved geography and classification

#### Scenario: Historical marquee policy is retained

- **WHEN** a world lacking Pro catalogue provenance is restored and advances
- **THEN** its prior permanent marquee venue assignment SHALL continue without reinterpretation

### Requirement: Permanent Pro Catalogue And Coherent Hosts

The new standard Pro catalogue SHALL contain exactly the 20 permanent IDs and approved event metadata below, with six PARKLAND, three WOODLAND, four LINKS, five HEATHLAND and two DESERT classifications. Each occurrence SHALL persist its event ID and selected host-venue ID. Every host SHALL have a stable identity, a region/country within its event's approved geography, and the event's classification. The selected generated course, weather classification, canonical family and player-facing scene SHALL resolve consistently from that classification and the world's pinned policy. Venue names and architecture MAY vary deterministically with world seed. No historical Mountain, Coastal or Tropical interpretation SHALL be removed.

| Week | Permanent ID | Tournament | Approved geography | Classification | Prestige | Host |
|---:|---|---|---|---|---|---|
| 1 | `pro-baja-peninsula` | Baja Peninsula Open | Los Cabos, Baja California Sur, Mexico | DESERT | REGULAR | ROTATING |
| 2 | `pro-lone-star` | Lone Star Invitational | Texas, USA | PARKLAND | REGULAR | ROTATING |
| 4 | `pro-sunshine-state` | Sunshine State Showdown | Florida, USA | PARKLAND | SIGNATURE | ROTATING |
| 5 | `pro-palmetto` | Palmetto Classic | Aiken, South Carolina, USA | HEATHLAND | REGULAR | ROTATING |
| 7 | `pro-grandmaster` | The Grandmaster Invitational | Georgia, USA | PARKLAND | MAJOR | FIXED |
| 8 | `pro-queen-city` | Queen City Championship | Charlotte, North Carolina, USA | WOODLAND | REGULAR | ROTATING |
| 9 | `pro-great-lakes` | Great Lakes Classic | Michigan, USA | HEATHLAND | REGULAR | ROTATING |
| 10 | `pro-prairie-state` | Prairie State Open | Illinois, USA | PARKLAND | REGULAR | ROTATING |
| 11 | `pro-canadian-national` | Canadian National Open | Ontario, Canada | WOODLAND | REGULAR | ROTATING |
| 12 | `pro-new-england` | New England Invitational | Cape Cod, Massachusetts, USA | LINKS | REGULAR | ROTATING |
| 14 | `pro-national-open` | The National Open | USA | PARKLAND | MAJOR | ROTATING |
| 15 | `pro-irish-links` | Irish Links Open | Western coastal Ireland | LINKS | REGULAR | ROTATING |
| 16 | `pro-berkshire` | Berkshire Classic | Berkshire, England | HEATHLAND | REGULAR | ROTATING |
| 17 | `pro-links-of-britain` | Links of Britain Championship | Western Scotland / Ayrshire | LINKS | SIGNATURE | ROTATING |
| 21 | `pro-seaside-open` | The Seaside Open | Great Britain and Ireland | LINKS | MAJOR | ROTATING |
| 22 | `pro-low-countries` | Low Countries Invitational | Netherlands | HEATHLAND | SIGNATURE | ROTATING |
| 24 | `pro-continental` | The Continental Championship | Continental Europe | HEATHLAND | MAJOR | ROTATING |
| 27 | `pro-desert-mountain` | Desert Mountain Challenge | Southern Utah, USA | DESERT | REGULAR | ROTATING |
| 28 | `pro-blue-ridge` | Blue Ridge Mountain Open | Western North Carolina, USA | WOODLAND | REGULAR | ROTATING |
| 30 | `pro-tour-championship` | Pro Tour Championship | Georgia, USA | PARKLAND | TOUR_CHAMPIONSHIP | FIXED |

The Pro venue registry SHALL contain 56 lightweight recipes: one for each of the two fixed hosts and three for each of the 18 rotating events. Rotating selection SHALL follow a deterministic, seed-offset three-season cycle among eligible regions; selected courses SHALL be generated lazily under the pinned course-generator version. The two fixed Georgia hosts SHALL have distinct venue identities and layouts while each remains consistent within a career.

#### Scenario: Identity survives a change of season and venue

- **WHEN** a rotating event returns in another season with a different host
- **THEN** its permanent catalogue ID and approved event metadata SHALL remain the same while its occurrence and venue IDs differ

#### Scenario: Host and presentation agree

- **WHEN** any new catalogue Pro event is scheduled or played
- **THEN** its selected host's region and classification SHALL be eligible for that event, and its course, weather and presentation family SHALL agree with the persisted classification and policy

#### Scenario: Existing legacy scene remains available

- **WHEN** a historical world with a Mountain, Coastal or Tropical presentation is loaded
- **THEN** its established scene and course provenance SHALL remain resolvable

