# commercial-commands Specification

## Purpose
TBD - created by archiving change player-sponsorship-and-finances. Update Purpose after archive.
## Requirements
### Requirement: Stable locked commercial decisions
Commercial mutations SHALL use owned session, stable target ID, expected revision and request ID/payload fingerprint. Validation and mutation SHALL run under the existing world lock with simulation/event boundary checks and authoritative sector/deadline validation. Same request/payload SHALL return its recorded outcome without reapplying; conflicting payload reuse SHALL fail. Index-based legacy endpoints SHALL NOT bypass these rules. Queries SHALL be side-effect-free.

#### Scenario: Concurrent or stale acceptance (B03, B08)
- **WHEN** concurrent requests compete for a sector or an offer revision has changed
- **THEN** at most one compatible decision SHALL apply and stale/conflicting requests SHALL not pay, provision gear or sign another list entry

### Requirement: Honest checkpoint outcome and retry
Durable success SHALL require a successful complete checkpoint containing decision/financial receipts, using existing revision/lineage/generation guards. Applied in-memory but uncheckpointed decisions SHALL be reported distinctly and retain a reconciliation identity. Other mutations/advancement SHALL be gated while that checkpoint is unresolved. Retry SHALL persist/reconcile the same state without replaying the action. An uncertain write SHALL be reconciled against committed receipt/lineage/revision rather than assumed failed/successful. Unsupported database-style multi-file or power-loss guarantees SHALL NOT be claimed.

#### Scenario: Write failure after application (B04, B08)
- **WHEN** acceptance/negotiation/decline/release applies but its save fails
- **THEN** the response SHALL identify checkpoint-pending state, not durable success
- **AND** retry SHALL not duplicate rewards/charges or allow spending/progression beyond the blocked checkpoint

#### Scenario: Lost acknowledgement and restart
- **WHEN** the file commit succeeds but the acknowledgement is lost, or the process restarts before/after commit
- **THEN** the saved receipt SHALL resolve the committed decision, while an uncommitted decision SHALL not be represented as successfully saved
- **AND** reconciliation SHALL not overwrite a newer conflicting head

### Requirement: Shared lifecycle financial boundaries
Manual completion, simulated player results, AI processing, bulk advancement, season transition and retirement SHALL use the same applicable commercial settlement identities. General signing SHALL wait for activation. Retirement SHALL settle before exclusion. Unexpected partial lifecycle failure SHALL block unsafe replay and recover a valid checkpoint rather than pretend existing sporting consumers are universally idempotent.

#### Scenario: Equivalent result processing (B08, B13)
- **WHEN** identical completed result facts are supplied through supported manual/simulated/automatic boundaries
- **THEN** commercial progress/payments SHALL match and retries SHALL not double-settle
- **AND** different shot simulation outcomes SHALL not be forced equal by commercial code

