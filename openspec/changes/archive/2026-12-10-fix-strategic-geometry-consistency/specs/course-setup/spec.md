## ADDED Requirements

### Requirement: Effective strategic coordinates share setup-specific terrain authority

When a generated hole has route-derived strategy or progression metadata, every spatial point used for active shot planning, option evaluation, simulated targeting, or human guidance SHALL be expressed in the same local yard coordinates as that hole's setup-specific canonical geometry. The effective strategic view SHALL be derived deterministically from the retained base architecture and the event's selected lateral setup exactly once. Base-course architecture, canonical terrain, cup placement, hazard and boundary rules, and setup factors SHALL remain unchanged by this derivation. A neutral width SHALL preserve the established base strategic values and behavior.

#### Scenario: Non-neutral architecture option is evaluated on effective terrain

- **WHEN** a V8 or V9 hole with a non-neutral width exposes a route-derived landing option
- **THEN** the option's literal aim point and route progress SHALL represent the effective route and the intended base option transformed into the effective coordinate space
- **AND THEN** viability and exposure SHALL be evaluated against the same effective canonical surface used by shot settlement, without a second coordinate transform.

#### Scenario: Effective fallback retains route intent

- **WHEN** a V5, V7, V8, or V9 hole needs a progression or ordinary fallback target under a non-neutral width
- **THEN** it SHALL preserve the established base architecture progression policy while returning a literal effective-coordinate target
- **AND THEN** the current club reach, surface rules and shot resolver SHALL still determine whether and where the shot contacts terrain.

#### Scenario: Neutral setup remains equivalent

- **WHEN** a retained generated hole uses width scale `1.0`
- **THEN** its route-derived target points, published options, policy choices and canonical geometry SHALL retain their established neutral behavior.

#### Scenario: Legacy spatial plans are not scaled twice

- **WHEN** V1/V2 has no architecture route or V3/V4 uses its existing setup-aware spatial-plan path
- **THEN** the new architecture derivation SHALL not invent a plan or apply another lateral transform to those paths.
