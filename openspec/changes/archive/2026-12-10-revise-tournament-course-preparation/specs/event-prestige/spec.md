## MODIFIED Requirements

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
