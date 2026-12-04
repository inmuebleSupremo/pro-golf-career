## Why

The standard Pro Tour has recurring titles but no permanent event keys, and its authored places and scenes can disagree with shared-pool hosts. Thirty consecutive seven-day turns also make each season drift through the calendar year. The owner has approved a 20-event Pro catalogue and a shared, annually recurring 30-turn schedule before future tournament branding work.

## What Changes

- Add stable catalogue IDs and geographically matched procedural venue recipes for all 20 approved Pro events, reusing the Development Tour's event/venue separation and lazy generation. Keep the two Georgia fixed hosts distinct; rotate every other Pro host, including three majors.
- Replace only the new standard profile's placements with the approved 30-week Pro and Development schedule. Pin a new Development catalogue schedule version for the three specified late week moves, leaving versions 1 and 2 intact; retain all other Development catalogue data and all sporting formats and eligibility rules.
- Map each playable week to an annually recurring date. Treat intervening dates and the off-season as elapsed calendar time without adding simulation turns or rewards. Make the backend's dated schedule authoritative for the Schedule UI.
- Pin catalogue, venue, and calendar provenance for new careers. Existing careers retain their prior Pro naming, course selection, date mapping, saved schedules, results, and course generation. Preserve the proportional path for non-standard worlds.

## Capabilities

### New Capabilities

- None. This change extends the existing world schedule, calendar, snapshot, save, API, and career presentation contracts.

### Modified Capabilities

- `world-schedule`: approved event identities, hosts, and 30-week placements.
- `world-calendar`: annual dates for 30 playable weeks without extra turns.
- `world-snapshot`, `save-persistence`, `course-persistence`: versioned provenance and historical compatibility.
- `graphql-api`, `web-career`: authoritative event dates, identity, and host presentation.

## Impact

The principal engine seams are `DevelopmentTourCatalogue`, `EventNaming`, `SeasonCadence`, `World`, `WorldCalendar`, `ScheduledTournament`, and `WorldSnapshot`. The app save envelope and GraphQL schedule mapping, plus the frontend Schedule view, need focused changes. No scoring calibration, unrelated generator work, emblems, photography, between-round experience, or tournament conclusion work is included.
