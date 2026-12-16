# Naming catalogue — editorial candidate

**Final acceptance, 16 December 2026:** this content/implementation is owner-accepted at the agreed workstream scope, including GI-01/GI-02. Earlier candidate/pending wording below records the original evidence; no new content review is required. [Final closeout](final-closeout.md).

Open [review.html](review.html) locally to search actual generated populations, switch seed/country, inspect ages and flags, and review construction samples for every sporting nationality. It is an offline review document outside the production interface. [Raw generated output](generated-populations.json), [statistics](content-statistics.json), [provenance](content-provenance.json).

## Actual resource counts

| Shared naming resource | Sporting options using it | Given names | Family components |
|---|---|---:|---:|
| anglophone | USA, ENG, AUS, ZAF (30% option), CAN (85% option), NZL | 237 | 270 |
| scottish | SCO | 249 | 111 |
| irish | IRL, NIR | 253 | 103 |
| welsh | WAL | 255 | 50 |
| fr | FRA, CAN (15% option) | 95 | 167 |
| de | GER | 113 | 1688 |
| it | ITA | 92 | 2170 |
| sv | SWE | 72 | 100 |
| da | DNK | 83 | 109 |
| nb_NO | NOR | 84 | 102 |
| nl | NLD | 110 | 135 |
| spanish | ESP, ARG, MEX | 94 | 649 |
| japanese | JPN | 134 | 120 |
| korean | KOR | 100 | 50 |
| chinese | CHN | 100 | 70 |
| indian | IND | 114 | 92 |
| thai | THA | 110 | 110 |
| afrikaans | ZAF (70% option) | 121 | 93 |

There are 2,416 given-name entries and 6,189 family-component entries across 18 profiles, with sharing shown above. These sums count entries across profiles, not globally unique personal names. Family compounds can create additional full strings. There are 269 nationality-specific locality entries. GBR has no new-AI eligibility and protected humans receive no invented hometown.

## Actual generation review

The same initial population generator/policy and seed coordinate used by production bootstrap generated 640 AI identities at each seed, without running tournament play:

| Seed | Golfers | Unique full names | Repeated full-name assignments | Distinct given names | Distinct family strings |
|---:|---:|---:|---:|---:|---:|
| 7 | 640 | 640 | 0 | 379 | 414 |
| 42 | 640 | 640 | 0 | 374 | 410 |
| 2026 | 640 | 640 | 0 | 376 | 411 |

Repeated common components are intentional. The review JSON records per-country counts; they are not quotas. These are a small sample, not a guarantee of zero collisions under every imaginable future roster. A bounded identity-only retry prevents practical active-full-name collisions and never renames incumbents. Migration also reserves protected and established identities.

## Representative construction samples

These examples force the stated nationality to make every construction profile reviewable, independently of whether that nationality occurred in a particular 640-person seed. The full actual populations remain available above.

| Sporting nationality | Construction samples |
|---|---|
| United States | Stuart Brady; Cameron Wilson; Warren Price; Benjamin Robinson |
| England | Victor Harris; Warren Bradley; Alan Coleman; Samuel Phillips |
| Japan | Shingo Kikuchi; Yuta Matsumura; Akira Kato; Teppei Maruyama |
| Australia | Jonathan Ross; Nicholas Chambers; Justin McCarthy; Luke Norman |
| South Africa | Andries de Bruyn; Gerhard Botha; Luan Kemp; Piet Maree |
| South Korea | Lim Seong-jun; Cho Jun-woo; Kim Do-yun; Lee Seung-woo |
| Sweden | Björn Eriksson; Erik Karlsson; Karl Johansson; Jonas Johansson |
| Spain | Iván Cano; Fabián González Márquez; Sergio Ramírez; Emilio Garrido |
| France | Édouard André; Maxime Bernard; Sébastien Martin; Hugo Girard |
| Canada | Richard Robinson; Vincent Martin; Stanley Cooper; Michael Day |
| Denmark | Jens Jensen; Niels Nielsen; Jens Christensen; Erik Nielsen |
| Scotland | Gerald Smith; Clayton Somerville; Derek Robertson; Struan McArthur |
| Ireland | Andrew Whelan; Reece Maher; Ronald McGrath; Guy O'Connor |
| New Zealand | Stuart Bishop; Harley Ward; Taylor Randall; Tom Dean |
| Germany | Michael Klein; Walter Lehmann; Kevin Lang; Benjamin Krause |
| Italy | Luigi Ferrari; Marco Rizzo; Alessandro Rossi; Matteo Gallo |
| Thailand | Phanuwat Pongpan; Kritsada Phrommee; Nattapong Chotiphan; Somsak Phromsri |
| India | Yash Sethi; Shankar Sarkar; Varun Nair; Gaurav Apte |
| China | Zhang Weifeng; Liu Yunlong; Sun Zixuan; Meng Jiawei |
| Argentina | Juan José García; Bruno del Río Rubio; Xavier Gil; Emilio Márquez de la Fuente |
| Mexico | Julio Peña; Juan Manuel Reyes González; Joaquín Nieto; Fabián Fernández |
| Norway | Espen Henriksen; Viktor Andersen; Per Henriksen; Oliver Berg |
| Netherlands | Matthijs van Dijk; Joost van Dijk; Roel Wagenaar; Thomas Jansen |
| Northern Ireland | Tomás Ryan; Frank Daly; Thomas Kelly; Tim Quinn |
| Wales | Leo Roberts; Daniel Lewis; Jackson Price; Clayton Jones |

