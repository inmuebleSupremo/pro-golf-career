## ADDED Requirements

### Requirement: Authoritative Schedule Identity And Date

The player-facing GraphQL schedule and current-event projections SHALL expose the world's policy-resolved, date-only ISO commencement date and, for new catalogue Pro events, their permanent event ID and selected venue identity. The existing occurrence `tournamentId` SHALL remain the action key for entry, withdrawal, play and result lookup. Event name, geography, host region, scene/course classification and date SHALL be resolved by the same world policy so legacy careers continue to receive their established display values.

#### Scenario: New catalogued event is projected consistently

- **WHEN** a new standard Pro event is requested in the schedule or as the current event
- **THEN** both projections SHALL identify the same permanent tournament and selected host, show its annual commencement date, and agree on event and course context

#### Scenario: Legacy schedule still works

- **WHEN** a supported older or non-standard career requests its schedule
- **THEN** it SHALL receive its pinned historical date and display context, and its occurrence ID SHALL continue to drive existing actions
