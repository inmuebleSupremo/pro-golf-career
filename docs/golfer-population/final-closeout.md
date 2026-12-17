# Golfer population optimisation - final closeout

**17 December 2026: owner-accepted at the agreed verification scope; ready for owner SourceTree commit/merge.** All manually accessible owner E2E checks passed, with no evident functional or presentation issues. This closes the workstream, not a claim of full release certification or production adoption.

## Acceptance and accepted implementation

Accepted: new-career creation; tournament participation/completion; continued naming, flags and golfer profiles; save/reload/career continuation. The owner accepts automated exact population-count and seasonal membership-stability evidence, and existing-career compatibility at the tested automated scope. Exact counts are not exposed through the UI; no extra UI, diagnostic screen, manual counting or save inspection is required. The previous real legacy identity-migration browser waiver remains in force.

Standard new careers use **480 active AI** and a persisted **102 TOTAL Pro-card target including a human when on Pro**. Initial AI allocation is 102 Pro / 378 Development; a created human adds one Development member (481 total, 102/379). Missing/null saved policy preserves the historical rounded 16% rule and existing custom semantics. Existing careers are not resized or rebalanced. Sporting mechanics, identity generation, historical records and retirement/replacement semantics remain accepted and unchanged.

The modest initial Pro attribute reduction is accepted **without sporting recalibration**. Older-V8-reader limitations remain acknowledged: those binaries cannot preserve fixed-card semantics on continuation/resave. Actual full-season participation and performance improvements remain unmeasured. No further development or repeated verification is required unless a genuine closeout defect is found.

[Accepted handover and exact prior test commands](handover.md), [archived acceptance](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/acceptance.md), [canonical project status](../project-status.md).

## OpenSpec and verification

- Strict pre-archive validation passed: `openspec validate optimise-golfer-population --strict`.
- Standard archive completed: `openspec archive optimise-golfer-population --yes`, creating `2026-12-17-optimise-golfer-population` and removing the active change path. All implementation/acceptance tasks are complete; Git/adoption is explicitly outside change completion.
- Canonical specifications synchronized: golfer-population, tour-membership and save-persistence. Archive applied **3 added requirements, 1 modified, none removed**.
- Strict canonical validation passed: `openspec validate --specs --strict --no-interactive` -> **81 passed, 0 failed**.
- `git -c core.safecrlf=false diff --check` and the corresponding `diff --cached --check` passed; staged diff is empty. New-file whitespace, conflict-marker, encoding and local-link checks also pass.
- Retain the implementation's **72 passing focused Java 21 tests**; no application tests, browser exercises, full seasons, builds or benchmarks were repeated at closeout.

The only unintended changes found were character-encoding damage in handover prose and five TourSystem comment lines. Those were corrected. Integrity checks across **1,730 Git-visible non-doc/spec files** confirm 1,729 byte-identical files; TourSystem's non-comment content hash is identical before/after correction. No executable behaviour, test logic, frontend, naming resource or asset changed during closeout. No temporary implementation artifact needs inclusion. Ignored build/data files were inventoried by name only, not opened or modified.

## Complete commit-candidate inventory

**10 modified tracked + 15 new = 25 intended files.** Zero tracked deletions/renames or staged files. The active untracked change folder was moved to its intended archive; this is not a tracked deletion or Git move operation. Every modified/new file and the absence of deletions were reviewed.

