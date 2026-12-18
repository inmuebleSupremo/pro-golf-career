# graphql-api Specification

## Purpose
TBD - created by archiving change add-graphql-read-api. Update Purpose after archive.
## Requirements
### Requirement: GraphQL API Surface

The application SHALL expose a schema-first GraphQL API over the world engine, served through Spring GraphQL, as the primary API surface. It SHALL make an interactive GraphiQL explorer available for manual use. All GraphQL types, resolvers, and mapping SHALL live in the application layer; the simulation core SHALL remain free of any API or framework dependency.

#### Scenario: The GraphQL endpoint is served

- **WHEN** the application is running
- **THEN** a GraphQL endpoint SHALL accept queries and mutations defined by the schema, and the GraphiQL explorer SHALL be reachable

#### Scenario: The engine stays framework-free

- **WHEN** the API is built
- **THEN** every GraphQL resolver, DTO, and schema file SHALL reside in the application layer and the simulation core SHALL contain no API/framework import

### Requirement: Engine Type Isolation

The GraphQL schema SHALL expose only application-layer DTO types. No raw simulation-engine record or entity (for example a golfer, a leaderboard entry, a schedule entry, a sponsorship offer, or a shot situation) SHALL appear as a GraphQL type or as a resolver return type; the application SHALL map engine read types to DTOs at the API edge.

#### Scenario: A leaderboard is projected to a DTO

- **WHEN** a query returns the field leaderboard for a session with a pending player event
- **THEN** each row SHALL be an application DTO carrying the golfer's identity (id and name) and standing, not the engine's golfer object

#### Scenario: No engine type leaks into the schema

- **WHEN** the GraphQL schema is inspected
- **THEN** it SHALL contain no type whose shape is a simulation-engine record; only application DTOs SHALL be present

### Requirement: World Lifecycle Mutations

The API SHALL let a client create and advance world sessions. It SHALL create a session from a seed, optionally with an explicit world configuration. Advance Week SHALL return world status; Sim Season SHALL return a session-scoped season-advance operation with its request id, starting season, state and completed season when available.

#### Scenario: A world is created from a seed

- **WHEN** a client runs the create-world mutation with a seed and no configuration
- **THEN** a new session SHALL be created with the engine's default configuration and its id and initial status SHALL be returned

#### Scenario: A world is created with an explicit configuration

- **WHEN** a client runs the create-world mutation with a seed and a configuration input
- **THEN** a new session SHALL be created honoring the supplied configuration fields, with unset fields taking engine defaults

#### Scenario: A week is advanced

- **WHEN** a client runs the advance-week mutation for a known session id outside an active season simulation
- **THEN** the session SHALL advance according to the existing week rules and the returned world status SHALL reflect its new season and week

### Requirement: Season Advance Operation Outcome And Reconciliation

Sim Season SHALL register an operation for the owner and session before advancing the world. The same request id and starting season SHALL return the existing operation without advancing again. A different request SHALL NOT start while an operation is running, failed or completed without a saved checkpoint. The operation-status query SHALL expose the latest operation without waiting for the long-running world lock, so a client whose mutation response times out can discover its outcome. Successful gameplay followed by a durable autosave SHALL report `COMPLETED`; successful gameplay whose autosave fails or is rejected SHALL report `COMPLETED_UNSAVED` with the completed season. A gameplay failure SHALL remain distinct from either completion outcome.

#### Scenario: Completed season is durably checkpointed

- **WHEN** Sim Season finishes gameplay and its automatic checkpoint succeeds
- **THEN** the operation SHALL report `COMPLETED` and the autosave SHALL contain the completed season

#### Scenario: Completed season has no accepted checkpoint

- **WHEN** Sim Season finishes gameplay but its automatic checkpoint is rejected or fails
- **THEN** the operation SHALL report `COMPLETED_UNSAVED` and the completed season SHALL remain available in the live session
- **AND THEN** a new Sim Season submission SHALL NOT replay or advance that session again

#### Scenario: Lost mutation response is reconciled

- **WHEN** the season-advance response times out or its connection is interrupted while the backend operation continues
- **THEN** the client SHALL be able to query the session's operation and distinguish running, durably completed, completed-but-unsaved and failed outcomes
- **AND THEN** repeating the original request id SHALL NOT advance another season

### Requirement: World Status Query

The API SHALL serve a read-only status of a world session by id, reflecting the engine's current state: the season, the week, the active population size, and whether the session is paused awaiting a player event.

#### Scenario: Status is read for a known session

- **WHEN** a client queries the world status for a known session id
- **THEN** the API SHALL return the current season, week, active population, and pending-player-event flag from the engine

