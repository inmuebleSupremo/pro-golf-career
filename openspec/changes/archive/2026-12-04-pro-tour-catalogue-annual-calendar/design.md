## Context

The current standard cadence creates 20 events on each tour. Pro names, locations, and scenes come from positional arrays; Pro occurrences have no catalogue ID. Regular/signature Pro hosts rotate through the shared pool by occurrence ID, while majors and the finale use seed-fixed shared-pool indices. Development already separates 20 permanent event IDs from 54 lightweight venue recipes, selects rotating hosts by seeded three-season cycles, and lazily materializes courses. `WorldCalendar` currently advances dates by seven days for every turn; the Schedule UI instead invents a 2025 April–October calendar. Existing snapshots pin course-generator and pool-policy versions and retain scheduled occurrences and archived results.

## Goals and boundaries

Implement the owner's exact catalogue and calendar for newly created standard worlds, with one season per calendar year and exactly 30 playable turns. Preserve all 20 Development identities and attributes except the three approved late week moves. Keep formats, fields, cuts, major qualification, tour membership, standings, rewards, and progression triggers. Existing and non-standard worlds continue under their pinned behavior. Do not expand course architecture or add off-season gameplay turns.

## Decisions

### 1. Permanent event and venue keys

Create an immutable `ProTourCatalogue` parallel to `DevelopmentTourCatalogue`, with explicit unique `pro-*` slug IDs, name, approved geography, classification, prestige, week, and host policy. The ID is independent of name, week, occurrence ID, and venue. The approved rows below are authoritative; venue names and architectural choices remain generated. For `WOODLAND`, persist that classification and resolve canonical family `PARKLAND` under the new-world pool policy.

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

Use a separate Pro venue registry with **56 recipes**: one each for the two fixed events and three each for the other 18. Each recipe has an immutable venue ID namespaced under its event, approved local region/country, and the event's classification. For broad major geographies, select three plausible subregions within the approved geography without changing the displayed tournament location. Derive recipe course identity and seed from world seed plus stable venue key and the pinned generator version. Use the existing seeded three-season rotation policy; fixed policies always select their one recipe. The two fixed Georgia venues have distinct keys and seed coordinates and must resolve to distinct course identities/layouts. Resolve any accidental generated display-name collision deterministically in the venue identity layer, without changing generator geometry.

Keep the 12-course shared pool and its policy for legacy worlds and non-catalogue uses. Materialize selected Pro venue courses lazily and cache them, as Development does; do not generate all 56 full courses at world bootstrap. A schedule occurrence stores `catalogueId` and explicit selected `venueId` plus its existing course reference. A versioned registry resolver validates that all three agree. The event's authored classification is the generated course classification and weather input; the API scene is derived from the same classification and policy, while raw `canonicalBiome` remains available. The existing weather model also uses playable season phase; it does not model local region climate. This change guarantees environmental/classification consistency and seasonal placement, without claiming city-level meteorological fidelity. No Mountain, Coastal, or Tropical case is deleted from legacy resolution.

### 2. Shared standard placements

Use an explicit 30-row placement template for new standard worlds. Development entries resolve by existing IDs; only Coachella, Sonoran, and Rio Grande change weeks. Pin this as **Development catalogue version 3**: retain the exact version-2 event identities, geography, classifications, prestige, host policies, venue recipes and classification-aware host naming, and change only those three week values. Preserve version-1 and version-2 week mappings and naming for existing careers. Pro entries resolve by the new IDs. `—` means no event on that tour. The Pro sequence has at most two consecutive events in the same canonical family, treating WOODLAND as PARKLAND.

| Week | 2026 Thursday | Development Tour | Pro Tour |
|---:|---|---|---|
| 1 | Jan 15 | Carolina Gateway Open | Baja Peninsula Open |
| 2 | Feb 12 | Sandhills Classic | Lone Star Invitational |
| 3 | Feb 26 | Lowcountry Coastal Open | — |
| 4 | Mar 5 | Piedmont Challenge | Sunshine State Showdown |
| 5 | Mar 19 | Southeastern Invitational | Palmetto Classic |
| 6 | Apr 2 | — | — |
| 7 | Apr 9 | — | The Grandmaster Invitational |
| 8 | Apr 23 | Ohio Valley Open | Queen City Championship |
| 9 | May 7 | Lake Michigan Dunes Classic | Great Lakes Classic |
| 10 | May 14 | Pine Barrens Open | Prairie State Open |
| 11 | May 21 | — | Canadian National Open |
| 12 | May 28 | Hudson Valley Open | New England Invitational |
| 13 | Jun 4 | Westchester Championship | — |
| 14 | Jun 11 | — | The National Open |
| 15 | Jun 18 | Ardennes Woodland Open | Irish Links Open |
| 16 | Jun 25 | — | Berkshire Classic |
| 17 | Jul 2 | Surrey Heath Invitational | Links of Britain Championship |
| 18 | Jul 9 | Northumbria Links Classic | — |
| 19 | Jul 16 | Irish Midlands Open | — |
| 20 | Jul 23 | Fife Coast Championship | — |
| 21 | Jul 30 | — | The Seaside Open |
| 22 | Aug 13 | — | Low Countries Invitational |
| 23 | Aug 20 | Pacific Coast Classic | — |
| 24 | Aug 27 | — | The Continental Championship |
| 25 | Sep 17 | — | — |
| 26 | Oct 1 | Coachella Valley Classic | — |
| 27 | Oct 8 | Sonoran Invitational | Desert Mountain Challenge |
| 28 | Oct 15 | Rio Grande Valley Open | Blue Ridge Mountain Open |
| 29 | Oct 22 | Development Tour Championship | — |
| 30 | Oct 29 | — | Pro Tour Championship |

