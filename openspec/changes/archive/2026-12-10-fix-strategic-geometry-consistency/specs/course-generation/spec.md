## ADDED Requirements

### Requirement: Retained base architecture remains distinct from effective strategic play

V5/V7 architecture routes and V8/V9 architecture routes and landing intent SHALL remain deterministic base-course metadata under their existing generator versions. An active round or playoff using that metadata SHALL derive an immutable effective strategic view from it and its selected setup, but SHALL NOT rewrite the generated course, its base route or option provenance, its canonical polygons, or its generator version. Any derived route station, literal landing centre, fallback point, or spatial extent consumed during play SHALL correspond to the same effective lateral transform as the authoritative terrain. Derived strategy SHALL not be persisted as an independently mutable course copy.

#### Scenario: Retained course regenerates unchanged

- **WHEN** a V5, V7, V8, or V9 course is regenerated from the same pinned seed, classification and generator version before and after the strategic-coordinate correction
- **THEN** its base architecture plan and canonical geometry SHALL be identical.

#### Scenario: Dogleg option is mapped as a literal point

- **WHEN** a non-neutral setup derives a landing option from a route with a turn
- **THEN** its effective literal centre SHALL equal the setup transform of the base option's literal centre
- **AND THEN** any effective route-order value used for candidate filtering SHALL be derived on the effective route rather than reused from the base route's arc length.

#### Scenario: Sporting consequences remain authoritative

- **WHEN** a golfer aims at a valid effective strategic point but execution reaches bunker, water, rough or out of bounds
- **THEN** canonical contact and existing hazard, relief, lie and stroke rules SHALL determine the outcome without a strategy-specific safety exception.
