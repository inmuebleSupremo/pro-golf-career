## 1. Authoritative finished-event read

- [x] 1.1 Add a nullable, owner-scoped finished-event GraphQL query and application DTO mapped from the pending DONE `PlayableEvent`, pinned event identity/format, and completed `TournamentResult`; keep reads side-effect free and REVIEW-only data separate.
- [x] 1.2 Include winner/player identities, final competition positions and tie facts, completed player rounds versus scheduled rounds, cut result, prize allocation and coherent final standings. Expose explicit playoff facts only where the completed event supports them reliably.
- [x] 1.3 Add focused backend projection/lifecycle checks for DONE versus ROUND/REVIEW/PLAYOFF/off-event; missed cut, ties, outright and playoff result, prize and read-only behaviour. Preserve sim purity and existing finalisation semantics.

## 2. Broadcast conclusion presentation

- [x] 2.1 Update the typed frontend operation and generated types, then replace only the existing `EventComplete` composition with the full-screen conclusion using the approved photo fallback chain, shared emblem resolver, authoritative identity, outcome/prestige styling and retained Career exit.
- [x] 2.2 Show accurate hero result, round performance, prize allocation and player-inclusive final standings. Handle missed-cut score scope, ties, outright margins and supported playoff context; show at most one reliable milestone and omit unsupported optional facts.
- [x] 2.3 Implement accessible, restrained, reduced-motion-aware atmosphere and distinct missed-cut, ordinary/strong, Development/Pro/Signature, major and Pro Tour Championship treatments. Keep Finish Event immediately actionable and reuse its existing pending, error and recovery controls.

## 3. Responsive and preservation checks

- [x] 3.1 Adapt desktop near 1360 × 625, tablet, mobile portrait and short mobile landscape. Keep essential information and Finish Event accessible without ordinary desktop page scrolling or horizontal overflow; provide contained/expandable secondary details and an accessible exceptional-viewport fallback.
- [x] 3.2 Add proportionate focused frontend checks for representative outcomes, missing identity/artwork, ties, playoff/cut copy, player below leaders, long names, reduced motion and responsive CSS contracts. Verify manual and simulated conclusion routing, Hub exit/Finish, season-boundary handoff and ambiguous-response/completed-unsaved safeguards without expanding into unrelated suites.
- [x] 3.3 Compare any shared layout or viewport calculations with the approved between-round baseline; preserve that screen and the existing Hub, Schedule and Career Records branding surfaces. Keep all supplied concept files unchanged.

## 4. Owner acceptance and closeout

- [x] 4.1 Hand off representative desktop, tablet, mobile portrait and mobile landscape cases for owner-controlled Docker/browser E2E and visual acceptance, including missed cut, ordinary/tied/strong finish, each victory prestige, playoff, player below leaders, absent optional data and season-boundary completion.
- [x] 4.2 Retain actual owner-approved browser captures alongside the supplied design package after acceptance; distinguish them from generated concepts. Record any approved departure explicitly.
- [x] 4.3 After owner acceptance, update the relevant canonical specs and `docs/project-status.md`, including the deferred post-event Hub career-progression-feedback candidate; validate and archive the OpenSpec change only at the authorised closeout stage. Leave Git operations to the owner.

**Acceptance reconciliation, 7 December 2026:** the owner accepted the final Queen City tied-28th desktop/mobile portrait and Prairie State tied-27th desktop captures. Earlier iterative browser reviews covered other ordinary/strong finishes, Development and Signature victories, a Development Tour Championship victory, missed cuts and mobile portrait. The final victory-specific numeric/overflow correction has focused automated evidence without a later victory browser capture. Major victories, every prestige variant, playoffs, tablet, short mobile landscape and every listed edge case were not independently browser-verified on the final build; the owner explicitly accepted those limits. Three final browser images and all seven creative concepts are retained. The older Signature victory interim image was absent at closeout and could not be renamed/retained; the owner authorised closeout with that documented evidence gap. The canonical specification update and archive are the final OpenSpec action in this task.
