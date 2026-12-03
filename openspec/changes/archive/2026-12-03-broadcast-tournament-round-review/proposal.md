## Why

OBS-01 identifies an immediate jump from the final hole of one regulation round to the next round. The current playable event resolves the whole field and then starts the next round before the player can review their result. OBS-03 and OBS-04 also expose a need for clear completed-round scoring and cumulative tournament context. The owner and ChatGPT have agreed on a broadcast-inspired, deliberate between-round milestone: **quiet while playing, expressive at meaningful moments**.

The present save model rejects every pending player event. A review screen alone would therefore offer only live-session resumption. The agreed experience includes a durable opportunity to save at the completed-round boundary and restore that review after loading the save.

## What Changes

- Pause an eligible interactive tournament at a backend-owned review phase after the player's completed round and the AI field's same round have been resolved, including the applicable cut decision. Begin Next Round is an explicit, guarded, repeat-safe action that starts the next playable round without simulating it.
- Expose one authoritative completed-round review projection with player cards, cumulative and round scores, tied standing, leader gap or lead, cut and format context, and an after-round leaderboard. Use factual deterministic headline selection in the client.
- Permit durable **explicit** saving at review boundaries only. Restore the pending event and review phase from a bounded snapshot; preserve existing save ownership, named-save revision checks, autosave lineage/generation checks, recovery-file protections, and post-event autosave behavior. A review is not called durably saved until a save mutation confirms success.
- Present the approved responsive composition inside immersive Play Mode, with the established safe exit available and contained scorecard/leaderboard details. The exact approved desktop reference is [broadcast-tournament-round-review-approved.png](../../../docs/frontend/design-references/broadcast-tournament-round-review-approved.png). It contains illustrative data and provisional artwork; application data remains authoritative.
- Keep Sim Event uninterrupted. Preserve missed-cut conclusion, final-round conclusion and playoff behavior, plus existing Finish Event safeguards.

## Capabilities

### Modified Capabilities

- `web-play`: review presentation, explicit progression, detail access, refresh/resume and truthful save/exit behavior.
- `web-hole-visualization`: preserve the immersive tournament exit convention while adding review-specific context and a safe save route.
- `tournament-play`: add an interactive review boundary without changing tournament scoring or the autonomous tournament lifecycle.
- `tournament-cut-playoff`: expose an evaluated cut truth at the review boundary without repeating evaluation.
- `graphql-api`: add the typed review projection and guarded Begin Next Round contract.
- `save-persistence`: allow a bounded review-only pending-event snapshot and explicit save/load while preserving existing save safeguards and historical files.

## Impact and non-goals

This is a coordinated engine/application/GraphQL/frontend/save-format change. It is not a general pending-event save feature: active shots, incomplete rounds, playoffs and the finished-but-awaiting-Finish-Event window retain their current persistence limits. The existing autosave checkpoints remain after event and season completion; no automatic review autosave is implied. The review's Save & Return must confirm a named-save write before leaving.

Progressive live AI standings, arbitrary new tournament formats, scoring or physics changes, tournament arrival/conclusion redesign, broader in-play HUD/scorecard redesign, career-management decisions, procedural course work, and full SVG tournament logo production remain out of scope. The review may display the existing photographic pools; new wide production backgrounds require separate owner and ChatGPT approval. Preserve a graceful text-brand fallback in the approved logo position.

## Development boundary

One change contains independently verifiable slices for the phase/progression, review data and bounded persistence, approved responsive presentation, and focused integration. Do not expose the new review path to players until durable save/restore and exit behavior are safe. Implementation requires separate authorization. The owner retains Docker, integrated browser E2E, visual acceptance and version control.
