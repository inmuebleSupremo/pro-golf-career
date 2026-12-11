# web-hole-visualization Specification

## Purpose
TBD - created by archiving change add-2d-hole-graphics. Update Purpose after archive.
## Requirements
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

### Requirement: Full-bleed Premium Gameplay Composition

Supported premium Generator 8 normal holes and physical putting SHALL render one continuous scenic viewport beneath the gameplay header, hole information, and command dock. The stage SHALL distinguish that viewport from the measured unobstructed gameplay-safe area. Its camera SHALL keep authoritative ball, cup or pin, target, and guidance readable in the safe area while preserving one projection and its inverse for pointer input. Interface controls SHALL intercept their own pointer events; decorative layers SHALL NOT block valid aiming. Legacy and unsupported presentations SHALL retain a valid stacked fallback.

#### Scenario: Premium play at wide and narrow viewports

- **WHEN** the player views a supported premium hole or physical green at a desktop or narrow viewport
- **THEN** the accepted renderer SHALL paint scenery behind translucent HUD and dock surfaces without a separate background image or scenic strip
- **AND THEN** the ball and target or cup SHALL remain visible outside the obstructed controls

#### Scenario: Aiming and overlays

- **WHEN** the player aims on the course or green after a viewport resize or shot transition
- **THEN** the SVG screen-to-world inverse SHALL select the matching authoritative coordinate
- **AND THEN** clicking a header, dock, or drawer control SHALL NOT change the aim

### Requirement: Parametric 2D Hole Rendering

The Play Event screen SHALL render a 2D graphical representation of the hole being played from the current hole's canonical geometry: its tee, active cup, playable boundary, and ordered terrain-region polygons. It SHALL not generate gameplay landforms from coarse dimensions, hazard flags, or a local layout seed. The rendering SHALL scale to any hole in any pool course without hand-authored layouts: changing canonical geometry SHALL change the rendered gameplay shape correspondingly. A client MAY still use stable local data for non-gameplay decoration only.

#### Scenario: A hole is drawn from canonical geometry

- **WHEN** the player is on a hole with canonical fairway, green, bunker, water, and playable-boundary polygons
- **THEN** the 2D view SHALL draw those landforms from their supplied vertices, with tee and cup in the supplied play direction

#### Scenario: Different holes render differently

- **WHEN** two holes have different canonical geometry
- **THEN** their 2D renders SHALL differ in length and layout accordingly, without a local terrain-layout generator

### Requirement: Faithful Representation of Mechanical Facts

The 2D layer SHALL be a truthful representation of the simulation and SHALL NOT contradict any resolved
mechanical fact. The hole's effective canonical terrain for the active event setup, active pin/cup position,
and each resolved shot's contact, final playable ball state, distance remaining, and penalty SHALL be
represented literally. The client SHALL NOT synthesize which flank a gameplay hazard occupies, dogleg lean,
hazard longitudinal position, fairway-width variation, or any other gameplay terrain. Presentation details not
represented by canonical geometry — vegetation scatter, texture, lighting, organic edge treatment, and camera
treatment — MAY be synthesized only when they cannot imply or obscure a different gameplay surface. Such
decoration SHALL be clipped to its owning canonical surface; vegetation that could read as an obstacle SHALL be
limited to authoritative tree terrain.

#### Scenario: The pin is drawn at its real position

- **WHEN** the active round's cup has a canonical position
- **THEN** the flag SHALL be drawn at that position

#### Scenario: Setup-specific terrain is drawn truthfully

- **WHEN** an event applies a non-neutral width setup
- **THEN** the 2D view SHALL draw the effective terrain polygons used by shot settlement rather than base-hole terrain polygons

#### Scenario: A water recovery is shown truthfully

- **WHEN** a resolved shot contacts water and settles at a legal recovery position
- **THEN** the animation SHALL show the water contact and the subsequent authoritative recovery position, and the shown penalty and distance remaining SHALL match the resolved outcome

#### Scenario: Decoration never overrides canonical terrain

- **WHEN** a cosmetic layer would visually suggest a surface different from canonical terrain
- **THEN** canonical terrain SHALL win and the cosmetic layer SHALL be suppressed, clipped, or restyled

