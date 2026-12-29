# Package C — automated verification evidence

**Current owner-directed restoration:** the visible-branding pass was rejected and reversed selectively to the immediately preceding presentation. Earlier Package C data, sponsored titles, frozen history and V10 work remain. See [restoration evidence and changed-file inventory](presentation-restoration.md). Package C and owner task 6.2 remain open/unaccepted; the visible-logo pass is historical, not approved presentation.

18 December 2026. Java 21.0.12.1, Maven, pnpm, Vitest 5.0.3 and Next 16.2.10. All persistence tests use temporary roots; opt-in QA export writes only ignored `backend/target/`. No application/owner save was inspected, installed, modified or deleted. Commands below ran from the named project directory. Repeated checks are not added to distinct totals.

## Backend — 92 distinct checks passed, 25 classes

Final Surefire XML reports have zero failures/errors/skips for this exact union:

| Selector | Checks |
|---|---:|
| TournamentCommercialResourcesTest | 4 |
| TournamentCommercialPersistenceTest | 4 |
| TournamentCommercialAcceptanceFixturesTest | 1 |
| TournamentCommercialGraphQlTest | 1 |
| CommercialV9AdmissionTest (historical filename; tests V10 admission) | 1 |
| ArchitecturePurityTest | 1 |
| DevelopmentTourCatalogueTest | 7 |
| ProTourCatalogueAnnualTest | 4 |
| DevelopmentTourCataloguePersistenceTest | 4 |
| WorldEventNamingTest | 5 |
| EventNamingCourseTypeTest | 5 |
| FinancialAccountTest | 7 |
| EquipmentInventoryTest | 2 |
| EquipmentBrandFitTest | 2 |
| EquipmentShotEffectTest | 2 |
| CommercialCommandsTest | 5 |
| CommercialTransitionTest | 1 |
| FilesystemSaveGameStoreTest | 18 |
| FilesystemSaveConflictTest | 3 |
| WorldServiceRoundReviewCheckpointTest | 7 |
| CommercialFoundationPersistenceTest | 1 |
| PopulationPolicyPersistenceTest | 3 |
| IdentityEnvelopeTest | 1 |
| CommercialGraphQlTest | 2 |
| CommercialEquipmentLifecycleTest | 1 |

Backend commands (Java home `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot`, prepended to PATH):

```powershell
mvn -q '-DskipTests' test-compile
mvn -q '-Dtest=TournamentCommercialResourcesTest,CommercialV9AdmissionTest,ArchitecturePurityTest' test
mvn -q '-Dtest=TournamentCommercialPersistenceTest' test
mvn -q '-Dtest=DevelopmentTourCatalogueTest,ProTourCatalogueAnnualTest,DevelopmentTourCataloguePersistenceTest,WorldEventNamingTest,EventNamingCourseTypeTest,FinancialAccountTest,EquipmentInventoryTest,EquipmentBrandFitTest,EquipmentShotEffectTest,CommercialCommandsTest,CommercialTransitionTest,FilesystemSaveGameStoreTest,FilesystemSaveConflictTest,WorldServiceRoundReviewCheckpointTest,CommercialFoundationPersistenceTest,PopulationPolicyPersistenceTest,IdentityEnvelopeTest' test
mvn -q '-Dtest=CommercialCommandsTest,TournamentCommercialAcceptanceFixturesTest' '-Dtournament.acceptance.export=true' test
mvn -q '-Dtest=TournamentCommercialAcceptanceFixturesTest,TournamentCommercialGraphQlTest,CommercialGraphQlTest,CommercialEquipmentLifecycleTest,FinancialAccountTest' '-Dtournament.acceptance.export=true' test
```

The fourth command initially completed **76/77**: the inherited commercial command fixture replaced literal V9 with V8, so it no longer made an incompatible envelope after V10 activation. Updated to replace V10 with V9 and assert different bytes; all five command checks passed on rerun. No assertion weakened. Version assertions for the new envelope and a standard-schedule population fixture were also updated to include required frozen metadata; unrelated historical helpers remain.

