# Design — Package C

## 1. Authority, baseline and sources
Preparation baseline, 18 December 2026. Branch `develop`, HEAD `00d1d075849198cf44eb5bcea7a97d3271d65aad`, clean before authoring. Local history confirms B implementation `751aebe`, refinement/closeout `0803d9e` and merge `00d1d07`. Subsequently the owner explicitly approved implementation and branch creation/switching; `feature/tournament-sponsorship-integration` was created at this unchanged HEAD. No other Git writes are authorised. `docs/project-status.md` and prior handovers contain historical pre-merge statements; actual Git history governs this baseline. The implementation handover/status now records the current baseline; earlier A/B closeout text remains historical.

Governing external copies remain accessible in `C:/Users/jmall/Downloads/`: `PRO-GOLF-CAREER-COMMERCIAL-SPONSORSHIP-PRODUCT-SPECIFICATION (3).md` V1.2 and `PRO-GOLF-CAREER-TOURNAMENT-COMMERCIAL-ASSIGNMENTS.md` V1.0. Their preceding-assessment fingerprints match A/B records: product `0a1bd351eccfcfad3d534a28d2cd240538103ca3ad8c98e45540cbebd8ca8903`, assignments `3f0649524f9253d695fd8d5b7a6da3dec5939a86fa4686ef9e8b8e12f967a1e0`. No content is reconstructed. The integrated `backend/src/main/resources/commercial/catalogue.json`, manifest/README and original frontend PNG tree remain authoritative for brand metadata/artwork. Root/backend/frontend AGENTS, A/B archives/handovers, canonical save/schedule/history/API/sponsorship/presentation requirements and `docs/commercial-presentation-review.md` govern reuse and scope.

The current owner decisions override earlier plans: attendance objectives and informational personal-sponsor/event links are deferred; pre-C careers need no preservation/migration; incompatible files still require preservation; new history must retain event-time commercial identity. Comprehensive visual refinement follows C/D. Product V1.2's historical baseline/next-action text does not authorise implementation.

## 2. Confirmed source seams
| Existing file / seam | Confirmed behaviour and reuse |
|---|---|
| `sim/world/DevelopmentTourCatalogue.java`, `ProTourCatalogue.java` | 20 permanent events per tour. Effective Development v3 moves Coachella/Sonoran/Rio Grande to weeks 26/27/28; Pro v1 is unchanged. Earlier assessment matched all 40 IDs/names/effective weeks and all 34 referenced brands; no re-curation. |
| `sim/world/ScheduledTournament.java`, `World.generateStructuredSchedule` | Occurrence ID, permanent catalogue ID, venue/course, week/tier/prestige remain distinct. IDs/courses are generated deterministically; commercial lookup must add no sporting RNG draws. |
| `World.generateSchedule`, season rollover, `WorldSnapshot.ArchiveSnapshot` | Current schedules are retained, then archived with results before next-season generation. These are the natural ownership boundaries for frozen commercial records. |
| `World.buildEventBody`, `recordPlayerCareerEvent`, `TournamentDefinition`, `TournamentResult` | Sporting names flow into definitions/results/records. Keep those names unchanged; decorate presentation separately. |
| `app/world/WorldService.playerCalendar`, `historicalResults`, career-record grouping | Calendar/current event already carry IDs; history joins archived schedules by occurrence ID. Modern player records group by catalogue ID, legacy helpers by recorded name. |
| `app/persistence/FilesystemSaveGameStore.java` | V9-only reads/writes; ignores unknown properties; exact-version destination/listing checks; locked conditional replacement/checksum/provenance. A version bump must cover admission, listings, named slots, autosaves and validation together. |
| `components/command/hub-dashboard.tsx`, `lib/play/scene.ts` | Hub matches pending events using sporting name/week; scene selection also depends on sporting names. New display text must not replace these inputs. |
| Existing calendar/play/history components, `BrandLogo`, `TournamentEmblem` | Reuse current routes, emblem map/variants, reserved aspect ratios, lazy delivery and text fallbacks. No shared visual-system redesign. |

