# Golfer population optimisation - owner-accepted implementation

17 December 2026. **Owner-accepted at the agreed verification scope.** The owner reports all manually accessible E2E checks passed, with no evident functional or presentation issues. SourceTree/Git operations and production adoption remain owner-controlled and unperformed by Codex. This is not full release certification. The completed [population study](../golfer-identities/population-study.md) remains historical evidence and was not reopened. [Accepted archived OpenSpec](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/proposal.md), [design](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/design.md), [tasks](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/tasks.md).

## A. Implementation and exact accounting

The standard `WorldConfig.defaults()` now creates **480 AI** with **102 total Pro cards**. AI-only initial allocation is 102 Pro / 378 Development. The existing strongest-attributes-first bootstrap remains intact. A newly created human is additional and starts on Development: **481 active members, 102 Pro / 379 Development**. Adopting an existing AI adds no member. If the human earns Pro membership, that card is within the 102-total-card target; no additional human card is reserved. Qualification, promotion limits and retirement can cause temporary differences in actual membership. The target is not an attendance guarantee.

The only new persisted value is nullable `WorldConfig.proCardTarget`:

| Value | Meaning |
| --- | --- |
| `102` in standard new careers | Fixed TOTAL Pro membership target, including human membership |
| absent or `null` | Historical `round(current tour membership * 0.16)`, including any human member |
| another validated positive integer | Explicit custom fixed-card configuration, less than initial AI population |

WorldConfig is the single persisted policy. World supplies it to TourSystem on creation and restoration. `TourSystem.targetSize()` supplies both bootstrap and annual review. There is no separate application-layer arithmetic or duplicate snapshot policy. Standalone legacy TourSystem/restore overloads retain proportional semantics; restoring an owned tour system passes its world's configuration.

The existing five/seven-argument WorldConfig constructors keep proportional semantics for all custom sizes, including an explicit custom 480 world. The eight-argument constructor can explicitly pin a fixed target; there is no new UI/settings framework. Standard creation already delegates through defaults, so no GraphQL/frontend change is necessary.

Annual review still uses season points, existing deterministic ID tie-break, sporting promotion/relegation priorities, exemptions, ten-card annual relegation count and 34% per-tier movement limits. It fills toward the persistent target only within those limits. Retirement still follows review; replacement still enters Development. No immediate post-retirement top-up was introduced. Stable IDs, generation seed/index offset, replenish counter, weighted nationality, authentic naming, potential, attributes, ages, progression and retained history are unchanged.

## B. Sporting comparison

### Measured evidence and its limits

`PopulationSportingCensusTest` built actual tournament fields through the existing `World.buildEvent()` seam for **seeds 11, 42 and 2026**, with both the established 640/16% configuration and the candidate 480/fixed-102 configuration. Each uses the existing standard authored 30-week, 40-event calendar. Generator 1 is an isolated fast course fixture; fields/entry use the production rules and bundled identity policy. Course play, Generator 10 scoring and completed-season outcomes are not measured by this census.

The census holds initial attributes, availability, zero standings and empty ranking fixed across the calendar. Major-first ordering and weekly commitments are exercised. It does not feed scores/results, accrue fatigue/injury, train golfers, update rankings or award points. Ranking, tour ledger, statistics and results were asserted unchanged. Every retained candidate golfer snapshot matches its counterpart in the 640 cohort: changing population does not recalibrate fixed generation coordinates. The calendar matches exactly.

