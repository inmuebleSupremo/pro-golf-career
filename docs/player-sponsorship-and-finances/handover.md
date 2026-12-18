# Package B implementation handover — 17 December 2026

## Functional closeout — 18 December 2026

Package B is closed at its implemented functional scope following the owner's report that it works well enough to proceed. **The current commercial UI/UX and visual presentation are not accepted as the intended final experience.** The owner finds necessary offer/agreement information dense, small and legalistic; warning behaviour and Finance reconciliation were not fully confirmed manually. Narrow-screen rendering and keyboard access are also not manually confirmed. Retained automated evidence supports functional closure without converting those gaps into browser passes. The [deferred screenshot-led presentation handover](../commercial-presentation-review.md) records the Hub, equipment naming, logo-backing, profile and responsive concerns in full.

The owner authorises the named D deferrals: actual-career income/satisfaction/termination/loss/recovery patterns, matched standard-population incremental season cost, long-term save growth and consequential AI effects. Tasks 6.2/6.4/6.5 close on that limited disposition and existing automated evidence; all 29 tasks are complete at this scope. The standard B archive is `2026-12-18-player-sponsorship-and-finances`, including [criterion-by-criterion acceptance](../../openspec/changes/archive/2026-12-18-player-sponsorship-and-finances/acceptance.md). No material functional blocker is established; financial/persistence correctness is not waived. C is next but requires separate assessment and authorisation; comprehensive presentation refinement follows C and D.

Branch/HEAD remain `feature/player-sponsorship-and-finances` / `751aebe68ffba17b0786ab8958826c0261797fe5`; `develop` is `8ea85a3`. The 18 starting refinement changes are retained. The refinement and documentation/archive outputs remain uncommitted pending owner Git review/commit/merge. V9 careers, application code, assets and saves are unchanged by this documentation closeout. Subsequent implementation-era statements and the evidence table below are historical except where explicitly updated by this disposition.

## Historical implementation handover

Package B is implemented for review. Owner browser acceptance, review of the initial balance/performance evidence, OpenSpec closeout and owner Git operations remain outstanding. This is not an owner-acceptance or full-backend-green declaration. Package C has not begun.

## Authority and repository

Starting and final branch: `feature/player-sponsorship-and-finances`. HEAD remains `8ea85a3fe44c74b95fc26a28927e3909a159f3ed`. The original 15 untracked OpenSpec change files were retained. All implementation changes remain unstaged and uncommitted.

Governing sources remain Product Specification V1.2, Tournament Commercial Assignments V1.0, Package A's canonical specifications/catalogue/handover and the approved `player-sponsorship-and-finances` proposal/design/deltas. The preparation-era statements about absent authorisation are historical and superseded by the owner's implementation instruction. Earlier assessment conclusions are carried through the approved design; no new broad architecture investigation was undertaken.

Source SHA-256 fingerprints were reconfirmed:

| Source in the owner's Downloads directory | SHA-256 |
|---|---|
| Product Specification V1.2, filename ending `(3).md` | `0a1bd351eccfcfad3d534a28d2cd240538103ca3ad8c98e45540cbebd8ca8903` |
| Tournament Commercial Assignments V1.0 | `3f0649524f9253d695fd8d5b7a6da3dec5939a86fa4686ef9e8b8e12f967a1e0` |
| Approved final 102-of-102 ZIP | `e7d972c9d939974b1578eb8dc1f67d583d045314e1901ee7391d3f439de1e259` |

## Implemented architecture

