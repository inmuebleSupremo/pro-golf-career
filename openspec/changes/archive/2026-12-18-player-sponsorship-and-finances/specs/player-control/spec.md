## MODIFIED Requirements

### Requirement: Sponsorship Accept or Decline
Human general offers SHALL await an optional player decision, never automatic signing, and allow direct accept/decline or one simplified counter. Commands SHALL use stable IDs/expected revisions, replay-safe outcomes, compatible intervals and disclosure before signing. Unanswered offers SHALL expire without blocking play. Future acceptance SHALL reserve the interval but defer rewards until activation. Existing equipment decisions SHALL use their mechanical path with shared sector/durability checks.

#### Scenario: Offers await an optional decision
- **WHEN** player opportunities are issued
- **THEN** they SHALL remain pending with readable deadline/terms/actions while ordinary golf remains available

#### Scenario: Stable compatible acceptance (B03, B04)
- **WHEN** a current compatible offer revision is accepted
- **THEN** one signed agreement/reservation SHALL result and durable success SHALL require its receipt-containing checkpoint
- **AND** reorder/replay/stale revision SHALL NOT sign a different agreement or duplicate rewards
