# Package B automated evidence — 17 December 2026

## Documentation closeout disposition — 18 December 2026

The owner authorises functional closeout using the retained evidence and explicitly deferred D/presentation scope. Final commercial UI/UX and visual presentation remain unaccepted. Warnings, Finance reconciliation, narrow rendering and keyboard access were not fully confirmed manually; no such pass is inferred. The prior review-pending text below is historical. See [archived acceptance](../../openspec/changes/archive/2026-12-18-player-sponsorship-and-finances/acceptance.md) and [deferred presentation/D evidence](../commercial-presentation-review.md).

Closeout performs active-change/archived-change and canonical strict OpenSpec validation, task/reference/inventory checks, `git diff --check` and before/after hashes of the nine existing modified/new frontend files. No application tests, builds, asset processing, simulations or browser operations are rerun. The historical 130/131 targeted backend result, two separately characterised A failures, additional included provenance failure, incomplete long equipment simulation with bounded alternatives and 50/50 refinement frontend result retain their exact recorded meaning. No full-backend-green or final visual acceptance is claimed.

Closeout result: standard archive `2026-12-18-player-sponsorship-and-finances` completed, synchronising ten capabilities (+18 added / 10 modified requirements, none removed). Active change and archived change strict validation passed; **87/87 canonical specifications** passed strict validation. The archive's suggestion to split more than ten deltas is non-blocking and the approved coherent package is retained. All 29 tasks are checked at the documented limited scope. All nine frontend files are byte-identical to their closeout-start versions. Final branch/HEAD remain `feature/player-sponsorship-and-finances` / `751aebe68ffba17b0786ab8958826c0261797fe5`; no staged files. All original refinement edits are retained; removed active-change paths are the normal archive move. See archived acceptance for the final inventory and operational confirmation.

## Functional usability refinement — 18 December 2026

Fresh baseline: clean `feature/player-sponsorship-and-finances`, HEAD `751aebe68ffba17b0786ab8958826c0261797fe5`; `develop` `8ea85a3fe44c74b95fc26a28927e3909a159f3ed`. The implementation and evidence below are retained historical B results, not simulations rerun for this frontend-only follow-up. See [refinement scope and acceptance disposition](usability-refinement.md).

From `frontend`, final focused command:

```text
pnpm exec vitest run src/components/career/views/sponsorships-view.test.tsx src/components/career/views/commercial-surfaces.test.tsx src/components/career/golfer-profile.test.tsx src/components/app/brand-logo.test.tsx src/components/command/hub-dashboard.test.tsx src/components/command/sidebar.test.tsx --maxWorkers=2
```

**50/50 tests passed across six files**, final run 5.90 seconds. Repeated runs are not additional distinct checks. Coverage includes essentials outside collapsed details, final revised/late acceptance dates, exact stable IDs/revisions/actions, future-income exclusion, objective targets/progress, persisted recovery wording after acknowledgement, relationship anchors without duplicate IDs, received-versus-contracted finance/cents, equipment sponsor/profile separation and original gear command, save-pending gating/retry and decorative logo naming. Narrow-width evidence is semantic/local wrapping markup, not a rendered viewport measurement. Owner keyboard/visual confirmation is pending.

`pnpm typecheck` (including GraphQL codegen), `pnpm lint`, `pnpm build`, and root `openspec validate player-sponsorship-and-finances --strict --no-interactive` passed. Production build retains the existing routes, including `/career/[id]/sponsorships`. No dependencies, schema or generated source files are added to version control. The scoped formatter's first sandboxed write attempt was denied with EPERM; the authorised run outside that filesystem boundary succeeded. Unrelated equipment formatting was subsequently retained as at baseline to keep the diff focused.

No backend source/API/state changes justify a fresh backend test run, and no simulations or full frontend suite are rerun. The **130/131 targeted backend** result below remains historical: its one failure is the independently reproduced pre-existing pending-save message assertion; the two other accepted A failures were reproduced separately, not counted as current-tree successes. The full backend suite is not established green. The original long equipment simulation remains incomplete with its accepted bounded alternative. Earlier 54/54 focused frontend and 92/92 serial renderer results are historical, not this refinement's fresh count.