- `sim/economy/SponsorshipBook.java` is career-account-owned state, captured by `FinancialAccount.Snapshot`. It holds stable offers/agreements, immutable minor-unit terms, revisions, one-counter outcomes, objective progress/reviews, reliability, notices, settlement receipts and command receipts. Equipment endorsement history is a small commercial association record; World still owns the mechanical deal, bag and payment schedule. There is no universal tournament/equipment contract engine.
- `sim/world/World.java` supplies the approved typed catalogue, independent commercial seeds, absolute-rank/form/tour/achievement standing, event-result identities and shared completed-week/season/retirement boundaries. Seasonal windows, first-win/major opportunities and pre-expiry renewals/alternative transitions are bounded. Eight general/apparel sectors and the separate human equipment sector replace the old overall cap. Pure historical domain helpers remain, but the old general sponsorship policy no longer runs.
- `app/world/WorldService.java` owns authenticated, world-locked commercial commands and checkpoint reconciliation. `CommercialController`, `CommercialDto` and the schema expose owned reads and stable-ID decisions. The persistent frontend shell reads only a lightweight checkpoint marker. No UI query runs whole-population commercial evaluation.
- `Manage → Sponsorships` owns general contract decisions, overview, active/future relationships, opportunities/renewals and history. `BrandLogo` and the unchanged catalogue/lookup are reused. Finance reports sporting/commercial/gross/net/expense/funds figures and recent ledger entries. Equipment retains gear decisions and independently names its commercial sponsor and actual mechanical/manufacturer identity. Inbox, Hub, player/AI profiles and selective existing news carry restrained projections.
- Legacy mutable-index general/equipment acceptance endpoints reject attempts to bypass the new commands. Existing sporting statistics, profile tournament earnings and sporting earnings records remain prize-money-only. Opening funds remain outside income.

The main changed source seams are `World`, `FinancialAccount`, `EconomyConstants`, `TransactionType`, `WorldService`, filesystem save admission/metadata, GraphQL schema/controllers/DTOs/error mapping, frontend commercial hooks/operations, Sponsorships and the listed existing presentation seams. Relevant tests and the implementation OpenSpec artifacts were updated. The complete working-tree inventory is in `verification-results.md`.

## Save admission and financial rules

Production writes and admission are **V9 only**. V2–V8/A careers are not migrated. Listings retain incompatible entries and disable their resume action. New-career creation preflights the reserved autosave, and destination checks under the existing slot lock protect both named and reserved incompatible files. Incompatibility is an actionable typed API error. No automatic deletion, truncation or replacement is performed; the owner controls deletion. New V9 books require valid continuation references and reconcilable settlement/ledger receipts. Unrelated identity/population/course defaults and decoder helpers remain available to isolated tests.

B establishes the supported new commercial-career baseline. No C/D reset is planned: existing B terms are frozen and later optional additions must use safe defaults without imposing new binding obligations on signed contracts.

Contracts use `[start,end)` playable-turn coordinates, with 1–5 seasonal equivalents. A late immediate acceptance retains the disclosed duration from its actual commencement; open offer revisions advance with career boundaries so stale dated quotes are rejected. The UI previews actual commencement/expiry and discloses cents.

For annual general retainer `R`, the season/closure credit is `roundHalfUp(R × active completed turns / playable turns per season)`. Retainers settle at seasonal boundaries or closure, independent of tournament attendance. General signing support pays once at activation, including future agreements only when due. Achieved incentives settle once. Unmet incentives pay nothing.

Voluntary release/disclosed binding breach can recover only `roundHalfUp(signing × unserved turns / total term turns)`, bounded by the signing support. Natural expiry, non-renewal, retirement and ordinary performance termination recover none. The release screen separately quotes earned retainer, achieved bonus, recovery and net settlement before confirmation; a stale agreement revision rejects an outdated quote. Immediate signing/release cannot retain unearned support. Retirement settles before exclusion and closes gear presentation without changing the retained inventory/loadout.

Existing equipment signing/retainer amounts retain their original double precision and full seasonal schedule. They are not silently subjected to the new general proration/recovery policy. Settlement keys cover those original payments too.

Command receipts bind request ID, target/revision/action and result. Settlement keys bind amount/category/ledger sequence. Repeated/lost-response requests cannot sign, provision or settle twice. A successful in-memory decision is **not** durable success: an accepted checkpoint containing state and receipts is required. Failed/uncertain checkpoints report `APPLIED_CHECKPOINT_PENDING`; conflicting mutations are blocked. Retry reconciles a matching committed receipt/lineage/generation or persists the same state. A newer conflicting head cannot be overwritten. Unexpected partial lifecycle failure requires safe reload rather than replaying sporting consumers. Existing filesystem replacement/CAS protections are retained; no database-style multi-file or arbitrary power-loss guarantee is claimed.

