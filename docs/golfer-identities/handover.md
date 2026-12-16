# Authentic golfer identities — implementation handover

16 December 2026. **Owner-accepted at the agreed verification scope; ready for owner commit/merge.** Branch: feature/golfer-sporting-identities. Unchanged HEAD: a00625b1e7148592239df80ac4babe861ac180a5.

**Editorial refinement completed, 16 December 2026:** [refinement closeout](editorial-refinement.md) records the South African/Canadian options, national overrides, exclusion update and 15 passing affected tests. Review content/counts below are refreshed. Prior broad verification remains historical; final owner acceptance is now complete at the agreed scope.

**Final owner acceptance, 16 December 2026:** GI-01 and GI-02 final browser rechecks both passed. The entire identity workstream is owner-accepted at the agreed scope. [Final closeout/inventory](final-closeout.md) records commit readiness; [GI observation record](e2e-corrections.md) records the two closed observations. Hall of Fame remains deferred without an observed defect; same-golfer Rankings/Rivals comparison requires no forced progression; real legacy migration browser acceptance remains waived with automated evidence/compatibility retained. Preserve current E2E careers. Git staging, commit, merge and deployment remain owner-controlled and have not been performed by Codex.

## A. Implementation summary

Implemented locally bundled naming and hometown resources, 25 weighted sporting-nationality options, four UK home nations, a reusable flag library, controlled legacy AI migration and one interactive golfer-profile modal shared across existing career screens. Given/family fields retain their meaning, with cultural display order, compact formatting, popularity tiers and bounded collision avoidance. Assigned identities persist rather than being reconstructed on reads.

**Population remains 640 AI**, plus the human. The 16% Pro allocation, eligibility, ranking calculations, potential, attributes, progression, strategy, retirement, shot/scoring mechanics and courses were not recalibrated. Generator 10 remains default; IBP-04 remains disabled by default; suspended premium artwork was not reopened.

A small read-only completed-season mode was added within the existing Calendar, using retained top-finisher records. No separate competitive screen or statistics platform was created. Exact DOB, debut dates, new handedness generation and cohort weighting are deliberately absent. No real saved career or volume was changed.

| Concern | Implementation evidence |
|---|---|
| Assigned identity | [Identity](../../backend/src/main/java/com/progolf/sim/player/Identity.java), [NameOrder](../../backend/src/main/java/com/progolf/sim/player/NameOrder.java), [Nationality](../../backend/src/main/java/com/progolf/sim/player/Nationality.java) |
| Preserve sporting draws; inject pure policy | [PopulationGenerator](../../backend/src/main/java/com/progolf/sim/population/PopulationGenerator.java), lines 41, 60 and 111; [policy](../../backend/src/main/java/com/progolf/sim/population/GolferIdentityPolicy.java) |
| Initial/replacement/restore integration | [World](../../backend/src/main/java/com/progolf/sim/world/World.java), lines 287, 606, 690 and 1583; [WorldService](../../backend/src/main/java/com/progolf/app/world/WorldService.java), lines 172 and 321 |
| Loading, validation and independent identity streams | [IdentityResources](../../backend/src/main/java/com/progolf/app/identity/IdentityResources.java), [catalogue](../../backend/src/main/resources/identities/catalogue.json) |
| Identity-only snapshot migration | [IdentityMigration](../../backend/src/main/java/com/progolf/app/identity/IdentityMigration.java) |
| Save envelope/legacy readers | [FilesystemSaveGameStore](../../backend/src/main/java/com/progolf/app/persistence/FilesystemSaveGameStore.java), lines 57–60 and 181 |
| Read-only profile/history | [GolferProfiles](../../backend/src/main/java/com/progolf/app/identity/GolferProfiles.java), [WorldService](../../backend/src/main/java/com/progolf/app/world/WorldService.java), lines 822 and 894; [schema](../../backend/src/main/resources/graphql/schema.graphqls) |
| Shared interaction | [Profile provider/name control](../../frontend/src/components/career/golfer-profile.tsx), [flags](../../frontend/src/components/career/nationality-flag.tsx), [Calendar history](../../frontend/src/components/calendar/historical-results.tsx) |

