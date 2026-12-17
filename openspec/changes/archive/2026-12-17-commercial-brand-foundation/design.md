# Design — Package A commercial brand foundation

## Authority and baseline
Read the external Commercial Sponsorship Product Specification V1.2 (Downloads filename ending `(3).md`), Approved Tournament Commercial Assignments V1.0 and definitive commercial archive/catalogue/manifest as sources, not permission to implement. The current chat authorises this OpenSpec change only. New-career policy supersedes earlier assessment migration proposals; tournament curation is C-only.

Observed 17 December 2026: `feature/commercial-brand-foundation`, HEAD `5e0b67abe097df7a1b73decbe34a488cacba66e2`, initially clean. Root/backend/frontend AGENTS.md read. Established OpenSpec convention is spec-driven proposal/design/tasks with capability deltas and targeted strict validation.

Sources under `C:/Users/jmall/Downloads/`, SHA-256:
- `PRO-GOLF-CAREER-COMMERCIAL-SPONSORSHIP-PRODUCT-SPECIFICATION (3).md`: `0a1bd351eccfcfad3d534a28d2cd240538103ca3ad8c98e45540cbebd8ca8903`
- `PRO-GOLF-CAREER-TOURNAMENT-COMMERCIAL-ASSIGNMENTS.md`: `3f0649524f9253d695fd8d5b7a6da3dec5939a86fa4686ef9e8b8e12f967a1e0`
- `pro-golf-career-commercial-library-final-102-of-102.zip`: `e7d972c9d939974b1578eb8dc1f67d583d045314e1901ee7391d3f439de1e259`
- Library `catalogue.json`: `ab2e45f3ceccd2c53663a8be3437942684511ca5c5d79e3e16bf16f4c314e3da`
- Library `catalogue.md`: `5bea1a61bfd7463e0370f79b5465e394ebf1cb23c73386e0122ae71348e408d2`
- Library `asset-manifest.csv`: `c906fcedd1377515c63e0f74dbf84d2f22adf52c9027b16c81cca85bb90655de`

Fresh read-only archive inspection found 34 brands, 102 PNGs, 24,899,603 asset bytes, no missing entries or catalogue-hash mismatches. This is not application test execution or fresh visual/alpha acceptance. Decode/transparency verification remains an implementation check. Verify imported metadata against archive entries, not only an unpacked directory or regenerated expectations.

## Reuse and affected areas
Repository-relative evidence:
- `backend/src/main/java/com/progolf/app/identity/IdentityResources.java`: bundled-resource loading precedent; keep JSON/files in app.*, supply immutable data to sim.*.
- `backend/src/main/java/com/progolf/sim/economy/{SponsorBrand,SponsorIndustry,SponsorshipMarket}.java`: current production market stays unchanged in A. The approved catalogue governs future relationships, not an immediate switch of these enums.
- `backend/src/main/java/com/progolf/sim/equipment/{EquipmentBrand,EquipmentDeal,EquipmentDealMarket,EquipmentCatalogue}.java`: four paid mechanical profiles, deal benefits and gear generation stay intact.
- `backend/src/main/java/com/progolf/sim/world/{World,WorldSnapshot}.java`, `app/world/WorldService.java`, `app/persistence/FilesystemSaveGameStore.java`: existing lifecycle/snapshots and V8 writes/V2–V8 reads; static data needs no new world field.
- `frontend/src/lib/career/tournament-emblem.ts`, `components/app/tournament-emblem.tsx`: explicit ID lookup, native images, sizes/srcSet, lazy/asynchronous loading and fallback; reuse pattern without refactoring accepted emblem components.
- Existing play preview components/development route guards: isolated review precedent. No production navigation or gameplay mutation.
- `docs/project-status.md`: backend-wide failures, suspended artwork, accepted gameplay and separate Hub/tournament candidates.

## Catalogue architecture
Use a small immutable CommercialBrand/sector representation in the existing economy domain, keyed by approved string IDs, not enum ordinals or slugs. Preserve exact names, origin strings, sector tokens, commercial_identity, tiers and asset metadata. Origin is descriptive nationality metadata; no sporting Nationality redesign/conversion is needed. Tier 1 is highest prestige, Tier 4 most accessible; no value curve or reputation mapping in A.

Retain one authoritative catalogue resource with app-owned parsing (e.g. `backend/src/main/resources/commercial/`). A generated frontend projection contains only lookup/display/asset fields and source fingerprint, not independently edited brand content. Generate explicitly as maintenance, not every build. Keep tuning, career agreements and future settlement/tournament relationships separate. No universal commercial framework, service registry or premature B schema.