### Requirement: Read Model Queries

The API SHALL expose the engine's player-facing read model as queries keyed by session id: the player's reviewable schedule, career-goal progress, the world's Hall-of-Fame inductions, and the player's pending sponsorship, staff, and equipment decisions. Each SHALL project engine read types into DTOs. When no player is assigned or no data exists, a query SHALL return an empty result rather than an error.

#### Scenario: The player schedule is read

- **WHEN** a client queries the player schedule for a session with an assigned player
- **THEN** the API SHALL return each eligible upcoming event as a DTO with its week, tour tier, prestige, and entered status

#### Scenario: Career goals report live progress

- **WHEN** a client queries career goals for a session whose player has chosen goals
- **THEN** the API SHALL return each goal as a DTO with its current value, target, and achieved status evaluated from live state

#### Scenario: Pending decisions are listed

- **WHEN** a client queries pending sponsorship, staff, or equipment offers for a session
- **THEN** the API SHALL return the current pending offers as DTOs, or an empty list when there are none

#### Scenario: Hall-of-Fame inductions are read

- **WHEN** a client queries the Hall of Fame for a session
- **THEN** the API SHALL return each induction as a DTO with the inducted golfer, the season, and the induction score

### Requirement: Playable Event Read Queries

The API SHALL expose the read side of a paused player event by session id: the current shot situation, the live event leaderboard, and whether the player made the cut. When the session is not paused at a player event, these queries SHALL return an empty/absent result rather than an error.

#### Scenario: The current situation is read during a pending event

- **WHEN** a client queries the current shot situation for a session paused at a player event
- **THEN** the API SHALL return the situation as a DTO describing the hole, distance, lie, and shot context

#### Scenario: Reads are safe off-event

- **WHEN** a client queries the current situation or leaderboard for a session that is not paused at a player event
- **THEN** the API SHALL return an absent/empty result and SHALL NOT raise an error

### Requirement: Saved Games Query

The API SHALL list the stored saved games as DTOs, newest first, each carrying the save's metadata. It SHALL expose optional saved golfer name, current tour tier, and career lineage ID alongside the existing fields; absent historical values SHALL remain null.

#### Scenario: Saves are listed

- **WHEN** a client queries the list of saves
- **THEN** the API SHALL return each stored save's metadata as a DTO, including available golfer identity, tour, and lineage fields

### Requirement: Error Classification

The API SHALL translate known engine-boundary failures into typed GraphQL errors rather than opaque server errors. A request naming an unknown world session SHALL yield a not-found-classified error, and a read for an unknown save SHALL likewise be not-found-classified. Save revision or autosave-generation conflicts SHALL be classified as `CONFLICT`. A player event whose gameplay completed but whose checkpoint failed SHALL instead be classified as `COMPLETED_UNSAVED`, distinct from both a gameplay failure and a durable completion.

#### Scenario: An unknown session is queried

- **WHEN** a client queries or mutates using a session id that does not exist
- **THEN** the API SHALL return a GraphQL error classified as not-found, not an opaque internal error

### Requirement: Player-Control Mutations

The API SHALL expose the player's standing management decisions as mutations, each delegating to the world engine: designate or create the player golfer, set the development focus, set resting, skip or re-enter a scheduled event, set career goals, and accept a pending sponsorship, hire or release staff, and buy a pending equipment upgrade. Creating a player SHALL return the new golfer's id; the other decisions SHALL confirm success.

#### Scenario: A custom player is created

- **WHEN** a client runs the create-player mutation with an identity and archetype for a session
- **THEN** a human-controlled golfer SHALL be created and admitted, and its new id SHALL be returned

#### Scenario: Career goals are set and then read back

- **WHEN** a client sets the player's career goals via mutation and then queries career goals
- **THEN** the chosen goals SHALL be reflected with their live progress

#### Scenario: A pending decision is accepted

- **WHEN** a client accepts a pending sponsorship, hires a pending staff candidate, or buys a pending equipment upgrade by index
- **THEN** the engine SHALL apply the decision when affordable/valid and the corresponding pending list SHALL no longer contain it

### Requirement: Playable-Event Mutations
The API SHALL let the player play or sim their paused event: play the current shot with a ball-strike intent, sim the current shot, sim the rest of the current hole, round, or event, and complete the finished event. Playing or visibly simming one canonical shot SHALL return its resolved outcome and materialized trace; completing the event SHALL resume the paused week, and a successful automatic checkpoint SHALL allow the mutation to return world status. Playing SHALL authorize the session and reject stale intents before a stroke is resolved. Completion of one pending event, its result feed and its automatic checkpoint SHALL be serialized on that session's world lock so concurrent Finish Event requests cannot record or checkpoint the same event twice.

