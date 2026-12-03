## ADDED Requirements

### Requirement: Authoritative Round-Review API

The schema-first API SHALL expose an explicit playable-event phase and a nullable completed-round review DTO only while a review is pending. The DTO SHALL contain event identity and actual format, completed player round cards and scores, cumulative tournament score, tied position, leader gap or margin, cut state, remaining regulation context and the full same-round leaderboard. It SHALL expose a guarded Begin Next Round mutation with expected event occurrence and completed round. Resolvers and mapping SHALL remain in the application layer; the client SHALL use generated operation types.

#### Scenario: Review projection is coherent

- **WHEN** a completed-round review is queried
- **THEN** its player and field scores SHALL describe the same completed round, its board SHALL be identified as `After Rn`, and no future-round result SHALL be present

#### Scenario: Phase distinguishes review from other pending states

- **WHEN** a player event is in review, active regulation play, playoff or finished-awaiting-completion
- **THEN** the API SHALL distinguish those phases without inferring review from a null shot situation alone

#### Scenario: Begin validates expected identity

- **WHEN** Begin Next Round names the current review
- **THEN** the API SHALL return the resulting authoritative phase without resolving a round
- **AND THEN** duplicate, stale and wrong-event requests SHALL have defined no-mutation outcomes suitable for fresh-state reconciliation

#### Scenario: Cut nullability is truthful

- **WHEN** a cut is not applicable or has not yet been decided
- **THEN** the review DTO SHALL identify that state explicitly rather than map it to a made/missed boolean
