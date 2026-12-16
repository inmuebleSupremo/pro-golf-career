from pathlib import Path
import collections, hashlib, html, json, sys, xml.etree.ElementTree as ET
R=Path(__file__).resolve().parents[1];D=R/'docs/golfer-identities'
NAMING_ONLY='--naming-only' in sys.argv
data=json.loads((R/'backend/src/main/resources/identities/catalogue.json').read_text(encoding='utf-8'))
generated=json.loads((D/'generated-populations.json').read_text(encoding='utf-8'))
digest=hashlib.sha256((R/'backend/src/main/resources/identities/catalogue.json').read_bytes()).hexdigest()
assert generated['catalogueSha256']==digest,'Regenerate actual populations with IdentityContentReviewTest first'
nations=[n for n in data['nationalities'] if n['weight']>0]
assert sum(n['weight'] for n in nations)==10000
profiles=data['profiles'];names={n['id']:n for n in data['nationalities']}
def write(name,text):
 if NAMING_ONLY and name in {'population-study.md','nationality-weights.md','flag-library.md'}: return
 p=D/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(text,encoding='utf-8')
weights='| Sporting nationality | ID | Candidate probability | Expected at 640 | Expected at 480 |\n|---|---|---:|---:|---:|\n'+'\n'.join(f"| {n['label']} | `{n['id']}` | {n['weight']/100:.2f}% | {640*n['weight']/10000:.2f} | {480*n['weight']/10000:.2f} |" for n in nations)+'\n| **Total** | **25** | **100.00%** | **640.00** | **480.00** |'
def profile_users(profile):
 users=[]
 for n in nations:
  options=data.get('namingOptions',{}).get(n['id'])
  if options:
   for option in options:
    if option['profile']==profile:
     users.append(n['id']+(f" ({option['weight']/sum(o['weight'] for o in options):.0%} option)" if len(options)>1 else ''))
  elif n['profile']==profile: users.append(n['id'])
 return ', '.join(users)
resource_table='| Shared naming resource | Sporting options using it | Given names | Family components |\n|---|---|---:|---:|\n'+'\n'.join(f"| {p['id']} | {profile_users(p['id'])} | {len(p['given'])} | {len(p['family'])} |" for p in profiles)
options_table='| Nationality | Naming option | Shared resource | Editorial share | Second-family draw |\n|---|---|---|---:|---:|\n'+'\n'.join(f"| {country} | {o['id']} | {o['profile']} | {o['weight']/sum(x['weight'] for x in options):.0%} | {o['secondFamilyPercent']}% |" for country,options in data.get('namingOptions',{}).items() for o in options)
editorial_examples='| Naming option | Actual policy-selected construction samples (hometown) |\n|---|---|\n'+'\n'.join(f"| {option} | "+'; '.join(f"{x['name']} ({x['hometown']})" for x in rows[:4])+' |' for option,rows in generated.get('editorialExamples',{}).items())

stats=[]
for p in generated['populations']:
 rows=p['golfers'];common=collections.Counter(x['given'] for x in rows).most_common(3)
 stats.append({'seed':p['seed'],'total':len(rows),'unique':len({x['name'] for x in rows}),'given':len({x['given'] for x in rows}),'family':len({x['family'] for x in rows}),'common':', '.join(f'{name} ({count})' for name,count in common),'nationalities':dict(sorted(collections.Counter(x['nationality'] for x in rows).items())), 'namingOptions':dict(sorted(collections.Counter(x['namingOption'] for x in rows).items()))})
