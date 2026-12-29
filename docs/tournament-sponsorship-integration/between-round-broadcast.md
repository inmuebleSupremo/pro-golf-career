# Between-round broadcast — approved identity integration

21 December 2026. **Implemented at the approved review-only scope; Package C and owner acceptance remain open.**

**Current composition:** the centred refinement below supersedes the earlier arrangement. All screenshots and rendered measurements in the original evidence sections show the preceding implementation, not the current refinement.

## Changes and boundaries

Only three application/test files changed:

- `frontend/src/components/play/round-review.tsx`: replaces this screen's Commercial partners disclosure with a private ReviewIdentity composition using the existing unchanged BrandLogo/TournamentEmblem components. Primary title artwork is immediately above an equally sized emblem. Presenting artwork is smaller and retains its exact Presented by credit. Ordered horizontal official logos sit beneath the identity. There are no repeated company-name captions beneath wordmarks.
- `frontend/src/components/play/round-review.module.css`: appends identity-only positioning, sizing, contrast and narrow-portrait flow. All original CSS remains an identical prefix; no headline, scores, cards, board, header/footer or viewport calculations were changed. The original intrinsic identity footprint is retained at the requested desktop sizes.
- `frontend/src/components/play/round-review.test.tsx`: adds five role/format/order/fallback/long-title and unassigned-event checks, retaining existing save/begin/leave/reconciliation tests.

Other application consumers and shared components are byte-unchanged from this assignment's starting hashes: event completion, Hub, Calendar, in-play, event-commercial helpers, BrandLogo, backend implementation/tests/schema, assignment data and persistence. No artwork, dependencies or configuration changed. Project status, this handover, the relevant active OpenSpec delta/tasks and cumulative inventory record this narrowly approved follow-up; they do not activate wider commercial presentation work.

## Visual treatment

Title sponsors use the approved **primary** PNG containing symbol and wordmark. At 1366×625, the title logo and emblem each occupy approximately 86×86 px; at the larger desktop sizes both are approximately 103×103 px. The presenting logo uses the approved horizontal format above the retained emblem with less visual area. Partners use equal horizontal slots: approximately 92–96×31–32 px at the short desktop (three partners share available width), 96×32 px at 1440×800 and 112×37 px at 1920×1080.

All images retain their original colours, aspect ratios and PNG artwork, with transparent backgrounds. There are **no white cards, ribbons or sponsorship panels**. Actual renders showed dark wordmarks losing contrast against the photograph. A fine, image-local two-pass one-pixel backing halo is used only for the individually inspected dark identities FB01, GE01, GE03, FB02, TH03, TH04, SA03, LG03 and SA01. It follows the image pixels rather than drawing a container; other tested artwork remains untreated. No invert, recolour, opacity change or regenerated artwork is used.

Accessible canonical names come from BrandLogo; the presenting logo is decorative because its retained credit supplies that name. Failed images fall back to canonical text, with bounded partner fallback lines and the full accessible name retained. Role labels do not invent sponsorship roles. At narrow portrait widths only the identity stack reflows, keeping the lead/emblem and partner wordmarks within their column and above sporting controls. This is not a mobile or wider screen redesign.

## Actual baseline and comparative rendering

The current review source/CSS and existing work were frozen before implementation under ignored `backend/target/between-round-branding/`. Actual rendered baseline screenshots were inspected and recorded before editing the production component. A temporary development-only harness rendered the **real production RoundReviewScreen**, under the same command-centre theme/providers, using an actual copied V10 QA review DTO and exact identities from the approved assignment resource. A frozen copy of the pre-change component/CSS supported repeated full-size comparisons without resetting working files.

The initial harness lacked the production theme wrapper and an authenticated static-asset session. Those harness issues were corrected before relying on baseline evidence; the recorded baseline uses the dark cinematic theme and successfully loaded assets. Browser viewport screenshots at the largest size were re-exported as full-page captures to include the full frame. All 30 final JPEGs have the exact requested dimensions. The temporary capture wrapper hides Next's developer-toolbar portal so its development-only badge does not cover the narrow Begin button; game UI and exported screenshot pixels were not edited.

No career simulation was run: an existing generated QA career was copied into isolated ignored storage, loaded and read once for its review DTO. Sporting results are reused across the controlled visual identities. These are rendering fixtures, not naturally achieved results, economic evidence or history mutation. The fixture route and frozen comparison source were removed from application source after verification; reproducibility material remains only in ignored target output.