Initial evidence does not establish natural-career commercial-to-sporting income, natural termination/recovery distributions, matched standard-population incremental full-season processing cost or long-term save growth. Named D deferrals are recommended for explicit owner approval, not claimed approved or verified. Task 6.2 remains open; broad satisfactory interim browser feedback does not complete 6.4 or final acceptance/6.5. Comprehensive commercial visual refinement follows C and D. No archive or C start.

This is a focused verification ledger, not a full-suite-green or owner-browser-acceptance claim. Latest results per distinct targeted test are counted; repeated runs are not counted again. Commands ran on Windows with Java 21.0.12.1, the repository Maven/frontend toolchain and OpenSpec CLI 1.5.0. Production/owner save directories were not used.

## Backend command ledger

From `backend`, the Java 21 environment was selected for each Maven invocation:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
```

`mvn -q -DskipTests compile` and `mvn -q -DskipTests test-compile` passed after implementation integration. Focused `mvn -q '-Dtest=…' test` runs used these exact selector groups during implementation; a repeated class in later groups is a rerun, not another distinct check:

```text
SponsorshipBookTest,CommercialCommandsTest,ArchitecturePurityTest,CommercialResourcesTest
SponsorshipBookTest,CommercialCommandsTest,CommercialEquipmentComparisonTest,CommercialCalibrationTest,ArchitecturePurityTest,CommercialResourcesTest,CommercialEquipmentLifecycleTest
SponsorshipBookTest,CommercialCommandsTest,CommercialV9AdmissionTest,CommercialGraphQlTest,FinancialAccountTest,EquipmentInventoryTest,EquipmentBrandFitTest,EquipmentShotEffectTest,EquipmentWorkabilityFeelTest,ArchitecturePurityTest
SponsorshipBookTest,CommercialCommandsTest,CommercialV9AdmissionTest,CommercialGraphQlTest,FilesystemSaveConflictTest,WorldCrossSessionAutosaveTest,WorldSaveProvenanceTest
SponsorshipBookTest,CommercialCommandsTest,CommercialV9AdmissionTest,FilesystemSaveGameStoreTest,FilesystemSaveConflictTest,WorldCrossSessionAutosaveTest,CommercialFoundationPersistenceTest,PopulationPolicyPersistenceTest,IdentityEnvelopeTest,WorldSponsorshipCapTest
CommercialAcceptanceFixturesTest,CommercialGraphQlTest,WorldServiceRoundReviewCheckpointTest
CommercialPerformanceTest,CommercialCalibrationTest,CommercialEquipmentComparisonTest,CommercialEquipmentLifecycleTest,WorldHealthTest,WorldEventNamingTest,WorldEconomyStakesTest,ArchitecturePurityTest
SponsorshipBookTest,CommercialCommandsTest,CommercialTransitionTest,CommercialV9AdmissionTest,CommercialGraphQlTest,CommercialAcceptanceFixturesTest,CommercialCalibrationTest,CommercialPerformanceTest,WorldUnsavedCheckpointOutcomeTest,WorldSeasonAdvanceOperationTest,ArchitecturePurityTest
WorldSeasonAdvanceOperationTest,WorldUnsavedCheckpointOutcomeTest,CommercialCommandsTest,CommercialTransitionTest,CommercialGraphQlTest,ArchitecturePurityTest
WorldSeasonAdvanceOperationTest,WorldUnsavedCheckpointOutcomeTest,CommercialCommandsTest,CommercialTransitionTest,SponsorshipBookTest,CommercialV9AdmissionTest,ArchitecturePurityTest
SponsorshipBookTest,CommercialCommandsTest,CommercialTransitionTest,CommercialAcceptanceFixturesTest,CommercialResourcesTest,ArchitecturePurityTest
CommercialEquipmentLifecycleTest,CommercialEquipmentComparisonTest,CommercialPerformanceTest,CommercialAcceptanceFixturesTest,CommercialGraphQlTest,CommercialCommandsTest,CommercialV9AdmissionTest,ArchitecturePurityTest
CommercialGraphQlTest,SponsorshipBookTest,CommercialTransitionTest,ArchitecturePurityTest
WorldEconomyTest#theSeasonalSponsorshipCycleRuns,SponsorshipTest,EconomyBoundaryTest,WorldConcurrentEventCompletionTest
CommercialGraphQlTest,WorldConcurrentEventCompletionTest
WorldPlayerControlTest,WorldPlayerServiceTest,WorldGraphQlApiTest#careerInboxAggregatesOnlyCurrentlyActionableCareerState
CommercialCalibrationTest,CommercialPerformanceTest,CommercialAcceptanceFixturesTest,CommercialTransitionTest,SponsorshipBookTest
SponsorshipBookTest,CommercialTransitionTest,CommercialCommandsTest,CommercialAcceptanceFixturesTest,CommercialCalibrationTest,CommercialPerformanceTest,CommercialEquipmentLifecycleTest,WorldSeasonAdvanceOperationTest,ArchitecturePurityTest
CommercialStandingIsolationTest,ArchitecturePurityTest
```

Fixture-export runs additionally used `'-Dcommercial.acceptance.export=true'`. The final player service/Inbox run used `'-Dprogolf.saves.dir=target/commercial-final-service-saves'`. Filesystem tests otherwise use their own temporary directories; Spring tests use test/build-output storage or a separate temporary directory. The explicit test report inventory below is the final authority for distinct counts.

Rules evidence includes all partial-start positions in a six-turn season, 1–5-season durations and every closure point; one-counter/revision/receipt conflicts; eight concurrent general sectors; half-open same/different-brand successors; signing only on activation; retirement before pending activation; expectation recovery/missing opportunities; exact settlement conflicts; stale release quotes; real filesystem before-write/after-move faults; concurrent duplicate requests; saved negotiation/decline outcomes; and V2–V8 rejection/byte preservation. The gear tests cover all five identity mappings and original signed bag/retainer/expiry behavior. Explicit World-level standing tests cover fixed absolute rank versus ranked-population size and general-reliability isolation from equipment and sporting outcomes.

## Baseline exceptions and changed assertions

An unchanged `git archive HEAD backend` export was made under a unique temporary directory, without switching or changing the repository. Java 21 reproduced:

- `WorldEconomyTest#seasonEndFinancialRankingMatchesPreOptimisationFixture`: expected the old pair of tied golfer IDs; actual was `golfer-d9dcb1375afe1314`. The unrelated fixture assertion was not weakened.
- `WorldSnapshotRoundTripTest#snapshotRejectsPendingEventRatherThanSilentlyDroppingBallState`: expected `Cannot snapshot while a player event is pending`; actual adds `outside review`. The pending snapshot guard and its assertion were not altered.
- `WorldSaveProvenanceTest#pendingEventStillRejectsSaveWithoutRebindingProvenanceOrOverwritingASlot`: expected the old snapshot-message fragment; actual is `Use Save & Return only at a completed-round review`. This additional pre-existing failure was reproduced separately and left unchanged.

