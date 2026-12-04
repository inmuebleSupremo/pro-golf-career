## ADDED Requirements

### Requirement: Catalogue Venue And Calendar Provenance

New standard world snapshots SHALL pin explicit Pro catalogue, Pro venue-registry and annual calendar policy versions separately from the existing Development catalogue, course generator and pool policy. The new Development catalogue schedule version SHALL retain version-2 identity, venue and naming behavior while changing only the three approved late weeks. Scheduled and archived new Pro occurrences SHALL retain permanent event and selected venue IDs alongside their existing occurrence ID, week, tier, prestige, course reference and play policies. Restoring a supported older snapshot without the new provenance SHALL preserve its positional Pro names, shared-pool host selection, consecutive-week dates and pinned Development week mapping for its current and future seasons. Unsupported explicit versions SHALL fail rather than be interpreted as the latest policy.

#### Scenario: New world restores identically

- **WHEN** a new standard world is captured and restored
- **THEN** its catalogued events, selected hosts, dates, generated courses, current schedule, archives and future season generation SHALL match uninterrupted continuation

#### Scenario: Existing world retains its policy

- **WHEN** a supported snapshot without Pro catalogue and annual calendar fields is loaded and later saved again
- **THEN** its legacy Pro and calendar behavior SHALL remain pinned, and its Development catalogue version, generator version and pool policy SHALL remain unchanged

#### Scenario: Historical schedule is not reidentified

- **WHEN** an existing archived or in-progress seasonal schedule is read after load
- **THEN** its occurrence IDs, week placements, course references, historical names and results SHALL not be silently mapped to new catalogue events
