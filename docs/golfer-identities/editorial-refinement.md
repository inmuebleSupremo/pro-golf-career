# Editorial refinement — pre-acceptance closeout

**Final acceptance, 16 December 2026:** this content/implementation is owner-accepted at the agreed workstream scope, including GI-01/GI-02. Earlier candidate/pending wording below records the original evidence; no new content review is required. [Final closeout](final-closeout.md).

16 December 2026. **Revised naming content is owner-approved; remaining new-career browser acceptance/adoption are pending.** Existing implementation and all uncommitted changes are preserved.

**Subsequent owner decision:** existing careers may be permanently discarded while accounts are retained. Real legacy-career migration browser acceptance is waived; automated migration/persistence checks and all compatibility code remain. No backup/isolated-restore/image-archival programme is required. Only the owner will clear main-store saves; Codex has not done so.

## A. Editorial changes

- **South Africa:** 70% existing Afrikaans-led resource, 30% English-language resource. The existing profile remains prominent; the English option reuses the anglophone pool with modest emphasis on names such as Shaun, Dean, Dylan, Grant and Graham, and surnames such as Stone, Barker and Brown. Given/family components are selected from one coherent option. The existing Afrikaans pool still contains its accepted English given-name overlap; this is a naming construction choice, not a population-group classification.
- **Canada:** 85% English / 15% French-Canadian. English uses the shared anglophone resource with modest Canadian preferences. French-Canadian reuses the French resource with Canadian family weights, five curated given entries and twelve family additions. The three existing Québec localities each receive weight 4 within the French option; the other nine each retain weight 1. This gives a calculated 57.14% Québec locality expectation within that option, not an allocation. English names remain possible in Québec, and French names elsewhere.
- **Spain / Argentina / Mexico:** one shared Spanish resource, modest local given/family weights, and second-family draw probabilities of 40% / 15% / 30% (previously 25% everywhere). Equal or overlength second components are declined, so successful output rates are a little lower. Compound given names remain whole curated entries, with different regional weights; given-first sporting presentation stays unchanged. Two shared given entries, Federico and Juan Ignacio, support the Argentine override without duplicated libraries.
- **English-speaking countries:** USA, England, Australia, English Canada and New Zealand retain the same 237-given / 270-family shared resource. Small absolute weight overrides favour familiar country associations while every unmodified entry keeps its existing positive weight. Examples: USA Austin/Cameron/Carson; England Harry/Archie/Freddie; Australia Lachlan/Mitchell/Brett; Canada Adam/Ryan/Graham; New Zealand Hamish/Lachlan/Grant. These are editorial preferences with broad overlap, not measured frequencies or national stereotypes. Scottish, Irish and Welsh resources are unchanged.
- **Exclusions:** added Jesper Svensson. Its previous seed-7 ID now receives Johan Bergström on fresh generation. Case, spaces, apostrophes, composed/decomposed Unicode and accents are covered by focused normalization checks. No additional conspicuous identity was encountered in the bounded review; no exhaustive real-person search was attempted. Already-assigned names, even a newly excluded name, remain protected.

