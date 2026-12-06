## ADDED Requirements

### Requirement: Authoritative Finished-Event Read

The GraphQL API SHALL expose a read-only, owner-scoped finished-event projection for a pending playable event only after the sporting result is settled and before `completeEvent` finalises career consequences. It SHALL be null outside that `DONE` window. The projection SHALL map existing `PlayableEvent`, `TournamentResult`, scheduled-event, course-scene and format facts through application-layer DTOs, without exposing engine types, recalculating prizes/scoring or invoking result consumers. The REVIEW-only projection SHALL retain its existing lifecycle.

#### Scenario: Settled result is projected coherently

- **WHEN** the owner reads a pending `DONE` event
- **THEN** the projection SHALL provide authoritative event identity/classification, nullable permanent catalogue identity, location/available course context, season/week, scheduled round count and the player's ordered completed rounds
- **AND THEN** it SHALL provide explicit winner/player identity, final position and cut status, relative score for the player's completed participation, prize allocation, cut line when applicable and the completed event's ordered standings
- **AND THEN** every value SHALL describe the same settled event without applying ranking, career, financial, calendar or persistence consequences

#### Scenario: Cut and playoff semantics remain truthful

- **WHEN** the player misses a cut or a playoff decided first place
- **THEN** the projection SHALL distinguish completed player rounds from the format's scheduled rounds, expose the applicable cut line, and identify the sole winner even if regulation scores match
- **AND THEN** explicit playoff fields SHALL be returned only for facts reliably available from the completed event; a zero regulation-stroke difference SHALL NOT be represented as an outright margin

#### Scenario: Non-finished phases have no conclusion result

- **WHEN** the session has no pending event or its phase is ROUND, REVIEW or PLAYOFF
- **THEN** the finished-event query SHALL return null without mutation or leakage of another owner's session
- **AND THEN** the existing round-review query and phase discriminator SHALL retain their current meanings
