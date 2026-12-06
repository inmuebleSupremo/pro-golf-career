# Pro Golf Career
## Broadcast End-of-Event Presentation — Design Specification

**Status:** Design specification prepared for owner approval; owner authorisation to proceed to OpenSpec is to be supplied in the handover.  
**Development baseline:** `develop` — `6bcb7b1`  
**Workstream:** Broadcast end-of-event presentation

This Markdown document records the agreed creative direction and the previously proposed nineteen-section design specification. The written requirements control over illustrative concept content. Repository technical details remain subject to the focused discovery already performed by Codex.

## 1. Purpose

Replace the existing tournament conclusion presentation with a premium, full-screen sporting experience that provides appropriate recognition of the player's tournament performance. Belong to the same visual family as the approved broadcast between-round experience while possessing a distinct emotional purpose.

**Quiet while playing, expressive at meaningful moments.**

The tournament conclusion is about achievement, reflection and sporting closure, not a career management dashboard.

## 2. Fundamental design principles

- The player's sporting achievement is the principal story.
- Tournament identity is a central visual ingredient.
- Presentation responds to both player achievement and tournament prestige.
- Routine conclusions remain efficient and satisfying throughout a long career.
- Exceptional achievements receive exceptional recognition.
- Sporting information must be accurate and authoritative.
- Existing tournament mechanics, progression and persistence boundaries remain unchanged.
- Previously approved application surfaces must be visually preserved.

## 3. Full-screen presentation

Use a dedicated full-screen presentation, following the established between-round experience. Do not display the standard application sidebar, career management header, persistent bankroll/ranking indicators or unrelated navigation and management controls.

Preserve the existing ability to leave the pending event and return to the career interface, using an appropriately restrained navigation control. The experience should feel like a temporary departure from the career management interface into a premium sporting broadcast.

## 4. Visual architecture

Use one shared presentation architecture with outcome-sensitive and prestige-sensitive variants.

**Tournament identity:** prominent approved tournament emblem; tournament name; authoritative tour/event classification; course and geographic information where available; quiet season/week context; restrained event-completion designation.

**Hero result:** dominant editorial result headline; player identity where appropriate; final position or missed-cut status; final relative-to-par score; relevant sporting context; prize money allocation; contextual milestone recognition where supported.

**Tournament performance:** compact broadcast scoring graphic displaying individual completed rounds and cumulative score.

**Final standings:** dedicated compact leaderboard showing leading competitors and ensuring the human player remains visible.

**Completion action:** clearly accessible Finish Event action integrated into the overall composition.

The relative prominence of these elements may vary by outcome. Do not force every outcome into an identical rectangular card arrangement.

## 5. Existing visual assets

Reuse the four approved cinematic biome photographs: Parkland / Woodland, Links, Heathland and Desert. Use the established premium photographic selection architecture and fallback behaviour.

Reuse the forty approved tournament emblems through the existing shared emblem component and authoritative permanent catalogue mapping. Preserve original artwork, transparency, proportions and individual identities. The conclusion may display emblems at a significantly larger size than other surfaces.

Generated concept artwork is representative only, and must not replace approved production assets. No new photographic or emblem production is required.

## 6. Visual language

Maintain continuity with the approved between-round presentation through editorial Newsreader headline typography, established supporting sans-serif typography, prominent readable scoring figures, dark translucent information surfaces, fine dividers, controlled decorative detailing, restrained champagne-gold accents, cinematic photographic framing, compact sporting graphics and generous but proportionate negative space.

Avoid excessive card nesting, ornamental clutter, generic trophy illustrations, artificial metallic effects and unnecessary repetition of victory language. The photograph should remain a meaningful component rather than being almost entirely obscured by panels.

## 7. Outcome-sensitive presentation

### 7.1 Missed cut

**Intended feeling:** Reflection and unfinished business.

Use a subdued atmospheric treatment, neutral ivory typography and minimal decorative emphasis. Present missed-cut status clearly without aggressive failure styling or punitive language.

Prioritise missed-cut status, score at elimination, completed rounds, cut-line score and deficit where authoritative, completed/unplayed round distinctions, eventual tournament winner and final standings. Clearly distinguish the player's elimination score from scores of competitors who completed the tournament. Do not compare a two-round elimination score against the winner's four-round total as an ordinary stroke deficit.

### 7.2 Ordinary completed tournament

**Intended feeling:** Professional closure.

Balanced, neutral broadcast treatment. Prioritise final position, final score, sporting context, prize money and round performance. The experience should remain attractive and efficient after hundreds of tournament appearances.

### 7.3 Strong non-winning finish

**Intended feeling:** Satisfaction and encouragement.