The first two are the accepted A exceptions; the third is an additionally characterised baseline exception, not silently counted as an A result. The current targeted `WorldSaveProvenanceTest` run retains that one failure. **The full backend suite is not established green.**

Approved B behavior legitimately replaced assertions in `WorldSponsorshipCapTest`, the pending/index-signing player-control/service cases, the seasonal sponsorship case in `WorldEconomyTest`, and the Inbox's old cap-based attention expectation. V9 tests now reject old production admission while retaining isolated unrelated decoder/default helpers. The A foundation version assertion moves to V9. Review-corruption inputs use V9; old V6 review admission is rejected without changing its file. Cross-session tests expect the earlier completed-turn checkpoint boundary. Concurrent/unsaved completion mocks now model a completed pending event and assert that the second request is rejected before a second consumer call; original single-result/single-payment/single-checkpoint protections remain. No sporting calibration assertion was weakened.

Intermediate implementation runs found and corrected integration/test-fixture defects, including lambda capture, public account construction, monetary floating-point comparison at the existing double ledger boundary, accurate completed-event mocks, typed GraphQL test error inspection, dated quote revisions and season-operation lock ordering. Latest focused results replace those failed intermediate attempts. Known baseline failures remain visible above.

The original long default-scale equipment simulation was not rerun or represented as passed. Its accepted bounded alternative is retained and extended by the new 64-seed differential, isolated World comparison and bounded full deal lifecycle.

## Catalogue and frontend commands

`python scripts/commercial-library.py verify` passed: 34 approved IDs/metadata, 102 original PNG hashes/manifest references, 24,899,603 PNG bytes, and generated lookup parity. `CommercialResourcesTest` additionally passed full image decoding, exact dimensions and transparency checks. No art was regenerated. `.gitattributes` pins the approved catalogue/lookup LF text and the original CRLF/BOM manifest; PNGs remain byte-preserved. No broad formatting or asset duplication was performed.

