## MODIFIED Requirements

### Requirement: Deterministic Spatial Continuity

Canonical generated course geometry and version-supported associated semantic plans SHALL be restored by deterministic regeneration from the saved world seed, configuration, and explicitly persisted course-generator version rather than by independently mutable polygon or semantic presentation copies. New saves SHALL record that provenance. A supported historical save lacking generator-version provenance SHALL restore through the documented historical V1 generator, never through the latest generator. Pending playable-event persistence SHALL remain excluded **except** for an explicit, quiescent completed-regulation-round review checkpoint. This exception SHALL retain the existing course/venue/pin/putting provenance and SHALL NOT serialize duplicate mutable course geometry or an incomplete shot.

#### Scenario: Version-pinned V3 save restores its course identity

- **WHEN** a world saved with explicit supported V3 provenance is loaded
- **THEN** its course pool, route/zone/green semantics, progression targets, and canonical geometry SHALL be regenerated with that same version

#### Scenario: Save contains no duplicate terrain authority

- **WHEN** a V3 world or eligible review checkpoint is saved
- **THEN** it SHALL persist generator provenance and necessary world/event state without serializing a separately mutable copy of course polygons or semantic terrain

## ADDED Requirements

### Requirement: Bounded Completed-Round Review Checkpoint

The application SHALL permit explicit durable saving only while a pending player event is at an authoritative completed-regulation-round review. The checkpoint SHALL restore the same review and permit identical deterministic continuation without replaying completed player or AI rounds, reapplying a cut or repeating prior week effects. It SHALL retain the ordered field, tournament standings and shot statistics, completed player scoring/achievement evidence, cut outcome, event/course policy provenance, paused-week cursor and committed-week participants needed for correct later resolution. No active-round, mid-shot, playoff or finished-awaiting-Finish-Event save capability is added. A review phase by itself SHALL NOT imply a successful save.

#### Scenario: Review checkpoint round trip

- **WHEN** an eligible review is explicitly saved, the backend is restarted and the saved career is loaded
- **THEN** a new session SHALL present that same review, completed cards and after-round standings
- **AND THEN** beginning and completing subsequent play SHALL produce the same scores, achievements and week progression as uninterrupted continuation from the saved review

#### Scenario: Historical save compatibility

- **WHEN** a supported existing save without a pending-review value is loaded
- **THEN** it SHALL retain its prior clean-boundary meaning and existing generator/policy fallbacks, without synthesizing an in-progress event

#### Scenario: Other pending phases remain unsavable

- **WHEN** an explicit save is attempted during an active round, active playoff or finished-but-awaiting-completion event
- **THEN** the existing pending-event restriction SHALL remain in effect

### Requirement: Truthful Review Save Outcome and Recovery

Review saving SHALL use the existing owner scope, named-save conditional revision, career-lineage/autosave-generation protections, checksum/version validation and atomic store write. The existing automatic autosave checkpoints after season and event completion SHALL remain unchanged; no automatic review autosave is required. Save & Return SHALL leave only after durable success is confirmed. A failed, conflicted or ambiguous write SHALL keep the live review available and SHALL NOT be called saved. A browser refresh SHALL recover a live same-session review while that backend session exists; after backend restart only a successfully written save can restore it. Progress made after loading or leaving a saved review is not durable until another accepted checkpoint.

#### Scenario: Named-save conflict at review

- **WHEN** another session has updated the same named career before a review Save & Return
- **THEN** the write SHALL be rejected without replacing the newer save, and the live review SHALL remain available

#### Scenario: Save failure or uncertain response

- **WHEN** a review save fails, conflicts or its response cannot establish durable success
- **THEN** the client SHALL not leave under a claim that saving succeeded and SHALL provide safe reconciliation or retry from the live session

#### Scenario: Later unsaved round is lost on reload

- **WHEN** the player begins the next round from a saved review and later abandons unsaved mid-round play
- **THEN** loading that older save SHALL return to its review, without claiming to restore the unsaved shots

#### Scenario: Recovery safeguards remain in force

- **WHEN** a review save or later event-completion autosave encounters a stale generation, ambiguous legacy recovery file or named-slot revision conflict
- **THEN** the existing protection SHALL prevent an unsafe overwrite and preserve the readable previous checkpoint