Use the standard conclusion composition with modest additional positive emphasis. Top-10, podium and runner-up recognition may be presented where supported by authoritative results. Do not use victory visual language.

### 7.4 Tournament victory

**Intended feeling:** Accomplishment and recognition.

Use a prominent Champion headline, increased emblem prominence, warmer atmospheric treatment and restrained celebratory gold detailing. Prioritise tournament identity, player identity, Champion headline, winning score, winning margin or playoff context, prize money, round performance and relevant milestone recognition.

The celebration should derive primarily from the tournament's individual identity and the player's achievement.

## 8. Tournament prestige

Tournament prestige and player achievement are independent dimensions. A prestigious tournament retains its sporting identity regardless of the player's result.

| Event classification | Victory treatment |
| --- | --- |
| Development Tour | Warm, personal accomplishment |
| Regular Pro Tour | Formal professional recognition |
| Signature event | Elevated prestige and stronger identity; enhanced Pro Tour treatment |
| Major championship | Monumental, career-defining recognition |
| Pro Tour Championship | Distinguished conclusion to the sporting calendar |

**Major championships:** May use a more ceremonial composition, larger emblem, stronger editorial typography and increased atmospheric emphasis. Where supported, recognise significant achievements such as a first major championship victory. Preserve access to round performance, prize money and standings. Prestige comes from scale, restraint and composition, not simply more decoration.

**Pro Tour Championship:** Give the season-ending tournament a distinctive, conclusive presentation. Do not imply that winning automatically makes the player season champion, world number one or winner of any separate season-long competition. Such recognition must be independently supported by authoritative state.

## 9. Sporting information requirements

| Information | Requirement |
| --- | --- |
| Tournament name | Required |
| Permanent tournament emblem | Required where available |
| Event classification | Required where available |
| Course and location | Where available |
| Season and week | Required |
| Player identity | Required within result or standings |
| Final position | Required for completed finishes |
| Tied position notation | Required where applicable |
| Victory status | Required where applicable |
| Missed-cut status | Required where applicable |
| Relative-to-par score | Required |
| Individual round scores | Required |
| Scheduled and completed rounds | Required for accurate presentation |
| Winning margin | Where applicable |
| Shots behind winner | Where applicable |
| Cut-line context | Where authoritative |
| Playoff recognition | Where authoritative |
| Prize money allocation | Required |
| Final standings | Required |
| Career milestone recognition | Conditional |

Do not invent information or infer tournament classification from event names or emblem artwork. Omit unavailable optional information gracefully without unnecessary empty panels.

## 10. Scoring and sporting edge cases

**Ties:** Conventional golf notation, e.g. T6 in standings and Tied 6th in editorial copy.

**Playoffs:** Distinguish a confirmed playoff winner from competitors sharing the same regulation score. Use explicit playoff recognition only where authoritative. Never present a zero-stroke winning margin as an ordinary outright victory.

**Round performance:** Use actual scheduled round count and completed round data; do not hardcode four rounds. Unplayed rounds are not even-par rounds or zero scores.

**Missed cuts:** Identify the player's score as completed participation, not a full tournament score. Compare against the corresponding cut line where available.

**Final standings:** Retain leading-competitor and player-inclusive behaviour. If outside the leading ten, preserve the player's result through a distinct additional row or equivalent presentation. Clearly identify champion and human player.

## 11. Prize money and career recognition

Sporting prize allocation is established before Finish Event and may be displayed in the conclusion. Do not imply it has already been credited. Use wording such as Prize Money or Tournament Prize, with unobtrusive clarification of finalisation timing where needed.

Outside required content: updated bankroll, post-event world ranking, event-attributed rank movement, committed tour points, newly unlocked achievements and definitive qualification or promotion implications. These become authoritative during or after finalisation.

**Selective milestone recognition:** Recognise a small number of significant achievements where existing career history supports them reliably. Preferred candidates are first professional tournament victory, first Pro Tour victory, first major championship victory and new career-best finish. Base recognition on the confirmed result and existing history. Do not introduce a new achievement/milestone persistence system. Omit recognition if reliable support requires disproportionate additional work. Display only the most meaningful applicable milestone.

## 12. Animation and atmosphere

| Outcome | Motion direction |
| --- | --- |
| Missed cut | Simple, quiet appearance |
| Ordinary finish | Subtle broadcast reveal |
| Strong finish | Slight positive emphasis |
| Development or Pro Tour victory | Elegant emblem and result entrance |
| Signature victory | Elevated celebratory emphasis |
| Major or championship victory | More ceremonial but restrained reveal |