Frontend commands from `frontend`:

```text
pnpm codegen
pnpm typecheck
pnpm lint
pnpm build
pnpm test
pnpm exec vitest run src/components/career/views/sponsorships-view.test.tsx src/components/command/hub-dashboard.test.tsx src/components/command/sidebar.test.tsx src/components/app/brand-logo.test.tsx src/components/app/home-menu.test.tsx src/components/career/golfer-profile.test.tsx src/components/onboarding/create-golfer-form.test.tsx --maxWorkers=2
pnpm exec vitest run src/components/play/course-family-render.test.tsx src/lib/play/premium-links-integration.test.ts src/lib/play/premium-parkland-acceptance.test.ts src/lib/play/premium-parkland-property.test.ts --maxWorkers=1
```

The initial broad `pnpm test` attempt completed 559 tests: 543 passed, 16 failed. Eight failures were the newly affected navigation/mock expectations, which were corrected for the approved integration. Eight were timeouts in unchanged renderer tests under unrestricted concurrent workers. Without modifying their assertions or timeouts, the four renderer files passed **92/92** when run with one worker. The final focused commercial/affected interface/onboarding group passed **54/54** across seven files. Do not describe the initial unrestricted run as green or add its repeated checks to the focused distinct count. Targeted Prettier commands were confined to the new commercial files.

GraphQL codegen, type checking, lint and production build passed. Build output includes `/career/[id]/sponsorships`. Tests check exact IDs/revisions/actions, final-counter controls, release confirmation, checkpoint retry/gating, cents, optional participation, responsive wrapping/disclosure, logos/fallbacks and the incompatible-autosave onboarding message. They are automated presentation evidence, not owner visual acceptance.

## Final economic observations

32 seeds (1001–1032) × five seasonal equivalents per profile. Amounts below are average annual **combined** commercial income over the five-year fixture; active scenarios include 90,000/year unchanged equipment income. The supplied profile/result scenarios are crafted diagnostics, not natural sporting progression or guaranteed reward bands.

| Profile | Annual combined P10 / median / P90 | Peak general portfolio P10 / median / P90 | Offers / closures / renewals (all 32 careers) |
|---|---|---|---|
| Emerging Development | 96,897 / 100,164 / 103,794 | 1 / 2 / 3 | 152 / 127 / 16 |
| Established Development | 117,532 / 126,108 / 140,390 | 2 / 4 / 5 | 254 / 117 / 92 |
| Promoted Pro | 202,755 / 237,717 / 294,894 | 2 / 4 / 5 | 280 / 118 / 93 |
| Established Pro | 443,097 / 595,557 / 812,901 | 2 / 4 / 5 | 304 / 131 / 104 |
| Elite | 1,588,803 / 2,461,039 / 3,076,261 | 3 / 5 / 6 | 351 / 146 / 128 |
| Loss/recovery, including a no-result period | 219,465 / 345,920 / 496,993 | 2 / 3 / 4 | 238 / 104 / 69 |
| Passive | 0 / 0 / 0 | 0 / 0 / 0 | 193 / 0 / 0 |

Emerging general support is approximately 10,164/year at the median after removing the controlled 90,000 equipment assumption; do not mistake that equipment assumption for a new-career equipment entitlement. Emerging agreements use Tier 4; stronger cohorts include higher prestige without changing catalogue numbering. No eight-general-sector full portfolio appeared in these final cohorts, while explicit sector tests establish that more than three partners and all eight general sectors remain legal. The initial hypothesis that routinely filled eight sectors was rejected and tuned through commercial availability/value parameters only.

The loss/recovery case changes supplied commercial standing, produces poor-result warnings and includes a missed-results season; it does not claim naturally generated injury/relegation histories. Existing tour/health behavior has separate preservation evidence. Multi-season standard-calendar consolidation remains an integrated D responsibility, not a claim established by these compact fixtures.

Real World pairs (1201–1203, 16 AI, three 3-week seasons) measure actual expenditure effects:

