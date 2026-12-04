## 1. Catalogue and venue provenance

- [x] 1.1 Add the approved 20-event Pro catalogue with immutable, unique IDs, names, geography, classification, prestige, week, and host policy; pin and validate the maximum two consecutive canonical-family rule.
- [x] 1.2 Add 56 lightweight Pro venue recipes (two fixed, 54 rotating), stable venue IDs, geographically appropriate region/country metadata, deterministic seeded three-season selection, distinct fixed Georgia hosts, and lazy course construction using the pinned generator.
- [x] 1.3 Carry Pro `catalogueId` and selected `venueId` through scheduled and archived occurrences; resolve title, location, classification, host details, scene, weather and course provenance consistently.

## 2. Shared annual schedule and clock

- [x] 2.1 Replace new standard profile placements with the exact approved 30-row template. Pin Development catalogue version 3 for Coachella 24→26, Sonoran 25→27, and Rio Grande 26→28, retaining version-2 venue naming and every other Development attribute and week. Keep version-1/version-2 week maps for older careers.
- [x] 2.2 Add snapshot-pinned annual date mapping from the approved 2026 Thursday anchors to the nearest Thursday in each later year; retain the legacy consecutive-week mapping for old and non-standard worlds.
- [x] 2.3 Preserve exactly one gameplay turn and existing preparation, AI development, health recovery, finances, staff costs, aging, standings and season-end actions per playable week/season. Route all World ranking awards/lookups through a separate legacy-equivalent seven-day-per-turn effective clock; keep annual dates for tournament, transaction and career history.

## 3. API, presentation, and compatibility

- [x] 3.1 Expose authoritative ISO commencement dates and permanent event/host identity where relevant through the GraphQL seam; regenerate frontend operation types.
- [x] 3.2 Make Schedule use authoritative dates across seasons while preserving month-grid/agenda layout, Thu–Sun duration, actions, results, responsiveness and existing legacy-career behavior.
- [x] 3.3 Pin Pro catalogue, venue-registry and calendar policies in snapshots; preserve old positional naming, saved/archived schedules, host indices, generator/pool policies, Development versions and historical records. Bump the save write format while keeping supported older reads.
- [x] 3.4 Keep non-standard proportional worlds on their established schedule/date behavior; retain legacy Mountain, Coastal and Tropical resolution.

## 4. Focused verification and acceptance

- [x] 4.1 Assert exact Pro catalogue and both tours' 30-week placements, category counts, stable/unique IDs, family distribution and no more than two consecutive Pro events of one canonical family.
- [x] 4.2 Assert deterministic fixed and rotating venues across seeds/seasons, distinct fixed hosts, region/classification/scene consistency, lazy materialization, and save/restore provenance. Weather classification follows the unchanged course input in `World.buildEvent`.
- [x] 4.3 Assert 2026 dates, recurring annual placement, Thursday rule, leap years, strict date order, season transitions, and frontend display from backend dates.
- [x] 4.4 Assert no extra playable turns or training/recovery/financial/progression effects, plus equivalent ranking-effective intervals and unchanged decay/qualification formulas, major selection, cuts, fields, one-event-per-week participation, tour standings and finales. Focused gameplay regressions and source review cover unchanged turn-bound actions.
- [x] 4.5 Verify V2–V5 and new-save compatibility, historical names/results/achievements, old pending-review checkpoints, prior Development versions, legacy pool policies and non-standard fallback through focused persistence, world, architecture, API mapping and frontend checks plus owner legacy-career acceptance. Relevant implementation reports passed; the Spring GraphQL regression class did not complete and is explicitly dispositioned below. Do not count it as passed.
- [x] 4.6 Validate the OpenSpec change strictly. Owner approval for implementation, browser acceptance and final archive/canonical-spec closeout is complete. Archive with the accepted automated-test limitations retained.
- [x] 4.7 Record all 15 owner browser E2E acceptance scenarios (4 December 2026):
  - PASS — all 20 Development Tour events remain correct.
  - PASS — all 20 Pro Tour events match the approved catalogue.
  - PASS — shared calendar dates and event order.
  - PASS — major preparation weeks and standalone season finales.
  - PASS — representative Parkland, Woodland, Links, Heathland and Desert events.
  - PASS — host-course geography and classification match tournament identities.
  - PASS — appropriate between-round photography.
  - PASS — full-season completion or simulation.
  - PASS — Season Review, promotion and relegation.
  - PASS — Season 2 begins in January 2027.
  - PASS — tournament identities and seasonal placements remain consistent.
  - PASS — both permanent Georgia hosts retain their respective identities across seasons.
  - PASS — representative rotating events change venues appropriately.
  - PASS — new career save/reload preserves dates and tournament identities.
  - PASS — backed-up legacy career retains its original catalogue and calendar.
- [x] 4.8 Disposition incomplete automated runs without treating them as passed. The Spring GraphQL class remains incomplete; a single targeted `annualCalendarDatesAndCatalogueIdentityReachGraphQl` attempt with Java 21 again started the context but did not complete within a bounded wait. Focused world/persistence tests and owner E2E cover the relevant dates and identity path. The broader `WorldSnapshotRoundTripTest` report passed 8/9; its sole exact-message mismatch is present at accepted baseline `e49d16d` and still throws the expected exception. The full-scale promotion regression was stopped after prolonged execution; an older baseline report passed 2/2, while owner E2E confirms season review, promotion and relegation on this implementation. The all-promoted-golfers exemption fixture itself remains unrerun. None of these incomplete runs is recorded as a pass or as a demonstrated implementation defect.