#### Scenario: Stale intent contains no trace
- **WHEN** a client submits a stale ball-strike revision
- **THEN** the typed stale result SHALL have no outcome and no trace
- **AND THEN** no spatial or scoring state changes.

#### Scenario: Concurrent Finish Event requests complete once

- **WHEN** two Finish Event requests reach the same session while one finished player event is pending
- **THEN** at most one SHALL complete and record that event, and the other SHALL be rejected after the pending event is cleared
- **AND THEN** the rejected request SHALL NOT attempt another autosave

#### Scenario: Player event completes without an accepted checkpoint

- **WHEN** Finish Event completes gameplay but its automatic checkpoint is rejected or fails
- **THEN** gameplay SHALL remain completed, and GraphQL SHALL return a `COMPLETED_UNSAVED`-classified error instead of a successful world status
- **AND THEN** a further Finish Event request SHALL NOT replay the completed result

### Requirement: Persistence-Write Mutations

The API SHALL expose durable-save writes as mutations: save a session under a save id, load a save into a new session, and delete a save. Loading SHALL return the restored session's status (including its new session id) so the client can continue; saving and deleting SHALL confirm success.

#### Scenario: A session is saved and loaded

- **WHEN** a client saves a session under an id and later loads that id
- **THEN** a new session SHALL be created from the save and its returned status SHALL reflect the saved season and week

#### Scenario: An unknown save is loaded

- **WHEN** a client loads or deletes a save id that does not exist
- **THEN** the API SHALL return a not-found-classified GraphQL error

### Requirement: Mutation Input Types
The API SHALL accept structured inputs for mutations that need them: ball-strike intent (catalogue club, absolute aim point, expected shot revision) and career goal (goal type with optional target). Enum-valued arguments SHALL be supplied as enum names and resolved at the API edge; an unrecognized name SHALL yield a client-error-classified GraphQL error.

#### Scenario: A ball-strike intent input is honored
- **WHEN** a client supplies a valid current ball-strike intent
- **THEN** the engine SHALL resolve the shot using that club and literal aim point.

#### Scenario: An unrecognized enum name is rejected
- **WHEN** a client supplies an enum-valued argument whose name is not valid
- **THEN** the API SHALL return a client-error-classified GraphQL error naming the bad value.

### Requirement: Client-Error Classification

The API SHALL translate client-fault engine failures into a client-error (bad-request) classified GraphQL error rather than an opaque internal error. These include acting with no player assigned, acting off-event, an out-of-range pending-offer index, and an invalid enum argument. The not-found classification for unknown sessions and saves SHALL be retained.

#### Scenario: An out-of-range index is rejected

- **WHEN** a client accepts a pending offer at an index outside the pending list
- **THEN** the API SHALL return a bad-request-classified GraphQL error, not an opaque internal error

### Requirement: Owned-Equipment Read Queries

The API SHALL expose, keyed by session id, the player's owned equipment and current tournament loadout: `playerEquipment` returns every item the player owns across all categories, and `playerLoadout` returns the item currently selected in each category. Both SHALL project to the equipment DTO and SHALL return an empty result when no player is assigned rather than an error.

#### Scenario: Owned equipment is listed

- **WHEN** a client queries the player's equipment for a session with an assigned player
- **THEN** the API SHALL return each owned item as a DTO with its name, category, quality, cost, and characteristics

#### Scenario: The current loadout is read

- **WHEN** a client queries the player's loadout for a session with an assigned player
- **THEN** the API SHALL return the item currently selected in each equipment category

#### Scenario: Reads are empty without a player

- **WHEN** a client queries the player's equipment or loadout for a session with no assigned player
- **THEN** the API SHALL return an empty result and SHALL NOT raise an error

### Requirement: Loadout Selection Mutation

The API SHALL let the player switch the tournament loadout to an already-owned item, addressed by its category and name. The mutation SHALL resolve the named owned item and equip it in that category, confirming success. Naming an item the player does not own SHALL yield a client-error-classified GraphQL error.

#### Scenario: An owned item is equipped

- **WHEN** a client runs the select-loadout mutation with the category and name of an item the player owns
- **THEN** the engine SHALL set that category's loadout slot to the item, and a subsequent loadout query SHALL reflect it

#### Scenario: An unowned item is rejected

- **WHEN** a client runs the select-loadout mutation with a category and name the player does not own
- **THEN** the API SHALL return a bad-request-classified GraphQL error, not an opaque internal error

### Requirement: Playing Hole Geometry Query