## Standing, objectives and quiet participation

General standing combines absolute ranking, current recent results, tour membership, wins/majors and bounded commercial reliability. Approved numerical tiers remain 1 highest/4 most accessible. Geography has a small preference, not nationality eligibility. Occupied sectors filter availability without lowering standing. The formula has no ranked-population denominator and does not change sporting attributes.

Current general offers normally contain a consistency expectation and a win incentive. Binding sector commitments are enforced at acceptance; there are no appearance or unavailable attendance obligations. Individual satisfaction is independent of overall standing: Delighted, Satisfied, Neutral, Concerned, Dissatisfied. Assessments require sufficient completed results and new opportunities since the previous review. Missing/injured/withdrawn opportunities do not fabricate failure. Concern, a subsequent warning and failed recovery precede permitted performance termination; natural expiry takes precedence at the contractual end. Renewals consider current market standing, retained satisfaction and modest duration/renewal continuity. Signed prior amounts do not change.

Offers, important deadlines, material concerns/warnings, renewal prospects and closure produce deduplicated player attention. Resolved offers and recovered concerns stop remaining actionable. There are no routine per-result/payment notifications. AI uses the shared general rules at meaningful boundaries, auto-accepts compatible proposals and has no negotiation simulation, personal Inbox, finite brand slots or new equipment endorsement machinery. Ignoring offers does not block career advancement or create a commercial fine.

## Equipment decision and evidence

All five approved GE identities resolve independently beside the four original paid mechanical profiles. Identity draws use an independent seed; the inventory and selected bag retain their real existing identities. Mechanical generators, shot characteristics, acquisition, payment coefficients and sporting RNG were not redeveloped.

The owner explicitly approved retaining the measured effect of neutralising former shared commercial momentum, with no compensatory payment/gear changes or parallel legacy calculation. Across 64 seeds at each frozen input, neutral momentum reproduces offers exactly. At base 0.4 with former momentum +0.2, old/neutral offers are 3/2, mean retainers 307,808.27/233,836.04 and mean gear tiers 0.8840/0.8353. At base 0.6 with former momentum −0.2 the direction reverses. Full comparison rows are emitted by `CommercialEquipmentComparisonTest`. Combined general/equipment income is included in calibration below.

## Initial economic evidence

These are diagnostics, not promised income bands or final production thresholds. Initial trials commonly filled all eight general sectors; opportunity availability and per-partnership values were reduced within commercial tuning. No tournament prize, entry/travel cost, staffing affordability rule or debt restriction was introduced to create pressure.

`CommercialCalibrationTest` supplies 32 deterministic seeds (1001–1032) per controlled profile, five 30-turn equivalents per career. The profiles are emerging Development, established Development, promoted Pro, established Pro, elite, loss/recovery with a missed-results season, and passive. These are crafted standing/result fixtures, not claims that 224 natural careers reached those sporting levels. The active combined-income fixtures include an unchanged 90,000 annual equipment retainer; passive fixtures accept neither source. Final distributions and counts are recorded in `verification-results.md`. Peak portfolio sizes are reported explicitly, rather than presented as ordinary/current entitlements.

Three paired real World runs (1201–1203, 16 AI, 3 playable weeks/season, 3 seasons) compare the same current implementation with/without general commercial activation. Passive human commercial income is zero in all three; prize income is 208,802.88 / 391,600.00 / 104,401.44; expenses are 60,000 each; ending funds are 198,802.88 / 381,600 / 94,401.44. These samples have no passive-player debt. A separate controlled negative-balance fixture (1210) establishes actual mechanics: a player starting at −100,000 still enters an event, earns zero prize and ends at −120,000. It does not claim that normal sponsorship loss necessarily causes debt or prevents staff retention.

Income changes affect AI spending: the paired samples show higher expenditure and different final selected bags. The changed-bag counts are not equipment purchase counts; purchase frequency and category-specific expenditure were not separately recorded. Two samples retain identical mean AI prize outcomes; one changes from 271,571.68 to 269,731.27. This is an observed indirect financial effect, not a change to scoring code or a promise of identical long-term progression.