| Seed | AI mean commercial receipts over 3 seasons | AI mean expenditure control → enabled | Changed AI bags | AI mean prize control → enabled | Snapshot JSON bytes control → enabled |
|---|---:|---|---:|---|---|
| 1201 | 381,607.31 | 201,613.62 → 267,673.49 | 11 | 292,546.59 → 292,546.59 | 211,080 → 384,296 |
| 1202 | 417,371.92 | 159,293.54 → 235,255.11 | 13 | 271,571.68 → 269,731.27 | 208,502 → 400,947 |
| 1203 | 381,069.81 | 188,158.47 → 295,594.01 | 12 | 299,071.68 → 299,071.68 | 207,880 → 368,093 |

Passive humans continue in all three pairs with zero commercial income and no debt at the nine observed boundaries. The separate seed-1210 controlled debt fixture enters an actual event from −100,000, earns zero prize and ends at −120,000. It confirms existing entry/mandatory-charge behavior, not an ordinary forecast of sponsor-loss debt. Existing staff policy can respond to being in debt; no new entry or staffing restriction was added, and these results do not prove inevitable staff loss after sponsorship loss.

## Performance and limits

Final seed-1204 commercial-only measurement: 480 accounts × five 30-turn equivalents = 72,000 account-turns; **147.58 ms** elapsed, **103,993,136 allocated bytes** for the measured run. Allocation is total generated allocation, not retained heap. An empty-book V9 standard-world save is **2,955,169 bytes**; activated bootstrap is **3,819,551 bytes**, an increase of 864,382 bytes (about 29.2%). Both use the current V9 schema; the control is not a V8 old-reader measurement.

The three compact World pairs measured control/enabled elapsed times of 1645.09/1407.93, 1723.93/1671.05 and 1578.77/1489.68 ms. These are bounded single paired observations affected by JIT/load; they do not prove a speedup or a statistical performance ceiling. Bounded commercial-only and World evidence supports review, with owner acceptance budgets still pending. No arbitrary threshold is called approved.

## Validation and final review

Strict workflow: `openspec validate player-sponsorship-and-finances --strict --no-interactive`. The active change must remain unarchived until owner acceptance. `git diff --check`, branch/HEAD, staged-file inventory, the 15-file change inventory, PNG count, catalogue hashes and untracked-file review form the final repository check. Build outputs, generated GraphQL files, `.next`, Maven output and QA fixtures remain ignored outputs, not added source artifacts. No temporary edit script is retained.

Owner acceptance and initial calibration/performance review are outstanding; see `browser-acceptance.md`. No Docker, browser automation, owner-save operations, branch/stage/commit/push/merge or Package C activation occurred.

<!-- The final targeted-test and working-tree inventories are appended after verification completes. -->

## Final targeted-test inventory

Latest report per listed class: **130/131 completed distinct targeted backend checks passed**; 1 retained, independently reproduced pre-existing failure. This aggregates focused runs, not a single full-suite execution. The two other accepted A failures were reproduced in the unchanged baseline export and are not added as current-tree successes.