stats_table='| Seed | Golfers | Unique full names | Repeated full-name assignments | Distinct given names | Distinct family strings |\n|---:|---:|---:|---:|---:|---:|\n'+'\n'.join(f"| {s['seed']} | {s['total']} | {s['unique']} | {s['total']-s['unique']} | {s['given']} | {s['family']} |" for s in stats)
examples='| Sporting nationality | Construction samples |\n|---|---|\n'+'\n'.join(f"| {n['label']} | {'; '.join(generated['examples'][n['id']][:4])} |" for n in nations)
town_count=sum(len(n['towns']) for n in nations)
provenance=json.loads((D/'content-provenance.json').read_text(encoding='utf-8'))
provenance.update({'candidateCatalogueSha256':digest,'candidateRevision':1,'editorialAdjustments':['Independently authored male given-name cores and English/UK/Asian/South African family components; only continental generic surname arrays supplemented from Faker.','Spanish common-family accents and surname particles corrected; NFC/case/apostrophe duplicates removed.','Explicit editorial common-name tiers; supplementary German/Italian/Spanish surname tails receive much less total probability than common cores. No empirical cohort/popularity frequency claim.','Japanese international romanized given-first display; Korean and Chinese family-first candidate display.','Hometowns independently curated by sporting nationality; not assigned to protected human identities.']})
provenance['editorialAdjustments'] += provenance.get('editorialRefinement',{}).get('changes',[])
write('content-provenance.json',json.dumps(provenance,ensure_ascii=False,indent=2)+'\n')
# Check all pinned artwork bytes and XML, without launching a browser or rendering course graphics.
asset_sources={Path(s['url']).name:s for s in provenance['sources'] if '/flags/4x3/' in s['url']}
flags=list((R/'frontend/public/flags').glob('*.svg'))
for p in flags:
 ET.parse(p)
 assert hashlib.sha256(p.read_bytes()).hexdigest()==asset_sources[p.name]['sha256'],p
for n in data['nationalities']:assert (R/'frontend/public/flags'/f"{n['flag']}.svg").exists()
write('content-statistics.json',json.dumps({'catalogueSha256':digest,'namingProfiles':len(profiles),'nationalNamingOptions':sum(len(v) for v in data.get('namingOptions',{}).values()),'givenComponents':sum(len(p['given']) for p in profiles),'familyComponents':sum(len(p['family']) for p in profiles),'towns':town_count,'flags':len(flags),'populations':stats},ensure_ascii=False,indent=2)+'\n')

