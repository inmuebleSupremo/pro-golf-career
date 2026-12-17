# Package A — implementation handover

17 December 2026. Branch `feature/commercial-brand-foundation`, starting HEAD
`5e0b67abe097df7a1b73decbe34a488cacba66e2`. The seven existing OpenSpec files were retained.
Implementation authorised by the owner after approval of the proposal. **Owner-accepted on
17 December 2026 at the intended, proportionate Package A scope; implementation is complete,
pending the owner's Git commit and merge.** The owner reports the application functions as expected
with no unintended changes to previously accepted functionality. A01–A08 are accepted through the
retained automated evidence and owner browser verification. This is scoped acceptance, not full
backend release certification. See the [archived acceptance record](../../openspec/changes/archive/2026-12-17-commercial-brand-foundation/acceptance.md).

Manual missing-image, retry and unresolved-brand cases were **not individually confirmed** by the
owner; their automated presentation evidence is expressly accepted instead. The incomplete long
equipment simulation is accepted through the documented bounded alternative. No further
implementation or repeated verification is required unless a specific closure blocker is identified.

## Implemented boundaries

- Static immutable commercial identity/sector types and app-owned lazy resource loader. No live market
  connection, Spring registration, RNG usage or agreement/configuration changes.
- Exact approved catalogue and manifest plus one original 102-PNG tree. Original bytes only; no
  derivatives, copied ZIP, artistic modifications or ordinary-build generation. Source/provenance:
  `backend/src/main/resources/commercial/README.md`.
- Explicit Python stdlib maintenance script with pinned archive/metadata hashes, all asset hashes,
  CSV/catalogue agreement and generated frontend projection verification.
- BrandLogo, ID lookup and a dev-only fixture. All 34 brands and three formats are selectable,
  with contrasting surfaces, a narrow frame, simulated image failure, retry and unresolved ID.
  Only the selected image is mounted. Owner browser evidence is accepted at the agreed scope;
  this record does not invent individual viewport or per-logo observations.
- Public access to the static commercial assets and development-only fixture proxy route; production
  fixture rendering is rejected. No production navigation or logo placements added.
- Isolated five-GE-ID endorsement fixture beside unchanged mechanical deal/inventory/loadout/money
  data; live sponsor activation remains in B. No equipment manufacturer relabelling.
- No changes to World, WorldSnapshot, financial processing, save readers/envelope, tournament
  definitions, accepted sporting mechanics, course generation/preparation or rendering.

## Persistence and later packages

A keeps V8 writes and existing readers. Fresh A careers save/reload/continue normally. The owner
approved that A-created careers need not convert into B. Complete B activation is the commercial
new-career baseline; V9 remains provisional and must be rechecked then. No migration, deletion,
compatibility removal or premature B fields were implemented. Incompatible saves/autosaves must
remain intact at B activation. C assignments remain external/inactive; D balancing is untouched.

## Commands and evidence

Java checks use Java 21 explicitly (system default is Java 17):

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
```

From repository root:

```
python scripts/commercial-library.py import --archive C:\Users\jmall\Downloads\pro-golf-career-commercial-library-final-102-of-102.zip
python scripts/commercial-library.py verify
openspec validate commercial-brand-foundation --strict --no-interactive
git diff --check
```

Import/verification: 34 brands; 102 original PNG hashes/manifest references; 24,899,603 bytes;
frontend projection matches. Java ImageIO checks all 102 decoded images, dimensions, alpha channel,
transparent pixels and visible pixels, in addition to SHA-256. No Codex visual inspection is claimed;
owner browser acceptance is recorded separately above.

From `backend/`:

```
mvn -Dtest=CommercialResourcesTest,ArchitecturePurityTest,FinancialAccountTest,SponsorBrandMarketTest,EquipmentBrandFitTest,LoadoutBagTest,GolfBagCharacteristicsTest,EquipmentInventoryTest,EquipmentShotEffectTest,WorldEconomyTest,WorldEquipmentDealTest,WorldSnapshotRoundTripTest,FilesystemSaveGameStoreTest test
mvn -Dtest=CommercialResourcesTest,CommercialEquipmentLifecycleTest,CommercialFoundationPersistenceTest,WorldEquipmentTest,WorldSnapshotRoundTripTest,ArchitecturePurityTest test
```

From `frontend/`:

```
pnpm test -- src/components/app/brand-logo.test.tsx src/lib/commercial/fixture-route.test.ts src/components/app/tournament-emblem.test.tsx src/lib/career/tournament-emblem.test.ts src/components/play/event-complete.test.tsx src/components/play/round-review.test.tsx
pnpm typecheck
pnpm lint
pnpm build
```

Frontend focused result: 27 tests passed in six files. Typecheck/codegen, lint and production build
passed. The production guard and unauthenticated fixture/image proxy behaviour have automated tests.
Responsive class/ratio checks are automated evidence; owner browser acceptance is recorded above.

Confirmed baseline failure: `WorldEconomyTest.seasonEndFinancialRankingMatchesPreOptimisationFixture`
fails at line 118 with actual `[golfer-d9dcb1375afe1314]`, expected
`[golfer-3602b73aace03848, golfer-c0152c0555d48bfc]`. The same assertion/output was reproduced on a
temporary Git archive export of unchanged starting HEAD, using Java 21 and:
`mvn -Dtest=WorldEconomyTest#seasonEndFinancialRankingMatchesPreOptimisationFixture test`.
No assertion or economic logic was altered. Export location:
`C:/Users/jmall/AppData/Local/Temp/pgc-commercial-baseline-da160deb022e47889e315b59c9ff9fd2`.
This read-only baseline export did not create/switch branches or copy owner saves. Full backend-wide
suite was not run and is not claimed green.

