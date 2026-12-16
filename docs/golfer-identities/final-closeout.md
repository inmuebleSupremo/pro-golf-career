# Golfer identity workstream — final closeout

**16 December 2026: owner-accepted at the agreed verification scope; ready for owner Git commit and merge.** Both final GI-01/GI-02 browser rechecks passed. This is scoped owner acceptance, not full backend-wide regression certification or every career/device state. No application behaviour changed during final closeout.

## 1. Acceptance and documentation

[Canonical project status](../project-status.md), [implementation handover](handover.md) and [GI observation record](e2e-corrections.md) record final acceptance. GI-01/GI-02 are closed by owner confirmation. The naming catalogue, tested flags, competitive profile access, safe dismissal, tournament/history/Calendar/News presentation, creation choices/confirmation, save-reload identity stability and normal continuation are accepted at the agreed scope.

Retain these dispositions without requiring extra exercises: Hall of Fame browser access is deferred until eligibility/no defect observed; same-golfer Rankings/Rivals comparison was impractical/no forced progression; real legacy migration browser acceptance is owner-waived, with automated migration/persistence evidence and all compatibility code retained. Preserve current users, E2E careers and volumes. No further clearing/backup/restore exercise is required.

Existing focused evidence is retained, not repeated: original implementation 28 backend/67 frontend; editorial 15 affected backend; GI corrections 7 backend/23 frontend, plus applicable static/contract/spec checks. The overlapping runs are not summed. Final closeout did not run application tests, builds or browser automation.

## 2. OpenSpec archival

Archived as [2026-12-16-authentic-golfer-identities](../../openspec/changes/archive/2026-12-16-authentic-golfer-identities/acceptance.md); all implementation/owner acceptance tasks are complete. Owner Git operations remain deliberately outside those completed tasks. The active change directory is absent.

Canonical golfer-population/player-entity/save-persistence were updated and golfer-profile was created: **8 requirements added, 4 modified, none removed**. Original required-field validation, ordinary immutability, save error classifications and preparation/geometry/history safeguards were retained. All 31 unrelated requirement blocks in the three existing canonical specs remain unchanged. Current V8 writes/V2–V7 reads and the narrow migration exception are reflected consistently in review-preparation requirements. A proposal-size advisory during archive was non-blocking; this remains one accepted cohesive change.

Checks: pre-archive strict change validation passed; standard `openspec archive authentic-golfer-identities --yes` completed; `openspec validate --specs --strict --no-interactive` passed **81/81**, zero failures. Final diff/new-file/link checks are recorded below.

## 3. Complete working-tree inventory

Branch **feature/golfer-sporting-identities**, unchanged HEAD **a00625b1e7148592239df80ac4babe861ac180a5**. All changes remain unstaged/uncommitted. There are **36 modified tracked**, **328 new/untracked**, **0 deleted**, **0 renamed** and **0 staged** files: **364 intended commit candidates**. The previously untracked active OpenSpec files moved into the archive, so this is not a tracked Git deletion/rename.

| Category | Modified | New | Total |
|---|---:|---:|---:|
| Backend application/API | 14 | 7 | 21 |
| Backend tests/fixtures | 2 | 10 | 12 |
| Content maintenance tools | 0 | 2 | 2 |
| Documentation/review/inventory | 1 | 15 | 16 |
| Flags, licence, provenance and attributes | 0 | 274 | 274 |
| Frontend application/runtime metadata | 13 | 6 | 19 |
| Frontend tests | 3 | 2 | 5 |
| Naming resource, licence and attributes | 0 | 3 | 3 |
| OpenSpec canonical/archive | 3 | 9 | 12 |
| **Total** | **36** | **328** | **364** |

The [complete machine-readable inventory](commit-inventory.json) enumerates every file by status and category. No unintended unrelated Git-visible change was found. All 1726 pre-closeout files outside docs/OpenSpec are byte-for-byte unchanged, including application code, tests, resources, configuration and maintenance tools.

Accounted for: 25 AI options/26 human-readable nationalities; UTF-8 catalogue and hometowns; coherent naming options and exclusions; migration/profile/API/persistence seams; flags and selection/profile integration; all targeted tests; 271 pinned SVGs and public provenance/attributes; all **four MIT notice copies** across deployable resources/documentation; offline actual-generation review and statistics; canonical/archive records.

The two tools are intentional maintainers' utilities, not temporary scripts: `tools/build-golfer-review.py` and `tools/sync-golfer-presentation.py`. Frozen LegacyIdentityGeneration/LegacyPlayerNames are intentional regression fixtures. PopulationAllocationStudyTest is the retained bounded membership-study evidence, not an implemented population reduction.

Generated but **intended for commit**: the frontend nationality manifest, actual generated-population review JSON, content statistics/provenance, offline review HTML and this inventory. These are runtime/review deliverables, distinct from ignored build output. Resource/export/provenance SHA values agree and every pinned SVG hash is accounted for. No resource catalogue or artwork was regenerated during closeout.

## 4. Exclusions and integrity

**No current Git-visible commit candidate needs exclusion.** Keep all existing ignored local/runtime/generated content excluded; do not force-add:

- .env and frontend/.env* (existing private/local configuration; do not force-add)
- backend/users/, backend/saves/, season5-recovery-backup.json (local account/save/recovery data)
- backend/target/ (compiled classes, copied resources, Surefire reports)
- frontend/node_modules/, frontend/.next/, frontend/next-env.d.ts, frontend/tsconfig.tsbuildinfo
- frontend/src/lib/graphql/generated/ (regenerated by existing codegen hooks)
- .impeccable/ (pre-existing local tool metadata)

No temporary implementation scripts, diagnostics, logs, binaries or build outputs were found among the Git-visible candidates. Temporary closeout helpers live outside the repository and are removed after the final audit. No ignored user/save/build directory was cleaned or deleted.

`git diff --check` passes for tracked changes. Authored new-file text was also inspected for trailing whitespace, invalid UTF-8/replacement characters and conflict markers; no issue was found. Upstream licensed resource bytes remain unchanged. All **76** local acceptance/archive/review Markdown file links resolved after archival; the staged diff is empty. The exact final audit is scoped inventory/spec integrity, not another application verification programme.

## 5. Recommended commit

```text
feat(golfers): add authentic identities and interactive profiles
```

Review/stage the 364 intended files in SourceTree, then commit and merge through the owner's normal process. No Git write, staging, commit, push or merge was performed by Codex. The local branch/HEAD remain as stated; no live remote synchronization is claimed.

## 6. Docker and next development task

Read-only final Docker inspection lists no main pro-golf-career containers. The original **pro-golf-career_backend-data** volume remains present. Final closeout performed no Docker lifecycle/data operation. The previous correction safe stop and later observed container absence are historical observations; Codex issued no removal command. Users/careers/volumes and unrelated projects were not touched.

**Next development task after merge:** reduce the **new-career** population to **480 AI golfers**, retaining approximately **102 Pro Tour members** through a **persistent per-world allocation policy**, applied consistently at bootstrap and seasonal review. Preserve existing saved-career populations and allocation policies. Scope and focused sporting verification belong to that separate task; current 640-AI/16% defaults are unchanged in this accepted workstream. No next-task implementation begins during closeout.
