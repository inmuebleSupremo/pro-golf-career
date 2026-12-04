## MODIFIED Requirements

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

## ADDED Requirements

### Requirement: Permanent Pro Catalogue And Coherent Hosts

The new standard Pro catalogue SHALL contain exactly the 20 approved permanent IDs and event metadata in the change design, with six PARKLAND, three WOODLAND, four LINKS, five HEATHLAND and two DESERT classifications. Each occurrence SHALL persist its event ID and selected host-venue ID. Every host SHALL have a stable identity, a region/country within its event's approved geography, and the event's classification. The selected generated course, weather classification, canonical family and player-facing scene SHALL resolve consistently from that classification and the world's pinned policy. Venue names and architecture MAY vary deterministically with world seed. No historical Mountain, Coastal or Tropical interpretation SHALL be removed.

#### Scenario: Identity survives a change of season and venue

- **WHEN** a rotating event returns in another season with a different host
- **THEN** its permanent catalogue ID and approved event metadata SHALL remain the same while its occurrence and venue IDs differ

#### Scenario: Host and presentation agree

- **WHEN** any new catalogue Pro event is scheduled or played
- **THEN** its selected host's region and classification SHALL be eligible for that event, and its course, weather and presentation family SHALL agree with the persisted classification and policy

#### Scenario: Existing legacy scene remains available

- **WHEN** a historical world with a Mountain, Coastal or Tropical presentation is loaded
- **THEN** its established scene and course provenance SHALL remain resolvable
