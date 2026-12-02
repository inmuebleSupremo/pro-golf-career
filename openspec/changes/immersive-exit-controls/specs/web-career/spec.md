## ADDED Requirements

### Requirement: Practice and training exit controls

The Free Practice range and putting green, Career Training overview and playable training scenes SHALL put an accessible exit control at the upper left. Desktop SHALL show an arrow and descriptive label; mobile SHALL show an arrow and `Leave` with an accessible activity name. The explicit exit control in Free Practice and Career Training without an active resumable session SHALL exit immediately to the existing destination. The explicit exit control during an active Career Training session SHALL require a modal confirmation showing the activity, recorded and total attempts, a compact progress indicator, truthful session resumption limits, and `Keep training` and `Leave training` actions. Confirmed leaving SHALL retain the active session and SHALL not invoke Abandon Session. Abandon Session SHALL retain its separate destructive confirmation. Active submission and persistence operations SHALL block the explicit exit.

The training confirmation SHALL share the tournament dialog's icon header, accessible close control, concise session-resumption and no-new-save notes, and responsive action layout. It SHALL show the activity and a session-progress label, attempt count, completion percentage and segmented indicator derived from the current session's challenges and attempts. Completed segments SHALL use the existing gameplay green and remaining segments a muted surface.

#### Scenario: Immediate activity exit

- **WHEN** the player leaves Free Practice or Career Training without an active session
- **THEN** the existing Career Hub destination SHALL open without a confirmation dialog

#### Scenario: Active training exit

- **WHEN** the player requests exit during a resumable Career Training session
- **THEN** the modal SHALL show authoritative session progress and distinguish leaving from abandonment
- **AND THEN** cancelling SHALL retain the current screen while confirming SHALL return to the Career Hub with the session active