#### Scenario: Parkland canopies remain inside tree terrain

- **WHEN** a parkland hole has one or more canonical `TREES` regions
- **THEN** the renderer SHALL derive any deciduous canopy decoration deterministically from the hole seed
- **AND THEN** it SHALL contain the visible canopy decoration within those supplied tree polygons
- **AND THEN** it SHALL not create canopy decoration in a fairway, green, bunker, water, or other terrain region

#### Scenario: Material treatment does not change a hazard boundary

- **WHEN** the renderer applies mowing, grass, sand, or water presentation to a canonical surface
- **THEN** the corresponding visible surface boundary SHALL remain the supplied canonical polygon
- **AND THEN** the renderer SHALL not imply a new carry, obstacle, lie, or penalty

### Requirement: Stable, Deterministic Hole Appearance

A given hole's gameplay landforms SHALL look the same every time it is rendered because they derive from
immutable canonical geometry, with only the permitted per-round cup position changing. Cosmetic decoration MAY
be derived deterministically from a stable per-hole decoration seed so a course's holes read as permanent,
designed venues; it SHALL not create or reshape a gameplay landform. Deterministic decoration that uses a
canonical region SHALL also incorporate that region's supplied vertices so a changed region cannot retain a
stale visual placement.

#### Scenario: A hole's gameplay layout is stable across rounds

- **WHEN** the same hole is played on different rounds of an event
- **THEN** its canonical fairway shape and hazards SHALL be identical, and only the permitted cup position and non-gameplay decoration variation MAY change

#### Scenario: Cosmetic layout is reproducible

- **WHEN** the same hole is rendered in two separate sessions
- **THEN** its deterministic cosmetic decoration SHALL be identical when given the same decoration seed

#### Scenario: Parkland treatment is reproducible

- **WHEN** the same parkland hole is rendered in two separate sessions with the same layout seed and canonical
  geometry
- **THEN** its material treatment and permitted canopy placements SHALL be identical

#### Scenario: Different canonical tree geometry changes decoration safely

- **WHEN** two otherwise equivalent holes supply different `TREES` polygons
- **THEN** the renderer SHALL derive decoration from the supplied polygons for each hole
- **AND THEN** neither render SHALL show tree decoration outside its own tree terrain

### Requirement: Biome-Styled Visual Themes

The 2D hole SHALL be styled using the host course's explicit world-policy-resolved family as well as its persisted classification. New-world Woodland SHALL use the Parkland theme with a denser Woodland vegetation variation; explicit Heathland SHALL retain the Heathland theme. Historical Woodland SHALL retain Heathland presentation. Links and Desert retain their themes; legacy Mountain uses Alpine and legacy Coastal uses the water-heavy Tropical theme.

Curated Pro event scene tokens can continue to use Mountain, Coastal, or Tropical independently of their generated host course's classification. Gameplay terrain and hazard boundaries SHALL still come only from canonical geometry.

#### Scenario: Theme follows the course classification

- **WHEN** a hole on a Links course and a hole on a Desert course are rendered
- **THEN** each SHALL use its biome theme — the Links hole with links styling, the Desert hole with desert styling

#### Scenario: Coastal renders as tropical

- **WHEN** a hole on a Coastal-classified course is rendered
- **THEN** it SHALL use the water-heavy Tropical theme

### Requirement: Premium Parkland V2 selection in normal play

Normal gameplay SHALL select the existing Premium Parkland V2 renderer for a live hole in the Parkland family (open Parkland or new Woodland variation), a Parkland-resolved scene type, matching supported Generator 8, 9 or 10 canonical provenance, and a valid canonical playable boundary. Supported Generator 10 Links, Heathland and Desert holes SHALL retain their established premium family renderers under matching provenance and valid canonical geometry; Heathland and Desert additionally require a valid green polygon. Generator 10 coastal Links holes SHALL retain the existing open-ocean presentation of their canonical ocean region. These renderers SHALL consume the supplied playing-hole geometry and layout seed without changing aiming, terrain classification, shot outcomes or save data. Unsupported provenance or incomplete geometry SHALL retain the Current canonical renderer when playable canonical geometry is available. Current, V1 and V2 comparison controls MAY remain available in development only.