The API SHALL expose a read-only query returning the geometry of a hole being played in the player's pending event, as an application DTO. The DTO SHALL carry the load-bearing facts needed to render the hole faithfully: the hole number and par, its length, its fairway and green dimensions, its elevation change, whether it carries a greenside bunker, water, and trees, the active round's pin lateral (and depth) offset, the host course's environment classification, and a stable layout seed for deterministic cosmetic placement. The query SHALL NOT mutate state, and no simulation-engine record SHALL appear as a GraphQL type.

#### Scenario: A playing hole's geometry is returned

- **WHEN** a client queries the geometry of a hole in the pending event
- **THEN** the API SHALL return a DTO with the hole's par, length, fairway and green dimensions, elevation, hazard flags, active-round pin offset, course type, and layout seed

#### Scenario: The pin reflects the active round

- **WHEN** the geometry for the same hole is queried for two different rounds of the event
- **THEN** the returned pin lateral (and depth) SHALL reflect each round's pin, while the hole's dimensions and hazard flags SHALL be identical across the rounds

#### Scenario: No engine type leaks

- **WHEN** the GraphQL schema is inspected for the playing-hole query
- **THEN** its return type SHALL be an application DTO, not a simulation-engine record such as `GeneratedHole` or `PinPosition`

#### Scenario: The layout seed is stable

- **WHEN** the geometry for the same hole is queried in two separate sessions of the same world
- **THEN** the returned layout seed SHALL be identical, so the client's synthesized layout is reproducible

### Requirement: Reachable Surfaces On The Shot Situation

The shot-situation projection SHALL additionally expose the current shot's reachable surface profile — the ordered distance bands the shot could find, each partitioned into lateral surface regions (a surface kind and its cumulative lateral extent from the centre outward) — as application DTO data, so the client can render a truthful shot-preview overlay rather than inventing reachable hazards. This SHALL be derived from the same reachable profile the simulation uses to resolve the shot, and SHALL NOT expose any engine record.

#### Scenario: The shot situation carries its reachable surfaces

- **WHEN** a client queries the current shot situation for a pending event
- **THEN** the situation SHALL include an ordered list of reachable distance bands, each with its lateral surface regions, spanning the shot's reach range contiguously

#### Scenario: Reachable surfaces match the resolver's profile

- **WHEN** the reachable surfaces reported for a shot are compared to the profile the simulation resolves that shot against
- **THEN** they SHALL describe the same surfaces, so a surface shown as reachable is one the shot could actually find

### Requirement: Canonical Playing-Geometry Read Model

The GraphQL API SHALL expose an authenticated, session-scoped read model for the current playable hole's **effective** canonical geometry and spatial state. The MVP SHALL add `PlayingHole.geometry` with `tee`, active `cup`, `playableBoundary`, and ordered `regions { surface, boundary }`; `PlayingHole.ball { position, lie }`; and `ShotOutcome.settlement { contact { position, surface }, recoveryPosition, recoveryKind, ball }`. Points SHALL be finite local-yard `{ x, y }` coordinates and all boundary/region lists SHALL use the canonical non-repeated, counter-clockwise polygon order. For an event with a non-neutral course setup, `PlayingHole.geometry` SHALL be the exact setup-specific geometry used by the active hole model for shot settlement. Existing coarse `PlayingHole` fields MAY remain as overview compatibility fields but SHALL NOT be a terrain-rendering source. It SHALL not expose simulation-engine records, SVG markup, rendering instructions, a path/corridor encoding, or a terrain-mutation API.

#### Scenario: Current geometry is projected faithfully

- **WHEN** a player queries the current playable hole during a pending event
- **THEN** the response SHALL contain DTO geometry and spatial state that match the engine's effective canonical terrain and current playable ball state

#### Scenario: Non-neutral setup geometry is projected faithfully

- **WHEN** the pending event applies a non-neutral width setup
- **THEN** the returned terrain regions and playable boundary SHALL match the setup-specific geometry used to resolve that hole

#### Scenario: Geometry is absent off-event

- **WHEN** a client queries canonical playing geometry without a pending playable event
- **THEN** the API SHALL return an absent result according to the existing playable-event read convention and SHALL NOT fabricate terrain

#### Scenario: Engine types remain isolated

- **WHEN** the GraphQL schema and resolver signatures are inspected
- **THEN** canonical geometry and ball state SHALL be represented only by application DTOs, not simulation-engine types

### Requirement: Ball-strike GraphQL contract
The GraphQL API SHALL expose a dedicated ball-strike intent input with a catalogue club ID, absolute aim-point coordinates, and expected opaque shot revision. It SHALL not expose engine-only decision objects as the public contract.

