# Package C — Tournament Sponsorship Integration

## Why
Packages A/B provide approved brand identities, assets and functioning personal commercial relationships. The 40 owner-approved event assignments require integration through this change. C adds credible tournament commercial identity while preserving sporting identity and event-time history. Sponsorship remains a component of the golfing career, not a game within a game.

## What Changes
- Integrate one validated, versioned resource containing the exact 40 approved display titles and title/presenting/ordered official partner assignments, keyed by permanent catalogue ID.
- Freeze a small commercial identity record for each event occurrence; retain it through current/pending events, completed results, archived seasons and career-history projections. Future assignment revisions do not rewrite recorded events.
- Establish a fresh V10-only career baseline, retaining B's personal commercial behaviour but excluding V9/B and older production save admission/migration. Preserve incompatible named saves and reserved autosaves with clear owner-controlled resolution.
- Expose additive server-owned commercial presentation across schedule/calendar/entry, Hub next event, tournament headers, round review/completion and history. Retain sporting names for matching, imagery and simulation, and retain approved emblems.
- Leave attendance objectives, obligations and personal-sponsor/event association indicators deferred. No personal contract, equipment, finance or sporting changes.

## Capabilities
### New Capabilities
- `tournament-commercial-identity`: exact assignment resource, immutable occurrence identity, version behaviour and safe fallbacks.
- `web-tournament-commercial`: restrained consistent event-lifecycle display using existing components and approved art.

### Modified Capabilities
- `world-schedule`: freeze commercial decoration without changing sporting schedule/generation inputs.
- `save-persistence`: V10 fresh baseline, complete event-time state and non-destructive incompatible-file handling; no B migration.
- `career-record`: event-time commercial presentation without altering recurring-event grouping or sporting facts.
- `graphql-api`: additive commercial projections alongside retained sporting names and occurrence IDs.
- `sponsorship`: activate event assignments while keeping attendance and all personal/event crossover inactive.

## Impact
Target existing World/ScheduledTournament/WorldSnapshot lifecycle, application resource loading and filesystem admission, WorldService DTO/schema projections and existing event components. Reuse A's CommercialResources/BrandLogo/TournamentEmblem; no new dependencies, duplicate asset collection or replacement commercial engine. See design.md for source evidence and the limited V10 proposal.

Owner decisions supersede earlier B-continuation and C-attendance expectations: B careers need no migration; event history must remain event-time accurate; personal-sponsor/event informational links are excluded. The owner explicitly approved implementation, V10-only new careers, frozen history and dedicated branch creation/switching on 18 December 2026. Implementation is complete with focused automated evidence; owner task 6.2 and closeout remain pending. See [handover](../../../docs/tournament-sponsorship-integration/handover.md) and [verification](../../../docs/tournament-sponsorship-integration/verification-results.md). Canonical specifications are not synchronised or archived before acceptance. D calibration and the later screenshot-led visual review retain their separate scope; B presentation is not an approved visual template.

Owner disposition: the subsequent visible-logo pass was rejected and has been reversed to the pre-pass presentation. Earlier C data/titles/history/V10 work remain; no replacement sponsor treatment is authorised by that restoration. See `docs/tournament-sponsorship-integration/presentation-restoration.md`. Package C remains open/unaccepted.
