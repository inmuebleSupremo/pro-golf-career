## ADDED Requirements

### Requirement: Broadcast End-of-Event Conclusion

When a pending playable tournament reaches its authoritative `DONE` phase, the play surface SHALL present a full-screen, responsive broadcast conclusion outside the career management shell. It SHALL preserve a restrained exit to the career interface and an immediately available Finish Event action using the existing completion and recovery flow. The conclusion SHALL use the written design specification in `docs/frontend/design-references/broadcast-end-of-event/design-specification.md` as its controlling visual and content reference, the approved tournament emblems and biome photographs as production assets, and the accepted between-round presentation as its established styling family. Illustrative image data SHALL NOT become application facts. The approved between-round review and other branded surfaces SHALL remain unchanged.

#### Scenario: Completed tournament opens the conclusion

- **WHEN** manual play, a granular simulation or Sim Event finishes the pending tournament, including a missed cut or resolved playoff
- **THEN** the same settled event SHALL open the conclusion without the sidebar, career header, persistent bankroll/rank indicators or unrelated management controls
- **AND THEN** leaving for the career interface SHALL keep the event pending until Finish Event is deliberately selected there or on the conclusion

#### Scenario: Sporting result and tournament identity

- **WHEN** the finished-event facts are available
- **THEN** the conclusion SHALL identify the tournament by authoritative name, tour/prestige, available course and location, season/week and approved permanent emblem where mapped
- **AND THEN** it SHALL display the player's outcome, final competition position with conventional tied notation where applicable, relative score, prize allocation, actual completed rounds against the scheduled round count, and compact final standings that identify the champion and retain the player when outside the leading competitors
- **AND THEN** unknown permanent identity or optional context SHALL fall back gracefully without inferring classification from event names or artwork

#### Scenario: Missed cut and comparable scores

- **WHEN** the player misses the cut
- **THEN** the conclusion SHALL use a subdued, non-punitive treatment and label the player's score as their completed participation, with unplayed rounds distinguished from played rounds
- **AND THEN** it SHALL use the authoritative cut line when available and SHALL NOT compare the player's shorter participation score with the champion's full-event score as an ordinary stroke deficit

#### Scenario: Ties, playoff and outright context

- **WHEN** a result includes tied positions or a resolved playoff
- **THEN** standings and editorial copy SHALL use competition-position tie notation, identify the sole champion from the authoritative result, and distinguish supported playoff recognition from an outright stroke margin
- **AND THEN** it SHALL omit unsupported margin or playoff claims instead of treating a zero-stroke regulation tie as an outright winning margin

#### Scenario: Outcome and prestige have distinct treatments

- **WHEN** the conclusion represents an ordinary or strong non-winning finish, a Development or regular Pro Tour win, a Signature win, a major win or a Pro Tour Championship win
- **THEN** the shared broadcast architecture SHALL vary meaningful hierarchy, typography, emblem prominence, atmosphere, accents or restrained entrance motion according to both the player's result and the event's authoritative prestige, beyond a headline or badge swap
- **AND THEN** a prestigious event SHALL retain its identity after a non-winning result, while a Pro Tour Championship win SHALL NOT imply a separate season-long title

#### Scenario: Prize and selective recognition precede career finalisation

- **WHEN** a prize allocation or reliable milestone is presented before Finish Event
- **THEN** the prize SHALL be described as a tournament allocation rather than credited funds, and at most one milestone SHALL be selected from the settled result and existing prior career history
- **AND THEN** updated bankroll/ranking, committed tour points/records, newly unlocked achievements and qualification or promotion SHALL NOT be claimed before finalisation

#### Scenario: Responsive and accessible conclusion

- **WHEN** the conclusion is viewed at about 1360 × 625 desktop, tablet, mobile portrait or short mobile landscape, with reduced motion or long names as applicable
- **THEN** essential identity, result, score, prize and Finish Event SHALL remain readable and accessible without horizontal overflow or clipped actions; ordinary desktop SHALL not require page scrolling for essentials
- **AND THEN** round and standings detail SHALL remain accessible through an appropriate contained or expandable presentation, with keyboard/touch access, contrast, safe-area handling and a usable overflow fallback for exceptional viewport or enlarged-text constraints
- **AND THEN** animation SHALL NOT delay actions or be required to understand the result

#### Scenario: Existing completion and restoration boundary remains intact

- **WHEN** the player refreshes the same live session, leaves to finish through the Hub, successfully finishes, crosses a season boundary, or must reconcile a lost or completed-unsaved Finish response
- **THEN** the existing pending-result restoration, duplicate protection, conflict-protected autosave, manual-retry limits, Hub/Season Review routing and recovery warnings SHALL remain in force
- **AND THEN** the conclusion SHALL NOT create a durable pending-DONE save checkpoint or change the approved between-round save/restore path
