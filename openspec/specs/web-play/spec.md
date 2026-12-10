# web-play Specification

## Purpose
TBD - created by archiving change add-play-event. Update Purpose after archive.
## Requirements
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

### Requirement: Advance to an event

The system SHALL let the player advance the career one week at a time, and SHALL surface a way to play their tournament when advancing lands on one. When a same-season advance creates a pending player event, the player SHALL remain on the Career Hub with a Play Event action and SHALL enter gameplay only by choosing that action. Crossing a season boundary SHALL retain the existing Season Review transition.

#### Scenario: Advancing reaches a tournament

- **WHEN** the player advances the week and their golfer has a tournament that week
- **THEN** the Career Hub SHALL remain visible and present a Play Event action for the pending event

#### Scenario: Advancing an ordinary week

- **WHEN** the player advances the week and their golfer has no tournament that week
- **THEN** the career shows the new week with no pending event

#### Scenario: Season boundary takes priority

- **WHEN** advancing crosses into the next season
- **THEN** the player SHALL reach Season Review before entering a new-season event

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

### Requirement: Complete the event

The system SHALL let the player complete a finished event so its result counts and the week resumes, returning them to the Career Hub or, on a season boundary, Season Review. If the complete-event response is ambiguous, both Finish Event controls SHALL offer a manual check against a fresh authoritative career read without automatically resubmitting completion. The client SHALL confirm live completion only for the same session when the original event is no longer pending and the calendar has advanced beyond its pre-submit season and week. Live completion SHALL NOT be described as a confirmed autosave. The client SHALL refresh affected session-scoped career reads and keep the autosave uncertainty visible through the destination handoff. An inconclusive or failed check SHALL remain retryable without asserting that completion failed. A fresh read showing the original finished event still pending MAY offer an explicit manual Finish Event retry under the existing backend guard.

#### Scenario: Finish the event

- **WHEN** the event's play is finished and the player completes it with a received mutation response
- **THEN** the result is committed, the paused week resumes, affected reads refresh, and the player is returned to the Career Hub or, on a season boundary, Season Review

#### Scenario: Lost response after live completion

- **WHEN** the entire Finish Event response is lost and a fresh same-session read shows no pending event and a later season or week
- **THEN** the client SHALL identify live completion, refresh dependent reads and open the appropriate Hub or Season Review destination
- **AND THEN** it SHALL warn that the autosave is unconfirmed and advise keeping the career open and using Save & Return when available

#### Scenario: Status remains inconclusive

- **WHEN** the fresh read fails, names a different session, or does not establish completion
- **THEN** the client SHALL retain an uncertainty state and allow another status check without automatic completion retry

#### Scenario: Original event is still pending

- **WHEN** a fresh same-session read still shows the finished event pending at its original season and week
- **THEN** the player MAY manually retry Finish Event, while concurrent status checks and submissions remain blocked in the client

### Requirement: Play-state handling

The play surface SHALL handle the absence of a pending event and the usual loading and error states.

#### Scenario: No event to play

- **WHEN** the play screen is opened for a session with no pending event
- **THEN** the player is directed back to the career hub

#### Scenario: Loading and error

- **WHEN** the play data is loading or fails to load
- **THEN** the corresponding loading or error state is shown

### Requirement: Spatial manual targeting
The play UI SHALL let a human choose an individual club and preview/select a literal canonical aim point on the hole display. It SHALL submit that point, not a derived strategy/distance/lateral decision.

#### Scenario: Player selects a course point
- **WHEN** a player clicks or taps a legal point on the displayed hole
- **THEN** the UI displays its target marker and intended direction, with updated target distance
- **AND THEN** submission uses the displayed canonical coordinates without guaranteeing that landing position.

### Requirement: Accessible multi-input targeting
The play UI SHALL support desktop pointer targeting and touch-friendly mobile targeting. It SHALL retain labelled
numerical X/Y target controls in Shot details for precise keyboard adjustment, and SHALL expose selected club,
distance, normal reach, and stale-state feedback without relying solely on colour.