| Approved identity | Coverage |
|---|---|
| Carolina Gateway / PaceHarbor Performance / Rookspan Golf | Required title-led primary artwork and emblem pairing |
| Sandhills Classic / Ashcombe Golf / Clearpine Spring | Presenting-led identity, exact credit and smaller lead treatment |
| Lowcountry Coastal Open / Westmere Hotels / Coralward Resorts | Official-only roles and order |
| Fife Coast Championship / Ashcombe Golf / Fjällsund Active / Toseki | Maximum approved official-partner count: three |
| Grafton & Weller Lone Star Invitational | Longest approved display title, 39 characters; exact Rivetmarch/Breakstride partner order |

Each identity was compared at **1366×625, 1440×800 and 1920×1080**: 15 before/after pairs. Measured rectangles for header, headline/context block, score area, round cards, leaderboard and footer were **identical before/after in all 15 cases**. There were no logo intersections with these protected areas, clipped controls or failed image loads. Actual screenshots were inspected for logo recognition and local placement, including the short desktop and maximum partner count.

Basic 390×844 checks covered Carolina, Sandhills and the three-partner Fife case. The first portrait prototype crossed the header/title; its identity-only flow was corrected and all three rechecked without those collisions or clipped controls. Partner logos wrap within the portrait identity rather than compressing into unreadable tiny marks. Desktop geometry remained unchanged.

### Before/after evidence

[Open all 15 actual comparison pairs](C:/Users/jmall/.codex/visualizations/2026/12/17/01a283e3-42a2-79d0-8097-d7b78b500d99/between-round-broadcast/index.html).

Carolina Gateway at the short desktop size:

![Before — 1366×625](C:/Users/jmall/.codex/visualizations/2026/12/17/01a283e3-42a2-79d0-8097-d7b78b500d99/between-round-broadcast/baseline-full-carolina-gateway-1366x625.jpg)

![Implemented — 1366×625](C:/Users/jmall/.codex/visualizations/2026/12/17/01a283e3-42a2-79d0-8097-d7b78b500d99/between-round-broadcast/implemented-full-carolina-gateway-1366x625.jpg)

The same artifact folder contains final baseline/implemented measurements and comparisons as JSON, plus the narrow screenshots. These local generated artifacts are not application assets or committed catalogue additions.

## Verification

From `frontend/`:

```powershell
pnpm exec vitest run src/components/play/round-review.test.tsx src/components/play/event-complete.test.tsx src/components/play/play-event-autosave.test.tsx src/components/app/brand-logo.test.tsx src/components/app/event-commercial.test.tsx src/components/app/tournament-emblem.test.tsx src/components/command/hub-dashboard.test.tsx src/components/calendar/season-calendar.test.tsx --maxWorkers=2
pnpm typecheck
pnpm lint
pnpm build
```

**69/69 checks across eight focused files passed** (including five new review checks); codegen/type checking, lint and production build passed. The narrower selector set is distinct from the earlier 76-test restoration run; counts are not added. The production route inventory contains no temporary review fixture.

Strict targeted OpenSpec validation and diff/preservation checks passed. No backend tests, backend simulations or asset-integrity investigations were repeated. Existing backend baseline failures and the incomplete equipment simulation remain historical and are not represented as a fresh green backend suite.

## Handover and limits

Ready for the owner's review at the tested scope, with no remaining clipping, overlap, unreadable tested logos or protected desktop displacement identified. This does **not** mark owner acceptance or certify every device/event/outcome combination. The visual fixtures do not submit live career decisions; existing command tests cover the unchanged save/begin/leave paths. Individual contrast treatment and overall identity composition remain subject to the owner's visual judgement.

Branch/HEAD remain `feature/tournament-sponsorship-integration` / `00d1d075849198cf44eb5bcea7a97d3271d65aad`. All earlier uncommitted C work is preserved. No staging, commits, pushes, merges, archival, Docker or owner-save operations. Isolated verification services are stopped after use. Owner acceptance task 6.2 remains unchecked.

## Current refinement — centred composition, owner visual acceptance pending

The latest owner direction replaces the preceding vertical/offset logo arrangement with a normal-flow identity stack: emblem and title sponsor primary logo side by side, equally sized and centred; sponsored name and tour/location centred below; assigned horizontal official partners centred beneath the metadata. Presenting-led events retain their exact credit and a less prominent horizontal mark beside the emblem. Absent sponsor roles create no placeholder row. The Title sponsor label is removed. Original transparent assets, canonical accessible names, partner order, error fallbacks and existing image-local contrast treatment remain unchanged.

