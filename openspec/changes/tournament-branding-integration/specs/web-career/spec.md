## ADDED Requirements

### Requirement: Permanent Tournament Branding In Career Views

The Central Hub Next Event, Schedule event cards and Career Records event cards SHALL display the owner-approved tournament emblem when their authoritative permanent catalogue ID has a verified asset mapping. Names, geography, host context, calendar density, entry and withdrawal actions, status and result indicators, record details and expansion behavior SHALL remain available. Artwork SHALL retain its transparency and proportions, use an appropriate supplied resolution for its rendered size, and avoid collection-wide preloading. Unknown, absent or failed artwork SHALL leave readable text and established generic icon treatment as applicable.

#### Scenario: Catalogued event is shown

- **WHEN** a listed event has a verified permanent catalogue ID
- **THEN** the corresponding emblem SHALL appear beside its existing tournament information without replacing the name or independent status indicators

#### Scenario: Legacy or non-standard event is shown

- **WHEN** the permanent ID is absent, unrecognized or its image fails to load
- **THEN** the established tournament text and generic treatment SHALL remain usable without inferring identity from name, venue, occurrence or position