#### Scenario: Keyboard player adjusts target
- **WHEN** a keyboard user operates the numerical target controls
- **THEN** a legal coordinate change updates the same visible target and submitted point
- **AND THEN** the current distance remains readable without relying solely on colour.

### Requirement: Human risk control retirement
The play UI SHALL remove conservative/balanced/aggressive as human shot-selection controls.

#### Scenario: Manual action dock has no strategy input
- **WHEN** a player prepares a manual ball strike
- **THEN** the action controls present legal club, technique, shape, target information, and submit state
- **AND THEN** no human strategy selector is shown or sent.

### Requirement: Trace-owned result feedback
During visible-shot playback, the play UI SHALL use the returned trace's intended aim, contact, transition, and final
point. Previous-shot text MAY use authoritative outcome carry, final lie, remaining distance, and penalty facts. The UI
SHALL not derive a completed shot's visual path or position from current guidance, selected next aim, or client terrain.

#### Scenario: Refetch cannot replace the completed shot target
- **WHEN** the server advances to the next pending shot while the prior visible shot is still being presented
- **THEN** result feedback SHALL display the completed trace's intended aim point
- **AND THEN** it SHALL not substitute the new shot's guidance/default target.

### Requirement: Accessible semantic result feedback
The play UI SHALL distinguish intended target, actual contact, final legal ball position, and any recovery/replay transition with labels and non-colour-only cues. It MAY show a miss vector from aim to contact when helpful.

#### Scenario: Penalty result is understandable without inferred motion
- **WHEN** a trace contains a water-drop or replay transition
- **THEN** the UI SHALL identify the contact and legal recovery/replay destination
- **AND THEN** it SHALL not imply the ball physically travelled between them.

### Requirement: Reduced-motion trace comprehension
When reduced motion is enabled, the play UI SHALL still expose all trace semantic markers and recovery/replay distinction without requiring animation to understand the result.

#### Scenario: Reduced-motion player receives complete result
- **WHEN** a visible shot resolves with reduced motion enabled
- **THEN** the UI SHALL render target, contact, final point, and applicable transition in a stable state
- **AND THEN** it SHALL retain accessible textual result feedback.

### Requirement: Deliberate technique selection
The play UI SHALL support deliberate target, club, technique, and shape choices before Play shot. It SHALL submit the
chosen legal family in `BallStrikeIntent` and SHALL not infer a technique from distance or a human strategy label.

#### Scenario: Unavailable family is not submitted
- **WHEN** current guidance marks a family unavailable for the selected club and lie
- **THEN** the controls SHALL offer only available families for that selection
- **AND THEN** a changed shot situation SHALL rederive a legal selection before submission.

### Requirement: Landing-target semantics
For PITCH and CHIP, the UI SHALL identify AimPoint as landing target / intended first contact. It SHALL not predict or present an uncomputed final resting position during planning.

#### Scenario: Planned chip target is not ball rest
- **WHEN** a player selects CHIP and adjusts the marker
- **THEN** the UI SHALL describe that marker as the landing target
- **AND THEN** final position remains resolver-owned until the shot resolves.

### Requirement: Putting boundary remains explicit
The UI SHALL select the green putting interaction from the backend-authored event putting policy while allowing deliberate eligible fringe ball-strike choices. For `LEGACY`, it SHALL preserve dedicated `playPutt` with no spatial controls. For an eligible `PHYSICAL_V1` green lie, it SHALL present the dedicated overhead putting view with independently adjustable intended starting direction and pace, optional backend-derived green-reading overlays, and authoritative trajectory playback. It SHALL not calculate a physical outcome, cup capture, or final resting position in the browser.

#### Scenario: Green does not show ball-strike family selector
- **WHEN** current lie is GREEN
- **THEN** the UI SHALL use the putting path
- **AND THEN** it SHALL not present normal ball-strike family choices.

#### Scenario: Legacy putting remains unchanged

- **WHEN** the backend reports `LEGACY` putting policy
- **THEN** the UI SHALL use the established `playPutt` interaction
- **AND THEN** it SHALL not expose physical line, pace, or green-reading controls.

