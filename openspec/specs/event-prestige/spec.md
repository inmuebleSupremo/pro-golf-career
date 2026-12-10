# event-prestige Specification

## Purpose
Event prestige distinguishes sporting significance, rewards, situational pressure and configured pin challenge without requiring compressed permanent terrain, amplified wind or a predetermined scoring average.
## Requirements
### Requirement: Event Prestige Levels

Every tournament SHALL carry an event prestige — Regular, Signature, Tour Championship or Major — distinct from and orthogonal to its tour tier. The prestige levels SHALL remain totally ordered **Regular < Signature < Tour Championship < Major**. Prestige SHALL weight ranking points, prize money and career significance monotonically along that order. Prestige SHALL continue to scale situational closing-round pressure along the same order, with Majors carrying the most pressure in contention. For newly started events, prestige SHALL retain its existing effect on configured pin aggression within the approved tournament-preparation policy; it SHALL NOT require global narrowing of permanent terrain, event-specific wind amplification, or a higher field-scoring average. Prestige SHALL NOT enter base shot mechanics directly; given the same hole, pin, weather, condition and competitive situation, resolution math remains prestige-independent.

#### Scenario: Prestige is independent of tour tier

- **WHEN** an event is defined
- **THEN** it SHALL have both a tour tier and an event prestige, and either may vary without the other.

#### Scenario: Higher prestige means greater rewards, monotonically

- **WHEN** two events of the same tour tier and field strength but different prestige are compared
- **THEN** the higher-prestige event SHALL award more ranking points and a larger purse for the same finishing position.

#### Scenario: A Tour Championship sits between Signature and Major

- **WHEN** Regular, Signature, Tour Championship and Major events of the same tour tier and field strength are compared
- **THEN** the Tour Championship SHALL award more than a Signature and less than a Major for the same finishing position.

#### Scenario: Higher prestige raises closing-round pressure

- **WHEN** the same competitive situation is evaluated at different prestige levels
- **THEN** the higher-prestige event SHALL impose more closing-round pressure on golfers in contention while leaving the base shot mechanics unchanged.

#### Scenario: Prestige affects credible pin challenge without prescribing scores

- **WHEN** two newly started events of the same tour tier but different prestige select preparation
- **THEN** their pin-aggression values SHALL retain the approved existing prestige relationship
- **AND THEN** their permanent terrain and natural weather SHALL not be narrowed or amplified solely to force a higher scoring average.

### Requirement: Majors Are Cross-Tour Marquee Events

A Major SHALL draw its field from the strongest active golfers across all tour tiers, rather than from a single tour's members, and SHALL carry the greatest ranking-point weight, the largest purse, and the greatest career significance of any event. The selection of the strongest field SHALL be deterministic.

#### Scenario: A major's field spans the tours

- **WHEN** a major is contested
- **THEN** its field SHALL be drawn from the strongest eligible active golfers across all tiers, not restricted to one tour's membership

#### Scenario: A major is the biggest news

- **WHEN** a golfer wins a major
- **THEN** the victory SHALL be reported as a distinct, high-prominence event in the world narrative

#### Scenario: A golfer plays at most one event per week

- **WHEN** a major and a tour event fall in the same week and a golfer qualifies for the major
- **THEN** that golfer SHALL be entered only in the major and SHALL NOT also be drawn into the concurrent tour event

