## ADDED Requirements

### Requirement: Human strategic guidance uses the active effective hole

The play experience SHALL receive safe, primary, aggressive and published strategic-option aim points, where applicable, from the same active effective hole model used to classify shots and project `PlayingHole.geometry`. Its initial non-putting aim SHALL use that server-authored effective primary point. The client SHALL not independently transform base architecture points or infer new terrain. Guidance remains advisory: the player MAY choose another legal literal aim, club, family and shape, and ordinary hazards and out-of-bounds consequences SHALL remain available.

#### Scenario: Major guidance and rendered terrain agree

- **WHEN** a non-neutral V8 or V9 hole presents route-derived guidance
- **THEN** its visible initial aim and selectable option points SHALL have the same literal coordinates supplied by the backend's effective guidance
- **AND THEN** the canonical terrain and boundary shown for that hole SHALL be the effective geometry against which those points were evaluated.

#### Scenario: Player overrides the suggested route

- **WHEN** a player moves the initial target to another point inside the existing planning envelope
- **THEN** the chosen literal point SHALL be submitted under the existing shot-intent rules
- **AND THEN** no strategic-coordinate correction SHALL substitute a safe outcome for the authoritative shot result.