During implementation, a schedule decoration initially returned an immutable list; the real review workflow exposed `replaceAll` use in existing putting-policy pinning. Restored the existing mutable-list convention without changing policy. New tests also initially used the wrong save boundary, expected an incorrect button label, omitted current-event metadata from a UI mock, or assumed Save As rebounded original-career provenance. Corrected the fixtures to exercise existing supported APIs/provenance, then reran affected tests. These were implementation/fixture findings, not relabelled baseline failures.

Two preliminary compile attempts used the repository root, which has no Maven project; rerun from `backend/`. A sandboxed process inventory could not inspect elevated test processes; approved process/report inspection resolved that operational limitation. Neither is application evidence.

## Deterministic scenarios and history

- Exact source: compare every role/title/partner in all 40 rows to independently retained unchanged approved MD, SHA-256 `3f0649524f9253d695fd8d5b7a6da3dec5939a86fa4686ef9e8b8e12f967a1e0`. Runtime JSON raw SHA-256 `43f686f79a47eed62ed13176cafcd3ac059df8671fd4145c40b3ac4bceb1fa17`; compact Jackson JSON fingerprint `80df46db3dc68fe3cccfe6b66e8318c012bf9c647e7d22a23a779a396fbeee5d`. Whitespace/line endings do not affect that parsed fingerprint; object/array order remains part of the pinned content. Invalid same-revision content, brands, missing rows and protected headlines reject.
- Seed **1301**, `WorldConfig(16,30,6,4,2,4,1)`: 16 AI, 30 playable weeks, fallback six events per tier, four-person base field, two courses, four majors/one signature per tier; default generator 10. The applicable standard catalogues supply 40 recurring events despite the deliberately small population. Matched decorated/control Worlds run one season with identical actions, comparing sporting schedules, golfers, accounts, equipment, selected loadouts and full captured results. Synthetic revision 2 changes future headlines and partner order only; earlier occurrences remain revision 1. This is bounded preservation evidence, not standard-population performance/economy evidence.
- Same seed/config with a human: calendar/schedule/current event/review, completed-round save/reload, completion, career appearance and season history retain one exact identity. A synthetic later headline is frozen in the next schedule, saved/reloaded with production revision 1 and then no historical registry; old results retain their exact prior identity and new frozen identity is not replaced. Synthetic titles are test-only, absent from production assignments and exported review careers.
- Seed **1302**, same standard config: autonomous archive disk round trip; seed 1302/config `(16,3,1,8,2,0,0)` checks custom unassigned fallback and preserved incompatible named/reserved files. Missing identity/unknown saved brand rejects without repair. V2–V9 admission fixtures reject without altering bytes; current/future envelope, CAS/racing-writer, ownership, receipt/replay, save-failure retry and review checks reuse the suites above. Standard 480-AI/102-card bootstrap policy is covered by PopulationPolicyPersistenceTest, not a played standard-population season.
- Schema-first Spring GraphQL inspection reported **no unmapped fields/registrations/arguments**. Owned schedule/calendar/current/review queries expose captured identity alongside unchanged sporting names. Existing commercial GraphQL command/admission checks passed.
- Prepared V10 careers use seed 1301 and the same small standard-catalogue config. Pro membership is deliberately crafted, not earned promotion. History includes one actually processed player event; the player then rests for season completion. They are acceptance aids, not calibration careers.

## Older-reader refusal — separate baseline check

Exported unchanged HEAD `00d1d075849198cf44eb5bcea7a97d3271d65aad` backend to temporary `progolf-c-max-v9-ff6d8f77826c4b598142d54a7cf3e8cd` using read-only `git archive`. No source patch or branch switch. Ran its existing:

```powershell
mvn -q -f '<temporary-export>\backend\pom.xml' '-Dtest=FilesystemSaveGameStoreTest#anUnsupportedFormatVersionIsRejected' test
```

**1/1 passed.** The unchanged max-V9 constant plus one produces V10 and is refused before deserialisation. This check is separate from the 92 current-tree checks, not a full baseline suite or migration test.

## Frontend, assets and specification

From `frontend/`:

```powershell
pnpm codegen
pnpm exec vitest run src/components/app/event-commercial.test.tsx src/components/calendar/season-calendar.test.tsx src/components/command/hub-dashboard.test.tsx src/components/play/round-review.test.tsx src/components/play/event-complete.test.tsx src/components/play/play-event-autosave.test.tsx src/components/career/views/career-records-branding.test.tsx src/lib/play/scene.test.ts src/components/app/tournament-emblem.test.tsx src/components/app/brand-logo.test.tsx --maxWorkers=2
pnpm typecheck
pnpm lint
pnpm build
```

Final **76/76 across ten files passed**, 8.81 seconds; earlier 73-pass run preceded three new identity assertions and is not added. Codegen, TypeScript, repository ESLint and final production build passed (21 static pages, existing application routes). New identity/credits checks cover exact canonical presenter/order, no invented roles or image dependency, fallback, long text/native disclosure semantics, Calendar action occurrence IDs, Hub sporting pending matching, review and completion. Existing emblems/scenes/layout contracts remain covered. These are DOM/source/SSR checks, not rendered screenshots or manual keyboard/accessibility certification. No browser automation ran.

From root: `python scripts/commercial-library.py verify` passed: **34 brands, 102 unchanged original PNG hashes/manifest references, 24,899,603 bytes, matching frontend projection**. No artwork import/transform/duplication; A's historical full decoding/transparency evidence was not rerun or claimed fresh.

`openspec validate tournament-sponsorship-integration --strict --no-interactive` passed. Final diff/inventory checks cover changes only, no staged files, unchanged HEAD and no owner storage/artwork/generated cache additions. The scoped OpenSpec change remains active, not archived.

## C01–C10 disposition

| Criterion | Automated/implemented evidence; manual disposition |
|---|---|
| C01 | Exact independent 40-row comparison, role order, valid canonical brands, pinned revision and invalid-source cases passed. |
| C02 | Effective IDs/weeks, protected titles, catalogue host/branding tests and unchanged emblem/scene files; Coachella/Sonoran/Rio Grande 26/27/28 passed. |
| C03 | Frozen current/archive identity through synthetic revision, registry removal, disk reload and historical/career projection passed. |
| C04 | Exact headline/canonical presenting/generic ordered text credits and fallback passed. No specialist roles inferred; visual placement awaits owner. |
| C05 | V10 normal/review/archive continuation, existing personal/equipment state and population policy checks passed; separate actual max-V9 refusal passed. |
| C06 | Older/future/corrupt admission and named/reserved-file preservation plus existing conflict/CAS paths passed. Owner storage untouched. |
| C07 | Bounded paired sporting/result/account/equipment preservation, naming/catalogue/scene/emblem and architecture checks passed. No full sporting calibration claim. |
| C08 | One identity through service/GraphQL event lifecycle and frontend helper/Calendar/Hub/review/completion passed; owner walkthrough pending. |
| C09 | Changed-file review and personal commercial/finance/equipment regressions passed. No attendance, association, market, renderer or new payout code. |
| C10 | Focused DOM/source/static/build/OpenSpec checks passed. Rendered/narrow/native keyboard and final visual quality remain owner/later-review items, not manual passes. |

## Historical baseline and limits

No full backend suite run or green-suite claim. **B's 130/131** included one confirmed pre-existing `WorldSaveProvenanceTest.pendingEventStillRejectsSaveWithoutRebindingProvenanceOrOverwritingASlot` failure. The separately characterised `WorldEconomyTest.seasonEndFinancialRankingMatchesPreOptimisationFixture` and `WorldSnapshotRoundTripTest.snapshotRejectsPendingEventRatherThanSilentlyDroppingBallState` are not two additional failures inside that 131. None of those three methods was rerun for C; unchanged historical evidence is retained. The incomplete long equipment simulation remains incomplete with previously accepted bounded alternatives; it was not restarted or counted as passed.

Package D still owns naturally evolved commercial/sporting income, satisfaction/termination/recovery, matched standard-population full-season cost, long-term save growth and consequential AI effects. C adds static metadata/presentation, not an economic rebalance or performance guarantee. Separate screenshot-led visual review, logo backing/naming/mobile questions and B manual evidence gaps remain open. Owner task 6.2 is pending; no owner result, archive or final acceptance is implied.