#### Scenario: Physical playback does not reveal future state

- **WHEN** a `PHYSICAL_V1` putt is animating
- **THEN** the UI SHALL render only the already traversed authoritative trajectory
- **AND THEN** it SHALL defer final resting state and hole-completion presentation until the relevant terminal sample is reached.

### Requirement: Human play selects only legal shot shape
For a non-putting shot, the play surface SHALL offer server-derived legal shapes alongside existing club, technique, and literal landing-target selection. It SHALL not expose curvature magnitude, wind compensation, launch, height, spin, endpoint prediction, or execution randomness controls.

#### Scenario: Short-game shape restriction is visible
- **WHEN** the selected club/family/lie permits only STRAIGHT
- **THEN** the play surface SHALL not submit FADE or DRAW for that shot.

### Requirement: Browser has no flight authority
The browser SHALL send only the selected club, family, shape, literal `AimPoint`, and revision. It SHALL render result feedback from backend `ShotTrace` values and SHALL not derive curve, wind drift, apex, first contact, rollout, recovery, or final ball position.

#### Scenario: Result feedback follows server path
- **WHEN** an observable result includes an airborne path
- **THEN** playback SHALL use the returned ordered points rather than a client-generated ballistic or curved route.

### Requirement: Wind is a minimal read-only gameplay observation
The play surface SHALL render the backend-authored effective canonical wind flow as a small direction arrow and
strength indicator in the existing gameplay UI. The arrow SHALL use an unmistakable symmetric arrowhead whose tip
points where wind is flowing toward after the same canonical-to-screen transformation used for the hole. At normal
gameplay scale, adjacent visible text SHALL say `Wind toward` and display the backend-provided effective-wind
strength with its stated unit. It SHALL clearly use canonical/effective reference semantics, not geographic north or
compass labels, and SHALL not provide wind compensation or flight-prediction controls.

#### Scenario: Wind presentation remains informational
- **WHEN** the active play read contains nonzero effective canonical wind flow
- **THEN** the UI SHALL show its direction and magnitude
- **AND THEN** changing `AimPoint` SHALL remain a player decision and SHALL not cause the browser to compute drift,
  carry, contact, settlement, or a replacement trajectory.

#### Scenario: Projected cardinal canonical flow reaches the matching arrow tip
- **WHEN** deterministic effective-wind fixtures use canonical flow vectors `(+X)`, `(-X)`, `(+Y)`, and `(-Y)`
- **THEN** the projected symmetric arrowhead tip SHALL respectively point screen-right, screen-left, screen-up, and
  screen-down
- **AND THEN** each nonzero fixture SHALL visibly identify the direction as `Wind toward` and show its effective
  strength/unit without implying geographic orientation.

#### Scenario: Development preview is presentation-only
- **WHEN** a developer opens the development-only wind-display preview with fixed, server-shaped headwind, tailwind,
  or crosswind fixtures
- **THEN** it SHALL render the same wind-display component used by play
- **AND THEN** it SHALL not mutate live weather/conditions, player state, ball state, shot intent, resolver inputs,
  or gameplay authority.

### Requirement: Player-directed shot strategy

The ordinary human shot dock SHALL allow the player to choose an intended target directly on the course and SHALL
not present SAFE/PRIMARY/AGGRESSIVE route buttons, prescribed route explanations, or suggested club-and-route
combinations. Backend route geometry, guidance data, and AI policy SHALL remain available to their existing consumers.

#### Scenario: Strategic options remain internal to ordinary human play

- **WHEN** a V4 shot exposes distinct SAFE and AGGRESSIVE strategic options
- **THEN** the ordinary human dock SHALL still accept any legal manual target within the aim envelope
- **AND THEN** it SHALL not turn those options into prescribed route controls or recommendations.

#### Scenario: Manual aim survives shot setup changes

- **WHEN** the player selects a legal course target and then changes club, technique, or shape
- **THEN** the selected target SHALL remain visible and SHALL be submitted with the current legal shot settings
- **AND THEN** the next shot revision SHALL start from its own default target.