The engine remains framework/I/O-free. The application loads and validates immutable policy data once. Low-level simulation overloads retain legacy naming for existing fixtures; production WorldService supplies the new policy at creation and restoration.

## B. Population-size findings

**Recommend 480 AI with approximately 102 Pro / 378 Development as the next adoption candidate, under a separately approved persistent per-world card policy. A bootstrap-only override is insufficient.** No population/allocation change is implemented here.

| AI-only candidate | Pro | Development | Ordinary Pro cut target before ties | Development field/roster |
|---|---:|---:|---:|---:|
| Existing 640 | 102 | 538 | 46 | 120/538 = 22.3% |
| 480 with current 16% rule | 77 | 403 | 35 | 120/403 = 29.8% |
| Preferred retained-Pro 480 | 102 | 378 | 46 | 120/378 = 31.7% |
| Retained-Pro 400 comparison | 102 | 298 | 46 | 120/298 = 40.3% |

These are **calculated nominal capacities**, before human entry, availability and ties. Removing 160 Development roster places leaves ample field capacity and preserves the nominal Pro field/cut structure and ten-card annual movement. No overlapping-event requirement establishes a need for 640. Selection remains merit/points-led; a smaller reservoir does not guarantee everyone a start.

An **executed membership-only fixture**, without golf simulation, produced successive annual-review counts:

- 640: 102 → 102 → 102 → 102 → 102.
- 480 initialized at 102: 102 → 92 → 82 → 77 → 77.
- 400 initialized at 102: 102 → 92 → 82 → 72 → 64.

A future retained-card policy must apply at bootstrap and every annual review, preserve old worlds and account for the human (641 total currently rounds to 103). Changing the global fraction would affect established careers. Replacements still enter Development; existing post-review retirement thinning must retain its accepted semantics.

480 retains a broader Development reservoir than 400. Even with 102 cards, the selected initial fraction changes from 15.94% to 21.25%; field quality, ranking strength and individual outcomes cannot be assumed identical. Major capacity remains viable at 120, with entry governed by existing ranking/availability rather than a new quota. Eligibility, prize and scoring rules need no change for this capacity arithmetic.

The nominal retained-Pro event-entry workload stays 4,512 per season: 20 Development × 120 + 16 ordinary Pro × 102 + 4 majors × 120. **No 25% scoring speedup is claimed.** Smaller weekly management/snapshots are plausible benefits, unbenchmarked. Retired registry/history accumulation continues.

Actual golfers receiving zero/few starts, detailed ranking effects and performance remain unmeasured. No production-scale 640-versus-480 season comparison was run. The smallest useful follow-up is one bounded participation/field-strength census and seasonal transition after approval of the pinned-card design. The 12-golfer transition used for identity regression is not population evidence. See [full study and source rationale](population-study.md).

## C. Nationality catalogue

Candidate weights sum to 10,000 integer units. Expected counts below are **calculations, not quotas**; initial and replacement AI share independent per-ID selection and vary naturally across seeds. Existing non-GBR AI nationalities are preserved. Human creation has all 26 values, including legacy GBR; AI eligibility, human availability and the 271-flag resource are separate.

