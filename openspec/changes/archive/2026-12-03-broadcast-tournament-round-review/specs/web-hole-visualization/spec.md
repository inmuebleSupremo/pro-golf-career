## MODIFIED Requirements

### Requirement: Deliberate tournament exit

The immersive tournament screen SHALL place an accessible exit control at the upper left with an arrow and descriptive desktop label, and an arrow with `Leave` on mobile. Leaving an in-progress tournament SHALL require a modal confirmation showing the tournament name, authoritative current round, hole and score, a truthful explanation of Career Hub resumption and existing persistence limits, and `Keep playing` and `Leave tournament` actions. Cancellation SHALL leave gameplay unchanged. Confirmation SHALL use the established exit path without withdrawal, forfeiture or penalties. Exit SHALL be unavailable during shot submission, playback and simulation operations.

At a completed-round review the same safe exit convention SHALL remain available with review-appropriate completed-round context instead of a nonexistent active hole. It SHALL distinguish a session-only Leave tournament path from an explicit durable Save & Return path. Save & Return SHALL navigate only after confirmed persistence; failures or conflicts SHALL keep the live review available. Beginning the next round SHALL require no extra exit-style confirmation.

The confirmation SHALL use the application's existing icon, surface, typography and button styles. It SHALL show a flag icon with the title and tournament name, an accessible close control, evenly distributed relevant statistics, and concise session-resumption and save notes with appropriate icons. Desktop actions SHALL align horizontally; narrow mobile actions SHALL stack without clipping.

#### Scenario: Confirm or cancel mid-round

- **WHEN** the player requests exit during an available in-progress tournament shot
- **THEN** the modal SHALL present current tournament context and keep focus within its actions
- **AND THEN** cancellation SHALL remain in play while confirmation SHALL return to the Career Hub with the tournament pending

#### Scenario: Exit at completed-round review

- **WHEN** the player requests exit from review
- **THEN** the confirmation SHALL present completed-round context and distinguish live-session leaving from durable Save & Return
- **AND THEN** a failed or conflicted save SHALL not navigate away or claim success

#### Scenario: Busy tournament action

- **WHEN** a shot, putting attempt, simulation, Begin Next Round or save is being resolved
- **THEN** the explicit exit control SHALL not navigate away from that operation
