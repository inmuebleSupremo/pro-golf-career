# IBP-04 Gate B — owner acceptance and closeout

**15 December 2026: owner-accepted at the agreed technical feasibility scope.**

**16 December 2026 closeout addendum:** implementation is merged into `develop` at `ba79301` (feature `14fb38e`). The owner reports passing all seven subsequent ordinary-production browser smoke tests: ordinary gameplay, existing careers, new careers, save restoration, tournament progression, all three gameplay views and experimental proof isolation. Retain the application unchanged, including Generator 10, existing graphics and the disabled-by-default IBP-04 feasibility fixture. This is scoped owner acceptance, not full regression certification. Premium authored course production is suspended indefinitely; procedural graphics and independent AI artwork-production experiments must not resume. Reopening requires explicit owner authorization and materially stronger evidence of a suitable production capability. See [current project status](../../../../docs/project-status.md#current-phase-and-next-step) and [proof disposition](../../../../docs/image-based-course-proof.md#suspended-workstream--ibp-05-and-later-authored-course-production). The original dated evidence below is retained with superseded pre-merge statements identified.

## Accepted outcome

The owner reports successfully building and starting the actual application with the image-course-proof Compose configuration and playing Champion's Bay Links Hole 7, including sound. Reported browser evidence covers:

- Access to the isolated development fixture.
- Full Hole within the existing interface and genuine golf shots.
- Short Game and Putting presentations.
- Completion in five strokes, recorded as par.
- Return to the fixture completion screen.

This establishes the accepted feasibility of authored canonical geometry, three registered static image backgrounds and dynamic gameplay overlays using existing authoritative sporting mechanics in the actual application. It does not approve the fixture as final production course content or authorize a general renderer/geometry replacement. Browser evidence is the owner's explicit report and described screenshots; no independent browser review or automation was performed during closeout.

## Retained automated evidence

The implementation handover records **43 backend tests passing**, **41 frontend tests passing across seven files**, TypeScript/code generation, targeted ESLint, an optimized Next.js build, accepted package/asset hashes, strict change validation and 79 then-existing canonical specifications. The implementation's final backend playthrough completed in five strokes by a genuine physical-putt hole-out; tests also covered actual penalties, physical-green equality, revision/ownership boundaries and default-off activation. Frontend evidence includes numerical registration/coverage, responsive calculations, actual view selection, simulated DOM controls and the playback-state handoff.

Closeout reviewed the existing Surefire XML and confirmed the 43-test total with zero failures/errors/skips. It did not rerun application tests or builds. The frontend and build results are retained handover evidence, not newly executed closeout checks. The full backend suite is not claimed green; its documented pre-existing limitations remain unchanged.

At the 15 December fixture closeout, separate confirmation was not supplied for Read green inspection, every hazard/recovery or prepared scenario, image-failure/off-art fallback, default-off browser reconfiguration, reset/abandonment checks or the full viewport matrix. The 16 December ordinary-production smoke acceptance additionally confirms all three gameplay views and experimental proof isolation within its agreed scope. It does not certify every proof-specific exception or device combination. Numerical tests and simulated DOM tests are not visual certification.

## Important outstanding limitation

The **280 × 260 Short Game** and **110 × 100 Putting** technical crops are graphically inadequate for final content. The owner reports difficulty identifying the cup and playing accurately. This is both a **graphical quality requirement** and a **gameplay readability/usability requirement**. Successful completion does not close it.

The original premium IBP-02 SG-01 `golden_links_golf_green.png` (1402 × 1122) and PT-01 `champions_bay_putting_view.png` (683 × 800) remain the approved artistic benchmarks, preserved in the Visual Lab. Their independent-view alignment discrepancies remain unresolved for production; closeout neither replaces assets nor accepts those discrepancies as tolerances. The integrated fixture retains its correctly registered technical crops.

Accepted fixture-specific authoring uncertainty, generous dimensions, fixed baked sporting markers and the lack of an authored whole-hole heightfield remain temporary proof limitations. This is one accepted technical fixture, not a fully validated premium course library.

## Isolation review

Read-only review confirms the backend service/controller require both `image-course-proof` profile and `progolf.dev.image-course-enabled=true`; the property defaults false. The frontend page and BFF require explicit runtime `PROGOLF_IMAGE_COURSE_PROOF=true`. The additional Compose file opts in; the base file is unchanged.

The proof service owns transient, authenticated, user-scoped sessions, with no `WorldService`, career or save-store dependency. It uses one authored slot plus seventeen generated support slots, bypasses support play and stops after Hole 7. Ordinary generated-course branches, Generator 10, scoring/shot/putting mechanics, normal pin policy and persistence contracts are retained. The subsequent owner smoke acceptance confirms ordinary-production proof isolation within the agreed scope. Disabled-by-default remains the retained configuration policy. This documentation update did not inspect or operate Docker or independently verify running-service settings.

## Suspension and merged status — 16 December 2026

IBP-04 is already committed and merged into `develop` at `ba79301`; the earlier recommendation to commit/merge the implementation is superseded. Current documentation changes await owner commit only.

The later IBP-05 and Hole 3 Lab work is preserved and suspended, rather than a not-started next production milestone. Premium individual artwork, registered three-view artwork and genuine gameplay were demonstrated; reliable neighbouring-hole geography, compliance with approved property architecture, repeatable premium artwork and sustainable recurring production effort/return on investment were not. The premium ambition remains valued. Preserve the complete Visual Lab, the approved Creative Production Specification v1.0 unchanged, Champion's Bay Links' approved architecture/routing, Hole 3's approved creative inputs/registered artwork and its G4 HOLD candidate. Hole 3 remains incomplete, without G5 gameplay or production integration approval. Suspension is recorded separately in the Lab's `WORKSTREAM-SUSPENSION.md`.

No new implementation, artwork, tests or operational work is authorized by this closeout. The application is retained unchanged and ready for the wider development roadmap, with unrelated observations still open. Stop for owner and ChatGPT review.

## Closeout verification

Closeout checks passed on 15 December 2026:

- `openspec validate add-image-based-course-proof --strict --no-interactive` passed before archive.
- `openspec archive add-image-based-course-proof --yes` reported all tasks complete, created the canonical proof specification with three requirements and archived the change as `2026-12-15-add-image-based-course-proof`.
- `openspec validate image-based-course-proof --type spec --strict --no-interactive` passed after archive.
- `openspec validate --specs --strict --no-interactive`: **80 passed, zero failed**.
- `git diff --check` passed.
- Read-only preservation comparison against the start-of-closeout hashes confirmed all **1,422 Git-visible files outside `docs/` and `openspec/` unchanged**, including existing application code, tests, configuration and imported assets. Eight relevant local documentation links resolved; the active change directory is absent and the archived task record is complete.
- Historical state at the 15 December archive handover: production was `feature/image-based-course-proof` / `524aaac`, with changes uncommitted; `develop` was `524aaac`. The then-reported Lab checkpoint was `main` / `3511e8a`, tag `image-based-course-gate-a-2026-12-14`. These are superseded checkpoints: the 16 December read-only recheck found production `develop` / `ba79301` and Lab `main` / `0089f43`, with pending Hole 3 inputs/candidate and README changes described in current documentation.

No application tests/builds, Docker operations, browser automation, Git write operations or IBP-05 implementation were performed during closeout. No newly demonstrated implementation blocker prevents closure at the accepted scope.
