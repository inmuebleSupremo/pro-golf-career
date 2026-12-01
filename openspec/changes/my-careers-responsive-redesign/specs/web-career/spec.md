## ADDED Requirements

### Requirement: My Careers Presentation

The authenticated saves screen SHALL retain branding, sign out, new-career creation, loading, error, empty, Continue, Resume, and confirmed Delete flows. It SHALL feature the recovery autosave when present, use the approved photographic assets as decoration, show the actual saved golfer name and available tour, season, week, save type, saved time, and custom save name, and keep recovery warnings visible. Decorative thumbnails SHALL be stable per recorded lineage; when lineage is absent, assignment SHALL be stable per save slot without claiming a shared career.

#### Scenario: Recovery and named saves

- **WHEN** recovery and named saves coexist
- **THEN** Continue SHALL load the recovery autosave, each named Resume SHALL load its own slot, and Delete SHALL require confirmation

#### Scenario: No recovery autosave

- **WHEN** only named saves exist
- **THEN** the newest named save SHALL remain directly accessible through Continue, and every named save SHALL appear in the collection

### Requirement: My Careers Viewport Pagination

The screen SHALL derive the number of visible saved-career cards from available viewport width and height and SHALL expose every save through pagination without imposing a save count limit. Normal desktop and mobile layouts SHALL avoid vertical and horizontal page scrolling while retaining readable text and reachable controls. Exceptionally constrained viewports and accessibility zoom MAY scroll to preserve usability.

#### Scenario: Ordinary desktop and mobile viewports

- **WHEN** the viewport is resized or mobile orientation changes
- **THEN** card capacity and page count SHALL update, the current page SHALL remain valid, and every save SHALL remain reachable

#### Scenario: Long names and constrained space

- **WHEN** a golfer or custom save name is long, or the viewport cannot fit one readable card
- **THEN** the full name SHALL remain inspectable and the interface SHALL preserve access without clipping actions
