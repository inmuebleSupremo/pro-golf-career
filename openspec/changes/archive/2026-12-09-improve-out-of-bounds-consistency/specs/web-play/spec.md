## ADDED Requirements

### Requirement: Sporting stroke and out-of-bounds result information

During active play, the shot HUD SHALL label the next sporting stroke from authoritative strokes already taken on the hole plus one, including penalties. An out-of-bounds result SHALL explicitly state its penalty and replay from the previous ball position in the existing dock. Expanded previous-shot information SHALL distinguish actual contact surface and carry from the current legal lie, remaining distance and next stroke. Ordinary shot communication SHALL retain its established behavior.

#### Scenario: Out-of-bounds opening drive

- **WHEN** the first tee shot is out of bounds with one penalty and the ball is restored to the tee
- **THEN** the HUD SHALL show `Stroke 3`, the dock SHALL state out of bounds, one penalty and replay from tee box, and details SHALL distinguish out-of-bounds contact from the current tee lie.

#### Scenario: Consecutive and non-tee replays

- **WHEN** another OOB shot occurs, or an OOB shot began from a non-tee lie
- **THEN** the next stroke SHALL include all played and penalty strokes
- **AND THEN** replay wording and current lie SHALL reflect the authoritative restored ball state.

#### Scenario: Ordinary play and transition

- **WHEN** an ordinary shot settles or playback advances to the next active situation
- **THEN** the HUD SHALL show the correct next sporting stroke without altering the physical shot counter or scoring state
- **AND THEN** ordinary result wording SHALL remain accurate.
