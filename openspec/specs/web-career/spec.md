# web-career Specification

## Purpose
TBD - created by archiving change add-career-hub. Update Purpose after archive.
## Requirements
### Requirement: My Careers Presentation

The authenticated saves screen SHALL retain branding, sign out, new-career creation, loading, error, empty, Continue, Resume, and confirmed Delete flows. It SHALL feature the recovery autosave when present, use the approved photographic assets as decoration within the established application design language, show the actual saved golfer name and available tour, season, week, save type, saved time, and custom save name, and keep recovery warnings visible. When a historical save has no golfer name, Season and Week SHALL form its primary title without repeating them in that card; unavailable tour information SHALL be omitted. Decorative thumbnails SHALL be stable per recorded lineage; when lineage is absent, assignment SHALL be stable per save slot without claiming a shared career. Existing recovery, conflict, deletion, and ownership safeguards SHALL remain available.

#### Scenario: Recovery and named saves

- **WHEN** recovery and named saves coexist
- **THEN** Continue SHALL load the recovery autosave, each named Resume SHALL load its own slot, and Delete SHALL require confirmation

#### Scenario: No recovery autosave

- **WHEN** only named saves exist
- **THEN** the newest named save SHALL remain directly accessible through Continue, and every named save SHALL appear in the collection

#### Scenario: Historical save without display metadata

- **WHEN** a supported save has no golfer name or current tour metadata
- **THEN** its card SHALL use the stored Season and Week as its title once, omit the unavailable tour, and retain its save type and saved time without inventing career details

### Requirement: My Careers Viewport Pagination

The screen SHALL derive the number of visible saved-career cards from available viewport width and height and SHALL expose every save through pagination without imposing a save count limit. Normal desktop and mobile layouts SHALL avoid vertical and horizontal page scrolling while retaining readable text and reachable controls. Exceptionally constrained viewports and accessibility text sizes MAY scroll vertically to preserve usability. Horizontal overflow SHALL be corrected at the responsible layout constraint rather than concealed by clipping.

#### Scenario: Ordinary desktop and mobile viewports

- **WHEN** the viewport is resized or mobile orientation changes
- **THEN** card capacity and page count SHALL update, the current page SHALL remain valid, and every save SHALL remain reachable

#### Scenario: Long names and constrained space

- **WHEN** a golfer or custom save name is long, or the viewport cannot fit one readable card
- **THEN** the full name SHALL remain inspectable and the interface SHALL preserve access without clipping actions or horizontal overflow

### Requirement: Resume a saved career

The system SHALL let an authenticated player resume a saved career from the saves screen, loading it into a session and taking them to that career's hub.

#### Scenario: Resume opens the career hub

- **WHEN** the player selects the resume action on a saved career
- **THEN** the save is loaded into a session and the player is taken to that session's career hub

#### Scenario: Resume failure is surfaced

- **WHEN** loading the save fails
- **THEN** a clear error is shown and the player remains on the saves screen

### Requirement: Career overview

The system SHALL show a read-only overview of a loaded career: its world status, its career goals with progress, and its upcoming schedule.

#### Scenario: World status is shown

- **WHEN** the career hub loads for a valid session
- **THEN** the current season, week, and the size of the active field are displayed

#### Scenario: Career goals with progress

- **WHEN** the career has self-chosen goals
- **THEN** each goal is shown with a readable label, its progress toward the target, and whether it is achieved

#### Scenario: No goals chosen

- **WHEN** the career has no goals
- **THEN** an intentional empty state is shown rather than a blank section

#### Scenario: Upcoming schedule

- **WHEN** the career has eligible upcoming events
- **THEN** the next events are listed with their week, tour tier, event prestige, and whether the player is entered

### Requirement: Read-only hub

The career hub SHALL be read-only in this capability: it presents career state and offers no actions that advance time, play events, or change career decisions.

#### Scenario: No state-changing actions

- **WHEN** the player views the career hub
- **THEN** it exposes only navigation and read views, and no control that advances the season/week, plays an event, or edits goals, staff, equipment, sponsorship, or schedule

### Requirement: Expired session handling

