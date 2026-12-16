# IBP-04 Gate B — authored image-based application proof

16 December 2026. **IBP-04 Gate B is owner-accepted at technical feasibility scope and merged into `develop` at `ba79301` (feature commit `14fb38e`).** Authored canonical geometry and three registered image presentations work inside the actual application with its existing authoritative sporting mechanics. The fixture remains unsaved and development-only. This acceptance does not approve final production course content, a general renderer replacement, authored-course rollout or geometry replacement.

## Owner acceptance and evidence boundary

The owner reports successfully building and starting the image-course-proof Compose configuration and playing Champion's Bay Links Hole 7 in the browser, including working sound. The reported browser evidence covers isolated fixture access, Full Hole within the existing interface, genuine shots, Short Game, Putting, completion in **five strokes (par)** and return to the fixture completion screen. This is owner-reported acceptance; Codex performed no browser automation or independent browser review during closeout.

The owner explicitly accepts this technical feasibility result. The low-resolution Short Game and Putting crops are **not accepted as final graphical quality or final gameplay usability**: they make cup identification and accurate play considerably harder. Restoring premium detail and cup/ball/aim readability is an outstanding requirement. The original high-resolution IBP-02 `golden_links_golf_green.png` (SG-01, 1402 × 1122) and `champions_bay_putting_view.png` (PT-01, 683 × 800), preserved in the Visual Lab's `ibp02-artwork-originals/`, remain the approved artistic quality benchmarks. Their earlier registration discrepancies are not accepted as production alignment tolerances, and they have not been substituted into this fixture.

