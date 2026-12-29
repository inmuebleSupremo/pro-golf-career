## MODIFIED Requirements

### Requirement: Versioned, Corruption-Detecting Save Format
At Package C activation the application SHALL write and admit supported new careers as V10 only. V9/B and earlier careers SHALL be rejected before session publication without migration, conversion, deletion or overwriting. This owner-approved fresh baseline supersedes the earlier requirement to preserve B-career admission through C; it SHALL NOT authorise discarding saved files. Checksum, owner isolation, conditional writes and atomic replacement SHALL remain. V10 SHALL persist complete frozen current/pending/archived event identities and existing personal commercial terms/progress/receipts, equipment references and sporting continuation state. Invalid/missing required state SHALL fail clearly. Harmless historical decoder/domain helpers MAY remain without enabling old production admission. Older max-V9 binaries SHALL reject V10 before silently dropping event-time metadata. Supported C careers SHALL be designed for continuation through D/later presentation work without a planned reset or retrospective obligations.

#### Scenario: Fresh C career continues (C05)
- **WHEN** a new standard V10 career is saved/reloaded at normal, accepted completed-round review and archived-result boundaries
- **THEN** its commercial event identities, sporting state, personal contracts, financial receipts, inventory/loadouts and continuation SHALL agree without rerolling offers or duplicating settlements

#### Scenario: Unsupported or corrupt input is preserved
- **WHEN** production C encounters a V2-V9 envelope, unsupported future envelope or corrupt/incomplete V10
- **THEN** it SHALL report incompatibility/corruption accurately without publishing a partial session, converting, deleting or overwriting the input

#### Scenario: Older B reader refuses C state
- **WHEN** a retained max-V9 reader is given a V10 envelope
- **THEN** it SHALL reject the version before deserialisation can discard the frozen event identity

### Requirement: Additive allocation policy persistence
The world's nullable fixed total Pro-card target SHALL remain persisted in WorldConfig and restored before allocation, including in V10. Missing/null policy SHALL preserve established proportional semantics in retained domain fixtures/default handling. Restoration SHALL NOT resize population, rebalance memberships or rewrite unrelated identities, sporting state/history, earnings, achievements or replacement counters. The C envelope boundary SHALL NOT change sporting allocation policy. Historical decoding/migration helpers MAY remain for unrelated compatibility tests but SHALL NOT admit pre-C production careers.

#### Scenario: Retained target survives C reload
- **WHEN** a supported new standard C career is saved/reloaded
- **THEN** its 480 AI, assigned identities, memberships and 102-total-card policy SHALL survive unchanged

#### Scenario: Historical policy helpers do not admit old careers
- **WHEN** an isolated retained domain fixture lacks the allocation field
- **THEN** null SHALL retain its proportional semantics without resizing state
- **AND** production C admission SHALL still reject incompatible pre-C envelopes

### Requirement: Protected incompatible save destinations
Listings SHALL clearly identify incompatible preserved careers without loading/publishing their worlds or hiding them as generic corruption. Every creation/save-as/checkpoint write SHALL inspect destination compatibility under the existing slot lock/revision protection. Incompatible named and reserved autosave files SHALL remain byte-intact unless the owner separately resolves them through an explicit existing owner action. An incompatible reserved autosave SHALL block new-career creation/checkpointing before partial session publication and explain the required owner action. No automatic deletion, overwrite, alternate-slot fallback or inferred replacement approval SHALL occur. Preflight alone SHALL NOT permit a racing write to truncate a file. Existing lineage/generation, checkpoint-pending/retry and conditional replacement guarantees SHALL remain intact.

#### Scenario: Reserved B autosave is not replaced (C06)
- **WHEN** a fresh C career would use a reserved autosave containing V9 or another incompatible envelope
- **THEN** creation SHALL explain the incompatibility and preserve the original bytes until explicit owner resolution
- **AND** cancellation SHALL not publish a partial career or silently use another save slot

#### Scenario: Named destination and inspection races
- **WHEN** save-as/checkpoint targets an incompatible named file, or another session changes the destination between inspection and write
- **THEN** locked compatibility/conditional replacement SHALL refuse or safely reconcile the operation without overwriting the preserved file or the other session's progress