#### Scenario: Supported Parkland hole plays with V2

- **WHEN** normal play displays an eligible Generator 8, 9 or 10 Parkland hole
- **THEN** the stage SHALL render Premium Parkland V2 from that hole's authoritative geometry
- **AND THEN** decorative property scenery SHALL not accept aim targets or affect shot resolution

#### Scenario: Woodland variation shares the accepted V2 renderer

- **WHEN** normal play displays a new-world Woodland hole eligible for Parkland V2
- **THEN** the same V2 renderer SHALL show denser deterministic canopies only within canonical tree regions and denser distant woodland outside the playable boundary
- **AND THEN** Open Parkland SHALL retain the accepted tree artwork, surfaces, lighting, targeting and gameplay while using fewer decorative crowns and larger managed grassland openings

#### Scenario: Desktop property access stays connected

- **WHEN** Premium Parkland V2 displays a generated hole on a sufficiently wide stage
- **THEN** its cart path SHALL follow a clear tee-to-green access route where one can avoid maintained surfaces and hazards, including on par-3 holes without fairway polygons
- **AND THEN** up to two authentic-scale neighbouring holes MAY appear only when each secondary cart path has a visible, clear junction with the active route
- **AND THEN** decorative property paths and neighbouring turf SHALL remain outside aiming and shot-resolution geometry

#### Scenario: Generator 10 retains accepted family presentation

- **WHEN** normal play displays a Generator 10 Parkland/Woodland, Links, Heathland or Desert hole with matching provenance and valid canonical geometry
- **THEN** its existing premium family renderer SHALL use the unchanged canonical surfaces, boundaries, hazards and layout seed
- **AND THEN** a coastal Links ocean SHALL retain its established open-ocean treatment

#### Scenario: Historical or unsupported hole retains Current

- **WHEN** normal play displays an unsupported older-generator hole, an incomplete hole, or a historical Woodland hole outside the supported Parkland family
- **THEN** the stage SHALL use the Current canonical renderer without changing the saved course

### Requirement: Shot Playback Animation

Each resolved shot SHALL be played back visually on the 2D hole using spatial settlement data: the ball travels from the authoritative pre-shot ball position to its sampled contact, then, when a penalty recovery or replay applies, visibly transitions to the resulting playable ball state. The final next-shot marker SHALL be on the authoritative settlement position and surface.

#### Scenario: A normal shot is animated to its result

- **WHEN** the simulation resolves a non-penalty player shot
- **THEN** the 2D view SHALL animate the ball from its authoritative origin to the contact/settlement position on the resolved surface

#### Scenario: A penalty recovery begins the next shot at settlement

- **WHEN** the simulation resolves a water drop or out-of-bounds replay
- **THEN** the 2D view SHALL retain the reported contact for playback and place the next-shot ball at the authoritative recovery or replay position

### Requirement: Flyover Introduction Per Hole

Each hole SHALL be introduced by a brief contextual card carrying the hole's identity (number, par, length) and the event's scene imagery, which SHALL recede to reveal the persistent 2D schematic as the play surface. The scene photograph SHALL serve this introductory and identity role rather than competing with the schematic during play.

#### Scenario: The intro precedes play

- **WHEN** the player reaches a new hole
- **THEN** a brief intro card showing the hole number, par, length, and scene imagery SHALL appear and then give way to the 2D hole for shot-by-shot play

### Requirement: Invertible canonical target mapping
The canonical SVG renderer SHALL provide tested project and unproject operations between canonical yard-space and SVG viewBox coordinates. For points in the interactive planning area, a project/unproject round trip SHALL remain within documented numerical tolerance.

#### Scenario: Pointer maps to selected aim point
- **WHEN** a user clicks or touches the canonical SVG
- **THEN** the viewBox coordinate is unprojected to a canonical aim point
- **AND THEN** rendering the target projects the same point back to the displayed location within tolerance.

### Requirement: Canonical trace playback
The canonical SVG renderer SHALL consume backend-authored `ShotTrace` values for visible shot playback. It MAY use frontend-owned timing/easing and a simple display interpolation from origin to contact, but that interpolation SHALL not be represented as or imply calculated ballistic flight.