| Status | File | Purpose |
| --- | --- | --- |
| Modified | [backend/src/main/java/com/progolf/sim/tour/TourSystem.java](../../backend/src/main/java/com/progolf/sim/tour/TourSystem.java) | Authoritative fixed/legacy tour target, configuration-aware restoration; five comment encoding corrections at closeout. |
| Modified | [backend/src/main/java/com/progolf/sim/world/World.java](../../backend/src/main/java/com/progolf/sim/world/World.java) | Pass world policy at creation/restoration and use shared bootstrap target. |
| Modified | [backend/src/main/java/com/progolf/sim/world/WorldConfig.java](../../backend/src/main/java/com/progolf/sim/world/WorldConfig.java) | Persist nullable fixed-card policy; preserve existing custom constructor semantics. |
| Modified | [backend/src/main/java/com/progolf/sim/world/WorldConstants.java](../../backend/src/main/java/com/progolf/sim/world/WorldConstants.java) | 480 AI default and 102 total Pro-card default. |
| Modified | [backend/src/test/java/com/progolf/app/identity/PopulationAllocationStudyTest.java](../../backend/src/test/java/com/progolf/app/identity/PopulationAllocationStudyTest.java) | Retain historical allocation fixture; remove obsolete production-default assertion/import. |
| New | [backend/src/test/java/com/progolf/app/persistence/PopulationPolicyPersistenceTest.java](../../backend/src/test/java/com/progolf/app/persistence/PopulationPolicyPersistenceTest.java) | Isolated V8 fixed-policy roundtrip and policy-absent V2-V8/custom compatibility. |
| New | [backend/src/test/java/com/progolf/sim/tour/ProCardPolicyTest.java](../../backend/src/test/java/com/progolf/sim/tour/ProCardPolicyTest.java) | Human accounting, repeated reviews, sporting priorities, move limits and retirement shortage recovery. |
| New | [backend/src/test/java/com/progolf/sim/world/PopulationSportingCensusTest.java](../../backend/src/test/java/com/progolf/sim/world/PopulationSportingCensusTest.java) | Deterministic actual-field frozen census, protected sporting ledger and human entry. |
| New | [backend/src/test/java/com/progolf/sim/world/WorldPopulationPolicyTest.java](../../backend/src/test/java/com/progolf/sim/world/WorldPopulationPolicyTest.java) | Generation/custom policy, retirement/replacement coordinates and bounded transition/reload. |
| Modified | [backend/src/test/java/com/progolf/sim/world/WorldScaleTest.java](../../backend/src/test/java/com/progolf/sim/world/WorldScaleTest.java) | Update standard population expectation/comment to 480; expensive methods not rerun. |
| New | [docs/golfer-population/census-output.txt](../../docs/golfer-population/census-output.txt) | Intended retained measured evidence, not temporary console output. |
| New | [docs/golfer-population/final-closeout.md](../../docs/golfer-population/final-closeout.md) | Final acceptance, integrity results, complete inventory and commit exclusions. |
| New | [docs/golfer-population/handover.md](../../docs/golfer-population/handover.md) | Accepted implementation, measured comparison, exact prior test commands and acceptance disposition. |
| Modified | [docs/project-status.md](../../docs/project-status.md) | Canonical owner acceptance, accepted policy, limitations and owner Git responsibility. |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/acceptance.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/acceptance.md) | Accepted archive: acceptance.md. |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/design.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/design.md) | Accepted archive: design.md. |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/implementation.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/implementation.md) | Accepted archive: implementation.md. |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/proposal.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/proposal.md) | Accepted archive: proposal.md. |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/specs/golfer-population/spec.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/specs/golfer-population/spec.md) | Accepted archive: spec.md (golfer-population). |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/specs/save-persistence/spec.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/specs/save-persistence/spec.md) | Accepted archive: spec.md (save-persistence). |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/specs/tour-membership/spec.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/specs/tour-membership/spec.md) | Accepted archive: spec.md (tour-membership). |
| New | [openspec/changes/archive/2026-12-17-optimise-golfer-population/tasks.md](../../openspec/changes/archive/2026-12-17-optimise-golfer-population/tasks.md) | Accepted archive: tasks.md. |
| Modified | [openspec/specs/golfer-population/spec.md](../../openspec/specs/golfer-population/spec.md) | Canonical 480-AI requirement and cosmetic-independent configuration policy. |
| Modified | [openspec/specs/save-persistence/spec.md](../../openspec/specs/save-persistence/spec.md) | Canonical additive V8 policy persistence and legacy protection. |
| Modified | [openspec/specs/tour-membership/spec.md](../../openspec/specs/tour-membership/spec.md) | Canonical persistent 102-total-card and legacy/null accounting. |

## Commit exclusions

Include all 25 inventoried files, including the raw census evidence and archived specifications. No Git-visible file requires exclusion. Preserve and exclude existing ignored local artifacts/data:

- Root `.env`, frontend environment files (including currently ignored `frontend/.env.example`) and `.impeccable/` local tooling.
- `backend/saves/`, `backend/users/` and `season5-recovery-backup.json` (owner data/recovery artifact).
- `backend/target/`, `frontend/.next/`, `frontend/node_modules/`, generated GraphQL output, `frontend/next-env.d.ts` and `frontend/tsconfig.tsbuildinfo`.

No forced addition, deletion, cleanup or unnecessary backup exercise is required. No owner-save or account contents were read or changed.

Recommended commit message:

```text
feat(population): reduce new careers to 480 AI with stable Pro membership
```

## Repository and Docker status

Repository `C:\workspace\pro-golf-career`; branch `feature/golfer-population-optimisation`; unchanged HEAD `2c88f69de8781af32be70cf385d56aa03f4640aa`. The accepted implementation and closeout remain unstaged/uncommitted. No Git writes, staging, commits, pushes or merges occurred; SourceTree/Git operations and production adoption remain owner-controlled.

Read-only Docker inventory lists no main `pro-golf-career` containers, only the older `pgc-v2-production-review` project with both containers exited. The original `pro-golf-career_backend-data` volume is present. The main application remains stopped. No Docker lifecycle/destructive/volume operation or application startup occurred during closeout; unrelated projects were untouched.

No closeout blocker or outstanding product-acceptance decision remains. Older-reader, standard full-season and performance measurement limits remain as documented. Existing unrelated backend-wide baseline limitations are not resolved or recertified by this workstream. Work stops for owner version control and adoption.