The first selection completed 11 classes / 51 tests (50 passed, the one baseline failure above).
It was then deliberately stopped during the default-480-population WorldEquipmentDealTest after
more than eight minutes. A thread dump showed active sporting simulation in the second season,
not deadlock. No pass/failure is claimed for that incomplete class, and the original assertion was
not weakened. CommercialEquipmentLifecycleTest supplies bounded real signing, seven-item bag,
retainer-every-season, lock-in, retained ownership/loadout and expiry coverage using a small world.
The final selection also runs the existing small-world equipment and snapshot regressions.

Final selection: **20 tests, 19 passed, one confirmed baseline message assertion**, zero errors/skips.
All six new Package A tests passed (four catalogue/image/boundary tests, one bounded equipment
lifecycle, one new human-career disk persistence/continuation test). Existing WorldEquipmentTest:
4/4 passed; WorldSnapshotRoundTripTest: 8/9 passed; ArchitecturePurityTest passed.
Across completed distinct tests in both selections, excluding duplicate runs and the interrupted
default-scale class: **66 tests, 64 passed, two confirmed baseline failures**, zero errors/skips.

Second baseline failure: `WorldSnapshotRoundTripTest.snapshotRejectsPendingEventRatherThanSilentlyDroppingBallState`
expects `Cannot snapshot while a player event is pending`, while existing code reports
`Cannot snapshot while a player event is pending outside review`. This exact mismatch also reproduces
in the unchanged HEAD export with:
`mvn -Dtest=WorldSnapshotRoundTripTest#snapshotRejectsPendingEventRatherThanSilentlyDroppingBallState test`.
The guard still rejects the unsafe snapshot. Neither implementation nor assertion was modified.

Final frontend run after fallback ratio verification: **27/27 tests passed**; production build,
including codegen/TypeScript, passed. Standalone `pnpm typecheck` and `pnpm lint` passed earlier;
final changed-file ESLint checks also passed. Unknown horizontal references retain a 3:1 frame.
Strict targeted OpenSpec validation and whitespace/diff checks passed. There was no application
browser inspection, performance claim or full backend-wide release certification.

## Acceptance and source inventory

| Criterion | Disposition |
|---|---|
| A01 | Exact approved 34-brand identity metadata verified against pinned source |
| A02 | Nine sectors/four tiers verified; 1 highest prestige, 4 most accessible |
| A03 | All 102 unchanged PNGs verified by hash, full decode, dimensions and alpha |
| A04 | Accepted using automated presentation evidence and proportionate owner browser review; manual missing-image/retry/unresolved cases not individually confirmed |
| A05 | All GE IDs and independent identity fixture pass; live activation deferred to B |
| A06 | Accepted using new human V8 save/load/continuation and non-destructive invalid-input checks plus owner browser evidence |
| A07 | Focused preservation checks pass subject to the two independently reproduced baseline assertions |
| A08 | Accepted: no new gameplay/assignments activated; owner reports no unintended changes |

Application additions: three Java identity/resource classes; three Java test classes; four commercial
resource/provenance files; 102 original PNGs; frontend generated lookup/utility, BrandLogo/test,
preview component/route and fixture route test; explicit Python maintenance script. Existing
production source edit is limited to the proxy public paths for static logos and the development
fixture. OpenSpec proposal/design/tasks reflect authorisation and evidence; all seven artifacts
are retained through archive. This handover and the canonical project status record acceptance; approved source catalogues
and PNGs remain byte-identical. No dependencies, lockfiles, financial or sporting sources changed.

OpenSpec: **17/17 tasks complete**, including the owner's accepted alternative evidence for task 5.3.
The established archive workflow synchronizes the three new canonical capabilities. Git commit,
merge and production adoption remain owner-controlled. No Codex Git write, Docker operation or
owner-save change occurred. Temporary tests and the isolated baseline export were the only
persistence used during implementation verification; closeout reruns no application tests/builds.

