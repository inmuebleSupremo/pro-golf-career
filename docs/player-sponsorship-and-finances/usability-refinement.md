# Package B functional usability refinement — 18 December 2026

## Subsequent functional closeout disposition

The owner has reviewed the refinement and authorises closure at the implemented functional scope, using the retained automated evidence. The system works well enough to proceed, but **the commercial UI/UX and visual presentation are not accepted as the intended final experience**. Warning behaviour, Finance reconciliation, narrow rendering and keyboard access are manually unconfirmed. Necessary offer/contract information is present yet dense, small and legalistic. The full owner feedback, including the disliked Hub reference, equipment naming and unexplained light logo rectangles, is recorded in [the deferred presentation handover](../commercial-presentation-review.md).

The named economic/performance gaps below now carry into D under the owner's express instruction. Tasks 6.2/6.4/6.5 can close at this limited scope; standard archive is `2026-12-18-player-sponsorship-and-finances`. This is not a claim that the missing measurements or individual manual scenarios passed. All subsequent review-pending wording and the 18-file final inventory describe the earlier refinement handover, not the completed documentation closeout. No additional application implementation or testing occurs in closeout.

## Authority and baseline

This is the owner's narrowly authorised usability follow-up, not a feature package or visual redesign. Starting branch `feature/player-sponsorship-and-finances`, HEAD `751aebe68ffba17b0786ab8958826c0261797fe5`, commit `feat(commercial): implement player sponsorship and commercial finances`, clean working tree; `develop` `8ea85a3fe44c74b95fc26a28927e3909a159f3ed`. No branch/staging/commit/merge operation is performed. Product Specification V1.2, Tournament Commercial Assignments V1.0, Package A canonical identity/presentation/boundary specifications and accepted archive, and the active B change remain governing references.

The owner reports broadly satisfactory functional browser testing. That feedback is not final B acceptance and does not individually confirm every original scenario. The refinement and its owner follow-up remain pending review.

## Scoped changes and preserved behaviour

| Files | Functional change |
|---|---|
| `frontend/src/components/career/views/sponsorships-view.tsx` | Visible annual/signing terms, dates/duration, sector, objectives and recovery conditions before offer actions, including final negotiation responses; direct opportunities anchor. Active and future status, excluded future income, progress beside targets and latest persisted concern/warning. Stable-ID links connect notices with relationships/offers. Player-facing saving language preserves blocking/retry/reload implications. |
| `frontend/src/lib/commercial/presentation.ts` | Display-only sector, lifecycle and ledger labels. No change to canonical tokens, policy or persisted records. |
| `frontend/src/components/career/views/finances-view.tsx` | Career receipts versus annual/future contract values, gross/net/recoveries and equipment/general scope explained. Consistent displayed cents for totals/transactions, with amounts and resulting funds clearly labelled. No new income split inferred from ambiguous ledger data. |
| `frontend/src/components/manage/equipment-section.tsx` | Clear sponsorship/payment labels, displayed cents and preserved sponsor/profile/manufacturer distinction. Existing gear commands, values, schedule and inventory actions unchanged. |
| `frontend/src/components/career/views/inbox-view.tsx`, `golfer-profile.tsx`, shared `CommercialSummary` | Sponsorship update wording; general-only partnership counts labelled consistently in Hub/player profile and general partners in golfer profiles. Adjacent canonical brand text uses decorative logos to avoid duplicate announcements. |
| Frontend tests | Essential terms remain visible with closed disclosures; revised/dated terms and exact command revision, future exclusion, goal progress, actual warning text after acknowledgement, unique links, readable outcomes, receipt cents, equipment command and accessible brand naming. |

Existing components, semantic tokens, BrandLogo originals and navigation are retained. Longer controls wrap locally; accept labels are short with brand-specific accessible names. There is no global button/layout change or new management flow. Detailed contractual calculations remain expandable.

Backend sources/tests, GraphQL schema/operations/hooks, V9 envelope, settlement calculations/precision, receipts/revisions/locking, career state, sporting RNG, equipment mechanics, AI policy, calibration parameters, approved assets and tournament presentation are unchanged. Existing supported B V9 careers require no conversion. Display rounding does not round or alter stored equipment payment values.

The API does not expose a generally authoritative next-review date or a structured review-reason history. The UI shows supplied current goals/results and persisted sponsor messages, including their actual recovery window; it does not invent a countdown, infer immediate satisfaction changes, or reconstruct historical review facts. A richer review timeline would need a separate approved data/presentation change.

## Verification

Fresh scoped commands/results are appended to [verification-results.md](verification-results.md). No backend tests or expensive simulations are repeated: there are no backend/API/state changes to justify them. Existing command/revision, checkpoint gating and equipment action payloads are exercised by the focused frontend checks. Their backend guarantees continue to rely on the recorded implementation evidence, not a new backend run.

