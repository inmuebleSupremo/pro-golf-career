# financial-identity Specification

## Purpose
TBD - created by archiving change add-economy. Update Purpose after archive.
## Requirements
### Requirement: Financial Identity
Every Professional Golfer SHALL retain a persistent financial identity. Reporting SHALL distinguish sporting receipts, gross commercial receipts including equipment, combined gross income, recovery/other expenditure, net commercial cash and available funds. Opening funds SHALL NOT count as income. Sporting statistics/prize records/earnings leaderboards SHALL remain sporting-only. Existing ambiguous player-profile sporting earnings SHALL NOT silently become total commercial income.

#### Scenario: Categories reconcile (B08, B11)
- **WHEN** prizes, signing/retainer/bonus income and a disclosed recovery are posted
- **THEN** funds SHALL equal opening plus receipts minus expenditure and each reporting total SHALL use its correct category
- **AND** sporting earnings/leaderboards SHALL exclude commercial income/recovery

### Requirement: Tournament Earnings

Prize money SHALL be awarded automatically according to Tournament results, credited to the golfer's available funds and tournament earnings, and preserved as part of permanent Career financial history.

#### Scenario: Prize money is awarded from a result

- **WHEN** a golfer finishes a Tournament in a paying position
- **THEN** their prize money SHALL be credited automatically to available funds and tournament earnings, and recorded

#### Scenario: Non-paying finishes credit nothing

- **WHEN** a golfer finishes outside the paying positions
- **THEN** no prize SHALL be credited, and their earnings SHALL be unchanged

### Requirement: Career Expenses

Professional Golfers SHALL incur Career-related expenses (for example tournament entry and travel), debited from their available funds and accumulated into career expenses.

#### Scenario: Competing incurs expenses

- **WHEN** a golfer competes in a Tournament
- **THEN** the associated career expenses SHALL be debited from available funds and added to career expenses

### Requirement: Economic Integrity
Every credit/debit SHALL retain an auditable immutable ledger record. Discretionary expenditure SHALL require available funds; mandatory obligations MAY create debt under existing rules. Commercial obligations SHALL use stable persisted settlement keys with amount/category and ledger references. Reprocessing SHALL NOT pay/charge twice; inconsistent key reuse SHALL fail. Existing tournament amounts and equipment benefit values SHALL remain unchanged.

#### Scenario: Commercial replay is deduplicated
- **WHEN** activation, retainer, bonus or closure is retried after save/reload
- **THEN** its receipt SHALL prevent duplicate posting, including a settled-zero obligation
- **AND** conflicting amount/category for the same key SHALL be rejected

#### Scenario: Negative-balance rules remain
- **WHEN** a mandatory recovery exceeds funds or a discretionary purchase is unaffordable
- **THEN** the charge SHALL be recorded as debt and the purchase SHALL be declined without inventing entry restrictions

### Requirement: Financial History

The simulation SHALL permanently preserve financial history — including career and seasonal earnings, sponsorship history, and major financial milestones — contributing to Career legacy.

#### Scenario: Financial history is preserved

- **WHEN** financial activity occurs over a Career
- **THEN** the account SHALL preserve the transaction history and major financial milestones for the life of the Career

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