### Requirement: Compact factual shot dock

For ordinary shots, the collapsed responsive dock SHALL show distance to pin, distance to the selected target, and
the selected club's server-provided normal reach together. Shot details SHALL disclose factual context and precise
target coordinates without permanently enlarging the dock. Previous-shot feedback SHALL have a concise summary and
expandable authoritative carry, lie, remaining-distance, and exceptional-result facts.

#### Scenario: Selected club or target changes the comparison

- **WHEN** the player selects another club or legal target
- **THEN** normal reach or target distance SHALL update from the current server club data or selected world point
- **AND THEN** the pin distance SHALL remain the current situation's authoritative value.

#### Scenario: A completed shot does not displace the controls

- **WHEN** shot playback completes and result feedback appears
- **THEN** the dock SHALL show the previous result separately from the next shot's target measurements
- **AND THEN** primary controls SHALL remain in their compact responsive arrangement.

#### Scenario: Introductory aim hint is dismissed

- **WHEN** a valid new point is selected directly on the course for the first time in a play session
- **THEN** the introductory aiming hint SHALL stay dismissed through later shots and holes
- **AND THEN** an invalid or unchanged target interaction SHALL not dismiss it.

### Requirement: Availability-backed shot controls and click-first aiming

The play UI SHALL initialize and maintain its non-putting club, family, and shape selection from the current server-authored availability projection. It SHALL preserve a still-legal player selection and SHALL not submit a default combination that the projection marks unavailable. The server remains the final authority for submitted intents. The hole click/tap target is the normal aiming interaction; the UI SHALL retain accessible numerical X/Y precision controls under a compact disclosure and SHALL not render directional aim-nudge buttons.

#### Scenario: A recovery lie changes the legal default without removing legal choice

- **WHEN** the current lie makes a long club or ordinary technique unavailable and a legal recovery combination is projected
- **THEN** the controls select a legal club, family, and shape
- **AND THEN** a player may still choose any other combination that the current projection marks legal.

### Requirement: Expected shot-validation feedback is actionable

When the server rejects a submitted shot with an expected `BAD_REQUEST` validation error, the play UI SHALL display the safe validation message. It SHALL show generic retry feedback for network or unexpected failures and SHALL not expose implementation details from those failures.

#### Scenario: An invalid manual aim is explained

- **WHEN** a course interaction would select a point outside the server's planning envelope
- **THEN** the dock SHALL retain the last legal visible target
- **AND THEN** any out-of-envelope submission that reaches the API SHALL be rejected without resolving a stroke.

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

### Requirement: Tournament Emblem In Accepted Between-Round Review

The completed-round review SHALL display a verified tournament emblem in its existing upper-left identity area when a permanent catalogue ID is available. It SHALL retain the readable tournament name and location, photograph and fallback chain, scoring hierarchy, headline, history, leaderboard, actions and responsive immersive framing of the owner-accepted presentation. An absent, unknown or failed emblem SHALL retain the generic flag or text treatment.

#### Scenario: Review has a known permanent identity

- **WHEN** an eligible review identifies a mapped catalogue tournament
- **THEN** its approved emblem SHALL appear in the established branding area without displacing the accepted scoring and action composition

#### Scenario: Review has no usable artwork

- **WHEN** the identity is absent or unknown, or the image fails
- **THEN** its tournament name and established fallback SHALL remain legible

### Requirement: Broadcast End-of-Event Conclusion

When a pending playable tournament reaches its authoritative `DONE` phase, the play surface SHALL present a full-screen, responsive broadcast conclusion outside the career management shell. It SHALL preserve a restrained exit to the career interface and an immediately available Finish Event action using the existing completion and recovery flow. The conclusion SHALL use the written design specification in `docs/frontend/design-references/broadcast-end-of-event/design-specification.md` as its controlling visual and content reference, the approved tournament emblems and biome photographs as production assets, and the accepted between-round presentation as its established styling family. Illustrative image data SHALL NOT become application facts. The approved between-round review and other branded surfaces SHALL remain unchanged.