Photographic colour treatment, overlays and illumination may vary by outcome. Use existing photography, not separate celebratory or subdued photographs. Avoid confetti, fireworks, intrusive particles, repetitive pulsing, excessive lens flares and forced celebration sequences. All actions must remain immediately available. Respect existing reduced-motion preferences and accessibility conventions.

## 13. Responsive design

Reorganise rather than merely scale down desktop.

**Desktop:** Principal acceptance viewport approximately 1360 × 625. Predominantly horizontal composition with hero and supporting standings. Essential information and Finish Event accessible without page scrolling at acceptance viewport. Contained scrolling for secondary detail where necessary.

**Tablet:** Spacious, intelligently reorganised presentation. Portrait may stack hero, round performance and standings; landscape may retain desktop relationship where space permits. Preserve readable typography and accessible actions.

**Mobile portrait:** Achievement-led vertical composition. Prioritise emblem/identity, hero result, final score, essential sporting context, prize allocation and Finish Event. Round performance and standings may use accessible expandable sections. Contextual milestones may remain visible. Avoid forcing the complete desktop leaderboard into the initial viewport.

**Mobile landscape:** Compact, height-sensitive broadcast composition. Identity, result, score and essential sporting context must remain clearly visible. Provide accessible standings and round details through compact or contained presentation. Finish Event must remain readily accessible. The concept board is not sufficient evidence of the final landscape arrangement; explicit implementation and owner browser acceptance are required.

**General:** No horizontal overflow, inaccessible completion action, overlapping or clipped essential information. Appropriate touch targets, readable typography and contrast, safe handling of long tournament/player names, graceful optional-data handling and safe-area consideration. Avoid rigid layouts that only work at the reference viewport.

## 14. Tournament finalisation and persistence

Preserve the distinction between completed sporting result and finalised career event. The conclusion appears while the completed tournament is pending finalisation. Additional data access should expose existing authoritative sporting results through a focused read-only projection. Do not duplicate prize calculations, scoring rules or domain logic in the frontend.

Finish Event must preserve existing completion locking and duplicate protection, conflict-protected recovery autosaving, ambiguous-response reconciliation, completed-but-unsaved handling, manual retry restrictions, return to Central Hub, Season Review transition where applicable, and ability to leave the pending result and finish through the Hub.

Preserve same-session conclusion restoration. A new durable conclusion save checkpoint is out of scope. Approved between-round checkpoint behaviour remains unchanged.

## 15. Visual reference interpretation

Retain the comparative desktop and responsive design references. They establish visual language, composition, hierarchy, outcome-sensitive atmosphere, prestige differentiation and responsive direction.

Generated references contain illustrative scores, prize amounts, artwork and other contextual information. They are not authoritative sporting data, new tournament identities or required game mechanics. Where a reference conflicts with this specification, this specification takes precedence.

Use existing approved between-round references as the primary source for established application styling conventions. Do not redesign the between-round screen.

## 16. Visual preservation

Follow existing frontend visual-preservation instructions. Retain approved design references in the repository. After implementation retain actual owner-approved browser screenshots covering representative outcomes and responsive arrangements. Use proportionate focused responsive regression tests where appropriate. Source-level automated checks do not replace owner-controlled visual acceptance. Intentional departures require explicit owner approval. Do not silently regenerate, simplify or reinterpret settled creative decisions.

## 17. Acceptance coverage

Representative scenarios: missed cut; ordinary completed finish; tied finish; strong non-winning finish; Development Tour victory; Pro Tour victory; Signature prestige treatment; major victory; Pro Tour Championship victory; playoff result; player outside leading ten; missing optional identity or sporting information; reduced-motion behaviour.

Cover desktop, tablet, mobile portrait and mobile landscape proportionately. Verify conclusion and completion flow for manually played and simulated tournament paths. Preserve existing recovery behaviour and season-boundary transitions. Use focused automated verification, not unrelated regression audits.

## 18. Scope exclusions

No new gameplay mechanics, tournament progression rules, scoring/difficulty calibration, tournament catalogue identities, photography/emblem assets, save-format changes, achievement systems, Hub redesign, Career Records redesign, tournament introduction screens, changes to approved between-round presentation, or changes to existing branding surfaces. Material dependencies outside scope require separate discussion and owner approval.

## 19. Future development candidate

**Post-event career progression feedback.** Consider restrained visual and animated recognition of newly applied career consequences when returning to the Central Hub after tournament finalisation: bankroll changes, world ranking movement, season wins, career milestones and newly unlocked achievements. Strengthen the connection between sporting achievement and career progression. Preserve this observation in canonical project status/development candidate backlog during closeout. Do not implement as part of this workstream.

---

**Intended delivery:** A frontend-led presentation redesign supported by a proportionate authoritative finished-event read projection, without changing existing sporting mechanics, career progression or persistence boundaries.