| Sporting nationality | ID | Candidate probability | Expected at 640 | Expected at 480 |
|---|---|---:|---:|---:|
| United States | `USA` | 30.50% | 195.20 | 146.40 |
| England | `ENG` | 10.00% | 64.00 | 48.00 |
| Japan | `JPN` | 8.00% | 51.20 | 38.40 |
| Australia | `AUS` | 7.00% | 44.80 | 33.60 |
| South Africa | `ZAF` | 6.00% | 38.40 | 28.80 |
| South Korea | `KOR` | 6.00% | 38.40 | 28.80 |
| Sweden | `SWE` | 3.50% | 22.40 | 16.80 |
| Spain | `ESP` | 3.50% | 22.40 | 16.80 |
| France | `FRA` | 3.00% | 19.20 | 14.40 |
| Canada | `CAN` | 3.00% | 19.20 | 14.40 |
| Denmark | `DNK` | 2.50% | 16.00 | 12.00 |
| Scotland | `SCO` | 2.00% | 12.80 | 9.60 |
| Ireland | `IRL` | 2.00% | 12.80 | 9.60 |
| New Zealand | `NZL` | 1.50% | 9.60 | 7.20 |
| Germany | `GER` | 1.50% | 9.60 | 7.20 |
| Italy | `ITA` | 1.50% | 9.60 | 7.20 |
| Thailand | `THA` | 1.50% | 9.60 | 7.20 |
| India | `IND` | 1.20% | 7.68 | 5.76 |
| China | `CHN` | 1.20% | 7.68 | 5.76 |
| Argentina | `ARG` | 1.00% | 6.40 | 4.80 |
| Mexico | `MEX` | 1.00% | 6.40 | 4.80 |
| Norway | `NOR` | 1.00% | 6.40 | 4.80 |
| Netherlands | `NLD` | 0.80% | 5.12 | 3.84 |
| Northern Ireland | `NIR` | 0.50% | 3.20 | 2.40 |
| Wales | `WAL` | 0.30% | 1.92 | 1.44 |
| **Total** | **25** | **100.00%** | **640.00** | **480.00** |


GBR has zero new-AI weight and remains readable, presentable and human-selectable. The original 16 enum values retain their spellings/order; ten values were appended. Sporting generation uses a frozen original-16 array for its legacy draw, avoiding enum-order drift.