#### Scenario: Intent mutation is validated
- **WHEN** a client submits malformed coordinates, an unknown club, or an out-of-envelope point
- **THEN** the API returns a validation error without resolving a stroke.

### Requirement: Planning guidance projection
The GraphQL API SHALL expose a coherent current-shot planning projection containing canonical ball state, revision, aim envelope, club/reach guidance, and SAFE/PRIMARY/AGGRESSIVE defaults.

#### Scenario: Reach warning is not a server rejection
- **WHEN** guidance reports a selected point beyond approximate club reach
- **THEN** the client can show a warning
- **AND THEN** a point inside the aim envelope remains submittable.

### Requirement: Stale-shot conflict contract
The API SHALL return a distinct retryable stale-shot result when expected revision does not match current round state, without leaking internal mutation details.

#### Scenario: Client refreshes after stale intent
- **WHEN** a stale-shot result is returned
- **THEN** the client can request the latest planning projection before retrying.

### Requirement: Shot trace projection
The GraphQL API SHALL expose an optional `ShotOutcome.trace` for observable canonical shots. The projection SHALL include factual club identity, origin, intended aim point, contact with surface, optional non-flight transition, and final legal point. It SHALL reuse established point/contact representations where practical and SHALL retain `ShotSettlement`.

#### Scenario: Observable ball strike returns trace and settlement
- **WHEN** an authorized client resolves a current canonical ball-strike intent
- **THEN** its outcome SHALL expose the trace that arose from that exact intent and resolution
- **AND THEN** trace final point SHALL agree with `settlement.ball.position`.

#### Scenario: Historical or summary result may have no trace
- **WHEN** an outcome was resolved without trace materialization or predates trace support
- **THEN** its trace field MAY be null
- **AND THEN** existing outcome and settlement consumers SHALL remain valid.

### Requirement: Transition projection is explicitly non-flight
The API SHALL project recovery/replay as an optional trace transition with kind, source contact point, and legal destination. It SHALL not encode this transition as a flight path.

#### Scenario: Out-of-bounds is distinct from endpoint travel
- **WHEN** a shot contacts out of bounds and settlement replays from a legal point
- **THEN** the API SHALL expose the out-of-bounds contact and replay transition
- **AND THEN** the client can distinguish it from ordinary travel to final point.

### Requirement: Additive ball-strike family input
The GraphQL ball-strike input SHALL accept an additive shot-family value using engine enum names. For compatible callers that omit it, the API boundary MAY supply `FULL`; the engine SHALL receive a non-null family.

#### Scenario: Legacy-compatible omission becomes full swing
- **WHEN** an otherwise valid legacy ball-strike request omits shot family
- **THEN** the API SHALL map it to `FULL`
- **AND THEN** it SHALL not expose internal execution values.

### Requirement: Policy-aware putting API
The API SHALL expose the backend-authored event putting policy. `LEGACY` SHALL retain dedicated `playPutt(expectedShotRevision)` for minimal `PuttIntent` submission. `PHYSICAL_V1` SHALL expose a distinct physical-putt mutation accepting only intended direction, intended roll feet, and expected shot revision; its result SHALL include the authoritative physical trajectory, final position, and holed outcome. The current playable-hole projection MAY expose read-only solver-derived GreenSurface slope samples and contours for physical presentation. The API SHALL not accept a client-authored surface, trajectory, final position, or capture result.

#### Scenario: Green uses putting operation rather than ball strike
- **WHEN** current lie is GREEN in a `LEGACY` event and a client submits a current expected revision through `playPutt`
- **THEN** the API SHALL resolve the existing putting route
- **AND THEN** it SHALL not require or infer a `BallStrikeIntent`.

#### Scenario: Physical route is explicit and authoritative

- **WHEN** current lie is GREEN in a `PHYSICAL_V1` event and a client submits valid physical intent at the current revision
- **THEN** the API SHALL resolve the physical putting route and return the solver's trajectory and outcome
- **AND THEN** a physical request outside that policy SHALL be rejected without a stroke.

### Requirement: Explicit Event Putting-Policy API

The authenticated API SHALL expose an owner-authorized way to set an eligible unstarted scheduled event's putting policy. Newly created and historical events SHALL remain `LEGACY` unless explicitly assigned `PHYSICAL_V1`. The mutation SHALL reject unknown, started, or otherwise ineligible events without a partial policy change.

#### Scenario: Explicit activation does not alter unrelated events