Initial mean ratings (each golfer's mean across all nine attributes; units are rating points):

| Seed | AI | Whole-cohort attributes | Whole-cohort potential | Pro attributes / ordinary field mean | Pro potential |
| --- | ---: | ---: | ---: | ---: | ---: |
| 11 | 640 | 63.667 | 74.978 | 85.964 | 88.310 |
| 11 | 480 | 64.216 | 75.137 | 84.235 | 87.683 |
| 42 | 640 | 63.504 | 74.711 | 86.321 | 88.009 |
| 42 | 480 | 63.564 | 74.565 | 84.670 | 87.105 |
| 2026 | 640 | 62.795 | 74.408 | 86.110 | 88.151 |
| 2026 | 480 | 62.717 | 74.212 | 84.093 | 86.892 |

The retained Pro field is **1.729 / 1.651 / 2.017 points lower on average** respectively. Its weakest initial Pro attribute means fall from 80.222/79.444/79.556 to 76.778/76.222/75.333. The Pro 10th percentiles fall from 80.889/81.000/81.000 to 78.222/78.222/76.333. Whole-cohort means vary modestly with the smaller sample; Pro selection now reaches further down the ability distribution. Exact min/10th percentile/mean/90th percentile distributions for attributes and potential are preserved in [raw census output](census-output.txt). Percentiles use floor((N-1)*p) order statistics, with no interpolation.

Frozen census results were identical across all three seeds for these counts:

| Measured census quantity, AI only | 640 / legacy | 480 / retained Pro |
| --- | ---: | ---: |
| Initial Pro / Development members | 102 / 538 | 102 / 378 |
| Ordinary Pro events and occupancy | 16 x 102 | 16 x 102 |
| Development events and occupancy | 20 x 120 | 20 x 120 |
| Majors and occupancy | 4 x 120 | 4 x 120 |
| Pro / Development in each major | 102 / 18 | 102 / 18 |
| Selected tournament entries | 4,512 | 4,512 |
| Development members receiving zero census selections | 418 (77.7%) | 258 (68.3%) |
| Development members receiving 1–2 selections | 0 | 0 |
| Development median / maximum selections | 0 / 24 | 0 / 24 |
| Development selections, including majors | 2,472 | 2,472 |
| Share of Development selections taken by top 120 selected members | 100% | 100% |

These are **frozen eligibility selections, not observed completed-season starts**. No assertion is made that 258 actual golfers will finish a real season with zero events. The fixture shows selection concentration when no health/progression/results perturb priority. It also confirms there is no mandatory Development rotation. The reduced reservoir still fills fields under these conditions.

A separate real-field check shows a created low-ability human displaces the 120th ordinary Development entrant, keeping 120. That human receives no guaranteed major place under the unchanged ranking/ability selection. Existing major tests exercise cross-tour participation, major victory and at-most-one event per week. There are no new major quotas.

### Membership and seasonal measurements

- Fixed-target ledger reviews with an additional human remain at 102 through five reviews and intermediate tour restoration. An extra Pro member temporarily produces 103 before review; it returns to 102 within existing rules. No drift to 77 occurs.
- Existing human-inclusive legacy rounding remains 103 for 641 members. The retained historical bootstrap-only study still reproduces 102→92→82→77→77 for legacy 480; its obsolete default-size assertion alone was removed.
- Fixed-target sporting-points fixtures verify the strongest Development finishers rise, the weakest Pro finishers fall, and small-tier movement limits remain effective. Standings reset and promoted exemptions still apply.
- **480-member actual seasonal boundary, seed 42:** an isolated age-64 protected Pro fixture reaches mandatory retirement within the normal transition. The final-week fixture has an empty completed calendar, not a played season. Review reaches 102, then one Pro retires: actual Pro=101, target=102, one new Development replacement, 480 active AI. The retiree/history remains retained; the counter advances once; replacement ID/attributes/potential match the unchanged seed/index coordinates and the bundled naming/nationality policy applies. A subsequent cheap ledger review restores 102. Snapshot restoration is exact.
- **Bounded real sporting season:** 12 AI, two weeks, one event per tier, six-player cap, fixed target 3, seed 9. Original and restored worlds play both events and cross one transition with equal full snapshots and the fixed policy retained. This verifies integrated continuation without attempting a standard full season. Existing selected major/cut/ranking tests provide additional focused sporting regression.

### Calculated capacities, inferred effects and unmeasured outcomes

The Development roster fraction available in a single full field increases from 120/538=22.3% to 120/378=31.7%, before the human and availability. Initial AI-only ordinary Pro cut target remains round(102*0.45)=46; a 120-player field targets 54. Actual ties/availability still govern the cut and prize allocation, using unchanged structures.

Keeping 102 cards preserves nominal attendance capacity and opportunities, **not identical strength**. The lower initial Pro attribute distribution is supported by all three sampled seeds. The owner accepts this modest reduction without sporting recalibration; the softer lower end of Pro is an acknowledged implementation tradeoff. No attribute/potential/scoring/ranking recalibration is required. Long-run ranking strength, scores, realised season participation, promotions driven by full-season results, injuries and eventual career competitiveness remain unmeasured at standard scale. No new sporting defect requiring a structure change was found within this evidence; no claim is made about unmeasured seasons.

The unchanged 4,512 nominal entries mean there is no supported 25% tournament-simulation speedup claim. Population management/snapshot overhead may decrease, but performance was not benchmarked. Retained retired identities still accumulate.

## C. Compatibility and persistence

V8 envelope and checksum/store architecture are unchanged. The nullable additive configuration field is backward-readable by this candidate for all supported V2–V8 saves. Missing field means legacy policy, **never an inferred fixed target based on a 480 or 640 size**. Existing saves are not resized or rebalanced on restoration. No owner saves were opened or changed.

Isolated 640-AI + human fixtures missing the field pass each V2–V8 reader with identical full snapshots, including membership/identities/other saved state; their next ledger review retains historical 103-card rounding. Existing explicit custom configurations retain proportional allocation. V8 candidate save/service-reload preserves 480 AI + human, exact assigned identities and the 102 policy; repeated post-load reviews remain stable. Invalid negative/zero/out-of-range explicit targets are rejected by configuration validation. Existing V2–V7 identity metadata-absent migration and V8 Unicode preservation pass the existing IdentityEnvelopeTest. Selected filesystem legacy-envelope coverage also passes. No migration resources or implementation were changed.

**Old-binary limitation:** the pre-change V8 mapper ignores unknown JSON properties and is structurally able to read an additive field, but old code cannot understand or preserve the fixed target on continuation/resave. A new retained-Pro career must continue under this candidate or later for policy stability. Old-binary continuation is not certified, and no old-binary executable test was run. An envelope bump solely to reject old binaries was not introduced; current supported legacy reads retain their meanings. Owner acceptance remains waived for real legacy identity migration as previously agreed; no backup exercise is required by this change.

## D. Verification

**72 tests passed, zero failures/errors/skips in the final focused run, Java 21.** All main and test sources compiled through Maven. The new policy/census tests total 13 methods; architecture purity and directly relevant existing tests supply the remainder. The first 13-test development run had 12 passes and one fixture error: it marked an active career already retired before transition, which correctly rejected advancing it. The fixture was corrected to reach mandatory retirement during the transition; no retirement production code was changed. That run is not added to the final count.

From `backend/`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
mvn -q '-Dtest=ProCardPolicyTest,WorldPopulationPolicyTest,PopulationPolicyPersistenceTest,PopulationSportingCensusTest,ArchitecturePurityTest,com.progolf.sim.tour.*Test,PopulationGeneratorTest,PopulationAllocationStudyTest,WorldRankingTest,RankingPrestigeTest,TournamentScoringCutTest,EventPrestigeTest,IdentityEnvelopeTest,WorldCreatePlayerTest#createPlayerBuildsDesignatesAndEntersAtTheBottomTier+onlyOnePlayerMayBeCreatedOrAssigned+createPlayerIsDeterministic,WorldMajorsTest#theScheduleContainsSignatureEventsAndMajors+aMajorDrawsACrossTourFieldAndProducesAMajorVictory+aGolferPlaysAtMostOneEventPerWeek,WorldSnapshotRoundTripTest#newWorldAndItsSnapshotPinCurrentGeneratorForDeterministicRegeneration+historicalV4SnapshotRetainsItsGeneratorAndRegeneratedCourses,FilesystemSaveGameStoreTest#v8EnvelopeRetainsLineageAndReadsHistoricalV7V6V5AndV4' test
```

| Test class | Tests | Failures | Errors | Skips |
| --- | ---: | ---: | ---: | ---: |
| ArchitecturePurityTest | 1 | 0 | 0 | 0 |
| EventPrestigeTest | 4 | 0 | 0 | 0 |
| FilesystemSaveGameStoreTest | 1 | 0 | 0 | 0 |
| IdentityEnvelopeTest | 1 | 0 | 0 | 0 |
| PopulationAllocationStudyTest | 1 | 0 | 0 | 0 |
| PopulationGeneratorTest | 7 | 0 | 0 | 0 |
| PopulationPolicyPersistenceTest | 3 | 0 | 0 | 0 |
| PopulationSportingCensusTest | 2 | 0 | 0 | 0 |
| ProCardPolicyTest | 4 | 0 | 0 | 0 |
| RankingPrestigeTest | 3 | 0 | 0 | 0 |
| SeasonStandingsTest | 3 | 0 | 0 | 0 |
| TourDeregisterTest | 1 | 0 | 0 | 0 |
| TourExemptionTest | 5 | 0 | 0 | 0 |
| TourMembershipTest | 3 | 0 | 0 | 0 |
| TourMigrationTest | 1 | 0 | 0 | 0 |
| TourReviewTest | 7 | 0 | 0 | 0 |
| TourStructureTest | 3 | 0 | 0 | 0 |
| TournamentScoringCutTest | 5 | 0 | 0 | 0 |
| WorldCreatePlayerTest | 3 | 0 | 0 | 0 |
| WorldMajorsTest | 3 | 0 | 0 | 0 |
| WorldPopulationPolicyTest | 4 | 0 | 0 | 0 |
| WorldRankingTest | 5 | 0 | 0 | 0 |
| WorldSnapshotRoundTripTest | 2 | 0 | 0 | 0 |

From repository root:

```powershell
openspec validate optimise-golfer-population --strict
git -c core.safecrlf=false diff --check
```

Both passed. WorldScaleTest's default assertion/comment was updated from 640 to 480; its expensive full-default-season methods were deliberately not run. No full backend suite, full identity programme, broad Spring/GraphQL harness, frontend/browser test, production build, extensive seasonal simulation or performance benchmark was run. The previously documented backend-wide baseline limitations in project status remain; no release certification is claimed.

## E. Owner browser acceptance - complete

**17 December 2026: owner-accepted at the agreed verification scope.** The owner reports all manually accessible E2E checks passed, with no evident functional or presentation issues:

- Successful new-career creation.
- Successful tournament participation and completion.
- Continued correct naming, flag and golfer profile functionality.
- Successful save, reload and career continuation.
- Automated population-count and seasonal membership stability verification accepted. Exact counts are not exposed through the existing UI; no new UI, diagnostic screen, manual counting or save inspection is required for acceptance.
- Existing-career compatibility accepted at the tested automated scope; the previous real legacy identity-migration browser waiver remains in force.
- Modest reduction in initial Pro Tour attribute strength accepted without sporting recalibration.
- Documented older-V8-reader limitation acknowledged.
- Actual full-season participation and performance improvements remain unmeasured.

The retained 72 passing focused Java 21 tests and bounded sporting evidence provide the agreed automated disposition. No application tests, browser exercises or full seasons were repeated at final closeout. This is scoped owner acceptance, not full release certification. No further development or repeated verification is required unless a genuine closeout defect is found. [Final closeout and complete working-tree inventory](final-closeout.md).

## F. Repository and operations closeout

Repository `C:\workspace\pro-golf-career`, owner-created branch `feature/golfer-population-optimisation`, unchanged HEAD `2c88f69de8781af32be70cf385d56aa03f4640aa` (identity feature `6a3ae81` merged). Initial tree was clean. Local develop and cached origin/develop matched HEAD; no live remote fetch was performed.

Accepted changes remain unstaged/uncommitted: four production Java files, four new focused test files, two narrowly updated existing tests, implementation/acceptance documentation and evidence, project status, three canonical specifications and the archived OpenSpec change. The archive synchronizes the 480-AI and persistent 102-total-Pro-card requirements and supersedes the earlier identity-workstream population freeze. No Git writes, staging, branch creation, commit, push or merge occurred.

The closeout reviewed every Git-visible modified/new/deleted/untracked file and ignored exclusions. It corrected character-encoding damage in this handover and five TourSystem comment lines only; executable code is unchanged. No temporary implementation artifact needs inclusion. The complete inventory and final checks are in [final closeout](final-closeout.md).

Read-only Docker inspection at final closeout lists no main `pro-golf-career` containers, only the older stopped `pgc-v2-production-review` project. The original `pro-golf-career_backend-data` volume is present. The main application remains stopped. No Docker lifecycle/destructive/volume operation, application startup, user/save access, backup exercise or browser automation occurred during closeout.

No product acceptance or implementation blocker remains. The owner retains SourceTree staging/commit/merge, application build/start and production adoption. Acceptance and archival do not claim those operations have occurred. Work stops at this final closeout.
