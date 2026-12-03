## 1. Round-review phase and guarded progression

- [x] 1.1 Add an authoritative review phase reached only after an eligible completed regulation round, same-round AI field resolution and any due cut evaluation; preserve missed-cut, final-round and playoff paths.
- [x] 1.2 Add expected-review Begin Next Round semantics with repeat-safe, stale-request and concurrent-action handling. Prevent shots and Sim Shot/Hole/Round from crossing review; keep Sim Event uninterrupted.
- [x] 1.3 Add focused engine/service tests for manual, Sim Hole, Sim Round, Sim Event, cut/no-cut context, missed cut, final round, playoff, duplicate Begin and unchanged scoring.

## 2. Review contract and bounded persistence

- [x] 2.1 Expose explicit play phase, review DTO and guarded Begin mutation through schema, app mapping and typed frontend operations. Include actual event format, round cards, standings, ties, leader gap, cut state and temporal labels.
- [x] 2.2 Implement an optional review-only pending-event world snapshot with paused week cursor and `committedThisWeek`; restore field/standings/player evidence by identity without replay, with strict validation and historical null fallback.
- [x] 2.3 Permit explicit named-career saving only at the review boundary, preserving save CAS, autosave lineage/generation and legacy recovery protections. Keep current automatic autosave timing and all other pending-event save restrictions.
- [x] 2.4 Add focused save/load continuation, completed card/achievement, season/week, size, corruption/version, existing-career, conflicting-save, failed-save and lost-response checks. Stop and seek scope review if review-only restoration proves disproportionate.

## 3. Approved responsive presentation

- [x] 3.1 Implement the approved immersive review composition and deterministic factual headlines using authoritative review data and established design tokens/controls; retain upper-left safe exit and text-brand fallback.
- [x] 3.2 Add contained completed-round Scorecard and Full Leaderboard access, a guarded Begin action, truthful Save & Return/leave behavior and fresh-state reconciliation after ambiguous responses.
- [x] 3.3 Reuse scene selection and fallback; integrate only separately owner-approved wide assets if supplied. Preserve majors and historical course-family mapping. No SVG logo collection is required.
- [x] 3.4 Add focused frontend state, score/standing, panel, exit, failure, refresh and responsive-layout checks. Preserve unrelated gameplay stage framing and existing in-play HUD/scorecard.

## 4. Integration and acceptance

- [x] 4.1 Run proportionate focused backend tests including `ArchitecturePurityTest`, frontend tests, GraphQL codegen/typecheck and targeted lint; validate this OpenSpec change strictly. Account for the documented eight unrelated backend assertions.
- [x] 4.2 Have the owner perform Docker startup, integrated browser E2E and visual acceptance at approximately 1360 × 625, short desktop, tablet, mobile portrait/landscape, enlarged text and reduced motion. Check no normal page scroll or horizontal overflow, detail-panel containment, and approved-reference fidelity.
- [x] 4.3 After owner acceptance, update the canonical project status and OpenSpec closeout as a separately authorized step; the owner handles Git integration through SourceTree.

Intermediate owner acceptance checkpoint (3 December 2026): core progression, simulation, cut handling, Save & Return, backend-restart checkpoint restoration and desktop/mobile/tablet responsiveness passed owner browser E2E. F01 review retrieval, F02 round-history completeness and the scoped visual refinements were corrected after that pass and awaited owner retesting at that stage. Playoff browser verification remains deferred until a natural playoff; focused automated verification exists. Final visual acceptance followed later, as recorded below.

Approved photography checkpoint (3 December 2026): four owner-supplied 1672 × 941 photographs were converted without crop or upscale to review-only WebP assets and associated with Parkland/Woodland, Links, Heathland and Desert. Known-family majors use the new image with the previous major/scene fallback chain; unsupported and legacy families retain existing imagery. Focused asset and review verification is recorded in `docs/project-status.md`. Owner browser crop, contrast and final visual acceptance followed later, as recorded below.

Final owner acceptance (3 December 2026): tournament progression, simulations, cut handling, explicit review checkpoints and restoration, responsive behavior, F02 complete round history, targeted visual corrections and premium photography were accepted in owner browser play across several tournaments. F01's identified cache race was corrected and regression-tested, but the original intermittent occurrence was not conclusively attributed; monitor normal play. Blue Ridge Mountain Open is authoritatively `MOUNTAIN`, so its existing deterministic mountain photograph is intentional rather than a missing premium-family mapping. Playoff browser observation remains deferred until a natural playoff; focused automated verification exists. Spring GraphQL execution remains unverified after prior stalls. The owner acceptance statement does not separately enumerate enlarged-text or reduced-motion results; no additional browser claim is made. Canonical specs and project status are updated in this closeout; the owner handles merge through SourceTree.