The 15 December fixture acceptance remains limited to that reported playthrough. On 16 December the owner additionally reports passing all seven ordinary-production browser smoke tests, covering ordinary gameplay, existing and new careers, save restoration, tournament progression, all three gameplay views and experimental proof isolation. The production application is owner-accepted within that agreed smoke-test scope and is retained unchanged with Generator 10 and existing course graphics. This does not certify every fixture penalty/prepared scenario, image-failure/off-art fallback, reset/abandonment path or viewport/device combination. See the [canonical project status](project-status.md#current-phase-and-next-step) for the acceptance record. No application tests/builds, Docker operations, independent browser review or browser automation were performed for this documentation update; no full regression certification is claimed.

The [archived OpenSpec change](../openspec/changes/archive/2026-12-15-add-image-based-course-proof/proposal.md) and [canonical proof specification](../openspec/specs/image-based-course-proof/spec.md) record the accepted scope. Implementation is already merged. Only the current documentation closeout awaits owner commit; no Git writes were performed.

## Retained proof activation instructions — workstream suspended

Premium authored course production is suspended indefinitely. The instructions and proof review scenarios below are historical reproduction material, not authorization to reactivate or extend the workstream. Preserve the disabled-by-default configuration. Reopening requires explicit owner authorization and materially stronger evidence of a suitable production capability.

From PowerShell in `C:\workspace\pro-golf-career`, with the normal existing `.env` configuration:

```powershell
docker compose -f docker-compose.yml -f docker-compose.image-course-proof.yml up --build -d
```

Sign in normally at `http://localhost:3000`, then open:

**http://localhost:3000/dev/image-course-proof**

No career is required. Select **Tee — full manual hole**, then **Enter authored hole**. This creates a separate in-memory session owned by the signed-in user. It never creates or mutates a career, save or tournament. The default Compose configuration does not activate the proof: the backend requires both profile `image-course-proof` and property `progolf.dev.image-course-enabled=true`; the frontend requires runtime `PROGOLF_IMAGE_COURSE_PROOF=true`. The additional Compose file supplies these explicitly. It does not alter the base configuration or save volumes.

Use the existing club, technique, flight-shape, target and **Play shot** controls. Existing physical putting controls include starting line, intended roll, **Read green** and **Roll putt**. **Sim this shot** is available; complete-hole/round simulation menus are deliberately absent from this context.

## Retained browser review checklist and reproduction scenarios

This is the original checklist for further targeted review or reproduction, not a declaration that all items below were browser-verified. The confirmed owner evidence is recorded above.

1. Start at the tee. Check Full Hole artwork, cup/ball alignment, aiming by pointer/touch and existing shot controls. Play genuine long shots and observe flight, contact and release. Distance and lie come from the engine.
2. Check automatic Short Game entry from an eligible off-green position. The unchanged selector uses the existing 40-yard green-edge rule and its normal eligibility checks. Check the registered crop, aiming and a short-game shot onto the green.
3. Check automatic Putting entry after playback completes. Inspect Read green, change the starting line/pace, roll physical putts and complete the hole. Confirm the final Hole 7 score and that play ends without exposing Hole 8.
4. Repeat relevant checks at desktop **1360 × 625** and mobile/tablet portrait/landscape. Check that the entire putting surface is visible, overlays remain aligned and the controls leave usable playing space. Numerical responsive tests are not visual acceptance.
5. Leave and re-enter or use **Reset and play again** after completion. Check that strokes reset and normal saved careers remain unchanged. Review normal generated-course gameplay with the proof disabled.

For quicker repeatable checks, the starting-context selector offers:

| Context | Genuine initialization and useful check |
| --- | --- |
| Tee | Fresh authored hole; full manual playthrough. |
| After opening shot | One actual simulated shot, retaining its stroke and resolved ball position. |
| After two preparation shots | Actual Driver aimed at `(0,240)`, then Three Wood at `(0,510)`. Verified resting position `(15.7744454,540.7053364)`, FAIRWAY, about 12.06 yd from the green boundary. A Sand Wedge/Pitch aimed at the cup reaches GREEN in the fixed engine test. |
| First green lie | Actual simulated shots until GREEN; their strokes remain. Exercises immediate physical putting and Read green. |

All coordinates above are world yards. No preset teleports the ball or fabricates a resolved outcome. The fixed player has uniform attributes 75, fresh condition, balanced strategy and calm weather. Preparation and outcomes are deterministic; deliberate manual variations can change them. Service tests also exercise real OOB and water penalties. An illustrative manual OOB check is Driver/Full/Straight aimed well left, approximately `(-300,0)` from the tee: actual engine settlement applies stroke-and-distance. Use ordinary aiming; there is no new coordinate-entry gameplay control.

**Reset/exit:** Leave round returns to the proof entry screen and closes its session. Completion shows the actual Hole 7 score; **Reset and play again** creates a fresh session. **Close proof session** discards the completed session. **Return to saved careers** opens `/saves`. Closing/reloading the tab cannot save the proof; abandoned sessions expire after 30 minutes of inactivity. A backend restart discards every proof session.

**Return to default configuration (owner):** stop the proof stack, then recreate the normal services without the override. Do not remove volumes:

```powershell
docker compose -f docker-compose.yml -f docker-compose.image-course-proof.yml stop
docker compose -f docker-compose.yml up --build -d --force-recreate
```

When disabled, authenticated proof API requests and the proof page are unavailable. A signed-out request can first encounter the normal login redirect. Ordinary careers retain their existing entry points and persistence.

## Imported source and spatial authority

Source: accepted corrected Gate A, Visual Lab commit **`3511e8a`**, tag **`image-based-course-gate-a-2026-12-14`**, `ibp04-corrected/`. The earlier blocked package and independent premium close-view artwork are not integration inputs. The Visual Lab remains a read-only provenance source, with no runtime path dependency.

- `backend/src/main/resources/fixtures/image-course-proof/hole-package.json` retains the exact accepted package bytes. `provenance.json` records its hash, source checkpoint and image integrity metadata.
- Canonical geometry has **205 regions**, tee `(0,0)`, fixed cup `(0,572)`, par 5, length 572 yards. The compatibility dimension carrier uses the same summaries as Gate A; actual polygon classifications remain authoritative. API provenance explicitly says authored fixture, with no claimed Generator 10 version.
- The existing physical-green generator reconstructs the accepted **49 × 45** grid and checks every sample's position, elevation and gradient against the imported recipe. The fixed experimental cup is retained; ordinary tournament pin selection is unchanged.
- Full Hole is the unchanged **1402 × 1182** extended common master. Short Game is the exact **280 × 260** crop at `(575,25)`; Putting is the exact **110 × 100** crop at `(652,103)`. Each is repository-local under `frontend/public/fixtures/image-course-proof/`.
- One uniform rotated similarity map uses tee pixel `(703,1090)`, cup pixel `(711,152)` and **0.6097859247835314 yards/native pixel**. Crop origins only translate image coordinates; they never move world geometry. Frontend registration metadata is in `frontend/src/lib/play/image-course-artwork.json`.

Hashes and dimensions are checked by `scripts/verify-image-course-proof.py`. Accepted world coordinates, authored cuts, native-pixel uncertainty and fixed markers have not been redesigned. Rendering the artwork does not classify lies or determine sporting outcomes.

## Implementation boundaries

`AuthoredHoleFactory.fixedPin` is a small pure adapter to the existing `RoundHole` constructor. `ImageCoursePackage` handles bundled data/provenance and physical recipe validation in the app layer. `ImageCourseProofService` owns an ordinary `PlayableRound` with one authored slot and seventeen genuine Generator 10 support slots. It simulates the first six structural slots automatically and rejects actions after Hole 7 completes; support scores are not presented as an authored course result.

The service has no `WorldService`, career, filesystem save or user-store dependency. Sessions have ownership checks, a 64-session bound, expiry and session-specific shot revisions. The narrow, profile-gated REST controller reuses existing JWT security, intent mapping and response DTOs. This explicit development transport avoids introducing temporary fixture operations into the normal career GraphQL schema or save lifecycle. It is not a new general gameplay API architecture.

The Next BFF uses the existing httpOnly JWT/refresh helpers; browser code never calls Spring directly. The optional Play Mode transport submits real engine intents and freezes the originating shot before applying the returned resting state. Existing shot sequencing owns playback, score presentation and view transitions. Shared components retain their ordinary career branches when fixture metadata/actions are absent.

Full Hole supplies an SVG image beneath existing trace, aim and course-limit overlays. Short Game and Putting reuse `PhysicalPuttingGreen`, actual physical trajectories and Read green, with a registered projector and exact green clip. Image orientation is applied to slope arrows. Baked flags remain, with an authoritative cup indicator instead of a duplicate dynamic flag.

## Known temporary limitations and future pipeline evidence

- The technical Short Game (280 × 260) and Putting (110 × 100) crops remain low resolution. The owner accepts them only to establish application feasibility and reports that cup identification and accurate play are materially harder. This is an unresolved **graphical quality and gameplay readability/usability requirement**, not merely optional polish. Generous green/tee dimensions and fixed baked markers remain accepted temporary proof conditions. No corrective artwork or geometry development is part of closeout.
- Accepted tracing uncertainty and semantic authoring decisions remain; this task verifies import fidelity and application consumption, not independent recertification of every visible edge. The native artwork is not surveyed terrain.
- There is no authored whole-hole heightfield. Existing physical green data is separate from painted lighting. No new sporting elevations, shot rules or putting mechanics were introduced.
- The Short Game crop covers the green's entire 40-yard neighbourhood; the Putting crop contains its complete boundary. If a target/trace extends outside a close crop, the registered Full Hole background temporarily appears **with an explicit notice and the gameplay context unchanged**. This preserves coordinates rather than silently clipping or moving an outcome. A trace beyond the master exposes unpainted space at its true position with a notice. These exceptional presentation cases still require owner review.
- Image load failure shows a visible diagnostic and canonical terrain in the same projector. It does not substitute geometry or sporting outcomes. No unreliable pixel-colour assertions are used.
- A browser reload loses the unsaved frontend context. Sessions are not resumable careers, and there is no authored-course catalogue, saved geometry migration or asset distribution service.
- A repeatable future authoring pipeline needs versioned geometry/image registration, fixed-marker policy, complete view coverage, matched physical-green recipes and asset integrity checks. This fixture demonstrates those contracts for one accepted package; it does not establish a complete 18-hole production workflow.
- No new library/runtime dependency was added. Three local PNGs are delivered through existing static assets; image decode, device memory and visual quality have not been measured on devices. No browser, Docker build/start, GPU performance or owner visual acceptance is claimed by automated tests.

## Verification — 15 December 2026

Run from the indicated production directories; Java commands require **Java 21**. These checks do not start Docker or a browser.

```powershell
# Repository root
python scripts/verify-image-course-proof.py
openspec validate image-based-course-proof --type spec --strict --no-interactive
openspec validate --specs --strict --no-interactive
git diff --check

# backend
mvn '-Dtest=ImageCourseProofTest,ImageCourseProofHttpTest,ImageCourseProofDisabledHttpTest,ArchitecturePurityTest,WaterDropTest,CourseGeometryTest,PhysicalPuttSolverTest,CourseGeometryRepresentationTest' test

# frontend
pnpm typecheck
pnpm exec vitest run src/components/play/image-proof-controls.test.tsx src/components/play/registered-image.test.tsx src/lib/play/registered-image.test.ts src/app/api/dev/image-course-proof/route.test.ts src/lib/play/stage-playback-state.test.ts src/lib/play/physical-putting.test.ts src/components/play/play-mode-exit.test.tsx
pnpm build
```

| Check | Result |
| --- | --- |
| Imported package/assets | PASS: exact accepted package and all three PNG hashes, dimensions and frontend registration metadata. |
| Java 21 focused run above | **43 tests passed**, zero failures/errors/skips. Includes true deterministic five-stroke completion with a physical-putt hole-out, real OOB/water settlement, actual pitch-to-GREEN transition, physical-grid comparison, ownership/revision/isolation, enabled/disabled authenticated HTTP contracts, existing geometry/save representation, water handling, physical putting and architecture purity. |
| Frontend run above | **41 tests passed across 7 files**. Numerical mapping/coverage and six viewport sizes; actual selector; SSR/image-failure fallback; simulated DOM shot/putt controls and ordered playback handoff; BFF activation/auth/refresh; existing playback/exit regression checks. Three affected renderer tests passed again after final diagnostic text wrapping. Runs overlap and are not additive. |
| TypeScript and Next.js build | PASS: code generation/typecheck and optimized production build; both new proof routes are dynamic. No browser/server was started. |
| Targeted ESLint | PASS: all 16 touched frontend TypeScript source/test files, zero errors/warnings after removing the two new-file unused-variable warnings found during verification. |
| OpenSpec | PASS: active change strict validation and **79 canonical specifications**, zero failures. |
| Diff/operational boundary | At implementation handover, `git diff --check` passed and read-only Compose inspection found no project containers. The owner subsequently built/started the proof for acceptance. This historical stopped-state observation is not a claim about the current Docker state; closeout neither inspected nor changed Docker. No Git write operations. |

Exact targeted ESLint command, run from `frontend/`:

```powershell
pnpm exec eslint src/app/dev/image-course-proof/page.tsx src/app/api/dev/image-course-proof/route.ts src/app/api/dev/image-course-proof/route.test.ts src/components/play/image-course-proof.tsx src/components/play/image-proof-controls.test.tsx src/components/play/registered-image-background.tsx src/components/play/registered-image-hole.tsx src/components/play/registered-image.test.tsx src/components/play/play-mode.tsx src/components/play/hole-transition.tsx src/components/play/physical-putting-green.tsx src/lib/play/registered-image.ts src/lib/play/registered-image.test.ts src/lib/play/image-proof-actions.ts src/lib/play/hole-geometry.ts src/lib/auth/backend.ts
```

These are retained implementation results, not tests rerun for closeout. The final backend run includes the strengthened genuine hole-out assertion; closeout reviewed the existing Surefire XML and confirmed the recorded total of 43 passing tests. The optimized frontend build preceded only the final diagnostic text wrapping and unused test-import cleanup; affected renderer tests and lint passed on those final files. Existing backend-wide baseline failures remain documented in `project-status.md`; the complete backend suite is not claimed green. Automated JVM, MockMvc, SSR and simulated DOM evidence remains distinct from the owner's reported browser playthrough. Technical feasibility acceptance is now complete; Git review remains with the owner. Post-archive specification and documentation-integrity checks are recorded in the archived acceptance note.

## Suspended workstream — IBP-05 and later authored-course production

The following unmet ambitions are retained for context, with no active production milestone or authorization:

- Geometry-controlled high-resolution artwork with accurate shared boundaries across all three views.
- Premium Short Game/Putting quality without relying exclusively on enlarged low-resolution Full Hole crops.
- Cup, ball and aiming readability at the actual gameplay viewing scales.
- Future artwork without baked-in dynamic sporting markers.
- Efficient, repeatable geometry authoring, registration, coverage and validation.

IBP-05 and subsequent Visual Lab trials did take place after the original Gate B closeout; the earlier "not started" statement is superseded. The owner now suspends premium authored course production indefinitely because neighbouring-hole geography, compliance with approved property architecture, repeatability and sustainable effort/return on investment were not demonstrated. Individual artistic quality and engine compatibility remain demonstrated; the desired premium artistic standard is retained. Procedural graphics experiments and independent AI artwork-production experiments must not resume.

Preserve the complete Visual Lab at `C:\Users\jmall\Documents\ChatGPT\golf game\pro-golf-career-visual-lab`, including approved Champion's Bay Links architecture/routing, Hole 3 creative inputs/registered artwork and its incomplete G4 sporting candidate. G0–G3 approvals remain at their recorded scopes; G4 is HOLD, G5 gameplay and production integration are not approved. The Lab's `WORKSTREAM-SUSPENSION.md` records detailed preservation/commit concerns separately from the unchanged approved Creative Production Specification v1.0. No Lab candidate is substituted into the merged Hole 7 fixture.

Repository state rechecked for this closeout: production **`develop` / `ba79301`**, clean before documentation edits; IBP-04 is merged. Visual Lab **`main` / `0089f43`**, with a pre-existing README modification and untracked `champions-bay-links-h03-g4-handover/` and `champions-bay-links-h03-g4/`. Those pending files are preserved; the current documentation updates also await owner commit. No application code, configuration, artwork, geometry, sporting mechanics or tests were changed. Stop for owner and ChatGPT review; the project is ready to return to its wider development roadmap.
