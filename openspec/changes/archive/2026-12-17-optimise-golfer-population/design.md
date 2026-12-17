# Design

## Policy and human accounting
WorldConfig.populationSize counts AI at bootstrap. defaults() selects 480 and proCardTarget=102. A created human joins Development in addition: 481 active members, 102 Pro / 379 Development. Adopting existing AI adds no member. The fixed target is TOTAL cards, so a human holding a Pro card occupies one of 102; no extra card is reserved. Qualification may temporarily exceed target, and retirements after review may thin membership. Target, actual membership and tournament attendance are distinct.

WorldConfig is the sole persisted policy. A nullable positive proCardTarget (less than initial AI population) means fixed cards; null means existing rounded 16% of current members, including human. The existing five/seven-argument custom constructors select null, even for an explicit custom 480 world. This avoids inferring new policy from old saved sizes or redefining custom configurations. The eight-argument constructor supports an explicit fixed target without adding a user-facing settings framework.

World supplies the configuration value to TourSystem on creation and restore. TourSystem.targetSize is authoritative at bootstrap and review. Tour snapshots retain membership/standings/history; their owning world's configuration supplies allocation on restore. Standalone legacy TourSystem and restore overloads preserve null/proportional semantics.

## Sporting lifecycle
Only the target calculation changes. The strongest initial AI obtain Pro membership. Annual review retains season points, ID tie-break, relegation priority, promotion priority, exemptions, ten-card relegation count and 34% movement limit. A shortage cannot bypass those limits. Retirement follows review and replacement joins Development one-for-one using the unchanged population offset/counter/seed and bundled naming/nationality policy. Retirees and historical records remain retained. Do not top up Pro after retirement.

## Persistence and compatibility
Add proCardTarget to existing saved WorldConfig; keep V8 envelopes, checksum and store protections. Absent/null values read as legacy at every population size; never reduce saved populations or rebalance on load. Preserve V2-V7 readers and identity migration. No duplicate policy in snapshots or application services. Unknown JSON fields are already ignored, making the addition structurally readable by old V8 binaries; those binaries do not understand retained cards and would lose the policy on resave. Policy-preserving continuation requires this candidate or later. No old-binary behavioural compatibility is claimed; an envelope bump solely to reject old binaries is unnecessary for the authorised additive change.

## Focused evidence
Use representative deterministic seeds and actual private field-building seams in test fixtures, without new production instrumentation. A frozen opening-state calendar census measures eligibility/occupancy and concentration, not a fully simulated season. Report attribute/potential summaries and cross-tour major representation; no quotas or rotation changes. Exercise repeated cheap ledger reviews, isolated V2-V8 saves, a bounded real sporting transition and a no-event full-population seasonal boundary. No extensive seasons, performance claim, owner saves or browser automation.
