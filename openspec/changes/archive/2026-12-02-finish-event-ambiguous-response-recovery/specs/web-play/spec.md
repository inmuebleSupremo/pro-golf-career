## MODIFIED Requirements

### Requirement: Complete the event

The system SHALL let the player complete a finished event so its result counts and the week resumes, returning them to the Career Hub or, on a season boundary, Season Review. If the complete-event response is ambiguous, both Finish Event controls SHALL offer a manual check against a fresh authoritative career read without automatically resubmitting completion. The client SHALL confirm live completion only for the same session when the original event is no longer pending and the calendar has advanced beyond its pre-submit season and week. Live completion SHALL NOT be described as a confirmed autosave. The client SHALL refresh affected session-scoped career reads and keep the autosave uncertainty visible through the destination handoff. An inconclusive or failed check SHALL remain retryable without asserting that completion failed. A fresh read showing the original finished event still pending MAY offer an explicit manual Finish Event retry under the existing backend guard.

#### Scenario: Finish the event

- **WHEN** the event's play is finished and the player completes it with a received mutation response
- **THEN** the result is committed, the paused week resumes, affected reads refresh, and the player is returned to the Career Hub or, on a season boundary, Season Review

#### Scenario: Lost response after live completion

- **WHEN** the entire Finish Event response is lost and a fresh same-session read shows no pending event and a later season or week
- **THEN** the client SHALL identify live completion, refresh dependent reads and open the appropriate Hub or Season Review destination
- **AND THEN** it SHALL warn that the autosave is unconfirmed and advise keeping the career open and using Save & Return when available

#### Scenario: Status remains inconclusive

- **WHEN** the fresh read fails, names a different session, or does not establish completion
- **THEN** the client SHALL retain an uncertainty state and allow another status check without automatic completion retry

#### Scenario: Original event is still pending

- **WHEN** a fresh same-session read still shows the finished event pending at its original season and week
- **THEN** the player MAY manually retry Finish Event, while concurrent status checks and submissions remain blocked in the client