The [naming catalogue](naming-catalogue.md#editorial-refinement--16-december-2026) records every option probability; [authoritative JSON](../../backend/src/main/resources/identities/catalogue.json) records every numerical component override. Overrides replace the weight of the named shared entry; they do not add another pool or independently mix traditions. All probabilities are editorial judgement, with no claimed demographic/statistical measurement.

## B. Actual generated content

18 shared resources remain. French changes from **90/155 to 95/167** given/family entries; Spanish changes from **92/649 to 94/649**. Global totals change from **2,409/6,177 to 2,416/6,189** (+7 given, +12 family). Localities remain 269; flags remain 271. Eleven configured naming options across nine nationalities reference the shared resources; other countries retain their existing defaults. No third-party content or licensing dependency was added. Independent curation and exact added entries are recorded in [provenance](content-provenance.json).

| Seed | Golfers | Unique full names | Duplicate assignments | Distinct given / family strings |
|---|---:|---:|---:|---:|
| 7 | 640 | 640 | 0 | 379 / 414 |
| 42 | 640 | 640 | 0 | 374 / 410 |
| 2026 | 640 | 640 | 0 | 376 / 411 |

All 1,920 permanent IDs, nationalities and competitive ages match their pre-refinement review rows. Full sporting fields separately match the frozen original generator in the Java tests. Realised South African existing/English counts are 30/15, 19/17 and 30/15; Canadian English/French counts are 14/1, 16/2 and 15/1 for seeds 7, 42 and 2026. These small random samples are not required to equal configured percentages.

| Naming option | Revised construction examples |
|---|---|
| south-african-afrikaans | Johan Nel — Somerset West; Thomas Fourie — Pretoria |
| south-african-english | Henry Smith — Pretoria; Malcolm Blake — George |
| canadian-english | David Harding — Kingston; Clark Duncan — Trois-Rivières |
| canadian-french | Aurélien Gauthier — Ottawa; Matthieu Bélanger — Sherbrooke |
| american-english | Brandon Wheeler — Madison; Daniel Burns — Sacramento |
| english | Ewan West — York; Joshua Riley — Exeter |
| australian-english | Ian Morris — Toowoomba; Leo Hayes — Coffs Harbour |
| new-zealand-english | Charles Morris — Wellington; Ralph Brown — Napier |
| spanish-spain | Tomás Gil Santana — Málaga; Samuel Benítez — Valencia |
| spanish-argentina | Patricio Iglesias — Córdoba; Daniel Salinas — Mar del Plata |
| spanish-mexico | Lorenzo Castro — Puebla; Rodrigo López — Morelia |

These construction examples force nationality and select IDs for which the **actual production policy** chooses the indicated option. They are separate from the three random populations. More examples and every actual row are in [offline review](review.html). Naming options shown in the review are diagnostic labels, not new persistent golfer fields.

| Nationality | Previous seed-7 generation | Revised generation, same ID |
|---|---|---|
| ZAF | Dries de Bruyn | Grant Little |
| CAN | Kevin Gould | Charles Campbell |
| ESP | Leandro Díez Rubio | Juan Carlos Romero |
| ARG | Luis Pérez | Arturo Morales |
| MEX | Hugo Jiménez Sanz | Gustavo de León Vázquez |
| USA | Joseph King | Ralph Gibson |
| ENG | George Anderson | Ellis Gray |
| AUS | Oliver Gregory | Rhys Richardson |
| NZL | Gareth Norton | Lachlan Turner |
| SWE | Jesper Svensson | Johan Bergström |

The before/after table compares **fresh generation at the same seed/IDs**, not an update to already-persisted revision-1 identities. No actual career was loaded or rewritten. Curated accent/hyphen/particle support remains unchanged, with additional Canadian compounds such as Marc-André and Pierre-Luc.

## C. Verification

**15 focused backend tests passed, zero failures/errors**, with Java 21. From backend/:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
mvn -q '-Dtest=IdentityEditorialTest,GolferIdentityTest,IdentityMigrationTest,IdentityContentReviewTest,IdentityEnvelopeTest,ArchitecturePurityTest' '-Didentity.review.dir=C:\workspace\pro-golf-career\docs\golfer-identities' test
```

This verifies resource/override validation, coherent deterministic options, cross-region Canadian support, exact unchanged nationality weights, generation/collision parity against the frozen baseline (1,920 initial golfers and 60 replacements), Unicode/compound order, exclusions, stable assigned identities, protected human/adopted identities, active/retired migration, idempotency, historical subject-name handling, a tiny existing sporting-transition fixture, V2–V7 fixture reads and V8 resave/reload. The one initial Maven invocation at repository root did not run tests; the corrected backend-directory run above passed.

From repository root:

```powershell
python tools/build-golfer-review.py --naming-only
python tools/sync-golfer-presentation.py --check
openspec validate authentic-golfer-identities --strict
git diff --check
```

The naming-only mode preserves completed weighting, population and flag documents. Before/after SHA-256 checks also confirmed unchanged flag assets/manifests, population study, nationality-weight document, generated frontend nationality metadata, PopulationGenerator, IdentityMigration and save-envelope implementation. The full nationality catalogue entries (including all weights) remained exactly equal. Review JSON/HTML and current catalogue hashes agree; the offline classic script was fed on standard input to `node --check` and parsed successfully without a browser. No frontend application component, API, save field or sporting simulation policy was changed. The previous broad verification is retained as historical evidence, not claimed rerun. No extensive simulation, benchmark, browser automation or repeated stalled test exercise occurred.

## D. Acceptance readiness

No implementation blocker remains. The candidate is ready for the four existing owner acceptance exercises in [handover](handover.md#i-owner-browser-acceptance); additionally inspect the two South African/Canadian options and regional preferences in the refreshed offline review. Editorial weights are not census estimates; Thai/Indian detail, uncommon surnames and incidental real-person coincidences retain the previously documented limits. No exhaustive cultural certification is claimed.

**V8 writes / V2–V7 reads remain unchanged.** The owner accepts a clean slate for saved careers and waives real legacy migration browser acceptance; no backup/restore exercise is required. V8 cannot be read by the old V7 binary. Existing migration, human protection and durable provenance remain implemented and automatically verified. Codex has not modified real saves or executed their deletion.

## E. Repository, Docker and deferred population work

Branch **feature/golfer-sporting-identities**, HEAD **a00625b1e7148592239df80ac4babe861ac180a5**. Existing implementation remains uncommitted. This refinement changes the application identity resource/policy, adds one focused editorial test, extends review export/generation and updates review/provenance/handover/project/OpenSpec records. No Git writes, branch changes, commits, pushes or merges occurred.

The two verified pgc-v2-production-review containers identify this repository through their Compose labels and remain **exited**. They were already stopped before edits; no stop/start/build or destructive Docker action was required. No volumes were accessed. Owner controls build/start and browser acceptance.

**Population adjustment remains separately deferred:** 480 AI for new careers, approximately 102 Pro Tour members, persistent per-world allocation policy, and preservation of existing saved-career populations/policies. Separate approval and focused sporting verification are required. Current defaults remain 640 AI / 16% Pro. No population investigation was repeated.
