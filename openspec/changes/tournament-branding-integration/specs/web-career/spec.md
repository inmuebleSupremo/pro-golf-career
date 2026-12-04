## ADDED Requirements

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
