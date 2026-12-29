# Tournament sponsorship integration — Package C handover

**Current owner-directed restoration:** the visible-branding pass was rejected and reversed selectively to the immediately preceding presentation. Earlier Package C data, sponsored titles, frozen history and V10 work remain. See [restoration evidence and changed-file inventory](presentation-restoration.md). Package C and owner task 6.2 remain open/unaccepted; the visible-logo pass is historical, not approved presentation.

18 December 2026. **Implemented; owner browser acceptance and closeout pending.**

## Baseline and authority

Started on `develop`, HEAD `00d1d075849198cf44eb5bcea7a97d3271d65aad`, with only the 12 untracked approved C OpenSpec files. Confirmed no existing feature branch/conflicts, preserved those files and performed the explicitly authorised `git switch -c feature/tournament-sponsorship-integration`. Ending branch is that feature branch; HEAD is unchanged. Implementation, tests and scoped documentation remain unstaged/uncommitted. No stage/commit/push/merge, Docker, browser automation, owner-save operation or OpenSpec archive occurred.

Governing Product Specification V1.2 and Tournament Commercial Assignments V1.0 remain the Downloads copies pinned in the [approved design](../../openspec/changes/tournament-sponsorship-integration/design.md). Assignment source SHA-256 is `3f0649524f9253d695fd8d5b7a6da3dec5939a86fa4686ef9e8b8e12f967a1e0`; its unchanged document is retained as a test-only transcription oracle. A's catalogue and artwork are unchanged. Latest owner approval authorises V10-only new careers, frozen occurrence identity and this restrained implementation; it does not accept final commercial visuals.

## Implemented architecture and file inventory

| Area | Files and resulting behaviour |
|---|---|
| Approved source | `backend/src/main/resources/commercial/tournament-assignments.json`; app loader `app/commercial/TournamentCommercialResources.java`. One runtime source, schema/revision 1, exact 40 rows, canonical brand references and ordered generic roles. Same-sector partners remain valid. Invalid/missing/duplicate curated rows and altered revision-one content fail before a fresh world is published. |
| Immutable occurrence | `sim/world/TournamentCommercialIdentity.java`, `ScheduledTournament.java`, `PlayerScheduleEntry.java`, `World.java`. Small immutable title/roles/revision/fingerprint captured in each schedule occurrence. Fresh schedule decoration adds no RNG calls. Every schedule copy retains it; archived schedules already persist with results. |
| Persistence | `app/persistence/FilesystemSaveGameStore.java`, `SaveMetadata.java`. Production V10 writes/reads/listing, structural and brand-reference validation of current/archived frozen identities. Existing lock/CAS/checksum/provenance/receipt machinery retained. |
| Application/API | `app/world/WorldService.java`, `app/api/ApiMapper.java`, new `dto/TournamentCommercialDto.java`, seven existing DTO files, `resources/graphql/schema.graphqls`. Additive nullable captured identity on schedule/calendar/current event/review/completion/history and per-appearance/scoring-highlight career records. Sporting fields retain their existing meaning. |
| Client | `frontend/src/lib/graphql/operations.ts`; new `components/app/event-commercial.tsx`; calendar/historical-results, Hub, play-mode/play-shared, review/completion and career-records components. Exact headline, separate canonical presenting credit, ordered text partners behind native disclosures. Existing emblems, scene inputs, sporting hierarchy and routes retained. No additional PNG collection or repeated logo strips. |
| Tests | New resource, persistence, GraphQL and acceptance-fixture backend tests; independent approved MD oracle; new shared-credit test and focused calendar/Hub/review/completion assertions. Version-dependent persistence fixtures updated transparently. `.gitattributes` scopes LF JSON and byte-preserved MD oracle only. |
| Records | This directory, project status, deferred presentation status and the original 12 OpenSpec artifacts; no canonical specs archived/synchronised yet. Full working-tree inventory is recorded in `changed-files.txt`. |

Java source paths above are under `backend/src/main/java/com/progolf/`; Java tests under the corresponding `backend/src/test/java/` packages. GraphQL client output, builds and QA saves are ignored output.

## Save admission and history

Fresh application-created C careers receive the exact assignments from their first schedule. Only envelope V10 is admitted; V9/B and earlier/future files are preserved, listed incompatible and rejected before restore/publication. No B migration. Existing reserved-autosave preflight and locked destination checks prevent implicit replacement; resolving an incompatible reserved slot requires an explicit owner action. No automatic alternate slot or deletion was introduced.

Each occurrence stores only its permanent catalogue reference, source revision/fingerprint, approved headline and role IDs. It does not duplicate the catalogue or images. Loading retains the recorded current/archive metadata and attaches today's valid source only for future schedule generation. A later source revision or removal of an old revision cannot rewrite history. A missing required captured identity is corrupt state, not permission to rebuild history. Unassigned/custom events keep their sporting names. Canonical brand text is used directly, so new credits do not depend on image loading.

Career recurring groups remain sporting/catalogue-based; individual results and highlights join the retained occurrence by season/catalogue/week. Existing free-form news, ledger descriptions, tournament definitions and result sporting names are not rewritten. Source revision 1 is pinned; a future approved revision requires an explicit source/pin update and verification, not an unreviewed live edit.

## Verification and acceptance disposition

See [actual commands/results and C01–C10 traceability](verification-results.md) and [one owner exercise with prepared careers](browser-acceptance.md).

- 92 distinct targeted current-tree backend checks across 25 classes passed after the documented fixture corrections; a separate unchanged max-V9 reader check passed. The full backend suite was not run and is not claimed green.
- 76 focused frontend checks across 10 files passed; codegen/typecheck/lint/production build and strict change validation passed. A's 102 original PNG hashes/projection passed the current integrity check.
- Bounded paired seed 1301 sporting/account/equipment/result preservation and seeds 1301/1302 persistence/history cases passed. No new economy calibration, standard-population full-season timing or long equipment simulation was undertaken.
- Owner acceptance task **6.2 remains unchecked**. Other implementation/handover tasks have automated/source evidence; DOM/source checks do not certify rendered narrow layout, native keyboard behaviour, readability or final visual quality.

No material product blocker or scope deviation remains identified. Ready for the owner's focused review, with any findings addressed before closeout. No D, attendance work, personal/event association, economic tuning, equipment/renderer redevelopment or broad commercial redesign began. Package D's actual-career economics, processing cost, save growth and AI evidence remain deferred, followed by the separate screenshot-led presentation review.
