# Package C — historical visible branding pass (rejected)

**Rejected and reversed by owner direction.** This document preserves the historical pass/evidence, not current presentation or acceptance. The application is restored to its immediately preceding presentation; see [restoration handover](presentation-restoration.md). No replacement branding was introduced.

18 December 2026. **Implemented correction; owner acceptance still pending.** The owner rejected the initial sponsored-title/text/disclosure-only treatment. This follow-up adds visible approved identities inside the existing C event experience, without changing its mechanics or accepting the final commercial visual design.

## Visible treatment by surface

| Surface | What is now visible |
|---|---|
| Hub / tournament introduction | Approved title/presenting logo with the exact canonical role/name below the event headline. Official-only events show their ordered partner logos instead. Existing emblem, sporting title hierarchy, venue and progression controls remain. The application enters play through this existing Hub event context; no separate introduction screen was invented. |
| Playing / broadcast header | Small approved lead symbol, or ordered official-only symbols, beside the event heading. Full horizontal logos/roles/partner names are available in the existing Details panel. No sponsor marks in leaderboard participant rows or course/shot area. |
| Schedule and event entry | Small lead/official-only symbols in existing event cards/buttons; existing title, presenting subtitle, tournament emblems, occurrence-ID entry/skip actions and calendar geometry retained. The existing monthly partner disclosure now contains full horizontal logos and canonical role/name credits. Branding is no longer available only inside that disclosure. |
| Round review | Visible lead and ordered official-partner horizontal logos beneath the round context, alongside the retained tournament emblem/title block. Exact presenting credit is included once with the lead identity. Scores, standings and existing controls keep their sporting priority. |
| Event completion | Visible lead/official logos and role/name credits in the existing tournament identity section. Existing emblem variants, result headline, prize, standings and Finish Event remain. |
| Historical results / career records | Continue using frozen event-time titles/roles and existing text credits; no extra logo strips on every historical row. No persistence/history changes. |

## Files and artwork investigation

`frontend/src/components/app/event-commercial.tsx` now provides `EventSponsorBranding` and `EventSponsorMark`, reusing the existing **unchanged BrandLogo**. Integrations are scoped to `command/hub-dashboard.tsx`, `calendar/season-calendar.tsx`, `play/play-mode.tsx`, `play/round-review.tsx` and `play/event-complete.tsx`. New assertions extend `event-commercial.test.tsx`; related existing event tests remain intact. No shared layout/viewport math, CSS module, schema, backend application source, catalogue, assignment or asset file changed in this follow-up.

The shared BrandLogo itself applies no background. Existing B Sponsorships wrappers explicitly use `bg-foreground text-background`, which produces a light rectangle in this dark theme. The original PaceHarbor/Ashcombe horizontal assets were inspected directly, and the existing full integrity/decoding/dimension/alpha check passed for **all 102 PNGs**. They have genuine transparent pixels and visible artwork; they were not replaced, flattened, recoloured, filtered or regenerated. This establishes source transparency and the explicit wrapper treatment, not a reconstruction of every earlier owner screenshot.

Several approved logos have dark lettering. C therefore uses an **intentional shared light contrast ribbon** (`bg-foreground` / `text-background` tokens) for primary event credits, and small contrast supports for calendar/header symbols. This is a presentation choice visible in the screenshots, not opaque PNG backing or an artwork correction. Original aspect ratios remain 3:1 for horizontal logos and 1:1 for symbols. Lead delivery is eager at the primary boundary; partners retain lazy/async delivery. Role/name captions remain visible and accessible when an image fails; decorative full-size images avoid duplicate screen-reader names. Dense marks retain canonical image names/tooltips and bounded fallback sizing. The owner may judge this treatment during acceptance; broader commercial composition remains deferred.

## Actual rendered evidence

The desktop-control tool failed to initialise, including after reset (`failed to write kernel assets`, OS error 3). The authorised rendering check used **headless Chrome with an independent temporary profile**, not mocked markup or a static mockup. A local Next dev server on port 3005 connected to an isolated local backend on port 8085; users/saves were explicitly confined to ignored `backend/target/visible-sponsors-review/`. Only generated QA career copies were installed there. No Docker or owner-save access occurred. The isolated review backend/frontend and temporary-profile Chrome were stopped after inspection; measurement-file session URLs are ephemeral, while screenshots remain available.