- **WHEN** an owner sets one eligible future event to `PHYSICAL_V1`
- **THEN** that event's policy read model SHALL report `PHYSICAL_V1`
- **AND THEN** other scheduled and historical events SHALL retain their recorded policy.

### Requirement: Authoritative family validation
The API SHALL reject invalid lie/club/family combinations before resolving a stroke. A rejected or stale submission SHALL contain no outcome, trace, roll, or state change.

#### Scenario: Invalid bunker full shot is rejected
- **WHEN** a client submits FULL from a bunker in the first-slice ruleset
- **THEN** the API SHALL return a client-classified validation error
- **AND THEN** no stroke or trace SHALL be created.

### Requirement: Family guidance projection
The current shot situation SHALL expose server-derived family availability for the current lie and selectable club, including concise disabled reasons. It SHALL not expose carry caps, variance multipliers, or rollout tuning controls.

#### Scenario: UI can explain unavailable family
- **WHEN** a selected club is not compatible with PITCH
- **THEN** guidance SHALL mark PITCH unavailable with an explanation
- **AND THEN** the client need not infer rules from club names.

### Requirement: Trace roll projection
Observable shot results SHALL project optional authoritative roll facts separately from recovery/replay transition, along with contact and final settled state.

#### Scenario: Recovery remains non-flight
- **WHEN** water or out-of-bounds settlement occurs
- **THEN** the result SHALL project recovery/replay transition when applicable
- **AND THEN** it SHALL not project that rules move as a roll phase.

### Requirement: Explicit Pin-Policy Adoption API

The authenticated GraphQL API SHALL expose a narrowly scoped owner-authorized read/mutation contract for a career's pin-placement policy. The read projection SHALL identify the current future-schedule policy and whether adoption is currently permitted. The mutation SHALL explicitly adopt V5 only at a clean event boundary, return the resulting policy status, and make no other career-management change. It SHALL reject a pending-event request without partial state mutation and SHALL be idempotent once V5 already governs all eligible future events.

#### Scenario: Owner adopts V5 at a clean boundary

- **WHEN** the owning player invokes the explicit adoption mutation with no event pending
- **THEN** the response SHALL report V5 as the future policy
- **AND THEN** subsequent policy reads SHALL agree

#### Scenario: Pending event blocks adoption

- **WHEN** the owning player invokes adoption while an event is pending
- **THEN** the API SHALL return a client-classified error and leave policy provenance unchanged

### Requirement: GraphQL exposes additive shape and airborne trace contracts
The GraphQL API SHALL accept an additive `shotShape` on `BallStrikeIntentInput`, project server-derived shape availability in shot guidance, and expose an optional airborne path on `ShotTrace`. Each airborne point SHALL contain normalized progress, canonical position, and derived height. Schema types SHALL remain application DTOs and the API SHALL not expose a client-authored trajectory or simulation-engine record.

#### Scenario: Legacy-shaped input remains compatible
- **WHEN** an existing client omits `shotShape` from a valid ball-strike input during the compatibility period
- **THEN** the API boundary SHALL submit `STRAIGHT`
- **AND THEN** the engine SHALL receive a complete intent.

#### Scenario: Trace path preserves contact identity
- **WHEN** an observable ball strike returns an airborne path
- **THEN** the final returned airborne point position SHALL equal `trace.contact.position`
- **AND THEN** its progress and height SHALL be respectively `1` and `0`.

### Requirement: GraphQL player handedness is additive and compatible
The GraphQL golfer-creation input SHALL accept nullable handedness and default an omitted value to `RIGHT`. The player-profile read model SHALL expose resolved handedness. Both values SHALL be application DTO/schema fields; handedness SHALL have no GraphQL control surface beyond player identity creation and read projection.

#### Scenario: Legacy creation caller defaults safely
- **WHEN** an existing creation caller omits handedness
- **THEN** the API SHALL create a `RIGHT`-handed player
- **AND THEN** existing caller inputs and response semantics SHALL remain compatible.

### Requirement: GraphQL exposes read-only effective wind observation
The GraphQL play read model SHALL expose the active hole's backend-authored effective canonical wind-flow vector and
its magnitude. Direction SHALL mean where the wind flows toward in canonical hole coordinates; strength SHALL use
the documented effective resolver wind units. This projection SHALL be informational only and SHALL not accept
client-authored wind, drift, carry, flight, contact, or settlement values.

#### Scenario: Wind projection is signed and non-geographic
- **WHEN** the active hole has effective wind flow
- **THEN** GraphQL SHALL return its signed canonical components and magnitude
- **AND THEN** it SHALL not label the direction as geographic north, a compass heading, or an authoritative flight prediction.

### Requirement: Structured strategic guidance projection

