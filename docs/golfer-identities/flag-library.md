# Local flag library

**Final acceptance, 16 December 2026:** this content/implementation is owner-accepted at the agreed workstream scope, including GI-01/GI-02. Earlier candidate/pending wording below records the original evidence; no new content review is required. [Final closeout](final-closeout.md).

271 unmodified 4×3 SVG assets from flag-icons v7.5.0, commit `7aa5b2bdddd570ece62c812c0cb588ccdc099e2e`. [Pinned source](https://github.com/lipis/flag-icons/tree/7aa5b2bdddd570ece62c812c0cb588ccdc099e2e/flags/4x3), [MIT notice](licenses/FLAG-ICONS-LICENSE.txt). Licence and provenance are also bundled in `frontend/public/flags` so deployed copies retain the notice. Source hashes are recorded and all imported SVGs were parsed and byte-checked against the downloaded pinned resources. No runtime CDN/package is required.

`NationalityFlag` renders a consistent-height containment box without stretching/cropping the SVG. These are the upstream standardized 4×3 assets, not a claim that every country's legal flag ratio is 4×3. All 26 supported identifiers have assets; broader asset coverage grants no new AI/human eligibility. `localFlagAsset` allows future controlled reuse of the wider collection. Unknown identifiers and load failures use neutral accessible presentation. `DEU` is a presentation alias for legacy `GER`; no staff generation changes were made.

## Northern Ireland candidate

The selected unmodified `gb-nir.svg` is the Ulster Banner sporting convention: white field, red cross, star/hand/crown. It is used here as an individual professional-golf sporting flag, not as an official sovereign national flag or as a substitute for Ireland's tricolour. [PGA TOUR identifies Northern Ireland separately](https://www.pgatour.com/pages/players/international); [reporting on golf's Northern Ireland flag convention](https://www.irishnews.com/news/2016/04/08/news/golf-body-u-turn-over-masters-leadership-flag-listing-478531/) and [the distinction from an official flag](https://www.belfasttelegraph.co.uk/comment/opinion/why-stars-are-aligning-for-a-new-flag-of-northern-ireland/a/112170036.html) informed this candidate. Olympic/team representation has different contexts and is not being generalized here. Owner convention/artwork acceptance is pending. No new artwork was invented.

No browser visual verification was performed. Inspect flags in the local review and owner application checks, especially Northern Ireland and the three other UK home nations. Future venue/tournament/commercial/sponsor integrations are not included.