Paths above are beneath `backend/src/main/java/com/progolf/` or `frontend/src/` as applicable. Existing relevant tests are listed in verification.md. No application tests, builds or asset processing run in preparation.

## 3. Static assignment source and validation
Recommend `backend/src/main/resources/commercial/tournament-assignments.json`, loaded once by an app resource loader following CommercialResources. Use a typed immutable framework-free assignment record, not a universal commercial abstraction. Inject validated data into World before publishing a fresh schedule and for future schedule generation; no resource I/O in `sim.*` and no query-triggered evaluation.

Resource revision 1 is an exact transcription of Assignments V1.0: permanent catalogue ID, approved commercial display title, nullable title/presenting IDs and ordered official partner IDs. Retain revision/source provenance and a reproducible content fingerprint. One runtime source owns these assignments; a small expected-data test oracle verifies transcription independently. Do not derive headlines from canonical brand names: approved short title wording differs intentionally. Presenting credits use full canonical names; official partners use generic credits in approved order. No inferred specialist roles, brand substitutions or personal sector filtering.

Validate all 40 rows/20 per tour, exact effective weeks/names for integrity checking, exact role membership/order and all brand references. Expected totals: 18 title-led, 16 presenting-led, six official-only; Development 8/10/2 and Pro 10/6/4. Preserve four major and two championship headlines. Approved same-sector partners remain valid. Invalid/duplicate/missing curated references or an altered same-revision source fail validation/configuration, not fuzzy matching or automatic correction. Calendar weeks are validation context, never assignment keys.

An event without an applicable permanent assignment (including custom compact worlds) remains sporting-only. An unknown/null catalogue ID must not acquire a sponsor through name/week/venue matching. Asset lookup failure gives canonical brand text, not invented art. No dynamic market, geographic recalibration, live edits or company budgets are introduced.

## 4. Immutable occurrence and historical ownership
Recommend a small `TournamentCommercialIdentity` value held by ScheduledTournament: catalogue ID, assignment revision/content fingerprint, exact display title and title/presenting/ordered official IDs. Sporting name remains independently available from the existing event definition/catalogue. Canonical brand names/artwork remain stable approved catalogue data; no full 34-brand catalogue or image data is saved per career. The immutable role/title copy per occurrence is a few small strings/IDs, not a second editable assignment registry.

Freeze this value when a new schedule occurrence is created/decorated, before first publication. Retain it unchanged through entry, pending review checkpoints, results and archived schedules. Injecting a newer source on reload affects only newly generated occurrences; do not re-decorate loaded current/archived schedules. Reuse this one value for every projection. No mutable independent UI/header copies or query-side generation.

World results already join schedules by occurrence ID. Player records supply season/catalogue ID/week; resolve their corresponding retained occurrence with a per-query index. If implementation finds an existing path lacks that reliable join, add the occurrence reference or the same small frozen value at capture time rather than resolving current assignments or refactoring statistics. Preserve catalogue-based recurring groups, stored sporting names, prizes, dates and host facts. Group headers may keep permanent sporting names; each appearance/highlight exposes its event-time commercial title. No rewriting free-form historical news or financial descriptions.

Historical revision behaviour:
- A later approved revision applies only to future generated occurrences, not current schedule or retained history.
- If a historical resource revision is no longer bundled, its complete persisted identity still renders unchanged using approved brand IDs/assets. Never substitute the newest title/roles.
- Changed content must carry a new revision; a mismatched fingerprint for the same revision fails source validation.
- A V10 save missing/inconsistent required frozen identity for a curated occurrence is invalid/corrupt, not an invitation to manufacture history from the current source. Null identity remains valid for deliberately unassigned/custom events.
- New generation requires a valid current assignment source. Missing/invalid current configuration must fail before publishing a partial schedule; existing checkpoint/file safeguards remain in force.

No attendance state, participant commitments or commercial gameplay evaluator is added.