The current-shot GraphQL planning projection SHALL expose an additive ordered collection of backend-authored strategic guidance options. Each option SHALL identify its role, literal aim point, suggested legal club/family, and concise qualitative route/exposure explanation. The API SHALL not expose client-authored terrain classification, probability, future execution result, or final-ball prediction.

#### Scenario: Distinct options are projected without browser inference

- **WHEN** an eligible V4 current shot has genuine strategic alternatives
- **THEN** GraphQL SHALL return only the backend-authored distinct options and their explanatory facts
- **AND THEN** the client can render them without comparing coordinates or inspecting canonical geometry.

#### Scenario: Ordinary fallback remains useful

- **WHEN** no distinct strategic alternative is viable
- **THEN** GraphQL SHALL return an ordinary PRIMARY guidance option
- **AND THEN** it SHALL not project a misleading SAFE or AGGRESSIVE option.

### Requirement: Starting Background Creation Input

The authenticated `createPlayer` mutation SHALL accept a Starting Background in addition to existing creation choices. Omission SHALL select Elite Amateur for older clients. Invalid background values SHALL be rejected. The API SHALL pass the choice to deterministic golfer creation without rewriting any existing golfer.

#### Scenario: Older creation client remains compatible

- **WHEN** a client invokes `createPlayer` without Starting Background
- **THEN** creation SHALL succeed with the Elite Amateur initial build and all existing argument meanings preserved

#### Scenario: Explicit choice reaches creation

- **WHEN** a client submits one of the three supported Starting Backgrounds
- **THEN** the resulting new golfer SHALL receive that background's starting ability for its age and Playing Style

### Requirement: Authoritative Development Purchase Read

The authenticated player-development read SHALL expose per-attribute current purchase availability, including next-point cost, remaining potential, remaining current-season purchased allowance, and whether a next point is purchasable or why it is blocked. These values SHALL be projected from the same backend rules used by spending validation and Development Inbox qualification. The GraphQL layer SHALL expose application DTOs, not engine entities.

#### Scenario: Training reads current availability

- **WHEN** a client reads development state after a purchase or season change
- **THEN** it SHALL receive the current bank and per-attribute availability without changing simulation state

#### Scenario: Read and mutation agree

- **WHEN** the read reports a next-point purchase unavailable under unchanged state
- **THEN** a spending mutation attempting that same raise SHALL not succeed

### Requirement: Player Rest Decision Read-Back

The GraphQL API SHALL expose an authenticated, owner-scoped read of the player's standing blanket rest choice from the current world session. The read SHALL return null when no player is assigned and SHALL not derive the choice from physical availability or per-event entry.

#### Scenario: Read after changing rest

- **WHEN** the owner sets or clears blanket rest and reads the decision
- **THEN** the read SHALL return the current choice without changing it

#### Scenario: Read a reopened career

- **WHEN** the owner opens a save containing a blanket rest choice
- **THEN** the read SHALL return the restored choice

### Requirement: Authoritative Round-Review API

The schema-first API SHALL expose an explicit playable-event phase and a nullable completed-round review DTO only while a review is pending. The DTO SHALL contain event identity and actual format, completed player round cards and scores, cumulative tournament score, tied position, leader gap or margin, cut state, remaining regulation context and the full same-round leaderboard. It SHALL expose a guarded Begin Next Round mutation with expected event occurrence and completed round. Resolvers and mapping SHALL remain in the application layer; the client SHALL use generated operation types.

#### Scenario: Review projection is coherent

- **WHEN** a completed-round review is queried
- **THEN** its player and field scores SHALL describe the same completed round, its board SHALL be identified as `After Rn`, and no future-round result SHALL be present

#### Scenario: Phase distinguishes review from other pending states

- **WHEN** a player event is in review, active regulation play, playoff or finished-awaiting-completion
- **THEN** the API SHALL distinguish those phases without inferring review from a null shot situation alone

#### Scenario: Begin validates expected identity

- **WHEN** Begin Next Round names the current review
- **THEN** the API SHALL return the resulting authoritative phase without resolving a round
- **AND THEN** duplicate, stale and wrong-event requests SHALL have defined no-mutation outcomes suitable for fresh-state reconciliation

#### Scenario: Cut nullability is truthful

- **WHEN** a cut is not applicable or has not yet been decided
- **THEN** the review DTO SHALL identify that state explicitly rather than map it to a made/missed boolean

### Requirement: Authoritative Schedule Identity And Date