The existing major field selection, one-event-per-golfer-per-week rule, ranking/standings awards, and season-end tour movement remain attached to event resolution. Major weeks are 7, 14, 21, 24; dedicated Pro preparation weeks are 6, 13, 20, 23. No Development event overlaps a major. Week 17 remains the dual-signature spotlight. Development and Pro finales are weeks 29 and 30.

### 3. Annual date mapping and simulation time

Pin an `ANNUAL_2026` calendar policy for new standard worlds; missing policy means `LEGACY_CONSECUTIVE_WEEKS`. For season `s`, use calendar year `2026 + s - 1`. Each approved 2026 month/day is a nominal anchor. The playable commencement date is the **nearest Thursday** to that anchor in the target year (distance at most three days); this preserves the exact approved dates in 2026, keeps every event Thursday–Sunday, and keeps subsequent seasons near the same time of year. Resolve in the target year only and assert dates are strictly increasing. This rule handles leap years without adding a week or moving late events through seasons. `dateFor(season, week)` is the single authority for scheduled dates and date-bearing history. Season transition occurs after Week 30; the next playable turn is the next year's Week 1, with no intermediate simulation turns.

Playable time remains `(season, week)`: one preparation/training opportunity, one automatic AI preparation pass, one recovery tick, and one possible event resolution per turn under existing rules; season costs, offers, aging, progression, rankings snapshot, and tour review fire once at the same season boundary. No skipped-calendar-period catch-up loops, additional recovery, training, income, or fees. Elapsed dates legitimately timestamp tournaments, transactions and career history. **Ranking uses a separate legacy-equivalent effective date**: `2026-01-01 + 7 * ((season - 1) * weeksPerSeason + week - 1)` days for new annual worlds. Pass that effective date consistently to ranking awards, field-strength and major-field lookups, pre-event/upset positions, current ranking, goals/achievements and season-end ranking snapshots. For legacy worlds it equals their existing calendar date. This keeps the unchanged day-based decay formula, window, award/qualification criteria and interval per playable turn; no abstracted off-season time accelerates decay. Ranking award and snapshot `date`/`asOf` fields are internal ranking-clock provenance, while tournament and career dates use the annual calendar. Weather retains the existing playable-week season phase, now aligned with annual dates.

Expose the authoritative ISO commencement date and event catalogue/venue IDs on schedule and current-event API projections. The Schedule UI consumes backend dates and the actual season year instead of the hardcoded 2025 April–October calculation; its Thursday–Sunday span, desktop month-grid fitting, mobile agenda, entry states, and controls remain intact. Historical worlds receive dates from their pinned legacy policy. Date strings are calendar dates, avoiding browser timezone shifts.

### 4. Compatibility and persistence

Pin `proCatalogueVersion` (nullable legacy), `calendarPolicy`, and a Pro venue-registry version in `WorldSnapshot`; retain `developmentCatalogueVersion`, course-generator version, and pool policy separately. New standard worlds opt into Pro catalogue version 1, Development catalogue version 3, Pro venue-registry version 1 and the annual calendar policy together. Old snapshots without the new fields restore the legacy positional Pro naming, shared-pool host rules, consecutive-week dates, and their existing Development catalogue version and week map. Non-standard configurations keep proportional scheduling and legacy date semantics unless explicitly designed later.

Persist selected Pro event and venue IDs on each new schedule occurrence and archived schedule. Do not infer identity from a name, week, or `tournamentId`. Resolve historical catalogue versions through retained definitions; unsupported versions fail explicitly rather than silently reinterpret. Keep completed `TournamentResult` names, `CareerEventRecord` names/locations, achievements, statistics, and dated history as stored. For old current/archived schedules, continue legacy positional resolution against their own schedule rather than remapping into the new catalogue. Preserve generator/pool provenance and course indices; no mass conversion of saves or courses.

The app's current save envelope is V5 and ignores unknown JSON properties. Bump the write format for new provenance so older binaries reject new saves rather than silently discarding identity/calendar fields; keep supported V2–V5 reads. New saves of old careers retain their pinned legacy policy. Check the existing review-checkpoint restore path as well as clean-boundary saves.

## Risks and verification focus

- **Rankings:** every World-to-Ranking call must use the ranking-effective clock. A missed call would accelerate decay or alter major qualification; focused multi-season equivalence tests must cover all consumers. The approved week moves can change results naturally, but the decay formula and per-turn timing remain unchanged.
- **Legacy naming:** current `nameFor` uses current-schedule ordinals; archive/history reads must use the archived schedule or stored result strings. Guard against historical relabeling.
- **Venue validity:** broad major geographies need explicit eligible subregions, and the registry must reject classification/geography drift and accidental fixed-host collision.
- **Weather granularity:** classification and season phase provide the existing coarse climate context; specific regional temperature/rain patterns are outside this bounded change unless owner review finds them necessary.
- **Presentation:** the Schedule's current nominal calendar and authored Pro scene can disagree with engine truth. Keep the API date and classification authoritative, and preserve legacy scene fallbacks.
- **Runtime work:** lazy venue materialization prevents a 56-course eager build, but measure selected-course cache and save/restore behavior in focused checks.

No additional product decision blocks this proposal. Venue display names and exact architecture remain generated; owner acceptance should review representative new-world dates, geography, scene/course coherence, ranking-time equivalence and legacy-career preservation.
