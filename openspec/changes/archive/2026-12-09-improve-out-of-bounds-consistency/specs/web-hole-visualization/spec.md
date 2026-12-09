## ADDED Requirements

### Requirement: Optional authoritative course limits

The active-hole full-hole gameplay view SHALL offer a manually controlled `Course limits` analytical view, inactive by default. When active, it SHALL lightly tint and hatch only visible territory outside the effective canonical playable boundary, using the same projection as canonical terrain and ball positions. The polygon edge SHALL define the sporting limit without stakes or a separate contour. Ordinary play SHALL retain the existing course appearance. The overlay SHALL preserve the appearance of playable territory, keep underlying scenery and shot markers legible, and SHALL NOT intercept aiming. Around the Green and dedicated putting views SHALL NOT display the Course limits control or overlay.

#### Scenario: Event setup changes the boundary

- **WHEN** the effective `playableBoundary` changes under an event setup
- **THEN** the analytical exterior treatment SHALL follow that supplied boundary rather than fairway, artwork or unscaled hole geometry.

#### Scenario: Active full-hole view

- **WHEN** the player enables Course limits in the full-hole gameplay camera
- **THEN** only visible out-of-bounds territory of the active hole SHALL receive the analytical treatment using that camera's world-to-screen transform
- **AND THEN** the view SHALL retain its established framing and shot controls.

#### Scenario: Inspection lifecycle and analytical controls

- **WHEN** the player toggles Course limits on or off
- **THEN** the analytical treatment SHALL appear or disappear without changing aim or club selection
- **AND WHEN** another shot begins, the hole changes, gameplay ends, or the active camera becomes Around the Green or Putting
- **THEN** Course limits SHALL be dismissed.

#### Scenario: Short-game analytical controls remain compact

- **WHEN** the active camera is Around the Green or Putting
- **THEN** Course limits SHALL have no control, placeholder or overlay in that view
- **AND THEN** Read green SHALL retain its existing eligibility, behavior and placement, and the short-game dock SHALL retain its compact layout.

### Requirement: Previous out-of-bounds contact marker

After an out-of-bounds shot settles, the course view SHALL distinguish its authoritative contact point from the restored legal ball with a temporary, restrained OOB marker. The marker SHALL remain until the next shot starts, clear on shot or hole replacement, and appear only when its actual point lies within the visible camera view. It SHALL NOT invent or relocate a missing or off-screen contact.

#### Scenario: Stroke-and-distance replay

- **WHEN** an OOB shot settles and its contact lies in the displayed camera
- **THEN** the marker SHALL identify that contact while the playable ball remains at the authoritative replay position.
- **AND WHEN** Course limits is enabled after the incident
- **THEN** the marker SHALL remain legible above the analytical treatment.

#### Scenario: Next shot or off-screen contact

- **WHEN** the next shot starts, the hole changes, or the authoritative contact lies outside the visible view
- **THEN** the prior contact marker SHALL not be shown.