The player-facing GraphQL schedule and current-event projections SHALL expose the world's policy-resolved, date-only ISO commencement date and, for new catalogue Pro events, their permanent event ID and selected venue identity. The existing occurrence `tournamentId` SHALL remain the action key for entry, withdrawal, play and result lookup. Event name, geography, host region, scene/course classification and date SHALL be resolved by the same world policy so legacy careers continue to receive their established display values.

#### Scenario: New catalogued event is projected consistently

- **WHEN** a new standard Pro event is requested in the schedule or as the current event
- **THEN** both projections SHALL identify the same permanent tournament and selected host, show its annual commencement date, and agree on event and course context

#### Scenario: Legacy schedule still works

- **WHEN** a supported older or non-standard career requests its schedule
- **THEN** it SHALL receive its pinned historical date and display context, and its occurrence ID SHALL continue to drive existing actions

### Requirement: Career Records Permanent Tournament Identity

Career Records event history SHALL expose the nullable permanent catalogue ID already retained by its underlying grouped ledger records. Legacy and non-standard records without that identity SHALL expose null; the API SHALL NOT infer a permanent ID from a historical display name, occurrence or host venue.

#### Scenario: Catalogue history

- **WHEN** a Career Records event group is keyed by a permanent catalogue ID
- **THEN** its event-history projection SHALL expose that same ID

#### Scenario: Legacy history

- **WHEN** a historical event group has no recorded catalogue ID
- **THEN** its event-history projection SHALL expose null and preserve the original display history

### Requirement: Authoritative Finished-Event Read

The GraphQL API SHALL expose a read-only, owner-scoped finished-event projection for a pending playable event only after the sporting result is settled and before `completeEvent` finalises career consequences. It SHALL be null outside that `DONE` window. The projection SHALL map existing `PlayableEvent`, `TournamentResult`, scheduled-event, course-scene and format facts through application-layer DTOs, without exposing engine types, recalculating prizes/scoring or invoking result consumers. The REVIEW-only projection SHALL retain its existing lifecycle.

#### Scenario: Settled result is projected coherently

- **WHEN** the owner reads a pending `DONE` event
- **THEN** the projection SHALL provide authoritative event identity/classification, nullable permanent catalogue identity, location/available course context, season/week, scheduled round count and the player's ordered completed rounds
- **AND THEN** it SHALL provide explicit winner/player identity, final position and cut status, relative score for the player's completed participation, prize allocation, cut line when applicable and the completed event's ordered standings
- **AND THEN** every value SHALL describe the same settled event without applying ranking, career, financial, calendar or persistence consequences

#### Scenario: Cut and playoff semantics remain truthful

- **WHEN** the player misses a cut or a playoff decided first place
- **THEN** the projection SHALL distinguish completed player rounds from the format's scheduled rounds, expose the applicable cut line, and identify the sole winner even if regulation scores match
- **AND THEN** explicit playoff fields SHALL be returned only for facts reliably available from the completed event; a zero regulation-stroke difference SHALL NOT be represented as an outright margin

#### Scenario: Non-finished phases have no conclusion result

- **WHEN** the session has no pending event or its phase is ROUND, REVIEW or PLAYOFF
- **THEN** the finished-event query SHALL return null without mutation or leakage of another owner's session
- **AND THEN** the existing round-review query and phase discriminator SHALL retain their current meanings

### Requirement: Authoritative commercial API
Schema-first commercial queries SHALL expose owned overview, offer/agreement detail, progress/satisfaction, allowed actions, career history/recent financial records and explicit financial categories. Decision mutations SHALL accept stable IDs/revisions/request IDs, never client-computed money or list positions, and return meaningful stale/expired/conflict/rejected/durable/checkpoint-pending outcomes. Reconciliation status SHALL be available without rerunning decisions. DTOs SHALL preserve engine/framework isolation and BFF authentication. Existing index-based sponsorship commands SHALL be retired/replaced, not left as a bypass; unrelated player controls SHALL remain available. Initial B history collections and the latest 100 ledger entries are the accepted functional delivery baseline; proposed pagination is not implemented and SHALL NOT be claimed shipped. Richer history delivery remains a later presentation/volume-review consideration, not a new closeout feature.

#### Scenario: Server remains authoritative (B11)
- **WHEN** an authenticated player reads an offer and submits a decision
- **THEN** disclosed terms, compatibility and allowed actions SHALL come from server state and the mutation SHALL revalidate them
- **AND** another owner's session SHALL remain inaccessible

#### Scenario: Frontend reconciles meaningful outcomes
- **WHEN** a response is stale, conflicting or applied-but-unsaved
- **THEN** the client SHALL receive the appropriate outcome/reconciliation reference and refresh affected views rather than infer success from an HTTP acknowledgement