Because a loaded session is held in memory and may no longer exist (for example after a server restart), the system SHALL detect an unknown session and guide the player back to their saves rather than showing a broken screen.

#### Scenario: Session no longer exists

- **WHEN** the career hub is opened for a session that is not found
- **THEN** the hub explains the session is no longer available and offers a way back to the saves screen to reopen the save

#### Scenario: Loading and error states

- **WHEN** the career overview is loading or fails to load
- **THEN** the hub shows the corresponding loading or error state

### Requirement: Training Explains Purchase Availability

The existing Development interface SHALL display banked Development Points and, for each attribute, its next-point cost, remaining potential, remaining allowable purchased gain in the current season, and a clear reason when another point cannot currently be purchased. It SHALL use the backend's current purchase availability for its controls and SHALL keep the backend spending mutation authoritative for submitted raises. It SHALL not introduce another development-management screen.

#### Scenario: A purchase is available

- **WHEN** an attribute has potential headroom, seasonal allowance, and sufficient banked points
- **THEN** the player SHALL see its next cost and remaining allowance and be able to propose a raise

#### Scenario: A purchase is blocked

- **WHEN** potential, seasonal allowance, or available points prevent another raise
- **THEN** the control SHALL prevent an invalid proposal and explain the applicable blocker

#### Scenario: Points remain visible after reaching a limit

- **WHEN** an attribute reaches its seasonal purchased limit while points remain banked
- **THEN** the balance SHALL remain visible and the interface SHALL explain that the attribute can be raised again in a later season if potential permits

### Requirement: Development Attention Matches Purchase Eligibility

The career experience SHALL show Development attention in the existing Career Inbox only when the backend reports at least one currently affordable, potential-bounded, seasonally permitted attribute raise. The Inbox SHALL remain a route to the existing Development interface, not a second purchase path. This requirement constrains the Development source of the active `add-career-inbox` change; its other sources and acknowledgements remain unchanged.

#### Scenario: Seasonal limits clear Development attention

- **WHEN** banked points remain but no attribute has a valid current-season purchase
- **THEN** the Career Inbox SHALL omit the Development item and count

#### Scenario: Development attention returns when valid

- **WHEN** a new season or changed balance makes at least one attribute purchase valid
- **THEN** the Career Inbox SHALL include Development attention derived from that current state

### Requirement: Schedule Rest Decision Reflects Career State

The Schedule page SHALL display the player's standing blanket rest choice from the current career state. It SHALL refresh that choice after a successful change and SHALL not present an assumed playing decision while the authoritative choice is unavailable. Fitness availability remains a separate physical status.

#### Scenario: Returning to Schedule while resting

- **WHEN** a player chooses blanket rest and returns to Schedule after navigation, remount, browser refresh, or reopening a save containing that choice
- **THEN** Schedule SHALL show the resting decision and offer to resume playing

#### Scenario: Failed rest change

- **WHEN** changing the blanket rest choice fails
- **THEN** Schedule SHALL continue to display the last authoritative decision

### Requirement: Schedule Calendar Presentation

The Schedule page SHALL place physical availability, the authoritative blanket rest decision, and the existing season simulation control in one compact control area. The monthly calendar SHALL remain the dominant page element, using the established design language and preserving month navigation, season progress, tournament classification, entry and withdrawal actions, completed/skipped states, results and win indication. It SHALL display each occurrence on its authoritative backend commencement date and actual policy-resolved season year, spanning the established Thursday–Sunday event presentation for annual-policy worlds, rather than inventing a fixed 2025 nominal calendar. It SHALL retain the corresponding legacy date mapping for supported older careers. Ordinary gameplay SHALL omit permanent development-oriented flag-placement notices while retaining the historical-pin adoption action for affected careers. Date presentation SHALL NOT alter simulation authority, event eligibility, duration, or gameplay turn count. Existing season-operation safeguards remain available as applicable.

#### Scenario: Reviewing and changing a schedule

- **WHEN** a player opens a loaded Schedule and reviews any month
- **THEN** the calendar SHALL show each event in its policy-resolved week with its classification and current state, and eligible future events SHALL keep their existing entry and withdrawal actions