write('population-study.md','''# Bounded population-size findings — candidate only

The production defaults remain **640 AI golfers, 16% Pro allocation and fields capped at 120**. No saved populations or allocation policy were changed.

## Source-derived structure and calculations

`World.bootstrap()` seeds the strongest golfers into `TourConstants.targetSize(PRO, population)`. `TourSystem.reviewSeasonEnd()` independently recalculates that target from membership size every year. `World.seasonalTransitionBody()` reviews tours before retirements, removes retirees and replaces them one-for-one on Development. A smaller birth cohort does not automatically protect the previous Pro target.

The following is AI-only initial arithmetic, before the separately admitted human and availability effects:

| Candidate | Pro | Development | Nominal ordinary Pro field | Pro cut target before ties | Development field / roster | Outside one full Development field |
|---|---:|---:|---:|---:|---:|---:|
| 640, current policy | 102 | 538 | 102 | 46 | 22.3% | 418 |
| 480, current policy | 77 | 403 | 77 | 35 | 29.8% | 283 |
| **480, retained Pro candidate** | **102** | **378** | **102** | **46** | **31.7%** | **258** |
| 400, retained Pro comparison | 102 | 298 | 102 | 46 | 40.3% | 178 |

These are field capacity calculations, not measured season participation. An entered human can displace an AI; injuries also affect actual fields. No rotation guarantees a start to the remaining golfers. Zero/low-event career counts cannot be established from these calculations.

## Executed membership-only check

`PopulationAllocationStudyTest` registered synthetic memberships and invoked four very cheap ledger reviews, with no golf, scoring or performance benchmark:

| Initial setting | Initial → review 1 → review 2 → review 3 → review 4 |
|---|---|
| 640 / 102 Pro | 102 → 102 → 102 → 102 → 102 |
| 480 / 102 Pro, current target rule | 102 → 92 → 82 → 77 → 77 |
| 400 / 102 Pro, current target rule | 102 → 92 → 82 → 72 → 64 |

The current review sheds ten cards even while above target, then refrains from filling surplus membership. A bootstrap-only override therefore does not hold. Human membership also participates in rounding: 641 members target 103 cards under the current rule. “Approximately 102” needs consistent human accounting in a future policy.

## Recommendation

**480 / approximately 102 Pro / approximately 378 Development is the preferred next candidate.** It preserves the nominal upper-tour field, cut/pay structure and roughly 10% annual relegation turnover while removing 160 Development roster places. The reservoir still comfortably exceeds a full 120-player field. No additional tournament concurrency requires 640: tours draw separate memberships, majors are cross-tour, and a golfer cannot play twice in one week.

A future implementation must pin a Pro-card target/policy per world and use it at both bootstrap and every seasonal review. Do not globally change 0.16 to 0.2125: that would also change existing 640 worlds. Preserve all existing career configurations, populations, replacement counters and policy meanings. Retirements would still thin Pro after review and be refilled in the next review, as today; replacement rookies still join Development.

The 400 retained-Pro comparison is technically plausible but has a thinner development reservoir and a larger change to talent selection. Prefer 480 first. Keeping 102 strongest golfers out of 480 selects 21.25% of the starting cohort instead of 15.94% out of 640. Thus identical field counts do not guarantee identical field quality, ranking strength or individual outcomes. Ranking/eligibility/scoring rules need not change, but populations and field-index-based random coordinates will differ.

Majors can retain their 120 cap, including at least roughly 18 Development entrants when 102 Pro members fill available major places. Actual composition follows existing ranking and availability rules, not a nationality/tour quota. Development entry remains merit/points-led; reducing the reservoir improves the fraction offered places but does not itself solve persistent participation concentration.

All retained-Pro options have the same nominal event-entry workload (20 Development events × 120 plus 16 non-major Pro events × 102 plus 4 majors × 120 = 4,512 entries before availability). Therefore do not promise a 25% tournament simulation speedup. Weekly management, snapshots and future retained identity accumulation can be smaller; these savings were not benchmarked. Retired golfers and sporting archives remain retained.

The smallest useful subsequent empirical check is an owner-approved bounded participation/field-strength census and one seasonal transition under an approved pinned-card candidate. No extensive multi-season simulation was run. No population or tour-policy change is part of this branch.

Sources: [TourConstants](../../backend/src/main/java/com/progolf/sim/tour/TourConstants.java), [review](../../backend/src/main/java/com/progolf/sim/tour/TourSystem.java), [world](../../backend/src/main/java/com/progolf/sim/world/World.java), [original rationale](../../openspec/changes/archive/2026-07-11-add-world-scale/design.md). The historic four-tier rationale and timing are not current performance evidence.
''')
write('nationality-weights.md','''# Candidate sporting-nationality weights

**Owner approval pending.** These are explicit editorial candidate probabilities, not measured world-ranking percentages or demographic quotas. Expected counts below are N × probability, not enforced allocations. Generation is independent per golfer and naturally varies by seed. Legacy GBR remains human-selectable/readable with zero new-AI weight.

'''+weights+'''

## Evidence and judgement

Reviewed 16 December 2026: the [PGA TOUR international-player reference](https://www.pgatour.com/pages/players/international) demonstrates substantial participation across the catalogue, including Japan, South Korea, Sweden and South Africa; the [2026 media guide](https://pgatourmedia.pgatourhq.com/static-assets/page/files/mediaguides/2026%20Media%20Guide_06.08.pdf) supplies a dated tour-membership reference. These are one-tour samples, not the global population. No professional full-name roster was incorporated into naming resources.

The [OWGR current table](https://www.owgr.com/current-world-ranking) exposed headings but no ranking rows through the permitted retrieval; its [archive](https://www.owgr.com/archive) exposed the Top-300 archive description but no usable selected ranking download. The [DP World Tour player page](https://www.europeantour.com/dpworld-tour/players/) similarly did not provide a complete usable membership census. No top-1000 country distribution was calculated or fabricated. Candidate calibration uncertainty remains material.

Material editorial decisions:

- USA is the largest share (30.5%); England is next (10%). These reflect a broad internationally mixed fictional world rather than reproducing the US tour alone.
- Japan (8%) and South Korea (6%) receive meaningful depth beyond a PGA-only reading. Australia (7%) and South Africa (6%) likewise have substantial candidate representation. Exact percentages are judgement, not estimates inferred from player names.
- Sweden/Spain (3.5% each), France/Canada (3% each), Denmark (2.5%), Scotland/Ireland (2% each), Germany/Italy/New Zealand/Thailand (1.5% each) provide a substantial international middle. Relative ordering is candidate editorial calibration, not a proven ranking of all professional populations.
- India/China (1.2% each), Argentina/Mexico/Norway (1% each), Netherlands (0.8%), Northern Ireland (0.5%) and Wales (0.3%) are smaller, positive options. These precise small shares have weaker quantitative support and require owner review; no minimum population representation is guaranteed.

The owner-prescribed limited catalogue excludes other real golfing nations. It is not a comprehensive global census. Weights normalize only across these 25 options; no excluded countries were silently added or mapped to unrelated nationalities. No cultural identity or sporting ability is inferred from real golfers' names.

Legacy GBR AI assignment uses the relative candidate weights England:Scotland:Wales:Northern Ireland = 1000:200:30:50 (78.125%, 15.625%, 2.34375%, 3.90625%). This creates new fictional sporting detail; it does not recover ancestry or birthplaces. Human GBR and all non-GBR existing nationalities remain unchanged. No existing career is otherwise rebalanced. Initial and replacement AI use the same new selection policy.
''')
write('naming-catalogue.md',f'''# Naming catalogue — editorial candidate

Open [review.html](review.html) locally to search actual generated populations, switch seed/country, inspect ages and flags, and review construction samples for every sporting nationality. It is an offline review document outside the production interface. [Raw generated output](generated-populations.json), [statistics](content-statistics.json), [provenance](content-provenance.json).

## Actual resource counts

{resource_table}

There are {sum(len(p['given']) for p in profiles):,} given-name entries and {sum(len(p['family']) for p in profiles):,} family-component entries across {len(profiles)} profiles, with sharing shown above. These sums count entries across profiles, not globally unique personal names. Family compounds can create additional full strings. There are {town_count} nationality-specific locality entries. GBR has no new-AI eligibility and protected humans receive no invented hometown.

## Actual generation review

The same initial population generator/policy and seed coordinate used by production bootstrap generated 640 AI identities at each seed, without running tournament play:

{stats_table}

Repeated common components are intentional. The review JSON records per-country counts; they are not quotas. These are a small sample, not a guarantee of zero collisions under every imaginable future roster. A bounded identity-only retry prevents practical active-full-name collisions and never renames incumbents. Migration also reserves protected and established identities.

## Representative construction samples

These examples force the stated nationality to make every construction profile reviewable, independently of whether that nationality occurred in a particular 640-person seed. The full actual populations remain available above.

{examples}

## Editorial refinement — 16 December 2026

The 18 shared resources now support coherent country-level options without duplicated libraries or persistent demographic fields. South Africa retains its existing Afrikaans-led option at 70%, with 30% English-language names. Canada is 85% English / 15% French-Canadian. These are editorial probabilities, not measured population shares or quotas.

{options_table}

All component overrides are absolute weights on existing shared entries; unspecified entries retain their base weights. Spain/Argentina/Mexico share one resource with local given/family preferences and 40%/15%/30% second-family draws. Successful two-family output is slightly less frequent because equal/overlength components are declined. Compound given names remain curated entries with modest regional weights, not independently mixed fragments. All retain given-first sporting presentation. USA/England/Australia/English Canada/New Zealand keep shared anglophone breadth with small country overrides; Scottish/Irish/Welsh profiles are unchanged.

The French-Canadian option favours the existing Québec, Sherbrooke and Trois-Rivières localities at weight 4 each, with the nine other Canadian towns at weight 1 (57.14% combined Québec expectation within this option). English Canada retains equal locality weights, including those three towns. Neither names nor towns exclusively determine the other.

{editorial_examples}

These extra examples force nationality and retain IDs whose **actual policy-selected option** matches the displayed row. They are construction samples, not the random populations above. Actual rows now identify the naming option for review only; it is not a new saved golfer attribute. [Refinement closeout, before/after examples and limitations](editorial-refinement.md). The full numerical overrides are in the authoritative catalogue JSON.

## Conventions and editorial limits

- Given/family fields retain their meaning. French hyphenated given names, Spanish compounds/two-family-name constructions, Dutch and South African particles, Irish apostrophes, and Scandinavian/French/Spanish diacritics are retained.
- Japanese names use the given-first romanized international presentation candidate; Korean and Chinese profiles use family-first display. Compact forms keep the entire family component. No ethnicity, ancestry or religion is stored.
- English-language naming is shared where appropriate; UK/Ireland profiles have additional regional components. Spanish resources are shared by Spain/Mexico/Argentina. Modest national popularity overrides and coherent South African/Canadian options now refine this shared foundation without demographic modelling.
- Common-component tiers and surname-tail weights are explicit editorial popularity variation. They are **not claimed measured frequency tables**. Cohort weighting is not implemented because no sufficiently useful verified cohort data was established; actual younger/older golfers remain reviewable by the age column, without invented generational statistics.
- Romanized Thai and Indian construction, uncommon supplementary continental surnames and the Korean/Chinese display convention deserve particular owner editorial attention. The catalogue is a substantial replacement, not final cultural certification.
- A small exclusion list avoids conspicuous professional full identities, including accent variants. No entire professional roster was copied. Incidental coincidence with a real personal name remains possible.

## Provenance and maintenance

Given-name cores and English/UK/Asian/South African family resources/localities are independently curated for this workstream. Continental family supplements were extracted from generic surname arrays in Faker v9.9.0, commit `1f0329155b4f6cf2c3ba742fcac4bb347af22971`. [Full MIT notices](licenses/FAKER-LICENSE.txt) are retained here and with the backend resource. No Faker runtime dependency was added. Source URLs, retrieval date, hashes and editorial changes are recorded in [content-provenance.json](content-provenance.json).

Edit [the authoritative resource](../../backend/src/main/resources/identities/catalogue.json), validate with `GolferIdentityTest`, then run `python tools/sync-golfer-presentation.py`. Its `--check` mode detects presentation drift. `IdentityContentReviewTest` with `-Didentity.review.dir=...` regenerates actual populations. `python tools/build-golfer-review.py --naming-only` refreshes naming review material while preserving population/weight/flag documents; the full command refreshes this document and the HTML and refuses stale generation output. Revision 1 choices are persisted; later resource edits do not rename assigned golfers.
''')