## Editorial refinement — 16 December 2026

The 18 shared resources now support coherent country-level options without duplicated libraries or persistent demographic fields. South Africa retains its existing Afrikaans-led option at 70%, with 30% English-language names. Canada is 85% English / 15% French-Canadian. These are editorial probabilities, not measured population shares or quotas.

| Nationality | Naming option | Shared resource | Editorial share | Second-family draw |
|---|---|---|---:|---:|
| ZAF | south-african-afrikaans | afrikaans | 70% | 0% |
| ZAF | south-african-english | anglophone | 30% | 0% |
| CAN | canadian-english | anglophone | 85% | 0% |
| CAN | canadian-french | fr | 15% | 0% |
| USA | american-english | anglophone | 100% | 0% |
| ENG | english | anglophone | 100% | 0% |
| AUS | australian-english | anglophone | 100% | 0% |
| NZL | new-zealand-english | anglophone | 100% | 0% |
| ESP | spanish-spain | spanish | 100% | 40% |
| ARG | spanish-argentina | spanish | 100% | 15% |
| MEX | spanish-mexico | spanish | 100% | 30% |

All component overrides are absolute weights on existing shared entries; unspecified entries retain their base weights. Spain/Argentina/Mexico share one resource with local given/family preferences and 40%/15%/30% second-family draws. Successful two-family output is slightly less frequent because equal/overlength components are declined. Compound given names remain curated entries with modest regional weights, not independently mixed fragments. All retain given-first sporting presentation. USA/England/Australia/English Canada/New Zealand keep shared anglophone breadth with small country overrides; Scottish/Irish/Welsh profiles are unchanged.

The French-Canadian option favours the existing Québec, Sherbrooke and Trois-Rivières localities at weight 4 each, with the nine other Canadian towns at weight 1 (57.14% combined Québec expectation within this option). English Canada retains equal locality weights, including those three towns. Neither names nor towns exclusively determine the other.

| Naming option | Actual policy-selected construction samples (hometown) |
|---|---|
| south-african-afrikaans | Johan Nel (Somerset West); Thomas Fourie (Pretoria); Zander Coetzee (Worcester); Christo Bezuidenhout (Bloemfontein) |
| south-african-english | Henry Smith (Pretoria); Malcolm Blake (George); Joshua Reynolds (Mossel Bay); Harry Bolton (Somerset West) |
| canadian-english | David Harding (Kingston); Clark Duncan (Trois-Rivières); Edmund Henderson (Ottawa); Malcolm Watson (Halifax) |
| canadian-french | Aurélien Gauthier (Ottawa); Matthieu Bélanger (Sherbrooke); Pierre Garnier (Edmonton); Damien Tremblay (Sherbrooke) |
| american-english | Brandon Wheeler (Madison); Daniel Burns (Sacramento); Russell Jones (Raleigh); Andrew Harvey (Jacksonville) |
| english | Ewan West (York); Joshua Riley (Exeter); Keith Carroll (Guildford); Carter Martin (Lincoln) |
| australian-english | Ian Morris (Toowoomba); Leo Hayes (Coffs Harbour); Quentin Gould (Coffs Harbour); James Parsons (Ballarat) |
| new-zealand-english | Charles Morris (Wellington); Ralph Brown (Napier); Morgan Hall (Tauranga); Adam Banks (Wellington) |
| spanish-spain | Tomás Gil Santana (Málaga); Samuel Benítez (Valencia); Borja Gómez (Alicante); Nicolás Gutiérrez (Girona) |
| spanish-argentina | Patricio Iglesias (Córdoba); Daniel Salinas (Mar del Plata); Jaime Martínez (Buenos Aires); Diego Martín (Rosario) |
| spanish-mexico | Lorenzo Castro (Puebla); Rodrigo López (Morelia); Juan José Pérez Pascual (Querétaro); José Manuel González Díaz (Querétaro) |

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