Expected IDs: GE01–GE05, SA01–SA04, AU01–AU04, FS01–FS04, LG01–LG03, TH01–TH04, TT01–TT03, FB01–FB04, IE01–IE03. Sector counts 5/4/4/4/3/4/3/4/3; tier counts 1=6, 2=10, 3=12, 4=6. Compare exact metadata with pinned source, not a second hand-maintained catalogue. Validate uniqueness, sectors/tiers and all references.

## Original assets and runtime delivery
During later authorised implementation, store one original PNG tree under `frontend/public/commercial-brands/assets/`, preserving archive sector paths/filenames. Retain catalogue and manifest once with provenance (e.g. backend commercial resources and a human-readable source record). Do not also commit the ZIP or duplicate master images. Normal deployable packaging is distinct from duplicate editable source.

Initially serve unchanged PNGs via the generated lookup. About 23.75 MiB total is not startup transfer: A has no production placements, and the fixture requests a selected small sample. Reuse native responsive sizing and lazy delivery. Do not claim srcSet bandwidth savings with only one original size. No new runtime image service/pipeline dependency is needed by default.

Derivatives require recorded transfer/decode/display evidence. Generate only through an explicit offline operation, retaining source/output hashes, dimensions, format, tool/version/options and mapping. Preserve proportions, transparency and visual identity; never crop, recolour or redraw. Ordinary dev/build must not regenerate artwork.

Cross-check archive/catalogue/manifest and imported bytes, 102 unique brand/format pairs and safe root-confined paths. Decode actual dimensions: primary 1200x1200, horizontal 1800x600, symbol 640x640. Check alpha, real transparency and nonempty visible bounds; PNG header colour type alone is insufficient. Preserve source/status/method fields. Empty manifest approval cells do not override the confirmed final owner approval.

## Presentation and review
BrandLogo accepts approved ID, format, responsive layout hints and explicit accessible/decorative context. Reserve dimensions/aspect ratio, use contain, default lazy/async and allow eager only for an explicitly important visible image. Known-ID load failure falls back to canonical text; unknown/absent IDs use supplied safe text or a neutral unavailable label, never a guessed identity. Reset failure state correctly on ID/format changes.

Use design-token surfaces/backplates and spacing for contrast without pixel/CSS-filter alterations. Announce the name once: meaningful alt if otherwise unnamed, decorative imagery if adjacent canonical text supplies it. Keep fallback readable with stable layout.

Provide a small opt-in dev-only fixture: representative brands, three-format selection, light/dark surfaces, narrow/wide layouts and controlled broken/unknown reference cases. Guard production access using existing conventions; no production nav or management interface. Do not corrupt canonical metadata for a failure demo. Automated integrity covers all 102; owner browser review need not display them all.

## Equipment: foundation in A, activation in B
All five GE IDs resolve independently from mechanical profiles. A demonstrates an association in an isolated test fixture beside unchanged deal data; no live EquipmentDeal/WorldSnapshot field or generic association service is necessary. Do not replace/rename EquipmentBrand or activate new sponsor labels in Equipment.

B will introduce a separate endorsement identity through its complete lifecycle. It must not imply that retained inventory was made by the sponsor: item manufacturers/names/characteristics and ownership remain authoritative, with endorsement text explicitly separate. Sponsor ID must not drive dealBag or rename inventory. Commercial identity draws must not consume sporting/equipment RNG. Exact B association rules and persisted contract fields are not decided here.

A05 is reference/association-boundary readiness plus unchanged live equipment behaviour, not live endorsement acceptance. No arbitrary one-to-one mapping between five identities and four profiles. Existing generation, acquisitions/loadouts, cash benefits, shots and AI purchases remain unchanged.

## Persistence and activation recommendation
Minimum A persistence change: none. Continue V8 writes/V2–V8 reads, historical defaults, identity compatibility, checksums, owner isolation, conditional writes and checkpoints. Verify a fresh A career's roundtrip/continuation, equipment and account state; keep existing unsupported-version/corruption failures non-destructive. Do not narrow current readers in A.

