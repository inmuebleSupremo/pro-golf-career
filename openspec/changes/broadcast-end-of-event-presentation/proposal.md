## Why

The existing end-of-event screen treats a missed cut, an ordinary finish and a tournament victory almost alike. It is visually less expressive than the owner-approved between-round broadcast review, even though concluding a tournament is a more significant sporting moment. The owner and ChatGPT have established an outcome-sensitive, prestige-sensitive direction in the [controlling design specification](../../../docs/frontend/design-references/broadcast-end-of-event/design-specification.md) and its [reference guide](../../../docs/frontend/design-references/broadcast-end-of-event/README.md).

## What Changes

- Replace the existing conclusion view with a full-screen broadcast presentation that retains leave-to-career navigation and an immediately accessible Finish Event action. Use approved course-family photographs, tournament emblems, typography and visual conventions without changing the between-round review or other branded surfaces.
- Present the player's settled result, tied position, relative score, actual completed rounds, prize allocation and compact player-inclusive final standings. Provide cut, outright margin, deficit and playoff context only where authoritative; distinguish a missed-cut participation score from a completed tournament score.
- Vary composition, emphasis, atmosphere and restrained motion by missed cut, ordinary/strong finish and victory, and by Development, regular Pro, Signature, major or Pro Tour Championship prestige. A prestigious event keeps its identity regardless of the player's result.
- Add a focused, read-only finished-event GraphQL projection from the existing pending `PlayableEvent`, `TournamentResult` and scheduled-event context. It exists only for a settled sporting result awaiting Finish Event, and does not commit career consequences.
- Preserve the current Finish Event, recovery, autosave, same-session refresh and season-boundary flows. Retain the supplied design package; later retain actual owner-approved browser captures from acceptance.

## Capabilities

### Modified Capabilities

- `web-play`: full-screen, responsive conclusion with accurate outcome and prestige treatment, detail access and unchanged completion safeguards.
- `graphql-api`: authoritative finished-event read contract with explicit availability and sporting semantics.

### New Capabilities

None.

## Impact and non-goals

This is a frontend-led presentation change with a small app-layer GraphQL read projection and, only if needed for reliable playoff facts, a read-only engine accessor. No tournament mechanics, scoring, catalogue, calendar, career finalisation, save format, durable conclusion checkpoint, new achievement system, artwork production, Hub redesign or between-round presentation change is proposed. Post-event career progression feedback on the Hub is a separate deferred candidate for the eventual project-status closeout.

Implementation needs separate owner authorisation. The owner retains Docker operations, browser acceptance and all Git writes.