#### Scenario: Annual schedule is shown across months and years

- **WHEN** a new standard career opens Schedule in 2026 or a later ordinary/leap season
- **THEN** the approved event weeks SHALL appear on their policy-resolved dates and correct month/year, with existing actions and result states intact

#### Scenario: Existing career keeps its calendar

- **WHEN** a supported legacy career opens Schedule
- **THEN** its pinned legacy event dates SHALL be displayed without reassigning its weeks or tournament identities

#### Scenario: Resting or simulating a season

- **WHEN** the player uses either season control
- **THEN** the authoritative rest state and season simulation confirmation, safeguards, progress, error handling, and reconciliation SHALL remain available

### Requirement: Schedule Viewport Adaptation

The desktop Schedule SHALL calculate space available below the persistent application header and within the page padding. A month with four, five, or six calendar weeks SHALL distribute that space among its actual week rows so the complete month, heading, weekday labels, and legend are accessible without vertical page scrolling at normal desktop viewport sizes. On narrow screens the Schedule SHALL use a week agenda that keeps event details and interactions readable without horizontal page overflow and MAY scroll vertically. Tournament names and secondary details in that agenda SHALL wrap naturally; its cards SHALL grow with their content rather than stretch to occupy unused viewport space. At exceptionally constrained heights where both fit and readability are impossible, the page SHALL preserve access through scrolling rather than clip event content.

#### Scenario: Desktop month of varying length

- **WHEN** a player views a four-, five-, or six-week month at a normal desktop viewport height, including a 1366 × 625 viewport
- **THEN** every week row and its event interactions SHALL be reachable without vertical page scrolling

#### Scenario: Narrow viewport

- **WHEN** a player views Schedule on a narrow mobile viewport
- **THEN** month navigation, season controls, event details, and entry actions SHALL remain readable and accessible without horizontal page overflow

#### Scenario: Long mobile tournament name

- **WHEN** a mobile agenda event has a long name or secondary detail
- **THEN** its card SHALL grow to show the wrapped information while keeping the result or entry action aligned and accessible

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

### Requirement: Permanent Tournament Branding In Career Views

The Central Hub Next Event, Schedule and Career Records event cards SHALL display the owner-approved tournament emblem when their authoritative permanent catalogue ID has a verified asset mapping. On a desktop Schedule month grid, a Thursday event MAY display its emblem in the free Wednesday cell immediately before its unchanged competition card; the date SHALL remain visible and the emblem SHALL communicate visual identity only, not another event or gameplay day. If that preceding cell is outside the month, occupied, unavailable or the image fails, the existing inline emblem treatment SHALL remain available. The mobile agenda SHALL retain its inline emblem. Names, geography, host context, calendar usability, entry and withdrawal actions, status and result indicators, record details and expansion behavior SHALL remain available. Artwork SHALL retain its transparency and proportions, use an appropriate supplied resolution for its rendered size, and avoid collection-wide preloading. Unknown or absent identity SHALL leave readable text and established generic icon treatment as applicable.

#### Scenario: Catalogued event is shown

- **WHEN** a listed event has a verified permanent catalogue ID
- **THEN** the corresponding emblem SHALL appear in the approved identity area without replacing the name or independent status indicators

#### Scenario: Schedule has an available Wednesday

- **WHEN** a catalogued event begins on Thursday and its preceding Wednesday is visible and free in the desktop month grid
- **THEN** its emblem MAY occupy that Wednesday cell while the actual event card remains on its original date and duration
- **AND THEN** the mobile agenda SHALL continue to show an inline emblem in its event card

#### Scenario: Schedule has no suitable Wednesday

- **WHEN** an event does not begin on Thursday, or its preceding cell is outside the month, occupied or otherwise unsuitable
- **THEN** the desktop event card SHALL retain its inline emblem without changing the authoritative date or card action

#### Scenario: Legacy or non-standard event is shown

- **WHEN** the permanent ID is absent, unrecognized or its image fails to load
- **THEN** the established tournament text and generic treatment SHALL remain usable without inferring identity from name, venue, occurrence or position

