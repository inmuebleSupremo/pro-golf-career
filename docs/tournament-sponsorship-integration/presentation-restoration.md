# Package C — pre-pass tournament presentation restored

18 December 2026. **Restoration complete; Package C remains open and unaccepted.** The owner rejected the visible-branding pass as a regression. No alternative sponsor treatment was introduced.

## What was restored

Seven application/test files were involved, rather than the four mentioned in the request:

| File under `frontend/src/components/` | Selective restoration |
|---|---|
| `app/event-commercial.tsx` | Removed only EventSponsorBranding, EventSponsorMark and their BrandLogo import; retained earlier C display-name, presenting-credit and text/disclosure helpers. |
| `app/event-commercial.test.tsx` | Removed the three tests/imports exclusive to the rejected visual treatment; retained the five original C helper tests. |
| `calendar/season-calendar.tsx` | Removed four compact-mark insertions and restored the existing monthly text-credit disclosure. Kept sponsored titles, presenting subtitle, permanent emblems and occurrence-ID entry/skip controls. |
| `command/hub-dashboard.tsx` | Removed the sponsor card/ribbon and restored the prior presenting-text helper. Kept sponsored headline, emblem and sporting-name pending matching. |
| `play/play-mode.tsx` | Removed compact playing-header marks and restored the existing Details text/disclosure. Kept earlier C commercial headline/accessibility/exit labels and sporting scene inputs. |
| `play/round-review.tsx` | Removed the ribbon beneath round context; restored the original text-credit disclosure beside the event title/emblem. Kept sponsored header/title, review identity and existing controls. |
| `play/event-complete.tsx` | Removed the identity ribbon and restored prior text credits/disclosure. Kept sponsored title, permanent emblem, result/prize/standings and Finish Event. |

No CSS module, shared viewport calculation, control logic, backend source/schema, commercial catalogue/assignment, artwork or save policy was changed. No whole-file Git reset/checkout, discarded uncommitted work, branch operation or deletion occurred.

## How the pre-pass state was established

Reviewed the actual cumulative Git diff, visible-branding handover and the recorded exact source edits from the preceding pass. The base HEAD predates C, so resetting to HEAD would incorrectly remove earlier C work and was not used. Backups and starting SHA-256 fingerprints were recorded in ignored `backend/target/presentation-restoration/starting-state.json` before editing.

The recorded pre-pass Git diff contained these normalised new-content fingerprints, all matched after reversal using read-only `git hash-object --path=...` (without `-w`):

| Restored file | Matching pre-pass content fingerprint |
|---|---|
| Calendar | `c9a70bf23f9f1e4fcba92cd39c5a78ef5b64d31a` |
| Hub | `a04f79011df4c65d16c1ece2dfb7f521249ee650` |
| Round review | `e6a73640c19f6d23922344ac4fe6ef8a95424891` |

For the helper/tests, playing view and completion, the recorded additions/replacements were reversed specifically and remaining C hunks were reviewed. Those four files did not have independently recorded pre-pass blob fingerprints; no stronger byte-for-byte historical claim is made for them. The original helper/test content and earlier title/credit additions remain. Searches confirm no EventSponsorBranding/EventSponsorMark implementation or use remains in frontend source.

All protected backend/data/assets/CSS/BrandLogo and other existing test files fingerprinted at restoration start remained byte-identical. That includes all earlier modified/untracked C backend implementation/tests, assignment JSON, source oracle, schema, canonical catalogue/manifest, all 102 original PNGs, both tournament CSS modules and unaffected existing frontend tests. The original 12 OpenSpec artifacts are retained; only their rejected-visual requirements/current disposition were corrected, with historical evidence retained.

## Desktop verification

Used the actual application in headless Chrome with a separate temporary profile, Next on port 3005 and an isolated backend on 8085. Only generated V10 QA copies were loaded into ignored `backend/target/presentation-restoration/runtime/`; owner saves and Docker were not used. Seed 1301 and the existing small standard-catalogue QA career supplied real review/completion data. No visual fixture replaced the production screens.

Inspected screenshots and measured visible control bounds at **1440×1000** and **1440×800**, plus the restored Commercial partners disclosure open at 1440×800 on both screens. Every checked state had:

- Zero rejected cards/ribbons/compact sponsor marks or commercial-logo images in the event screen.
- No horizontal page overflow, intersecting visible control rectangles or controls outside the viewport.
- Review headline above the score area, and completion event identity above its result section, without overlap.
- Retained tournament emblem, sponsored title, scoring/result content and continuation controls.