## 5. Fresh-career persistence policy
Recommend **V10-only production reads/writes** (next available envelope at this baseline), with no V9/B or earlier migration. Reject unsupported older/future versions before session publication. This is the efficient owner-approved fresh baseline, not an upgrade path or delayed activation policy. New C standard careers receive assignments from their first schedule; no next-season B activation boundary is needed. Retain harmless historical decoder/domain fixture helpers without enabling old production admission.

A new envelope is justified because older B readers ignore unknown properties and could silently lose frozen event identity when resaving V9 additions. V10 lets existing max-V9 binaries reject before dropping that state. It retains B's commercial rules/terms/receipts and existing financial machinery; no new personal commercial rules revision is needed solely for event presentation. V10 persists/validates current, pending and archived frozen identity alongside existing sporting/personal state. Validate identity structure, matching occurrence/catalogue references and approved brand IDs without requiring an unavailable old assignment resource.

Keep old files, including reserved autosave, intact. Listing exposes preserved/incompatible status with resume disabled and actionable explanation. New-career creation preflights its intended autosave; an incompatible reservation blocks creation/checkpointing before partial session publication. Named save-as/checkpoint paths repeat the check under existing slot/revision locks to cover races. No automatic deletion, overwrite, alternate-slot fallback or implicit permission to replace a file. Owner deletion through an existing explicit confirmation remains separate. Current ownership, checksum, lineage/generation, CAS, atomic replacement and checkpoint-pending/retry guarantees remain. Do not claim database transactions or expand the filesystem architecture.

Do not reset supported C careers for D or later presentation work; preserve new event history and agreed personal terms. The earlier canonical promise of B continuation is explicitly superseded by this owner's fresh-C decision, recorded in the save/sponsorship deltas rather than silently ignored.

## 6. API and restrained initial presentation
Add an owned nullable commercial-identity projection alongside existing sporting fields in relevant DTOs/GraphQL operations. It carries the frozen title/roles/revision; canonical brand resolution is shared. Keep `name`/`tournamentName` as sporting values for engine logic, pending matching, scenes and sporting records. Components choose a commercial headline only for display. Queries remain read-only and resolve one occurrence consistently; historical queries must not consult today's assignment for its identity. Regenerate frontend types during implementation, not preparation.

| Surface | Initial treatment |
|---|---|
| Schedule/calendar/entry | Approved headline; separate presenting text when assigned; one expandable partner credit list in the existing event context. Entry/skip still uses occurrence ID. No personal-sponsor indicator or Calendar obligation. |
| Hub next-event | Same headline and restrained presenting text where it fits existing space. Preserve composition, emblem and sporting imagery; do not move/redesign the disliked personal-sponsorship summary. |
| Introduction/play/leaderboard header | Same event title; presenting/partner credits available in the event information context. No logos in participant rows, duplicate partner strips in every panel or new broadcast layout. |
| Round review/completion | Same frozen headline/presenting credit using existing header/identity slots and unchanged emblem/layout. Reuse one compact disclosure for partner information where appropriate; do not displace scoring/controls. |
| Results/history | Event-time headline/credits from retained occurrence. Recurring career grouping stays sporting-ID based; previous appearances do not take a newer sponsor identity. |

Use text-first credits, at most a selectively justified existing BrandLogo treatment in event detail, and canonical text fallback. Reuse native disclosures/links and token styles. Preserve aspect ratio, lazy delivery, meaningful once-only accessible names, long-title wrapping and usable narrow controls. No global logo-backing treatment, full mobile polish, mockups or broad layout changes. The cause of reported light rectangles is unresolved; no assumption that originals are opaque or authority to alter them. B's current interface is not an approved visual template. Later screenshot-led commercial review remains responsible for comprehensive composition/logo/mobile refinement and final visual expectations.