Only the review component, scoped stylesheet and its existing tests changed in application source. R1–R4 minimum heights are modestly reduced (ordinary desktop 6rem to 5rem; tall 6.25–8.25rem to 5.25–6.75rem), together with their internal spacing and adjacent/footer spacing. The tall identity grid now reserves its actual minimum content height instead of a fixed 10rem minimum. Main score font sizes and all leaderboard rules/markup remain unchanged. The header, action handlers, buttons, dialogs, sporting calculations and every other page remain unchanged. These are source preservation statements, not measured current geometry.

Lightweight checks: 21/21 review and BrandLogo tests passed; targeted ESLint passed; TypeScript passed; strict active OpenSpec and whitespace validation passed. Existing review tests retain command, lost-response reconciliation, save retry and safe-exit coverage. Assertions reflect the approved composition/size changes; no sporting or financial assertions were weakened. No production build, backend simulations, asset investigations or previously completed broad checks were repeated.

No browser was launched, no viewport tests were conducted and no screenshots were captured for this refinement, as instructed. The prior 15 screenshot pairs and 69-test result remain historical evidence only. The owner will inspect the centred title-led, presenting-led and official-only arrangements, long names/partner counts, short-desktop fit and all existing controls through the normal between-round screen. Current clipping/overlap/legibility and manual E2E are not claimed verified. Package C and owner task 6.2 remain open; no commit, merge, archival, Docker or owner-save operations.

## Follow-up — centred composition accepted; sporting displacement rejected

The owner accepts the centred sponsor composition but rejects its displacement of the surrounding broadcast. At approximately 1366×625 the owner supplied reference ranges of leaderboard y220–511, round cards y403–499 and footer separator near y558, with unobstructed actions. These are comparison references, not hardcoded CSS positions or fresh measured results.

Cause: the identity's enlarged intrinsic height became the masthead's auto/min-content row size. The sporting row moved down while its zero minimum allowed children to overflow into the footer. The review-only correction shares the existing desktop top breathing space with the identity: the identity spans that space and the headline row, with size containment preventing it from growing the row. Its flexible logo row uses the space remaining after compact metadata/partner credits. The headline, main scores and leaderboard retain their preceding layout inputs; the earlier sporting gaps/footer padding are restored and reduced round-card heights retained. Sporting rows now have a content-sized minimum and the footer occupies the following auto-sized row. Normal main-area scrolling is available if content cannot fit; no negative margins, positional offsets, concealed sporting content or layered controls are introduced.

Only `round-review.module.css`, its existing source-preservation assertions in `round-review.test.tsx`, and this handover changed. The accepted centred component/role ordering, other pages, gameplay, data, assets, history and persistence are unchanged. Focused round-review verification passed 17/17; source/hash and whitespace checks passed. No browser, viewport measurements, screenshots, build or repeated broad verification was undertaken. Actual restored coordinates, logo legibility and unobstructed controls remain for owner visual E2E; Package C is not marked accepted or archived.

## Isolated logo-size restoration — layout retained

The owner partially accepted the corrected sporting/footer layout and centred identity, but rejected the logo reduction. The saved source immediately before that reduction confirms 5rem square emblem/title boxes at 621–759px desktop heights (80×80 CSS px at a 16px root), and 6rem horizontal partner boxes (96×32), with original 6.25rem squares/7rem partners on the applicable larger desktop bands. Visible artwork occupies less than these boxes because the approved transparent PNGs include clear space; the owner's approximate visual dimensions are not forced image ratios.

Only the final desktop identity override was changed: the primary row no longer flexes into leftover height, its percentage-height clamp is removed, and the 5rem partner reductions are removed. Original responsive logo boxes and ordered multi-partner flex sizing apply again, in normal flow within the size-contained identity. This uses the available space below its former shrunken content without increasing the parent grid contribution. Grid tracks, containment, sporting geometry inputs, cards, footer, controls, typography, artwork and shared logo defaults are unchanged. No offsets, new clipping, hiding or overlap treatment was added.

17/17 existing round-review checks and whitespace/source-preservation checks passed. The application diff is limited to this identity-only stylesheet block; tests/components/backend/data are unchanged. No browser, viewport measurements, screenshots, build or broader verification was run. Actual logo prominence, fit across partner counts and absence of visual collisions remain for owner browser E2E; no current rendered geometry is claimed. No staging, commit, merge or archive.
