# IBP-04 Gate B — owner acceptance and closeout

**15 December 2026: owner-accepted at the agreed technical feasibility scope.**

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

No separate owner confirmation is claimed for Read green inspection, all hazard/recovery or prepared scenarios, image-failure/off-art fallback, default-off browser reconfiguration, reset/abandonment checks, or the full desktop/mobile/tablet viewport matrix. Numerical tests and simulated DOM tests are not visual certification of these scenarios.

## Important outstanding limitation

The **280 × 260 Short Game** and **110 × 100 Putting** technical crops are graphically inadequate for final content. The owner reports difficulty identifying the cup and playing accurately. This is both a **graphical quality requirement** and a **gameplay readability/usability requirement**. Successful completion does not close it.

The original premium IBP-02 SG-01 `golden_links_golf_green.png` (1402 × 1122) and PT-01 `champions_bay_putting_view.png` (683 × 800) remain the approved artistic benchmarks, preserved in the Visual Lab. Their independent-view alignment discrepancies remain unresolved for production; closeout neither replaces assets nor accepts those discrepancies as tolerances. The integrated fixture retains its correctly registered technical crops.

Accepted fixture-specific authoring uncertainty, generous dimensions, fixed baked sporting markers and the lack of an authored whole-hole heightfield remain temporary proof limitations. This is one accepted technical fixture, not a fully validated premium course library.

## Isolation review

Read-only review confirms the backend service/controller require both `image-course-proof` profile and `progolf.dev.image-course-enabled=true`; the property defaults false. The frontend page and BFF require explicit runtime `PROGOLF_IMAGE_COURSE_PROOF=true`. The additional Compose file opts in; the base file is unchanged.

The proof service owns transient, authenticated, user-scoped sessions, with no `WorldService`, career or save-store dependency. It uses one authored slot plus seventeen generated support slots, bypasses support play and stops after Hole 7. Ordinary generated-course branches, Generator 10, scoring/shot/putting mechanics, normal pin policy and persistence contracts are retained. The owner may keep the explicit proof configuration running; disabled-by-default describes normal configuration, not the current runtime state. No Docker inspection or intervention was performed during closeout.

## Next milestone and version control

**IBP-05 — Premium artwork and repeatable course production pipeline** is recorded but not started. Its objectives are geometry-controlled high-resolution artwork, consistent three-view sporting boundaries, premium close-view quality, readable cup/ball/aim presentation, future marker-free artwork and efficient repeatable authoring/validation. Enlarged low-resolution Full Hole crops must not be the exclusive quality strategy.

The owner retains all commit/merge decisions. Recommended commit for the complete implementation plus closeout:

`feat(play): add isolated image-based course gameplay proof`

The change is ready for owner commit and merge review at the accepted development-only technical scope. Premium-content approval and unconfirmed browser scenarios are not implied.

## Closeout verification

Closeout checks passed on 15 December 2026:

- `openspec validate add-image-based-course-proof --strict --no-interactive` passed before archive.
- `openspec archive add-image-based-course-proof --yes` reported all tasks complete, created the canonical proof specification with three requirements and archived the change as `2026-12-15-add-image-based-course-proof`.
- `openspec validate image-based-course-proof --type spec --strict --no-interactive` passed after archive.
- `openspec validate --specs --strict --no-interactive`: **80 passed, zero failed**.
- `git diff --check` passed.
- Read-only preservation comparison against the start-of-closeout hashes confirmed all **1,422 Git-visible files outside `docs/` and `openspec/` unchanged**, including existing application code, tests, configuration and imported assets. Eight relevant local documentation links resolved; the active change directory is absent and the archived task record is complete.
- Production remains `feature/image-based-course-proof` at `524aaac`, with implementation and closeout changes uncommitted. `develop` remains `524aaac`. Visual Lab remains clean on `main` at `3511e8a`, tag `image-based-course-gate-a-2026-12-14`.

No application tests/builds, Docker operations, browser automation, Git write operations or IBP-05 implementation were performed during closeout. No newly demonstrated implementation blocker prevents closure at the accepted scope.
