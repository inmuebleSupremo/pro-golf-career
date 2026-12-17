## ADDED Requirements

### Requirement: Additive allocation policy persistence
V8 saves SHALL persist the world's nullable fixed total Pro-card target in WorldConfig and SHALL restore it before future allocation. An absent/null target in supported V2-V8 saves SHALL retain historical proportional allocation regardless of saved population size. Restoration SHALL NOT resize populations, rebalance memberships or rewrite unrelated identities, sporting state, history, earnings, achievements or replacement counters. Existing identity migration and legacy readers SHALL remain supported. No new envelope version SHALL be required for this additive field.

#### Scenario: Retained target survives reload
- **WHEN** a standard new career is saved and reloaded
- **THEN** 480 AI, assigned V8 identities, memberships and the 102-total-card policy SHALL survive unchanged and subsequent reviews SHALL use that policy.

#### Scenario: Existing career retains its meaning
- **WHEN** a supported legacy or V8 career lacks the allocation field
- **THEN** its saved population and sporting state SHALL remain intact and future review SHALL use the historical rounded 16% rule, including human accounting.