| Test class | Completed | Passed | Failed |
|---|---:|---:|---:|
| `SponsorshipBookTest` | 10 | 10 | 0 |
| `CommercialCommandsTest` | 5 | 5 | 0 |
| `CommercialResourcesTest` | 4 | 4 | 0 |
| `ArchitecturePurityTest` | 1 | 1 | 0 |
| `CommercialEquipmentComparisonTest` | 2 | 2 | 0 |
| `CommercialCalibrationTest` | 2 | 2 | 0 |
| `CommercialEquipmentLifecycleTest` | 1 | 1 | 0 |
| `CommercialGraphQlTest` | 2 | 2 | 0 |
| `CommercialV9AdmissionTest` | 1 | 1 | 0 |
| `FinancialAccountTest` | 7 | 7 | 0 |
| `EquipmentInventoryTest` | 2 | 2 | 0 |
| `EquipmentBrandFitTest` | 2 | 2 | 0 |
| `EquipmentShotEffectTest` | 2 | 2 | 0 |
| `EquipmentWorkabilityFeelTest` | 3 | 3 | 0 |
| `FilesystemSaveConflictTest` | 3 | 3 | 0 |
| `WorldCrossSessionAutosaveTest` | 2 | 2 | 0 |
| `WorldSaveProvenanceTest` | 7 | 6 | 1 |
| `FilesystemSaveGameStoreTest` | 18 | 18 | 0 |
| `CommercialFoundationPersistenceTest` | 1 | 1 | 0 |
| `PopulationPolicyPersistenceTest` | 3 | 3 | 0 |
| `IdentityEnvelopeTest` | 1 | 1 | 0 |
| `WorldSponsorshipCapTest` | 2 | 2 | 0 |
| `CommercialAcceptanceFixturesTest` | 1 | 1 | 0 |
| `WorldServiceRoundReviewCheckpointTest` | 7 | 7 | 0 |
| `CommercialPerformanceTest` | 2 | 2 | 0 |
| `WorldHealthTest` | 4 | 4 | 0 |
| `WorldEventNamingTest` | 5 | 5 | 0 |
| `WorldEconomyStakesTest` | 2 | 2 | 0 |
| `WorldUnsavedCheckpointOutcomeTest` | 2 | 2 | 0 |
| `WorldSeasonAdvanceOperationTest` | 5 | 5 | 0 |
| `CommercialTransitionTest` | 1 | 1 | 0 |
| `WorldConcurrentEventCompletionTest` | 2 | 2 | 0 |
| `SponsorshipTest` | 7 | 7 | 0 |
| `EconomyBoundaryTest` | 1 | 1 | 0 |
| `WorldEconomyTest` | 1 | 1 | 0 |
| `WorldPlayerControlTest` | 6 | 6 | 0 |
| `WorldPlayerServiceTest` | 1 | 1 | 0 |
| `WorldGraphQlApiTest` | 1 | 1 | 0 |
| `CommercialStandingIsolationTest` | 2 | 2 | 0 |

## Final validation and working-tree inventory

Strict `openspec validate player-sponsorship-and-finances --strict --no-interactive` passed. `git diff --check` passed. Branch/HEAD remain `feature/player-sponsorship-and-finances` / `8ea85a3fe44c74b95fc26a28927e3909a159f3ed`; staged diff is empty. The original 15 change files (14 Markdown plus `.openspec.yaml`) remain present. 24/27 tasks are checked; 6.2/6.4/6.5 retain owner calibration/performance review, browser confirmation and closeout obligations. No archive occurred.

All listed changes are scoped application/test/documentation/attributes work or the retained approved change. PNG/source catalogue content is unchanged. Generated caches are ignored and were not added; the two QA saves remain only in ignored `backend/target/commercial-acceptance/review/`. The one-off editing/evidence scripts are removed.