Recommend supported commercial careers begin at complete B activation with the next free envelope version (V9 at this baseline; recheck before B). No automatic commercial conversion of V2–V8, including A-created V8 careers. Old binaries must reject the new envelope before ignoring fields; B must explain pre-feature incompatibility before publishing a restored session. Preserve older files; no automatic deletion, migration or silent replacement. B must handle listing/recovery and reserved autosave safely: distinguish incompatibility from corruption and do not overwrite an incompatible autosave through new-career side effects. Leave it intact until owner deletion or explicit owner replacement. These are B acceptance dependencies, not A tasks/code.

A careers work in A; continuation into B is not promised. Disclose that in A handover/acceptance. This is simpler than a bridge, legacy registries, sector mapping, grandfathering or parallel evaluators. Leave unrelated compatibility code intact. The approved catalogue is static, so no catalogue version field in world snapshots is needed in A.

## Acceptance traceability
| ID | A evidence | Deferred boundary |
|---|---|---|
| A01 | Exact 34 approved IDs/names and reference resolution | Offer use B |
| A02 | Nine sectors, exact metadata/tiers, corrected ordering | Tuning B/D |
| A03 | 102 imported originals equal pinned sources; dimensions/alpha | Optional justified derivatives need provenance |
| A04 | Component tests; representative owner responsive/contrast/fallback review | Production placement B/C |
| A05 | All GE IDs; independent association fixture; unchanged live gear/RNG | Live association B |
| A06 | New A roundtrip/continuation; existing unsafe-input rejection | B fresh-career envelope; no A conversion |
| A07 | Focused equipment/finance/snapshot/sporting regressions | No calibration |
| A08 | Live markets, rules/UI and sporting tournament identity unchanged | B lifecycle; C assignments/attendance |

## Verification and acceptance
Future automated scope: exact metadata/Unicode/unique IDs; full asset references/hashes/decode/alpha; frontend projection/source parity; optional derivative provenance; component accessibility, error recovery and aspect ratios; no-RNG reference operations and unchanged deal/gear/inventory/loadout/money state. Use temporary test storage, never owner saves.

Reuse SponsorBrandMarketTest, FinancialAccountTest, WorldEconomyTest, WorldEquipmentDealTest, WorldSnapshotRoundTripTest, FilesystemSaveGameStoreTest, characteristics/loadout/shot-effect tests and ArchitecturePurityTest. Keep existing market expectations until B. Add focused A coverage; no extensive migration fixtures. Frontend uses Vitest; codegen/typecheck/lint/build are later implementation checks, not authorised now.

Backend-wide baseline is not green: project-status records a historical 964-test run and subsequently eight retained assertions (scoring/strategy, Hall of Fame, player career, realism), plus later numeric/message/API-environment limitations. Not a fresh failure count. For relevant failures record test/assertion/config and compare the unchanged HEAD in the same environment; classify baseline/environment/A regression. Do not weaken assertions, tune accepted scoring or repair unrelated failures. Prefer narrow deterministic checks over long unrelated suites.

Owner browser exercise after implementation: (1) representative named logos in all formats at desktop/narrow width and contrasting surfaces; (2) broken/missing text fallback and stable layout; (3) create/save/reload/continue a fresh A career; (4) inspect/select existing gear with no relabelling or changed controls/benefits. No extensive seasons or artwork reapproval. Owner controls build/start, browser and Git. Codex browser automation still requires explicit task authorisation.

## Dependencies, risks and review
B consumes IDs and activates fresh commercial careers/contracts, independent equipment endorsement identity, financial safeguards and AI/UI; C consumes catalogue/assets for the approved 40 assignments and feasible attendance; D verifies combined balance/performance. None is partially activated by A. C assignments stay external and out of A runtime resources.

Risks: premature market replacement; manufacturer misrepresentation/RNG drift; duplicate/altered assets; production-exposed fixture; false A-to-B continuity promise; incompatible autosave overwrite. Mitigations: explicit nonactivation, pure lookup/boundary fixtures, pinned hashes/decoded checks, dev guards and disclosed B envelope policy. Preserve suspended visuals and independent Hub/tournament work. Active OpenSpec directories alone do not prove unfinished implementation dependencies.

The owner approved these choices and Package A implementation on 17 December 2026, including V8 continuity in A, the fresh commercial-career baseline at B and deferral of live equipment identity association. The implemented fixture exposes all 34 brands through a selector while mounting only one image at a time. The owner subsequently accepted A01–A08 and authorised closeout/archive, including documented bounded equipment coverage and automated fallback evidence in place of individually confirmed manual cases. See `docs/commercial-brand-foundation/handover.md` and acceptance.md. Commit/merge remain pending owner operations; B implementation is not authorised.
