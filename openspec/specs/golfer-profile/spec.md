# golfer-profile Specification

## Purpose
Provide owner-scoped, read-only golfer profiles and context-preserving access from existing career screens, with authoritative sporting facts, clear ranking/season-standing presentation and reusable accessible nationality flags/selection.
## Requirements
### Requirement: Read-only individual golfer profile
The application SHALL expose an owner-scoped profile for any retained active or retired golfer, using authoritative name, nationality, competitive age, hometown when assigned, handedness, tour/status, ranking, tour standing, wins, majors, tournament earnings, existing playing characteristics and at most five recent retained results. Unavailable data SHALL remain absent. No DOB, invented debut, new tracking or sporting mutation SHALL be introduced.
#### Scenario: Profile isolation
- **WHEN** a caller requests a golfer from an unowned session
- **THEN** the profile SHALL not be disclosed.

### Requirement: Context-preserving interactive profiles
Existing competitive name surfaces SHALL open one shared dismissible career-scoped profile with keyboard/touch access, loading/failure states and focus return. Existing rankings, rivals, live/review/final leaderboards, current/historical result presentations and retained Hall of Fame identities SHALL support access where present.
#### Scenario: Inspect and dismiss
- **WHEN** a player opens and closes a profile during a tournament
- **THEN** simulation, shot/round state, underlying scroll/filter context and career state SHALL remain unchanged.
#### Scenario: Retained historical result access
- **WHEN** a player selects a completed season in the existing Calendar
- **THEN** retained tournament top finishers SHALL expose permanent-ID profile access and authoritative nationality without changing career state or inventing missing historical facts.

### Requirement: Reusable nationality presentation
A shared catalogue and component SHALL render pinned locally bundled rectangular SVG flags with preserved proportions, accessible descriptions and a neutral unknown fallback. Existing identifiers and legacy GBR SHALL remain presentable independently of AI eligibility.
#### Scenario: Unknown identity
- **WHEN** a nationality has no recognized asset
- **THEN** presentation SHALL use a neutral unavailable description rather than another country's flag.

### Requirement: Clear profile ranking and season standings
Profile presentation SHALL distinguish the rolling world ranking from the golfer's current-tour season points. Zero season points SHALL not expose an arbitrary positional standing. Equal positive point totals SHALL use shared points-place and a tie indication in the profile only; authoritative sporting ordering and tie-breakers SHALL remain unchanged. Retired/nonmember golfers SHALL have no current tour standing.
#### Scenario: Season reset with a retained global rank
- **WHEN** a golfer has a world rank from retained ranking awards but zero current-season points
- **THEN** the profile SHALL show the world rank separately from an unavailable tour season position and explain that no season points have been earned.
#### Scenario: Equal positive seasonal points
- **WHEN** current tour members share positive season points
- **THEN** profiles SHALL present their joint points-place and explain the tie without changing competitive entry or review ordering.

### Requirement: Flagged human nationality selection
Human golfer creation SHALL show the shared local flag and nationality description beside every choice and the selected value. Existing human options/identifiers, home nations, legacy GBR, form validation, keyboard/touch access and confirmation presentation SHALL remain intact.
#### Scenario: Choose and confirm a sporting nationality
- **WHEN** a player selects a nationality by pointer or keyboard and advances to confirmation
- **THEN** the selected identifier SHALL be preserved and its corresponding flag/name SHALL appear both in the control and on confirmation.