Seed 1301, the existing small standard-catalogue QA configuration, actual application routes and actual GraphQL data were used. A copied QA career advanced through Carolina Gateway, Sandhills and Lowcountry using existing simulation/completion APIs. The renderer loaded original image URLs successfully and measured their visible bounds. At **1440×1000**, lead horizontal logos render at 160×53.33 px, partners at 96×32 px and dense symbols at 28×28 px; no horizontal page overflow was observed. Review was also inspected at **1440×800** and **390×844**, including retained scoring/continuation controls. These are selected automated/browser-render inspections, not exhaustive responsive/accessibility certification or owner acceptance.

Local screenshots and JSON measurements remain in ignored test output:

- [Title-led round review](../../backend/target/visible-sponsors-review/screenshots/title-review.png) — PaceHarbor Performance, Rookspan Golf and retained Carolina emblem.
- [Title-led completion](../../backend/target/visible-sponsors-review/screenshots/title-completion.png) — the same occurrence's branding alongside the actual result.
- [Presenting-led introduction/Hub](../../backend/target/visible-sponsors-review/screenshots/presenting-introduction.png) — Sandhills Classic, Ashcombe logo and exact `Presented by Ashcombe Golf`.
- [Official-only round review](../../backend/target/visible-sponsors-review/screenshots/official-review.png) — Lowcountry Coastal Open, Westmere Hotels then Coralward Resorts; no invented title/presenting sponsor.
- [Schedule/entry](../../backend/target/visible-sponsors-review/screenshots/official-schedule.png) — visible marks, retained emblems and entry/result controls.
- [Narrow review](../../backend/target/visible-sponsors-review/screenshots/title-review-narrow.png) and [shorter desktop review](../../backend/target/visible-sponsors-review/screenshots/title-review-short.png).

The earlier `presenting-review.png` was captured before removing a duplicate presenting sentence; it is not the final screenshot reference. Other linked screenshots match the final affected treatment. Headless checks do not certify every major/championship outcome variant or every approved name/viewport. Exact 40-row data and protected identities retain the prior backend evidence.

## Verification

From `frontend/`:

```powershell
pnpm exec vitest run src/components/app/event-commercial.test.tsx src/components/calendar/season-calendar.test.tsx src/components/command/hub-dashboard.test.tsx src/components/play/round-review.test.tsx src/components/play/event-complete.test.tsx src/components/play/play-event-autosave.test.tsx src/components/career/views/career-records-branding.test.tsx src/lib/play/scene.test.ts src/components/app/tournament-emblem.test.tsx src/components/app/brand-logo.test.tsx --maxWorkers=2
pnpm typecheck
pnpm lint
pnpm build
```

**79/79 tests across ten files passed** (including three new visible-role/order/fallback checks). Codegen/typecheck, repository lint and production build passed. Only the two scoped helper/test files were formatted, without broad source formatting.

From `backend/`, Java 21:

```powershell
mvn -q '-Dtest=CommercialResourcesTest#all102OriginalsDecodeWithCorrectDimensionsAndTransparency' test
```

**1/1 passed**, accounting for all 102 exact original PNG hashes, full decoding, dimensions, alpha channel and both transparent/visible pixels. This is the only backend test rerun for the presentation follow-up; prior C 92-check evidence is retained, not newly executed or added to this one. No full backend suite, economy simulation or long equipment simulation was run. Historical failures/incomplete coverage remain unchanged and separate.

Strict targeted OpenSpec validation and diff/scope inventory checks passed. Package C remains active, with owner task **6.2 unchecked**. Existing C frozen history, V10 admission, personal sponsorship and sporting code were not changed. No attendance, association, advertising, dynamic market or broader commercial redesign was added.

## Owner review

Use the [existing prepared-career installation/restart exercise](browser-acceptance.md), performed by the owner. Review title-led Carolina Gateway, presenting-led Sandhills and official-only Lowcountry on Hub/Schedule; then the prepared round-review career through completion. Inspect the visible logos/roles/partner order beside the retained emblems. All main-app restart/Docker actions remain owner-operated. Screenshots above are available without starting anything.

Initial rejection is recorded; no replacement owner approval is inferred. Final acceptance/closeout and all Git operations remain pending owner direction.
