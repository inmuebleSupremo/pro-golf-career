## MODIFIED Requirements
### Requirement: Versioned, Corruption-Detecting Save Format

Each save SHALL record a format version and a checksum of its payload. The application SHALL write new saves as **V8** and SHALL continue to read supported **V2–V7** envelopes with their established historical policy defaults. V7 protects explicit pending-tournament preparation provenance: a pre-Package-B binary whose highest supported version is V6 SHALL reject a V7 envelope as unsupported before deserializing or ignoring the new descriptor. Existing checksum validation, owner isolation, conditional writes and atomic replacement SHALL remain in effect. An unsupported format SHALL fail with a version-mismatch error; checksum failure, malformed payload or invalid required V7 or V8 preparation provenance SHALL fail as a corrupt/invalid save. V8 additionally protects assigned identity/name-order/locality metadata, durable migration provenance and new sporting nationality identifiers: readers supporting at most V7 SHALL reject V8 before dropping that metadata or interpreting those identifiers. Neither failure SHALL admit a partially restored world or silently choose another setup.

#### Scenario: A corrupt save is rejected

- **WHEN** a saved file's payload is altered after it was written and the save is loaded
- **THEN** the load SHALL fail with a corruption error rather than returning a world.

#### Scenario: An unsupported format version is rejected

- **WHEN** a save recorded with a format version the store does not support is loaded
- **THEN** the load SHALL fail with a version-mismatch error.

#### Scenario: A pre-Package-B reader rejects V7

- **WHEN** a V7 save is opened by a pre-Package-B reader supporting at most V6
- **THEN** that reader SHALL reject the envelope as an unsupported version before any unknown preparation field can be ignored.

#### Scenario: Supported legacy save remains loadable

- **WHEN** a supported V2–V7 save is loaded by the current binary
- **THEN** its historical catalogue, calendar, course, schedule, result and review-checkpoint meanings SHALL remain unchanged
- **AND THEN** a later write by that binary SHALL use V8 without requiring a bulk migration.

#### Scenario: Assigned identities survive ordinary saving

- **WHEN** a migrated or newly generated world is saved and restored
- **THEN** the V8 payload SHALL retain assigned names, display order, locality and naming revision without another migration.

#### Scenario: Pre-V8 reader rejects V8

- **WHEN** a V8 save is opened by a binary supporting at most V7
- **THEN** it SHALL reject the envelope before discarding migration provenance or interpreting unsupported nationality identifiers.

#### Scenario: Legacy identity migration preserves sporting state

- **WHEN** supported V2–V7 state is restored
- **THEN** only explicitly authorised identity information and corresponding historical subject-name presentation SHALL migrate; unrelated sporting and career state SHALL remain unchanged.

### Requirement: Review restoration derives corrected strategy only for unresolved play

A supported saved completed-round review SHALL retain its already-recorded standings, scores, shot evidence, cut and week state. The restored event SHALL regenerate its pinned base course and derive setup-specific strategic information for future unresolved shots from that base course and the tournament's selected preparation. Package A's effective strategic view SHALL remain derived rather than stored as duplicate mutable geometry. Restoring a review SHALL NOT replay completed rounds, recalculate historical results or change permanent venue or generator provenance. New saves SHALL use V8, and supported V2–V7 reads SHALL preserve their established meanings.

#### Scenario: Corrected review resumes without replay

- **WHEN** an eligible V7 or V8 review checkpoint is saved and restored under the corrected implementation
- **THEN** its completed-round sporting evidence SHALL be unchanged
- **AND THEN** subsequent human guidance and simulated decisions SHALL use strategic coordinates matching the checkpoint's retained effective geometry and continue deterministically relative to an uninterrupted session under that same implementation.

#### Scenario: Historical career retains recorded results

- **WHEN** a supported existing career or V2–V7 save is loaded
- **THEN** its pinned generator, course-pool, venue, pin and putting policy meanings and completed historical results SHALL remain unchanged
- **AND THEN** only future unresolved shots MAY use the tournament's retained effective strategic view.

### Requirement: Review checkpoints pin tournament preparation

An event SHALL select its preparation when it begins and SHALL retain it through completion. A saved between-round review SHALL carry one immutable descriptor containing a supported interpretation mode and the exact pin-aggression, wind and width factors needed to continue that event. The descriptor SHALL NOT contain duplicate course polygons or replace recorded standings, scores or shot evidence. A newly started event with no pending review SHALL select the current new-event preparation when it begins, including in an existing career.

When a supported V2–V6 checkpoint has no preparation descriptor, the current binary SHALL select the frozen legacy tier/prestige mapping for that already-started event. If that event is saved again as V8, its checkpoint SHALL explicitly carry `LEGACY_LATERAL` mode and exact retained factors, and subsequent restoration SHALL keep them until completion. A new-preparation V7 or V8 checkpoint SHALL explicitly carry its uncompressed mode and exact factors. A V7 or V8 save containing a pending review but no descriptor, an unsupported mode, non-finite or non-positive factor, or a mode/factor combination inconsistent with its defined policy SHALL be rejected as invalid/corrupt; it SHALL NOT default to legacy or new preparation. A V7 or V8 save without a pending review need not contain the descriptor. Validation SHALL occur before the loaded world becomes an active session.

#### Scenario: Descriptor-free historical review continues as legacy

- **WHEN** a supported V2–V6 save with a pending completed-round review and no descriptor is loaded
- **THEN** future rounds of that event SHALL use the frozen legacy setup for its tier and prestige
- **AND THEN** completed results, standings and shot evidence SHALL remain unchanged.

#### Scenario: Legacy review resaved with provenance stays legacy

- **WHEN** a legacy review loaded from V2–V6 is subsequently saved as V7 or V8 and restored again
- **THEN** its descriptor SHALL explicitly retain legacy interpretation and the exact original factors
- **AND THEN** the event SHALL not switch to uncompressed preparation before completion.

#### Scenario: New review retains its selected preparation

- **WHEN** a newly started tournament is saved at an eligible review and restored from V7 or V8
- **THEN** the exact uncompressed setup selected at event start SHALL govern all remaining rounds and any playoff
- **AND THEN** restored and uninterrupted continuations under the same implementation SHALL agree without replaying completed rounds.

#### Scenario: Missing or malformed V7 review provenance is rejected

- **WHEN** a V7 save contains a pending review with absent, unsupported, malformed or internally inconsistent preparation information
- **THEN** loading SHALL fail as invalid/corrupt before a playable session is created, without silently selecting any other setup.

#### Scenario: The next event receives new preparation

- **WHEN** a retained legacy event in an existing career finishes and a later scheduled tournament begins
- **THEN** the later tournament SHALL select the current uncompressed new-event policy independently of the completed event's descriptor.
