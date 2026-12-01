## ADDED Requirements

### Requirement: Schedule Calendar Presentation

The Schedule page SHALL place physical availability, the authoritative blanket rest decision, and the existing season simulation control in one compact control area. The monthly calendar SHALL be the dominant page element. It SHALL retain month navigation, season progress, tournament classification, entry and withdrawal actions, completed and skipped states, results, and win indication. The calendar presentation SHALL NOT change event dates, durations, eligibility, or simulation authority.

#### Scenario: Reviewing and changing a schedule

- **WHEN** a player opens a loaded Schedule and reviews any month
- **THEN** the calendar SHALL show each event in its existing week with its classification and current state, and eligible future events SHALL keep their existing entry and withdrawal actions

#### Scenario: Resting or simulating a season

- **WHEN** the player uses either season control
- **THEN** the current authoritative rest state and season simulation confirmation, safeguards, progress, error handling, and reconciliation SHALL remain available

### Requirement: Schedule Viewport Adaptation

The desktop Schedule SHALL calculate space available below the persistent application header and within the page padding. A month with four, five, or six calendar weeks SHALL distribute that space among its actual week rows so the complete month, heading, weekday labels, and legend are accessible without vertical page scrolling at normal desktop viewport sizes. On narrow screens the Schedule SHALL keep event details and interactions readable without horizontal page overflow and MAY scroll vertically. At exceptionally constrained heights where both fit and readability are impossible, the page SHALL preserve access through scrolling rather than clip event content.

#### Scenario: Desktop month of varying length

- **WHEN** a player views a four-, five-, or six-week month at a normal desktop viewport height, including a 1366 × 625 viewport
- **THEN** every week row and its event interactions SHALL be reachable without vertical page scrolling

#### Scenario: Narrow viewport

- **WHEN** a player views Schedule on a narrow mobile viewport
- **THEN** month navigation, season controls, event details, and entry actions SHALL remain readable and accessible without horizontal page overflow