#### Scenario: Playback uses authoritative endpoints
- **WHEN** canonical trace playback starts
- **THEN** its displayed start and contact positions SHALL be trace origin and trace contact
- **AND THEN** it SHALL not calculate a separate contact, lateral miss, or route from strategy.

### Requirement: Recovery/replay has distinct presentation
The canonical renderer SHALL present a trace transition as a labelled/styled rules recovery or replay, distinct from origin-to-contact display interpolation. It SHALL use trace final point as the resting ball location.

#### Scenario: Water relief is not animated as rollout
- **WHEN** a trace contains a water-drop transition
- **THEN** the renderer SHALL show water contact and legal drop as distinct semantic states
- **AND THEN** it SHALL not animate contact-to-drop as bounce, roll, or flight.

### Requirement: Synthetic flight authority retirement
Once all active playable holes use canonical geometry and trace playback covers normal shots, water, out of bounds, recovery, hole-out, and reduced motion, no live production play component SHALL depend on client-generated flight profiles, strategy/club trajectory mappings, carry-based club inference, synthetic bounce/spin/roll, or client-generated outcome placement.

#### Scenario: Canonical event has no synthetic fallback
- **WHEN** an active playable event renders a resolved shot
- **THEN** its presentation SHALL be driven by canonical geometry and its backend trace
- **AND THEN** it SHALL not fall back to synthetic flight authority that can disagree with resolver state.

### Requirement: Canonical roll playback
The canonical renderer SHALL consume optional backend-authored trace roll endpoints for a resolved shot. It MAY animate contact-to-roll-end as display timing, but SHALL not calculate roll distance, terrain response, or final placement client-side.

#### Scenario: Chip feedback uses trace roll
- **WHEN** a chip result includes an authoritative roll phase
- **THEN** playback SHALL show the returned contact and roll endpoint
- **AND THEN** the final marker SHALL use the returned final point.

### Requirement: Roll and recovery are visually distinct
Canonical playback SHALL distinguish calculated ground response from a rules-based recovery/replay transition through labels and styling, including reduced-motion presentation.

#### Scenario: Water never appears as roll
- **WHEN** a trace contains water contact and a recovery transition
- **THEN** the renderer SHALL show the rules transition distinctly
- **AND THEN** it SHALL not render contact-to-drop as a roll.

### Requirement: Contact versus final-state feedback
The renderer SHALL preserve separate semantic markers for first contact and final settled ball when they differ. It SHALL retain those facts in reduced-motion mode without relying on animation or colour alone.

#### Scenario: Release reaches a different final lie
- **WHEN** bounded resolver rollout changes the final settled point after playable contact
- **THEN** feedback SHALL identify contact and final ball as different authoritative states
- **AND THEN** it SHALL not infer either from carry/lateral or planning guidance.

### Requirement: Canonical airborne path playback
The canonical hole renderer SHALL render a trace's backend-authored ordered airborne path using frontend-owned timing and reduced-motion presentation only. It SHALL preserve origin, contact, roll, recovery/replay, and final-settlement semantics already required by the trace contract.

#### Scenario: Airborne path ends at first contact
- **WHEN** playback renders a trace with airborne samples
- **THEN** the moving ball's final airborne position SHALL be the trace contact marker
- **AND THEN** any roll or recovery/replay SHALL begin only after that point.

### Requirement: Authoritative post-contact roll is sequenced visibly
When `ShotTrace.roll` is present, the renderer SHALL sequence backend-authored airborne playback to authoritative
first contact, then visually interpolate only from `roll.from` to `roll.to`, then reveal the authoritative final
resting ball position. It SHALL expose a visible `Rolling` phase/status for the positive authoritative roll and make
the contact and final-settlement facts distinguishable when their positions differ. Timing and/or non-geometric
presentation emphasis SHALL make short positive releases comprehensible at normal whole-hole scale without enlarging
their physical distance, changing resolver endpoints, or manufacturing movement. It SHALL not reveal final position
while airborne or roll playback remains active. When roll is absent, playback SHALL finish at contact without
inventing rollout; an authoritative recovery/replay transition continues after contact according to the returned
trace and remains semantically distinct from roll.