The [PGA TOUR international reference](https://www.pgatour.com/pages/players/international) and [2026 media guide](https://pgatourmedia.pgatourhq.com/static-assets/page/files/mediaguides/2026%20Media%20Guide_06.08.pdf) informed broad presence, not a global statistical fit. OWGR retrieval supplied headings/archive descriptions without usable country rows; the DP World Tour page did not yield a complete census. No global top-1000 distribution was fabricated. USA/England lead, Japan/Korea/Australia/South Africa have substantial depth, with smaller positive shares for the remaining prescribed nations. **Every exact percentage is editorial calibration**, especially the smallest shares. See [evidence and per-group rationale](nationality-weights.md).

Legacy GBR AI use relative ENG:SCO:WAL:NIR weights 1000:200:30:50 (78.125%, 15.625%, 2.34375%, 3.90625%). This assigns fictional detail before corresponding names/hometowns; it does not recover ancestry. No human nationality changes and no other saved-career rebalance occurs. Replacements gradually change roster distribution without enforcing headcounts.

## D. Naming catalogue

**Open [review.html](review.html) locally** for actual 640-person populations at seeds 7, 42 and 2026, searchable by name/hometown and selectable by seed/nationality, plus samples for all 25 options. No application/server is needed. [Full catalogue](naming-catalogue.md), [raw output](generated-populations.json), [statistics](content-statistics.json), [provenance](content-provenance.json).

| Shared naming resource | Sporting options using it | Given names | Family components |
|---|---|---:|---:|
| anglophone | USA, ENG, AUS, ZAF (30% option), CAN (85% option), NZL | 237 | 270 |
| scottish | SCO | 249 | 111 |
| irish | IRL, NIR | 253 | 103 |
| welsh | WAL | 255 | 50 |
| fr | FRA, CAN (15% option) | 95 | 167 |
| de | GER | 113 | 1688 |
| it | ITA | 92 | 2170 |
| sv | SWE | 72 | 100 |
| da | DNK | 83 | 109 |
| nb_NO | NOR | 84 | 102 |
| nl | NLD | 110 | 135 |
| spanish | ESP, ARG, MEX | 94 | 649 |
| japanese | JPN | 134 | 120 |
| korean | KOR | 100 | 50 |
| chinese | CHN | 100 | 70 |
| indian | IND | 114 | 92 |
| thai | THA | 110 | 110 |
| afrikaans | ZAF (70% option) | 121 | 93 |

Totals: **2,416 given-name entries, 6,189 family components across 18 shared profiles, and 269 country-specific locality entries**. These sum entries across profiles, not globally distinct names.

| Seed | Golfers | Unique full names | Duplicate assignments | Distinct given / family strings |
|---|---:|---:|---:|---:|
| 7 | 640 | 640 | 0 | 379 / 414 |
| 42 | 640 | 640 | 0 | 374 / 410 |
| 2026 | 640 | 640 | 0 | 376 / 411 |

Examples include Johan Nel and Henry Smith (the two South African options), Aurélien Gauthier and Matthieu Bélanger (French-Canadian), and Tomás Gil Santana (Spain). These are actual policy-selected construction samples, not claimed real golfers. [Editorial closeout](editorial-refinement.md) distinguishes forced-country samples, freshly regenerated seed comparisons and protected already-assigned identities.

Spanish construction can add a second family component; French hyphens, Irish apostrophes, Dutch/South African particles and diacritics remain literal Unicode. Chinese/Korean use family-first display; Japanese uses international given-first romanisation. Compact formatting preserves the entire compound family component and a Unicode-aware given initial.

Common-name tiers introduce popularity variation, with low-weight continental surname tails. Bounded normalized retries never consume sporting draws, add numerical suffixes or rename incumbents. New golfers avoid active full names; migration also reserves protected/already assigned identities. Future arrivals may reuse retired names. A small full-name exclusion list catches conspicuous professional identities, including accent variants; incidental real-person coincidence cannot be eliminated.

Given-name cores, English/UK/Asian/South African families and hometowns are independently curated. Continental surname supplements use generic Faker v9.9.0 data at commit 1f0329155b4f6cf2c3ba742fcac4bb347af22971, under the retained MIT notice. No runtime Faker dependency or professional roster import exists. Provenance records retrieval dates, source hashes and editorial changes; notices accompany deployed resources.

**Editorial limits:** no measured name-frequency/cohort model is claimed. Shared Spanish/English resources, rare continental surnames, Indian regional combinations, Thai romanisation and Asian display conventions deserve owner review. No stored ethnicity/religion or cross-profile random mixing exists. Breadth/collision success is not cultural certification. Later catalogue edits do not rewrite established revision-1 identities.

## E. Flag library

271 exact upstream rectangular SVGs from flag-icons v7.5.0, commit 7aa5b2bdddd570ece62c812c0cb588ccdc099e2e, MIT licensed. Notices/provenance accompany documentation and deployed public/flags. All assets were XML-parsed and checked against pinned-source SHA-256 values. Scoped Git attributes preserve LF bytes. No runtime CDN, package or image-generation dependency exists.

All 26 domain identifiers have assets. Wider coverage grants no additional AI/human eligibility. A generated presentation manifest avoids manually duplicated mappings; DEU aliases existing GER for presentation without changing staff generation. NationalityFlag uses rectangular containment, preserved proportions, accessible descriptions and a neutral unknown/load-failure fallback. Upstream standardized 4×3 is not a claim about every country's legal aspect ratio.

Northern Ireland uses the upstream **Ulster Banner sporting convention** (gb-nir.svg), separately from Ireland's tricolour and legacy GBR. It is not presented as an official sovereign national flag. The [flag note](flag-library.md) links sporting-convention evidence and the official/political distinction. Owner acceptance remains pending. Future venue/tournament/commercial integration is excluded.

## F. Migration and compatibility

Identity adds nameOrder, nullable hometown and namingRevision; absent legacy values default to given-first, no hometown and revision 0. Revision 1 is assigned once and persisted. Identity remains ordinarily immutable, with a narrow snapshot-transformation exception for legacy AI migration.

Normal owner-scoped loading transforms revision-0 AI before restoring linked references, in the retained registry's existing order. Both HUMAN control types and the actual designated player ID (including an adopted AI) are excluded. Active and retired golfers are included. Permanent IDs, collection order, potential, attributes, archetype, DOB/competitive age, handedness, career references, achievements, accounts, rankings, membership, retirement and all unrelated snapshot fields are retained.

Tournament, ranking and Hall of Fame references resolve through permanent IDs to the restored registry. Subject-linked news receives only the correct old-to-new subject name in supported factory forms. Repeated legacy names are disambiguated by ID. Unsupported/ambiguous forms fail explicitly **before session admission and without persisting migration**. Such a failure needs a small anonymised diagnostic fixture and narrowly supported template; no real-save repair was attempted.

Names, nationality, locality and collision retries use independently salted permanent-ID-derived streams. The original two name draws and nationality draw are still consumed before sporting age/archetype generation. Fixed-seed comparisons use a frozen original generator, including replacements and forced collisions. Migration preserves saved sporting state rather than regenerating players.

The candidate **writes V8 and reads V2–V7**. The additive identity contract/new enum values require an envelope barrier: old binaries reject newer saves rather than strip provenance and rename again or misread new nationalities. Existing course/calendar defaults remain; V7/V8 review preparation remains mandatory, with V2–V6 descriptor-free handling preserved. Older-version fixtures do not represent every historical owner save. Old max-version rejection is established from source, not a claim that an old production binary was run here.

Loading migrates in memory; ordinary permitted save/autosave paths subsequently persist V8. There is no bulk rewrite. A protected human at revision 0 remains protected on every load. Assigned identities survive resave/reload and future catalogue changes without reassignment.

### Historical clean-slate waiver — pre-E2E careers only

The owner previously accepted permanent loss of pre-E2E careers while retaining accounts and waived real legacy-career migration browser acceptance. No backup/restore or image-archival programme was required for that decision. It is not an instruction to clear the current E2E careers: preserve all current users, saves and volumes during GI-01/GI-02 correction and rechecks. Codex has not executed save deletion.

V8 writing, V2–V7 reading, durable migration provenance, human protection and existing automated migration/persistence evidence remain unchanged. V8 still cannot be read by an older V7 binary. The general recovery documentation is retained without introducing a recovery exercise for this acceptance correction.

## G. Golfer profiles and presentation

One career-scoped native modal queries the permanent golfer ID lazily through the existing authenticated BFF/GraphQL boundary. Owner checks prevent cross-career disclosure. Opening/closing performs queries only, without navigation or sporting mutations. Mouse/touch/keyboard buttons, Escape/close, loading/error/unavailable states and return focus are provided. Underlying leaderboard state remains mounted.

Fields: full/compact name, nationality/flag, authoritative competitive age, assigned hometown, current tour or retired status, existing handedness, current world ranking, current tour standing, career victories, majors, career tournament earnings, existing strategy label/three strongest current attributes and up to five recent retained results. Results use stored positions/cut/withdrawal/score; missing weeks remain absent. Unranked/no-results/unavailable hometown states are explicit. No synthetic debut, DOB, biography or history is invented.

| Existing surface | Flags | Interactive names/profile access | Retired support / limitation |
|---|---|---|---|
| Human profile/header | Yes | Existing human experience retained | No invented human hometown |
| Career creation/confirmation | Yes; all 26 choices | Existing creation purpose retained | GBR retained |
| World rankings | Yes | Shared RankingList name control | Any retained ID returned by ranking |
| Rivals | Yes | Same ranking control | Authoritative retained IDs |
| Live tournament leaderboard | Yes | Shared row opens modal | Current field; no gameplay mutation |
| Between-round / round-review compact/full standings | Yes | Shared review BoardRow control | Same result IDs; dismisses to review |
| End-of-event standings/champion | Yes | Standing rows/displayed champion control | Final context retained; narrative prose need not be separately linked |
| Current Calendar results | Yes | Resolved-card Results disclosure, top finishers | Retained IDs; no full-field redesign |
| Historical Calendar results | Yes | Completed-season selector, read-only top finishers | Retired IDs resolve; absent archive shows empty state |
| Hall of Fame | Yes | Retained member names open modal | Retired registry retained |
| Dedicated News view | In profile | Subject-linked headline button | No parsing nationality/name from prose |
| Hub news preview | Existing navigation | Opens News via existing card, then subject profile | Avoids nested button inside navigation link |
| Tour standings | In profile | Current standing appears in profile | No separate screen exists/was created |

Historical mode uses stored tournament names/weeks/top finishers, without recreating historical venue artwork/dates or full fields. Opening a profile keeps the selected season/rows intact. Returning to current schedule restores management controls and desktop sizing. Owner responsive/visual acceptance remains required, especially dense rows, long names and calendar disclosures.

## H. Verification

Latest GI-01/GI-02 correction verification: **7 backend tests and 23 frontend tests passed**, with TypeScript/GraphQL, focused lint, strict OpenSpec and diff checks. [Exact current commands/evidence](e2e-corrections.md#focused-verification). Earlier runs below remain historical; no broad programme was repeated.

The later editorial pass ran only the affected **15 backend tests**, resource checks and strict OpenSpec/diff validation; see [exact commands and results](editorial-refinement.md#c-verification). No frontend components changed and no broad verification rerun is claimed.

**Original implementation verification (before editorial refinement): 28 focused backend tests passed, zero failures/errors; 67 frontend tests passed across eight files (63 main-run tests plus four CalendarView tests).** GraphQL generation/TypeScript, focused ESLint, catalogue sync, SVG provenance, strict OpenSpec and diff integrity passed. This is not browser acceptance or a backend-wide green baseline.

Backend, from backend/, with Java 21 selected explicitly:

~~~powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
mvn -q '-Dtest=GolferIdentityTest,IdentityMigrationTest,GolferProfileTest,IdentityContentReviewTest,IdentityEnvelopeTest,PopulationAllocationStudyTest,ArchitecturePurityTest,PopulationGeneratorTest,PlayerEntityTest,FilesystemSaveGameStoreTest#v8EnvelopeRetainsLineageAndReadsHistoricalV7V6V5AndV4,WorldServiceRoundReviewCheckpointTest#descriptorFreeV6ReviewUsesFrozenLegacySetupAndRetainsItAfterV8Resave+v7RejectsMissingUnsupportedAndInconsistentReviewPreparation' '-Didentity.review.dir=C:\workspace\pro-golf-career\docs\golfer-identities' test
~~~

Coverage: 1,920 initial golfers, 60 replacements, deterministic repetition, collisions/Unicode/order, protected human/adopted identities, active/retired migration, subject-ID news changes, idempotency, snapshot preservation, one tiny sporting season transition, V2–V7 metadata-absent fixtures, V8 resave/reload, V7 review rules, owner-only profile/history queries and existing population/player/architecture regressions. Temporary fixtures were isolated; no owner saves were used. No broad/stalled Spring/API harness or extensive multi-season exercise was repeated.

Frontend, from frontend/:

~~~powershell
pnpm typecheck
pnpm exec vitest run src/components/career/golfer-profile.test.tsx src/components/play/round-review.test.tsx src/components/play/event-complete.test.tsx src/components/play/play-event-autosave.test.tsx src/components/onboarding/create-golfer-form.test.tsx src/components/calendar/season-calendar.test.tsx src/components/command/hub-dashboard.test.tsx
pnpm exec vitest run src/components/calendar/calendar-view.test.tsx
~~~

Component checks cover actual ranking/live/historical row interaction, lazy query-only requests, active/retired/missing/error states, Unicode compounds, accessible flags/aliases, focus/Escape, filter/scroll preservation, historical mode and restoration of Schedule controls/desktop sizing. Other integrations have source/type checks and existing relevant component regressions; no browser rendering is claimed.

Focused ESLint, from frontend/:

~~~powershell
pnpm exec eslint src/components/career/golfer-profile.tsx src/components/career/golfer-profile.test.tsx src/components/career/nationality-flag.tsx src/components/calendar/historical-results.tsx src/components/calendar/calendar-view.tsx src/components/calendar/calendar-view.test.tsx src/components/calendar/season-calendar.tsx src/components/career/golfer-header.tsx src/components/career/views/hall-of-fame-view.tsx src/components/career/views/news-view.tsx src/components/career/views/rankings-view.tsx src/components/onboarding/create-golfer-form.tsx src/components/play/event-complete.tsx src/components/play/play-event-autosave.test.tsx src/components/play/play-shared.tsx src/components/play/round-review.tsx src/lib/golfer-nationality.ts src/lib/graphql/operations.ts src/lib/onboarding/options.ts 'src/app/(app)/career/[id]/layout.tsx'
~~~

Repository-root content/spec checks:

~~~powershell
python tools/sync-golfer-presentation.py --check
python tools/build-golfer-review.py
openspec validate authentic-golfer-identities --strict
git diff --check
~~~

The builder checks catalogue/generated-output SHA agreement and all 271 pinned SVG hashes/XML before refreshing documents. Full application/Docker builds, live GraphQL execution, browser accessibility/layout and real-career migration remain owner acceptance. Existing backend-wide baseline failures remain in project status; no broad release certification is claimed.

## I. Owner browser acceptance

**Complete at the agreed scope.** The owner reports the original competitive/profile/flags/creation/history/save-reload exercises passed and now confirms GI-01 and GI-02 both passed. Do not repeat these exercises. Hall of Fame interaction remains deferred until eligibility/no defect observed; a same-golfer Rankings/Rivals comparison requires no additional career progression; real legacy-career migration browser acceptance remains waived with automated migration/persistence coverage retained. [Full dispositions](e2e-corrections.md).

## J. Next task and owner Git operations

No identity acceptance blocker remains. Owner Git staging/commit/merge and production adoption are outstanding. After acceptance and merge, the next development task is 480 AI for new careers with approximately 102 Pro members through a persistent per-world allocation policy; existing saved populations/policies must remain intact. This accepted workstream does not implement that reduction.

## K. Repository closeout

Changes remain uncommitted on the owner-created branch; HEAD did not move. The working tree includes backend identity/policy/migration/profile/API/save work, frontend profile/flag/competition/calendar integration, licensed naming/flag resources, focused tests, two maintenance scripts, offline review documentation, candidate OpenSpec and project-status updates. Generated GraphQL/build/test output remains ignored. No Git branch/commit/index/push/merge operation was performed.

For GI-01/GI-02, the running main `pro-golf-career` project was verified against this repository, root `docker-compose.yml` and the `pro-golf-career_backend-data` mount, then stopped with `stop --timeout 120` before application/test edits. Both were verified exited after the stop; the final check found no main-project containers present/running and the original data volume retained and unused. Codex performed no container-removal operation. Current users, careers and volumes were preserved; no saved data was read or modified. The older October review project and unrelated Docker projects were untouched. The owner subsequently completed the two rechecks successfully; no further identity recheck is required.

OpenSpec implementation and owner acceptance tasks are complete; canonical requirements are synchronized and the change is [archived](../../openspec/changes/archive/2026-12-16-authentic-golfer-identities/acceptance.md). Git commit/merge/adoption remain owner-controlled and unperformed by Codex. Previous production smoke acceptance, Generator 10, production V7 persistence and artwork suspension remain historical/production facts; acceptance does not itself constitute production merge/deployment.

Owner controls Git review/commits, merge and adoption. Final closeout did not rerun application tests/builds or operate Docker. Work stops for owner Git review.