```text
 M backend/src/main/java/com/progolf/app/api/ApiMapper.java
 M backend/src/main/java/com/progolf/app/api/GraphQlErrorResolver.java
 M backend/src/main/java/com/progolf/app/api/dto/EquipmentDealDto.java
 M backend/src/main/java/com/progolf/app/api/dto/GolferProfileDto.java
 M backend/src/main/java/com/progolf/app/api/dto/SaveDto.java
 M backend/src/main/java/com/progolf/app/identity/GolferProfiles.java
 M backend/src/main/java/com/progolf/app/persistence/FilesystemSaveGameStore.java
 M backend/src/main/java/com/progolf/app/persistence/SaveMetadata.java
 M backend/src/main/java/com/progolf/app/persistence/SaveVersionMismatchException.java
 M backend/src/main/java/com/progolf/app/world/WorldService.java
 M backend/src/main/java/com/progolf/sim/economy/EconomyConstants.java
 M backend/src/main/java/com/progolf/sim/economy/FinancialAccount.java
 M backend/src/main/java/com/progolf/sim/economy/TransactionType.java
 M backend/src/main/java/com/progolf/sim/media/NewsType.java
 M backend/src/main/java/com/progolf/sim/world/World.java
 M backend/src/main/resources/commercial/catalogue.json
 M backend/src/main/resources/commercial/catalogue.md
 M backend/src/main/resources/graphql/schema.graphqls
 M backend/src/test/java/com/progolf/app/api/WorldGraphQlApiTest.java
 M backend/src/test/java/com/progolf/app/persistence/CommercialFoundationPersistenceTest.java
 M backend/src/test/java/com/progolf/app/persistence/FilesystemSaveGameStoreTest.java
 M backend/src/test/java/com/progolf/app/persistence/IdentityEnvelopeTest.java
 M backend/src/test/java/com/progolf/app/persistence/PopulationPolicyPersistenceTest.java
 M backend/src/test/java/com/progolf/app/world/WorldConcurrentEventCompletionTest.java
 M backend/src/test/java/com/progolf/app/world/WorldCrossSessionAutosaveTest.java
 M backend/src/test/java/com/progolf/app/world/WorldPlayerServiceTest.java
 M backend/src/test/java/com/progolf/app/world/WorldServiceRoundReviewCheckpointTest.java
 M backend/src/test/java/com/progolf/app/world/WorldUnsavedCheckpointOutcomeTest.java
 M backend/src/test/java/com/progolf/sim/world/WorldEconomyTest.java
 M backend/src/test/java/com/progolf/sim/world/WorldPlayerControlTest.java
 M backend/src/test/java/com/progolf/sim/world/WorldSponsorshipCapTest.java
 M docs/project-status.md
 M frontend/src/components/app/home-menu.test.tsx
 M frontend/src/components/app/home-menu.tsx
 M frontend/src/components/app/my-careers-model.ts
 M frontend/src/components/career/golfer-profile.tsx
 M frontend/src/components/career/views/finances-view.tsx
 M frontend/src/components/career/views/inbox-view.tsx
 M frontend/src/components/career/views/profile-view.tsx
 M frontend/src/components/command/command-shell.tsx
 M frontend/src/components/command/hub-dashboard.test.tsx
 M frontend/src/components/command/hub-dashboard.tsx
 M frontend/src/components/command/sidebar.test.tsx
 M frontend/src/components/command/sidebar.tsx
 M frontend/src/components/dev/commercial-brand-preview.tsx
 M frontend/src/components/manage/equipment-section.tsx
 M frontend/src/components/onboarding/create-golfer-form.test.tsx
 M frontend/src/components/onboarding/create-golfer-form.tsx
 M frontend/src/lib/api/manage.ts
 M frontend/src/lib/api/play.ts
 M frontend/src/lib/commercial/brands.generated.ts
 M frontend/src/lib/graphql/operations.ts
?? .gitattributes
?? backend/src/main/java/com/progolf/app/api/CommercialController.java
?? backend/src/main/java/com/progolf/app/api/dto/CommercialDto.java
?? backend/src/main/java/com/progolf/sim/economy/SponsorshipBook.java
?? backend/src/test/java/com/progolf/app/api/CommercialGraphQlTest.java
?? backend/src/test/java/com/progolf/app/commercial/CommercialCalibrationTest.java
?? backend/src/test/java/com/progolf/app/commercial/CommercialCommandsTest.java
?? backend/src/test/java/com/progolf/app/commercial/CommercialEquipmentComparisonTest.java
?? backend/src/test/java/com/progolf/app/commercial/CommercialPerformanceTest.java
?? backend/src/test/java/com/progolf/app/commercial/CommercialStandingIsolationTest.java
?? backend/src/test/java/com/progolf/app/commercial/CommercialTransitionTest.java
?? backend/src/test/java/com/progolf/app/persistence/CommercialAcceptanceFixturesTest.java
?? backend/src/test/java/com/progolf/app/persistence/CommercialV9AdmissionTest.java
?? backend/src/test/java/com/progolf/sim/economy/SponsorshipBookTest.java
?? docs/player-sponsorship-and-finances/browser-acceptance.md
?? docs/player-sponsorship-and-finances/handover.md
?? docs/player-sponsorship-and-finances/verification-results.md
?? frontend/src/app/(app)/career/[id]/sponsorships/page.tsx
?? frontend/src/components/career/views/sponsorships-view.test.tsx
?? frontend/src/components/career/views/sponsorships-view.tsx
?? frontend/src/lib/api/commercial.ts
?? frontend/src/lib/commercial/money.ts
?? openspec/changes/player-sponsorship-and-finances/.openspec.yaml
?? openspec/changes/player-sponsorship-and-finances/design.md
?? openspec/changes/player-sponsorship-and-finances/proposal.md
?? openspec/changes/player-sponsorship-and-finances/specs/commercial-calibration/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/commercial-commands/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/equipment-influence/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/financial-identity/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/financial-strategy/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/graphql-api/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/player-control/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/save-persistence/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/sponsorship/spec.md
?? openspec/changes/player-sponsorship-and-finances/specs/web-sponsorships/spec.md
?? openspec/changes/player-sponsorship-and-finances/tasks.md
?? openspec/changes/player-sponsorship-and-finances/verification.md
```