#### Scenario: Roll trace plays airborne, contact, roll, final
- **WHEN** an observable trace contains airborne samples and authoritative roll
- **THEN** the presentation order SHALL be `airborne → contact → roll → final`
- **AND THEN** contact, roll endpoints, final point, score, and settlement SHALL remain backend-authored.

#### Scenario: Existing short releases remain perceptible without altered mechanics
- **WHEN** deterministic authoritative fixtures contain the existing positive-roll examples of a `0.75`-yard PITCH
  release or a `2.55`-yard CHIP release
- **THEN** the renderer SHALL expose distinct airborne, contact, visible `Rolling`, and final-settlement phases using
  only their returned contact, `roll.from`, `roll.to`, and final point
- **AND THEN** it SHALL retain distinguishable contact/final feedback and SHALL not render the final ball before the
  `Rolling` phase completes
- **AND THEN** it SHALL not enlarge the endpoint separation, change timing-dependent resolver facts, or calculate a
  replacement roll distance.

#### Scenario: Trace without roll does not manufacture ground motion
- **WHEN** an observable trace has no authoritative roll, including FULL, CONTROLLED, BUNKER, or a recovery trace
- **THEN** playback SHALL finish airborne travel at contact and SHALL not animate invented rollout.

#### Scenario: Recovery stays a rules transition rather than a roll
- **WHEN** a trace contains an authoritative recovery/replay transition and no `ShotTrace.roll`
- **THEN** the renderer SHALL present the returned transition after contact without a `Rolling` status or
  contact-to-final ground-roll animation.

### Requirement: Playback releases canonical targeting at completion
The canonical-hole renderer SHALL reject target selection only while its authoritative result playback is active.
After non-holing playback clears, it SHALL accept pointer selection as canonical `AimPoint` input from the current
rendered ball position; showing or clearing a trace SHALL not change backend ball state.

#### Scenario: Result trace no longer blocks the next target
- **WHEN** a non-holing result playback has completed
- **THEN** selecting the canonical hole SHALL emit a new `AimPoint`
- **AND THEN** the previous result's textual feedback MAY remain visible without retaining input-blocking playback.

### Requirement: Playback samples are not terrain authority
The renderer SHALL not test sampled airborne points against rendered terrain or imply that passing over a displayed feature changed the resolved outcome. It SHALL not represent samples as future collision authority.

#### Scenario: Path crosses a rendered hazard before contact
- **WHEN** a returned airborne path visually crosses a rendered hazard before its contact point
- **THEN** the renderer SHALL preserve the resolver's returned contact and settlement facts
- **AND THEN** it SHALL not invent a collision, splash, penalty, or recovery.

### Requirement: Condition-sensitive release is rendered from authoritative trace facts
For an observable eligible ground response, the canonical renderer SHALL show the backend-authored airborne path to first contact, the authoritative roll segment, and the final ball position in that order. It SHALL not calculate firmness, release distance, boundary intersection, final surface, or final placement locally.

#### Scenario: Firm and soft playback uses distinct returned endpoints
- **WHEN** otherwise equivalent firm and soft observable results return distinct authoritative roll endpoints
- **THEN** playback SHALL display each returned contact-to-roll endpoint and final point
- **AND THEN** it SHALL not replace either endpoint with a client-derived condition response.

#### Scenario: Ordinary boundary changes final lie visibly
- **WHEN** an authoritative permitted release finishes on a different ordinary playable surface from first contact
- **THEN** the renderer SHALL preserve distinct contact and final markers on their returned canonical positions
- **AND THEN** the next-shot marker SHALL use the resolver-authored final position and lie.

### Requirement: Clamped release remains distinguishable from recovery
When first-milestone boundary policy clamps an eligible release before a second or non-playable boundary, playback SHALL present the returned ground segment and final point as ordinary resolver-authored release, not as water relief, out-of-bounds replay, bounce, or invented hazard collision.

#### Scenario: Hazard-adjacent release does not create cosmetic recovery
- **WHEN** a trace returns a clamped release before a water or out-of-bounds boundary and contains no recovery transition
- **THEN** the renderer SHALL not show a splash, penalty, drop, replay, or contact-to-final rules transition
- **AND THEN** it SHALL leave all scoring and final-state meaning to the returned outcome.

