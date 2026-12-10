## ADDED Requirements

### Requirement: Review restoration derives corrected strategy only for unresolved play

A supported saved completed-round review SHALL retain its already-recorded standings, scores, shot evidence, cut and week state when loaded after effective strategic-coordinate correction. The restored event SHALL regenerate its pinned base course and derive setup-specific strategic information for future unresolved shots from that base course and the event's existing setup. The corrected view SHALL not be stored as duplicate mutable geometry, replay completed rounds, recalculate historical tournament results or require a new save-envelope version. New V6 writes and supported V2–V5 reads SHALL retain their existing provenance and compatibility meanings.

#### Scenario: Corrected review resumes without replay

- **WHEN** an eligible V6 review checkpoint is saved and restored under the corrected implementation
- **THEN** its completed-round sporting evidence SHALL be unchanged
- **AND THEN** subsequent human guidance and simulated decisions SHALL use effective strategic coordinates and continue deterministically relative to an uninterrupted session under that same implementation.

#### Scenario: Historical career retains recorded results

- **WHEN** a supported existing career or V2–V5 save is loaded
- **THEN** its pinned generator, course-pool, venue, pin and putting policy meanings and completed historical results SHALL remain unchanged
- **AND THEN** only future unresolved shots on applicable architecture versions MAY use the corrected effective strategic view.
