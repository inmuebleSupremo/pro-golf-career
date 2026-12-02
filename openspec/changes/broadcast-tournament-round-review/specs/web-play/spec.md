## MODIFIED Requirements

### Requirement: Shot-by-shot play

The system SHALL let the player play a pending event shot by shot. For an ordinary non-putting shot, the player SHALL choose a legal club, literal canonical target, shot family, and shape; the simulation SHALL resolve the outcome. An eligible completed regulation round SHALL present the backend-owned review before another regulation round begins.

#### Scenario: Play a shot

- **WHEN** the player submits the current shot's club, target, family, and shape
- **THEN** the outcome is resolved and the next shot situation, eligible completed-round review, or event completion is presented according to authoritative event phase

#### Scenario: Situation and standing are shown

- **WHEN** the player is on the play screen for a pending active shot
- **THEN** the current shot situation and the player's position on the leaderboard are displayed

#### Scenario: Target is constrained to the shot

- **WHEN** the player selects a target on the hole
- **THEN** its coordinates SHALL remain inside the server's inclusive aim envelope
- **AND THEN** approximate club reach SHALL be information, not a target-selection limit

### Requirement: Sim shortcuts

The system SHALL let the player skip play at any active shot by simulating the current shot, the rest of the hole, the rest of the round, or the rest of the event. A simulation shortcut SHALL NOT cross an authoritative review boundary except that Sim Event SHALL continue uninterrupted through all remaining play.

#### Scenario: Sim the rest of a hole or round

- **WHEN** Sim Hole completes the eligible final hole of a regulation round, or Sim Round completes an eligible regulation round
- **THEN** the same completed-round review SHALL be presented as after manual completion

#### Scenario: Sim the rest of the event

- **WHEN** the player chooses to sim the rest of the event
- **THEN** the event is resolved without further shot decisions or intermediate review presentation and the player is offered event completion

## ADDED Requirements

### Requirement: Immersive Completed-Round Review

After an eligible regulation round the play surface SHALL show the approved broadcast-inspired review within the immersive tournament experience, with no Career Hub navigation shell. It SHALL distinguish completed-round strokes and relative score from cumulative tournament score; show authoritative tied position, leader gap or lead, cut and next-round context; label standings by their completed round; and offer completed-round Scorecard, Full Leaderboard and deliberate Begin Next Round actions. The review SHALL keep the approved photographic composition, branding position, editorial serif headline, score hierarchy, angled history, compact board and bottom action placement, adapted responsively. Headlines SHALL be factual and deterministic. The exact approved desktop reference is `docs/frontend/design-references/broadcast-tournament-round-review-approved.png`; its sample data and provisional artwork SHALL NOT become application facts.

#### Scenario: Completed round is reviewed

- **WHEN** manual play, Sim Hole or Sim Round completes an eligible regulation round
- **THEN** the review SHALL show that round's actual strokes and relative score, cumulative score, position and after-round standings before the next round starts

#### Scenario: Detailed information

- **WHEN** the player opens Scorecard or Full Leaderboard
- **THEN** the former SHALL show the player's completed-round cards and the latter the complete authoritative standings for that same completed-round state
- **AND THEN** the compact board SHALL include the player's row even when outside the displayed leaders

#### Scenario: Responsive presentation

- **WHEN** the review is displayed at ordinary desktop, tablet, mobile portrait, mobile landscape or short desktop viewports, including about 1360 × 625
- **THEN** essential scoring, context and Begin SHALL remain visible without page-level scrolling or horizontal overflow, with readable type and usable touch targets
- **AND THEN** detailed panels MAY scroll or paginate internally; exceptional viewport constraints or enlarged accessibility text MAY use an accessible overflow fallback rather than clipping controls

#### Scenario: Deliberate progression

- **WHEN** the player selects Begin Next Round from the active review
- **THEN** the appropriate next regulation round SHALL become playable without a compulsory animation, countdown, extra confirmation or round simulation

### Requirement: Truthful Review Save and Resume

The review SHALL offer explicit Save & Return using a durable review-only checkpoint. A session-only leave path SHALL state its persistence limit. Save failure, conflict or an unconfirmed response SHALL keep the live review available and SHALL NOT be described as a completed save. Refresh of a live session SHALL restore its current phase; loading a successfully saved review after backend restart SHALL restore that review in a new session. Later unsaved mid-round play SHALL NOT be represented as recoverable from the older review checkpoint.

#### Scenario: Save succeeds before return

- **WHEN** a review checkpoint save is confirmed durable
- **THEN** Save & Return MAY leave the immersive experience and reopening that named career SHALL show the same review

#### Scenario: Save is not confirmed

- **WHEN** a review save fails, conflicts or its response remains ambiguous
- **THEN** the player SHALL stay in the live session with a truthful, retryable or reconcilable state and no claim that the review was saved

#### Scenario: Refresh and older checkpoint

- **WHEN** the browser refreshes while the backend session is alive
- **THEN** it SHALL reread and present the authoritative live review or active round
- **AND THEN** if later in-round progress was not saved, loading the earlier durable review SHALL return to that review rather than reconstruct the unsaved shots