## 7. Decisions, risks and delivery boundary
| Item | Recommendation / disposition |
|---|---|
| Save envelope | Approve V10-only fresh baseline with this proposal, rechecking that V10 remains free before implementation. Existing files are preserved, not converted. |
| History strategy | Freeze the small exact title/role/revision value per occurrence. Version-only lookup would require old resources forever; full-catalogue copies are unnecessary. |
| Scope | Owner-resolved: no attendance mechanics and no informational personal/event association. No outstanding gameplay policy is needed for C. |
| Main implementation risks | Restored events accidentally re-resolved; one DTO/header using current data; sporting names substituted into scene/matching inputs; incomplete V10 autosave admission; history paths with weak occurrence joins; long titles disturbing accepted headers. Focused tests target each. |
| Remaining owner action | Implementation/V10/frozen history and the feature branch were explicitly approved. Focused owner browser review and closeout remain pending; no additional product decision currently blocks that review. |

One package, internal stages: (1) exact source/immutable identity and fresh save admission; (2) lifecycle/history/API consistency and preservation tests; (3) restrained frontend integration and focused static/component checks; (4) prepared owner acceptance and handover. No separate equipment, finance, attendance or design-system package. D retains integrated economic/performance/save-growth assessment; C does not repeat expensive cohorts or retune economics.

## 8. Implementation record — 18 December 2026

The approved design is implemented without attendance, personal/event association, financial/equipment changes or broad visual redesign. `TournamentCommercialResources` loads one pinned revision-one JSON source in the app layer; the pure immutable occurrence value lives on existing ScheduledTournament records and their persisted schedules/archives. WorldService injects assignments only for fresh decoration/future generation. Schema/client projections remain additive alongside sporting names. Text-first native partner disclosures avoid new art delivery or image-dependent credits. Save admission writes/reads V10 only and retains the existing provenance/locking/checkpoint guards; old files are not migrated or replaced.

Actual file inventory, commands, seeds, C01–C10 evidence and limitations are in `docs/tournament-sponsorship-integration/`. Prepared careers are confined to ignored target output. Twenty-one of 22 implementation tasks are complete; task 6.2 awaits actual owner outcomes. This records implementation, not owner visual approval or canonical archive.

## 9. Historical visible branding correction — rejected; superseded by section 10

The owner rejected the initial text/disclosure-only treatment. This explicitly supersedes the earlier text-first/at-most-selective-logo recommendation without changing C mechanics or assignment data. `EventSponsorBranding` reuses BrandLogo horizontal originals in one visible contrast ribbon: assigned title/presenting sponsor with canonical role/name, then ordered smaller official partners. Review places it beside the existing emblem/title block under the round context; completion uses its existing identity section. Hub shows the lead or, for official-only events, the ordered partner group. `EventSponsorMark` uses small approved symbols in calendar entry controls and the playing header; Details and the existing monthly credit disclosure provide full branding. No participant-row logos or new commercial management layout.

The shared BrandLogo has no background; existing B screens explicitly set `bg-foreground`. Full source hashes/PNG decode/dimensions/alpha verification passed again. New tournament contrast surfaces are intentional existing foreground/background tokens for dark approved lettering, not opaque source rectangles, artwork changes, CSS recolouring or runtime derivatives. Final visual preference remains for owner review.

Actual local Chrome renders were inspected at 1440×1000, with review checks at 1440×800 and 390×844, using only copied QA careers and isolated target storage. The desktop-control tool failed to initialise after reset; headless Chrome provided actual application screenshots instead of substituting DOM assertions for rendered evidence. See `docs/tournament-sponsorship-integration/visible-branding.md`. Owner task 6.2 remains unchecked; no archive.

## 10. Owner-directed pre-pass presentation restoration — 18 December 2026

The owner rejected the section 9 visual additions as regressions. Reverse only that pass: remove EventSponsorBranding/EventSponsorMark and their three new tests, restore existing text credits/disclosures on Calendar/Hub/play/review/completion, and retain every earlier C title/role/history/persistence change. No alternative branding, CSS/layout/control redesign or backend change. Calendar, Hub and round-review normalised content fingerprints match the recorded pre-pass blobs; other scoped edits are reversed from their recorded source changes. The rejected visible-only spec additions are withdrawn; the original restrained-presentation delta is restored. Actual restored desktop renders and preservation checks are in `docs/tournament-sponsorship-integration/presentation-restoration.md`. Task 6.2 remains unchecked. This is restoration, not owner acceptance of C or a final commercial visual direction.