payload=json.dumps({'data':data,'generated':generated,'statistics':stats},ensure_ascii=False).replace('</','<\\/')
review='''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Golfer identity content review</title>
<style>body{font:15px/1.5 system-ui,sans-serif;background:#101713;color:#eef2f0;max-width:1280px;margin:auto;padding:24px}h1,h2{line-height:1.2}p,small{color:#acb9b0}nav{display:flex;flex-wrap:wrap;gap:12px;position:sticky;top:0;background:#101713;padding:16px 0}label{display:flex;flex-direction:column;gap:4px}select,input{font:inherit;background:#1a251e;color:inherit;padding:8px;border:1px solid #536259;border-radius:4px}table{width:100%;border-collapse:collapse}th,td{text-align:left;padding:9px;border-bottom:1px solid #304136}th{color:#8fc0e9}img{height:16px;width:24px;object-fit:contain;vertical-align:middle;margin-right:8px}article{border:1px solid #304136;padding:16px;margin:12px 0}ul.examples{display:grid;grid-template-columns:repeat(auto-fit,minmax(240px,1fr));gap:5px 16px;padding-left:22px}.scroll{overflow:auto}a{color:#8fc0e9}</style>
<h1>Authentic golfer identities — candidate review</h1><p>Offline content review, not the production application. Names below are actual generated identities for three 640-golfer seeds. Sporting generation remains unchanged. Editorial and browser acceptance are pending.</p>
<nav><label>Seed<select id="seed"></select></label><label>Sporting nationality<select id="nation"><option value="">All</option></select></label><label>Search names or hometowns<input id="search" type="search"></label></nav>
<p id="summary" role="status"></p><div class="scroll"><table><thead><tr><th>Name</th><th>Sporting nationality</th><th>Naming option</th><th>Age</th><th>Hometown</th><th>Permanent ID</th></tr></thead><tbody id="rows"></tbody></table></div>
<h2>Construction samples for all 25 sporting nationalities</h2><p>These samples force nationality for review. They do not impose minimum representation in the random populations.</p><div id="examples"></div>
<h2>Editorial naming options</h2><p>Actual policy-selected samples after forcing nationality; these do not impose population quotas. South Africa: 70% existing / 30% English. Canada: 85% English / 15% French-Canadian. <a href="editorial-refinement.md">Refinement closeout and before/after examples</a>.</p><div id="editorial-examples"></div><h2>Scope and provenance</h2><p>18 coherent profiles; given/family fields retain meaning. Common-name tiers are editorial; no demographic or cohort frequencies are claimed. Chinese/Korean display is family-first; Japanese uses international given-first romanization. Review Thai/Indian romanization and regional detail carefully.</p><p><a href="naming-catalogue.md">Resource counts and content limitations</a> · <a href="nationality-weights.md">Candidate weights and evidence limitations</a> · <a href="content-provenance.json">Pinned provenance and hashes</a> · <a href="handover.md">Implementation handover</a></p>
<script type="application/json" id="content">__PAYLOAD__</script><script>
const {data,generated,statistics}=JSON.parse(document.getElementById('content').textContent);const nations=new Map(data.nationalities.map(n=>[n.id,n]));const seed=document.getElementById('seed'),nation=document.getElementById('nation'),search=document.getElementById('search');
const escape=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const flag=n=>'<img alt="" src="../../frontend/public/flags/'+escape(n.flag)+'.svg">';
generated.populations.forEach(p=>seed.add(new Option(p.seed,p.seed)));data.nationalities.filter(n=>n.weight>0).sort((a,b)=>a.label.localeCompare(b.label)).forEach(n=>nation.add(new Option(n.label,n.id)));
function render(){const p=generated.populations.find(p=>p.seed===Number(seed.value));const q=search.value.normalize('NFD').replace(/[\\u0300-\\u036f]/g,'').toLowerCase();const rows=p.golfers.filter(g=>(!nation.value||g.nationality===nation.value)&&(!q||(g.name+' '+g.hometown).normalize('NFD').replace(/[\\u0300-\\u036f]/g,'').toLowerCase().includes(q)));document.getElementById('summary').textContent=rows.length+' displayed · seed '+p.seed+' · '+p.unique+' unique full names of 640 · no repeated full-name assignments';document.getElementById('rows').innerHTML=rows.map(g=>{const n=nations.get(g.nationality);return '<tr><td>'+escape(g.name)+'</td><td>'+flag(n)+escape(n.label)+'</td><td>'+escape(g.namingOption)+'</td><td>'+g.age+'</td><td>'+escape(g.hometown)+'</td><td><small>'+escape(g.id)+'</small></td></tr>'}).join('')}
seed.onchange=nation.onchange=search.oninput=render;render();
document.getElementById('examples').innerHTML=data.nationalities.filter(n=>n.weight>0).map(n=>'<article><h3>'+flag(n)+escape(n.label)+' <small>'+escape(n.id)+'</small></h3><ul class="examples">'+generated.examples[n.id].map(x=>'<li>'+escape(x)+'</li>').join('')+'</ul></article>').join('');
document.getElementById('editorial-examples').innerHTML=Object.entries(generated.editorialExamples).map(([option,rows])=>'<article><h3>'+escape(option)+'</h3><ul class="examples">'+rows.map(x=>'<li>'+escape(x.name)+' <small>'+escape(x.hometown)+'</small></li>').join('')+'</ul></article>').join('');
</script></html>'''
write('review.html',review.replace('__PAYLOAD__',payload))
write('flag-library.md','''# Local flag library

271 unmodified 4×3 SVG assets from flag-icons v7.5.0, commit `7aa5b2bdddd570ece62c812c0cb588ccdc099e2e`. [Pinned source](https://github.com/lipis/flag-icons/tree/7aa5b2bdddd570ece62c812c0cb588ccdc099e2e/flags/4x3), [MIT notice](licenses/FLAG-ICONS-LICENSE.txt). Licence and provenance are also bundled in `frontend/public/flags` so deployed copies retain the notice. Source hashes are recorded and all imported SVGs were parsed and byte-checked against the downloaded pinned resources. No runtime CDN/package is required.

`NationalityFlag` renders a consistent-height containment box without stretching/cropping the SVG. These are the upstream standardized 4×3 assets, not a claim that every country's legal flag ratio is 4×3. All 26 supported identifiers have assets; broader asset coverage grants no new AI/human eligibility. `localFlagAsset` allows future controlled reuse of the wider collection. Unknown identifiers and load failures use neutral accessible presentation. `DEU` is a presentation alias for legacy `GER`; no staff generation changes were made.

## Northern Ireland candidate

The selected unmodified `gb-nir.svg` is the Ulster Banner sporting convention: white field, red cross, star/hand/crown. It is used here as an individual professional-golf sporting flag, not as an official sovereign national flag or as a substitute for Ireland's tricolour. [PGA TOUR identifies Northern Ireland separately](https://www.pgatour.com/pages/players/international); [reporting on golf's Northern Ireland flag convention](https://www.irishnews.com/news/2016/04/08/news/golf-body-u-turn-over-masters-leadership-flag-listing-478531/) and [the distinction from an official flag](https://www.belfasttelegraph.co.uk/comment/opinion/why-stars-are-aligning-for-a-new-flag-of-northern-ireland/a/112170036.html) informed this candidate. Olympic/team representation has different contexts and is not being generalized here. Owner convention/artwork acceptance is pending. No new artwork was invented.

No browser visual verification was performed. Inspect flags in the local review and owner application checks, especially Northern Ireland and the three other UK home nations. Future venue/tournament/commercial/sponsor integrations are not included.
''')
print('Refreshed naming review, counts and provenance; unrelated documents preserved.' if NAMING_ONLY else 'Refreshed full review documentation.', 'Verified',len(flags),'unchanged SVG assets.')