## Governing references and next commercial workstream

Commercial Sponsorship Product Specification **V1.2** and Tournament Commercial Assignments
**V1.0** remain governing references, with exact source fingerprints retained in the archived design.
**Package B — Player Sponsorship and Commercial Finances** is next in the commercial roadmap,
subject to separate planning/implementation authorisation. It has not begun through this closeout.
The supported new commercial career baseline remains deferred until complete B activation;
V9 is provisional. A remains V8 with existing readers and no promised A-to-B conversion.
Live equipment sponsor identity activation stays in B; tournament assignment/attendance activation
stays in C. No existing save is modified or deleted by this decision.

## Original owner browser checklist — retained for reference

Acceptance is complete at the disposition above. This original checklist is retained as context,
not an instruction to repeat verification or evidence that every individual step was performed.

### Development logo fixture

The normal Docker frontend is production mode: `/dev/commercial-brands` is intentionally unavailable
there. The fixture itself needs no backend, account or career.

In a separate owner-operated terminal:

```powershell
Set-Location C:\workspace\pro-golf-career\frontend
pnpm dev --port 3001
```

Open `http://localhost:3001/dev/commercial-brands`.

1. Select all 34 brands using the Brand dropdown; check the three formats. Pay particular attention
   to long names (TH02, FS01), pale lettering (FS01) and compact symbols. Compare Dark surface on/off
   without expecting a light-only mark to become dark through recolouring.
2. Check ordinary desktop width and a narrow/mobile viewport. The Narrow frame checkbox also
   provides a compact in-page sample. Confirm whole artwork, proportions, readable names and controls.
3. Use Simulate missing image, then Retry image; select Unresolved brand fallback and then a valid
   brand. Confirm stable, readable fallback and recovery. Synthetic failure does not alter source files.
4. Confirm the page calls itself a verification facility, with no contracts or tournament assignments.

### Main career smoke check (owner operates Docker)

If the main application needs rebuilding/restarting, from repository root run:

```
docker compose up --build -d
```

Do not delete volumes or saves. The owner can instead use their established build/start procedure.
Use the main frontend `http://localhost:3000` (or the dev frontend on 3001 with backend running).

5. Sign in, open My Careers (`/saves`), select New career (`/new`), and create a fresh golfer. Save to
   a new named slot, reload that slot, confirm identity/funds/gear and continue normal play. Do not
   overwrite an existing owner career for this exercise.
6. Open Equipment and inspect/select an owned item where available. Confirm names, characteristics,
   selection and controls remain normal; no approved commercial sponsor is presented as manufacturer.
7. Check Finance/Inbox and one tournament entry/presentation: no new Sponsorships screen, contract
   mechanics, sponsored event title or attendance objective should appear. Existing legacy sponsorship
   functionality may still appear under its unchanged rules; A does not disable that system.

The owner has supplied the acceptance disposition recorded above. No extensive manually played
seasons or repeat exercise is required. No Docker or browser operations were performed by Codex.

## Final closeout results — 17 December 2026

- All 17 OpenSpec tasks complete; pre-archive strict change validation passed.
- `openspec archive commercial-brand-foundation --yes` completed successfully, archiving to
  `openspec/changes/archive/2026-12-17-commercial-brand-foundation/` and creating three canonical
  specifications with seven added requirements. Generated purpose placeholders were replaced with
  concise purpose descriptions; all canonical requirement/scenario bodies match the archived deltas.
- Strict individual validation passed for commercial-brand-catalogue, commercial-brand-presentation
  and commercial-foundation-boundary. The active change directory is absent; the archive retains
  all seven original artifacts plus acceptance.md. Canonical project status records acceptance and B
  as the next commercial workstream. No existing gameplay/save specification was changed.
- Final working-tree review: 132 untracked files (including 102 original PNGs and expected
  implementation/archive/canonical-spec/documentation files); tracked modifications are the existing
  fixture/static-image proxy change and this closeout's project-status update. No staged files,
  unintended new images, duplicate original hashes, or untracked cache/archive/log files.
  Existing ignored build caches and owner data remain untouched and outside the commit inventory.
- Application/source/asset inventory before and after closeout is identical: 1,762 files under
  backend/frontend/scripts, aggregate SHA-256
  `de76e16107d5729267ea4ae7745782c812465b801f76e4df43d0fe17b5188beb`.
  All 102 commercial PNG hashes are distinct and remain in one original collection.
- `git diff --check` passed. Branch and HEAD remain `feature/commercial-brand-foundation` /
  `5e0b67abe097df7a1b73decbe34a488cacba66e2`. No application tests/builds were rerun, no owner
  data or production state was changed, and no Git staging/commit/push/merge/switch occurred.

Package A is ready for owner Git commit and merge. There is no outstanding Package A product or
closure blocker; the accepted verification limitations above remain explicit. Package B has not begun.
