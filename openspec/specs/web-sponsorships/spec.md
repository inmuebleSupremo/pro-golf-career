# web-sponsorships Specification

## Purpose
TBD - created by archiving change player-sponsorship-and-finances. Update Purpose after archive.
## Requirements
### Requirement: Dedicated progressive Sponsorships spoke
Manage navigation SHALL include a dedicated Sponsorships interface with overview, active agreements, opportunities/renewals and history, using progressive details rather than a screen per mechanic. It SHALL show commercial standing, active/reserved partners, annual contracted income with partial-period disclosures, material relationship attention, readable terms/progress/deadlines and simple optional decisions. Approved BrandLogo/assets SHALL be used selectively with responsive/keyboard/text-state/fallback conventions. The A development fixture SHALL NOT become the player interface.

#### Scenario: Straightforward decisions on desktop and mobile (B03, B11)
- **WHEN** the player opens Sponsorships at desktop/narrow width
- **THEN** overview and detailed allowed decisions SHALL remain readable/accessible without compulsory management steps or colour-only satisfaction

#### Scenario: Essential terms before an offer decision (B03, B11)
- **WHEN** an open offer or final negotiation response is presented with accept, decline or optional counter controls
- **THEN** annual/signing payments, commencement/expiry/duration, sector exclusivity, principal expectations/incentives, response deadline and material signing-recovery conditions SHALL be visible without expanding detailed contractual explanations
- **AND** actionable opportunities SHALL be directly reachable, with concise readable controls and brand-specific accessible names

#### Scenario: Active and future relationships remain understandable (B04, B06, B07, B11)
- **WHEN** a player inspects active or signed future agreements
- **THEN** status/dates and current annual rates SHALL clearly distinguish future commitments from active income, and objective targets SHALL appear with available current progress and textual satisfaction
- **AND** existing concern/warning messages SHALL be associated with the relevant relationship where their stable references permit, preserving supplied recovery dates without inventing review timing or reasons unavailable from existing data
- **AND** signed agreements SHALL NOT repeat offer-only commencement explanations

### Requirement: Coherent finance and restrained existing-surface integration
Finance SHALL own sporting/commercial/gross/net/expense/funds reporting, while Sponsorships owns general contract decisions and Equipment retains gear management. Existing Hub, Inbox, player/AI profiles and selective news SHALL receive concise relevant summaries/links rather than duplicated management. GraphQL cache invalidation SHALL keep balances, portfolio, offers, Equipment and attention consistent after decisions/advancement. Accepted sporting/tournament presentation responsibilities SHALL remain intact.

#### Scenario: Views reflect one decision (B11)
- **WHEN** a contract activates, closes or a material review is checkpointed
- **THEN** Sponsorships/Finance/Inbox and affected profile/Equipment views SHALL reflect the same authoritative state without stale balances or duplicate acceptance controls

#### Scenario: Financial and related-surface labels preserve meaning (B08, B09, B11)
- **WHEN** a player reconciles commercial transactions or follows a commercial summary
- **THEN** contracted annual rates, future commitments, received career income, equipment/general scope, signing recoveries and available funds SHALL be distinguished, with sufficiently consistent monetary precision for reconciliation
- **AND** player-facing sector/status/reason labels, general-only partnership counts and save-retry language SHALL preserve existing contractual and persistence safeguards without changing commands, stored amounts or mechanical manufacturer identities

### Requirement: Consequential nonblocking attention
Notifications SHALL be limited to actionable opportunities, material deadlines/warnings, renewals, termination and selected significant developments. Stable attention transitions/acknowledgements SHALL prevent repeated alerts on query/reload. Ordinary results, minor satisfaction changes and routine settlements SHALL NOT create spam or gameplay interruptions. Ignoring offers SHALL remain a valid nonblocking player choice under existing financial rules.

#### Scenario: Passive player continues (B15)
- **WHEN** a player advances golf while leaving commercial opportunities unanswered
- **THEN** deadlines SHALL lapse, no forced sponsor screen SHALL interrupt play, and attention SHALL remain aggregated and deduplicated

### Requirement: Functional closeout distinct from final presentation acceptance
Owner-authorised Package B functional closeout SHALL distinguish implemented information/actions and retained automated evidence from final commercial UI/UX and visual acceptance. Dense or unintuitive presentation and individually unconfirmed warning, Finance reconciliation, narrow-rendering or keyboard cases SHALL NOT be described as manually passed. The owner MAY defer comprehensive screenshot-led commercial presentation acceptance until after C and D while proceeding with the implemented functional scope. The later review SHALL cover Sponsorships, Finance, Hub, Inbox, Equipment, profiles, integrated tournament presentation and responsive layouts without treating deferred design as approved.

#### Scenario: Functional feedback permits progress with presentation deferred
- **WHEN** the owner reports that B works well enough to proceed but does not accept its current presentation as the intended final experience
- **THEN** closeout SHALL record that exact limited disposition, manual evidence gaps and specific presentation concerns rather than certify final readability, visual quality or unperformed browser checks
- **AND** equipment naming SHALL preserve sponsor/profile/manufacturer distinctions, and the cause of observed light logo rectangles SHALL remain open for later rendering/asset-transparency investigation without presumed opacity or artwork modification