#### Scenario: Completed tournament opens the conclusion

- **WHEN** manual play, a granular simulation or Sim Event finishes the pending tournament, including a missed cut or resolved playoff
- **THEN** the same settled event SHALL open the conclusion without the sidebar, career header, persistent bankroll/rank indicators or unrelated management controls
- **AND THEN** leaving for the career interface SHALL keep the event pending until Finish Event is deliberately selected there or on the conclusion

#### Scenario: Sporting result and tournament identity

- **WHEN** the finished-event facts are available
- **THEN** the conclusion SHALL identify the tournament by authoritative name, tour/prestige, available course and location, season/week and approved permanent emblem where mapped
- **AND THEN** it SHALL display the player's outcome, final competition position with conventional tied notation where applicable, relative score, prize allocation, actual completed rounds against the scheduled round count, and compact final standings that identify the champion and retain the player when outside the leading competitors
- **AND THEN** unknown permanent identity or optional context SHALL fall back gracefully without inferring classification from event names or artwork

#### Scenario: Missed cut and comparable scores

- **WHEN** the player misses the cut
- **THEN** the conclusion SHALL use a subdued, non-punitive treatment and label the player's score as their completed participation, with unplayed rounds distinguished from played rounds
- **AND THEN** it SHALL use the authoritative cut line when available and SHALL NOT compare the player's shorter participation score with the champion's full-event score as an ordinary stroke deficit

#### Scenario: Ties, playoff and outright context

- **WHEN** a result includes tied positions or a resolved playoff
- **THEN** standings and editorial copy SHALL use competition-position tie notation, identify the sole champion from the authoritative result, and distinguish supported playoff recognition from an outright stroke margin
- **AND THEN** it SHALL omit unsupported margin or playoff claims instead of treating a zero-stroke regulation tie as an outright winning margin

#### Scenario: Outcome and prestige have distinct treatments

- **WHEN** the conclusion represents an ordinary or strong non-winning finish, a Development or regular Pro Tour win, a Signature win, a major win or a Pro Tour Championship win
- **THEN** the shared broadcast architecture SHALL vary meaningful hierarchy, typography, emblem prominence, atmosphere, accents or restrained entrance motion according to both the player's result and the event's authoritative prestige, beyond a headline or badge swap
- **AND THEN** a prestigious event SHALL retain its identity after a non-winning result, while a Pro Tour Championship win SHALL NOT imply a separate season-long title

#### Scenario: Prize and selective recognition precede career finalisation

- **WHEN** a prize allocation or reliable milestone is presented before Finish Event
- **THEN** the prize SHALL be described as a tournament allocation rather than credited funds, and at most one milestone SHALL be selected from the settled result and existing prior career history
- **AND THEN** updated bankroll/ranking, committed tour points/records, newly unlocked achievements and qualification or promotion SHALL NOT be claimed before finalisation

#### Scenario: Responsive and accessible conclusion

- **WHEN** the conclusion is viewed at about 1360 × 625 desktop, tablet, mobile portrait or short mobile landscape, with reduced motion or long names as applicable
- **THEN** essential identity, result, score, prize and Finish Event SHALL remain readable and accessible without horizontal overflow or clipped actions; ordinary desktop SHALL not require page scrolling for essentials
- **AND THEN** round and standings detail SHALL remain accessible through an appropriate contained or expandable presentation, with keyboard/touch access, contrast, safe-area handling and a usable overflow fallback for exceptional viewport or enlarged-text constraints
- **AND THEN** animation SHALL NOT delay actions or be required to understand the result

#### Scenario: Existing completion and restoration boundary remains intact

- **WHEN** the player refreshes the same live session, leaves to finish through the Hub, successfully finishes, crosses a season boundary, or must reconcile a lost or completed-unsaved Finish response
- **THEN** the existing pending-result restoration, duplicate protection, conflict-protected autosave, manual-retry limits, Hub/Season Review routing and recovery warnings SHALL remain in force
- **AND THEN** the conclusion SHALL NOT create a durable pending-DONE save checkpoint or change the approved between-round save/restore path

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