At 1440×800 the review footer controls end at y=768 and Finish Event ends at y=789.61; both fit the viewport. The first open-disclosure inspection accidentally targeted Audio settings; its selector was corrected to Commercial partners and the final review capture/measurements were replaced. No audio preference was changed and that preliminary state is not counted as commercial-disclosure evidence.

Local generated screenshots (ignored output):

- [Restored round review, 1440×1000](../../backend/target/presentation-restoration/screenshots/restored-review-1440x1000.png)
- [Restored completion, 1440×1000](../../backend/target/presentation-restoration/screenshots/restored-completion-1440x1000.png)
- [Round review, 1440×800](../../backend/target/presentation-restoration/screenshots/restored-review-1440x800.png)
- [Completion, 1440×800](../../backend/target/presentation-restoration/screenshots/restored-completion-1440x800.png)
- [Open review disclosure](../../backend/target/presentation-restoration/screenshots/restored-review-open-1440x800.png) / [open completion disclosure](../../backend/target/presentation-restoration/screenshots/restored-completion-open-1440x800.png)

**Limits:** there is no independently archived pre-pass browser screenshot for pixel comparison. Restoration is supported by the recorded source/fingerprint comparison, unchanged CSS/control implementation and actual current desktop inspection. No remaining difference from the intended pre-pass source was identified; exact historical pixels, every event/outcome variant, mobile presentation and comprehensive accessibility are not certified. Earlier C sponsored titles/text disclosures remain intentionally. This is not owner acceptance of C or its final presentation.

## Automated checks

The original focused selector set passed **76/76 tests across ten files**: event-commercial, season-calendar, hub-dashboard, round-review, event-complete, play-event-autosave, career-records-branding, scene, tournament-emblem and brand-logo, using `pnpm exec vitest run <those files> --maxWorkers=2` (7.84 seconds). The rejected pass's three exclusive tests were removed with the feature; no retained assertion was weakened.

`pnpm typecheck` (including codegen), `pnpm lint`, `pnpm build`, `git diff --check` and `openspec validate tournament-sponsorship-integration --strict --no-interactive` passed. No backend tests, long simulations or broad economy programme were rerun: protected backend/data code is unchanged, and the isolated V10 review load/simulation exercised real continuation. Existing backend baseline failures and the incomplete equipment simulation remain historical/distinct; the full backend suite is not claimed green.

## Disposition and operations

The previous visible-branding document is marked rejected/historical. Project status, handover/verification/browser notes and active OpenSpec records now identify this restoration; the visible-only delta additions were withdrawn to the prior restrained-presentation scope. Task 6.2 remains unchecked. No archive or alternative design.

Started and ended on `feature/tournament-sponsorship-integration`, unchanged HEAD `00d1d075849198cf44eb5bcea7a97d3271d65aad`. Initial tree: 37 modified / 28 untracked files. Final tree: 37 modified / 29 untracked files, including this new report; nothing staged/deleted. The preceding C work remains uncommitted. No stage/commit/push/merge, Docker or owner-save change occurred. Isolated review processes are shut down after inspection; screenshots/QA evidence remain in ignored output.

The exact files changed by this restoration are listed below; the cumulative Package C tree remains in `changed-files.txt`. Ignored build/review output is excluded.

## Exact restoration file inventory

- `docs/project-status.md`
- `docs/tournament-sponsorship-integration/browser-acceptance.md`
- `docs/tournament-sponsorship-integration/changed-files.txt`
- `docs/tournament-sponsorship-integration/handover.md`
- `docs/tournament-sponsorship-integration/presentation-restoration.md`
- `docs/tournament-sponsorship-integration/verification-results.md`
- `docs/tournament-sponsorship-integration/visible-branding.md`
- `frontend/src/components/app/event-commercial.test.tsx`
- `frontend/src/components/app/event-commercial.tsx`
- `frontend/src/components/calendar/season-calendar.tsx`
- `frontend/src/components/command/hub-dashboard.tsx`
- `frontend/src/components/play/event-complete.tsx`
- `frontend/src/components/play/play-mode.tsx`
- `frontend/src/components/play/round-review.tsx`
- `openspec/changes/tournament-sponsorship-integration/design.md`
- `openspec/changes/tournament-sponsorship-integration/proposal.md`
- `openspec/changes/tournament-sponsorship-integration/specs/web-tournament-commercial/spec.md`
- `openspec/changes/tournament-sponsorship-integration/tasks.md`
- `openspec/changes/tournament-sponsorship-integration/verification.md`