Seed 1204 measures default 480-account commercial processing over five seasonal equivalents/72,000 account-turns, allocation and empty-versus-activated V9 save size. Representative full-world pair times and save-size changes are recorded with their limitations. Compact 3-week worlds are not a full standard-calendar performance guarantee; broader integrated C/D consolidation remains deferred. No arbitrary performance budget is asserted as owner-approved.

## Verification disposition and acceptance mapping

See `verification-results.md` for exact command families, counts, known baseline failures and resolved intermediate failures. Focused rules, persistence, concurrency, gear, financial and sporting checks have passed; the backend-wide suite is not established green. The two A failures were reproduced in an unchanged temporary HEAD export. An additional old pending-save message assertion was also independently reproduced there and left unchanged.

| Criteria | Implemented and automated evidence | Acceptance |
|---|---|---|
| B01 | V9 admission/round-trip, protected old files, actionable errors, 480 AI/102-card policy | Functionally closed on retained evidence |
| B02 | Sector intervals, >3 general partners, future reservations, human equipment boundary | Functionally closed on retained evidence |
| B03 | Stable offers, accept/decline, deadline, one final counter, persisted outcomes | Functionally closed; dense presentation deferred |
| B04 | Pending/active/closed lifecycle, expiry/renewal/transition, durable receipts | Functionally closed on retained evidence |
| B05 | Absolute-rank/form/tour/achievement/reliability standing; isolated equipment valuation | Functionally closed; neutral-input effect approved |
| B06–B07 | Automatic objective progress, opportunity-aware reviews, warning/recovery/consequences | Automated basis retained; warnings not manually confirmed; presentation and actual-career patterns deferred |
| B08 | Proration, signing/bonus/closure/retirement, replay/CAS/fault/retry protections | Automated basis retained; manual Finance reconciliation unconfirmed; clarity deferred |
| B09 | Five GE identities, unchanged original gear/payment path and bounded differential evidence | Functionally closed; equipment naming presentation deferred |
| B10 | Shared automated AI rules, selective profiles/news, measured processing | Initial bounded evidence accepted; matched season cost/AI effects carried to D |
| B11 | Sponsorships/Finance/Inbox/Hub/Equipment/profiles, responsive markup and UI tests | Functional scope closed; final UI/UX expressly unaccepted; no manual narrow/keyboard pass |
| B12 | Initial seeded cohorts, failed-hypothesis correction, economics/allocation/save-size diagnostics | Initial diagnostics accepted with named D deferrals, not integrated certification |
| B13 | Focused sporting/financial/equipment/persistence preservation, classified baseline exceptions | Functionally closed; full backend suite not established green |
| B14 | No assignment loading, sponsored event presentation, attendance goals or Calendar obligations | Closed; C requires separate direction |
| B15 | Ignored/declined offers expire without forced screens; actual passive career continuation | Functionally closed; no guaranteed financial comfort claimed |

D01 uses A identities with B's V9/GE activation; D02 relationships, D03 simplified contracts, D04 standing, D05 objectives/satisfaction and D06 commercial money are covered here. D08 renewals/loyalty/AI and D09 personal commercial interfaces are covered. D07 tournament sponsorship, D05 attendance-linked objectives and D09 tournament/Calendar/event commercial surfaces remain explicitly C-only. D consolidates integrated evidence after C. No approved B requirement is intentionally displaced into a new equipment, gameplay or management package.

## Owner handover and operational boundaries

Follow the single exercise in `browser-acceptance.md`. The two crafted QA saves are generated only under `backend/target/commercial-acceptance/review/`. They have not been installed in owner save storage. Owner browser outcomes and acceptance must be recorded before archive/closeout. The active OpenSpec change remains unarchived; canonical specs have not been prematurely rewritten.

No Docker, browser automation, Git staging/commit/push/merge/branch operation, owner-save modification/deletion, artwork change or tournament sponsorship activation was performed. Tests used temporary/build-output stores. Catalogue text portability is handled by narrowly scoped `.gitattributes`; approved text content/BOM/provenance and byte-exact PNG hashes remain intact. Build/codegen caches and QA fixtures remain in their normal ignored output locations. Package C has not begun.
