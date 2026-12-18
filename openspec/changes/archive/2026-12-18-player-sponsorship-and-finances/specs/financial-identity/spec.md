## MODIFIED Requirements

### Requirement: Financial Identity
Every Professional Golfer SHALL retain a persistent financial identity. Reporting SHALL distinguish sporting receipts, gross commercial receipts including equipment, combined gross income, recovery/other expenditure, net commercial cash and available funds. Opening funds SHALL NOT count as income. Sporting statistics/prize records/earnings leaderboards SHALL remain sporting-only. Existing ambiguous player-profile sporting earnings SHALL NOT silently become total commercial income.

#### Scenario: Categories reconcile (B08, B11)
- **WHEN** prizes, signing/retainer/bonus income and a disclosed recovery are posted
- **THEN** funds SHALL equal opening plus receipts minus expenditure and each reporting total SHALL use its correct category
- **AND** sporting earnings/leaderboards SHALL exclude commercial income/recovery

### Requirement: Economic Integrity
Every credit/debit SHALL retain an auditable immutable ledger record. Discretionary expenditure SHALL require available funds; mandatory obligations MAY create debt under existing rules. Commercial obligations SHALL use stable persisted settlement keys with amount/category and ledger references. Reprocessing SHALL NOT pay/charge twice; inconsistent key reuse SHALL fail. Existing tournament amounts and equipment benefit values SHALL remain unchanged.

#### Scenario: Commercial replay is deduplicated
- **WHEN** activation, retainer, bonus or closure is retried after save/reload
- **THEN** its receipt SHALL prevent duplicate posting, including a settled-zero obligation
- **AND** conflicting amount/category for the same key SHALL be rejected

#### Scenario: Negative-balance rules remain
- **WHEN** a mandatory recovery exceeds funds or a discretionary purchase is unaffordable
- **THEN** the charge SHALL be recorded as debt and the purchase SHALL be declined without inventing entry restrictions

## ADDED Requirements

### Requirement: Disclosed activation accrual and closure settlement
Signing rewards SHALL be paid once at activation, not future acceptance. General retainers SHALL settle seasonally using disclosed proportional partial-period rules. Earned closure/retirement amounts SHALL settle once accounting for already-paid amounts. Limited unearned signing recovery SHALL apply only under disclosed reviewed conditions; ordinary non-renewal/expiry/retirement SHALL NOT invent penalties. Equipment's original package/cadence SHALL be preserved and disclosed distinctly. Proposed exact general arithmetic P02/P03 and equipment exception P05 SHALL be reviewed before implementation.

#### Scenario: Partial season and closing accrual (B08)
- **WHEN** a general agreement activates/closes within a season
- **THEN** credited retainer SHALL reflect the disclosed active completed-turn fraction rounded once, without duplicate season/closure reward
- **AND** renewal SHALL NOT repeat signing money unless the new linked term explicitly includes it

#### Scenario: Immediate release cannot create signing gain
- **WHEN** a golfer activates and immediately voluntarily releases a recoverable-signing agreement before serving a turn
- **THEN** disclosed unearned signing recovery SHALL eliminate that gain without extra invented penalties
- **AND** replay SHALL NOT create another payment/charge

#### Scenario: Retirement has a complete financial boundary
- **WHEN** a golfer retires at the existing boundary
- **THEN** earned applicable amounts and already-due equipment benefits SHALL settle once before exclusion from finance
- **AND** future inactive commitments SHALL close without signing rewards or retrospective penalties