DOM tests cover collapsed-disclosure visibility, accessible labels/native controls and local wrapping classes. They do not measure pixel layout, actual keyboard focus behaviour or screen-reader output in a browser. Owner desktop/narrow-width confirmation remains necessary; no Codex browser automation is undertaken.

## Initial economic/performance disposition

Existing results are retained; no values are retuned and no new measurement is asserted:

- Seven profiles × 32 seeds (1001–1032) × five seasonal equivalents are supplied-standing/result book fixtures, not naturally evolved World careers. Active profiles assume 90,000 equipment income annually; sporting prize income is not modelled. They cannot establish natural commercial-to-sporting income ratios.
- Peak portfolios are career maxima, not normal current sizes. Signed tier counts include renewals/history. Closures are not separately attributed to natural expiry versus early termination; satisfaction-state distributions and natural recovery durations are not measured.
- Actual Worlds use seeds 1201–1203, 16 AI plus one passive human and three three-week seasons. Passive careers continued with zero sponsorship income. Greater AI spending and changed selected bags are measured; purchase counts/category-specific spending and promotion/ranking trajectories are not.
- The World control/enabled timings (1645.09/1407.93, 1723.93/1671.05, 1578.77/1489.68 ms) are three-season totals, not individual season timings. Control uses `advanceSeason`, enabled uses week advancement/player-event completion. These single observations, on current B code with general sponsorship disabled/enabled, do not establish incremental standard-population full-season cost or speedup.
- Seed 1204 measures a separate 480-account commercial loop: 72,000 account-turns, 147.58 ms and 103,993,136 allocated bytes; no shots/I/O or matched no-op control. V9 bootstrap save size is 2,955,169 versus 3,819,551 bytes (+29.2%). This does not establish standard-calendar end-to-end overhead or long-term save growth; allocation is not retained heap.
- A controlled seed-1210 negative balance does not prevent event entry. Sponsorship loss is not proven to block participation or inevitably remove staff. No new financial restriction is introduced to manufacture pressure.

**Recommendation:** accept these explicitly as initial B diagnostics and defer full standard-calendar economic distributions, natural termination/recovery/debt/staff interactions, commercial-to-sporting income, attributable AI purchasing/progression effects, matched incremental full-season processing cost and long-term save growth to D. This is a proposed owner disposition, not an already granted waiver or completed verification. B's existing requirement for representative matched performance evidence is not silently relaxed: task 6.2 remains open until the owner explicitly accepts this named limitation/deferral or requests a bounded matched benchmark. If requested, that benchmark should use the same driver/configuration and repeated warmed seeds; it is not run in this refinement.

No concrete economic/performance defect is demonstrated that requires a mechanics change before B acceptance. Durable payments/save admission, sector safeguards and existing career continuation are B requirements and cannot be deferred to D if a defect emerges. Likewise, a reproducible unreadable decision control or hidden essential term would be a functional acceptance blocker. None is established by the completed scoped automated checks; actual rendered clarity remains for owner review.

## Outstanding owner requirements and sequencing

- **6.2:** explicitly accept or reject the above initial calibration/performance limits and D deferrals. No invented performance budget or guaranteed income band is proposed.
- **6.4:** complete the short [owner refinement exercise](browser-acceptance.md#short-functional-refinement-follow-up), recording any unexercised cases and explicit automated alternatives; grant or decline final B acceptance. Earlier broad satisfactory testing is retained as interim evidence.
- **6.5:** after approval, separately authorise B closeout/archival and record acceptance/status. Owner controls commits/merges and Docker/save operations. No archive is performed now.

The approved sequence is B functional usability refinement/closeout → C tournament sponsorship/integration → D integrated economic/performance calibration → comprehensive commercial UI/UX and visual refinement. Logo scale/surface composition, broad responsive redesign, richer dashboards/history/filtering and speculative review timelines are deferred rather than introduced here. C names, assignments, attendance objectives and Calendar commercial integration remain inactive. No Package C work begins.

## Final repository and operational review

Branch/HEAD and `develop` remain at the starting revisions. Final inventory: 15 modified tracked files and three intended new files (this note, the display-label helper and the related-surface test), all unstaged/uncommitted; 18 scoped files total. No unexpected untracked files, duplicate assets or generated caches appear in the source inventory. Backend, approved commercial assets, schema/operations and commercial API hooks have no diff. Normal ignored build/codegen outputs remain build outputs. `git diff --check` and strict active-change validation pass. OpenSpec has 26 checked tasks and three open owner obligations (6.2/6.4/6.5); the change remains unarchived. No owner-save modification/deletion, Docker, browser automation, Git write/branch operation, Package C activation or new functionality outside the authorised presentation scope occurred.