### Requirement: Links canonical-hole visual treatment
The playable canonical-hole renderer SHALL give Links holes an open fescue-and-dune visual identity distinct from Parkland, with exposed-turf fairways, muted greens and pot-bunker styling. Every rendered playing surface, bunker, water feature and tree region SHALL derive from backend canonical geometry; non-playable landscape texture SHALL NOT be represented as a gameplay hazard.

#### Scenario: Ordinary generated Links hole
- **WHEN** a V5 Links hole is rendered from its canonical terrain regions
- **THEN** the renderer SHALL distinguish fairway, rough, deep rough, green, bunker and any present water or tree regions with Links-specific materials
- **AND THEN** its aiming and shot feedback SHALL continue using the canonical projection and backend-authored positions.

#### Scenario: Links background contains decorative dune texture
- **WHEN** dune contours or distant fescue are shown beyond the canonical playable boundary
- **THEN** they SHALL remain presentation-only landscape context
- **AND THEN** they SHALL not add a playable surface, obstacle or hazard to the simulation.

### Requirement: Automatic playable camera selection

The tournament stage SHALL select its playable camera automatically from the displayed authoritative ball state and canonical green geometry. An eligible `PHYSICAL_V1` ball on `GREEN` SHALL use Putting regardless of distance to the cup. Otherwise, a ball on `FAIRWAY`, `FRINGE`, `FIRST_CUT`, `PRIMARY_ROUGH`, `DEEP_ROUGH`, `BUNKER`, `WASTE_AREA`, `RECOVERY_AREA`, or playable `TREES` SHALL use Around the Green when outside the green polygon and at most 40 yards from its boundary. `TEE_BOX` SHALL use Full Hole. Other off-green balls beyond 40 yards SHALL use Full Hole. Club, technique, aim, device size, and previously selected camera SHALL not change settled-state eligibility or legal shot options.

#### Scenario: Fairway ball close to the green

- **WHEN** a settled fairway ball is 40 yards or less from the target green boundary and has supported rendering geometry
- **THEN** the stage SHALL use Around the Green even if Full Hole art uses the Current presentation

#### Scenario: Tee and distant ball

- **WHEN** the lie is `TEE_BOX` or an off-green ball is more than 40 yards from the green boundary
- **THEN** the stage SHALL use Full Hole

#### Scenario: Putting takes precedence

- **WHEN** the ball is on `GREEN` and the existing physical putting eligibility is satisfied
- **THEN** the stage SHALL use Putting without a distance limit

#### Scenario: Device parity

- **WHEN** the same settled hole is shown at desktop and mobile widths
- **THEN** the selected camera SHALL be identical while each view retains its established framing

### Requirement: Safe camera fallback

Around the Green SHALL use canonical ball, cup, green, fringe, and playable-boundary geometry and a supported terrain family. When required data is unavailable, invalid, or unsupported, it SHALL retain a safe Full Hole fallback with an identifiable reason. It SHALL not invent geometry or modify the putting policy, shot mechanics, or eligible techniques.

#### Scenario: Unsupported green rendering data

- **WHEN** an off-green ball is within 40 yards but required short-game geometry is invalid or unavailable
- **THEN** the stage SHALL retain Full Hole and identify the fallback reason

### Requirement: Camera handoff after authoritative playback

The stage SHALL preserve the originating camera through its existing shot trace, physical putt trajectory, and result observation timing. After playback completes, it SHALL select a camera from the resulting authoritative ball state, including green arrival, off-green putt results, shots that finish farther from the green, penalty relief, and loading or resuming play. The shot information shown with the camera SHALL use the same displayed ball lie and position.

#### Scenario: Approach reaches green

- **WHEN** a Full Hole or Around the Green shot settles on the putting surface
- **THEN** its originating camera SHALL remain through authoritative playback
- **AND THEN** Putting SHALL appear after the existing playback handoff

#### Scenario: Recovery moves the ball away

- **WHEN** a shot settles at a penalty relief position beyond 40 yards from the green boundary
- **THEN** the originating camera SHALL remain through playback
- **AND THEN** Full Hole SHALL appear for the next shot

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

