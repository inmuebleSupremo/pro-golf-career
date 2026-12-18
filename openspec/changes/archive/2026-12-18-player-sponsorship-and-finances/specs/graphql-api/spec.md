## ADDED Requirements

### Requirement: Authoritative commercial API
Schema-first commercial queries SHALL expose owned overview, offer/agreement detail, progress/satisfaction, allowed actions, career history/recent financial records and explicit financial categories. Decision mutations SHALL accept stable IDs/revisions/request IDs, never client-computed money or list positions, and return meaningful stale/expired/conflict/rejected/durable/checkpoint-pending outcomes. Reconciliation status SHALL be available without rerunning decisions. DTOs SHALL preserve engine/framework isolation and BFF authentication. Existing index-based sponsorship commands SHALL be retired/replaced, not left as a bypass; unrelated player controls SHALL remain available. Initial B history collections and the latest 100 ledger entries are the accepted functional delivery baseline; proposed pagination is not implemented and SHALL NOT be claimed shipped. Richer history delivery remains a later presentation/volume-review consideration, not a new closeout feature.

#### Scenario: Server remains authoritative (B11)
- **WHEN** an authenticated player reads an offer and submits a decision
- **THEN** disclosed terms, compatibility and allowed actions SHALL come from server state and the mutation SHALL revalidate them
- **AND** another owner's session SHALL remain inaccessible

#### Scenario: Frontend reconciles meaningful outcomes
- **WHEN** a response is stale, conflicting or applied-but-unsaved
- **THEN** the client SHALL receive the appropriate outcome/reconciliation reference and refresh affected views rather than infer success from an HTTP acknowledgement
