## MODIFIED Requirements

### Requirement: Versioned, Corruption-Detecting Save Format
At complete Package B activation the application SHALL write and admit supported new commercial careers as V9 (or the next free envelope version confirmed before implementation). Pre-feature V2–V8/A careers SHALL be rejected before session publication or commercial migration. The envelope SHALL retain checksum, owner isolation, conditional writes and atomic replacement protections. V9 SHALL persist complete commercial IDs/revisions, terms, progress/reviews, counters, policy revision, receipts and equipment endorsement references needed for deterministic continuation. Invalid/missing required commercial state SHALL fail clearly rather than activate a legacy policy. Harmless historical serializers/default helpers SHALL remain without enabling a parallel legacy gameplay path. Earlier-version binaries SHALL reject the new envelope before ignoring its state.

#### Scenario: Supported commercial career continues (B01, B04)
- **WHEN** a new B career is saved, loaded and advanced through identical actions
- **THEN** its sporting state, terms/progress, reserved intervals, finances and receipts SHALL continue consistently without rerolling offers or duplicating settlement

#### Scenario: Old or corrupt input is non-destructive
- **WHEN** B encounters a V2–V8/A envelope, unsupported future envelope or corrupt V9
- **THEN** it SHALL report incompatibility or corruption accurately without publishing a partial session, converting, deleting or overwriting the input

#### Scenario: Older reader cannot drop commercial obligations
- **WHEN** an earlier binary supporting at most V8 opens a B envelope
- **THEN** it SHALL reject the version before deserializing away new obligations/receipts

#### Scenario: B careers do not require a planned C reset
- **WHEN** later C/D functionality is introduced
- **THEN** B continuation SHALL be designed for additive safe defaults or narrowly compatible version handling rather than a planned mandatory career restart or new binding obligations on existing terms

### Requirement: Additive allocation policy persistence
The world's nullable fixed total Pro-card target SHALL remain persisted in WorldConfig and restored before allocation, including in V9. Missing/null policy SHALL preserve its established proportional semantics in retained domain fixtures/default handling. Restoration SHALL NOT resize population, rebalance memberships or rewrite unrelated identities, sporting state/history, earnings, achievements or replacement counters. The commercial envelope bump SHALL NOT change this sporting policy. Historical decoding/migration helpers MAY remain for unrelated compatibility tests, but pre-feature V2–V8 gameplay admission SHALL NOT be re-enabled by this requirement.

#### Scenario: Retained target survives B reload
- **WHEN** a supported new standard B career is saved/reloaded
- **THEN** its 480 AI, assigned identities, memberships and 102-total-card policy SHALL survive unchanged

#### Scenario: Historical policy helpers do not admit old commercial careers
- **WHEN** a retained isolated domain fixture lacks the allocation field
- **THEN** null SHALL retain its old proportional meaning without resizing state
- **AND** production B loading SHALL still reject the incompatible pre-feature envelope

## ADDED Requirements

### Requirement: Protected incompatible save destinations
Listings SHALL identify incompatible careers without loading/publishing their worlds or hiding them as generic corruption. Every creation/save-as/checkpoint write SHALL inspect destination compatibility under the existing slot lock/revision protection. Incompatible named and reserved autosave files SHALL remain intact unless the owner explicitly deletes/replaces them. Preflight alone SHALL NOT permit a racing write to truncate a file. B SHALL disclose its recommended creation gate when an old reserved autosave requires owner action; no automatic deletion or alternative-slot fallback is permitted implicitly.

#### Scenario: Old reserved autosave blocks implicit overwrite (B01)
- **WHEN** a new B career would write over an incompatible reserved autosave
- **THEN** creation/checkpointing SHALL explain the conflict and preserve its bytes until explicit owner action
- **AND** cancellation SHALL not create a partially published career or alter the old file

#### Scenario: Slot changes after inspection
- **WHEN** another session changes the destination between inspection and write
- **THEN** conditional replacement SHALL reject/reconcile the conflict without discarding the other session's progress or incompatible file
