## ADDED Requirements

### Requirement: Interactive Regulation-Round Review Boundary

The interactive playable event SHALL enter a review phase after an eligible regulation round has been submitted once, the same round has been resolved for the AI field and the player's completed round has been recorded. The Tournament's existing lifecycle, field scoring, deterministic seed use and completed-round immutability SHALL remain authoritative. The review phase SHALL NOT itself resolve a shot or start the next round. It SHALL expose a distinct expected review identity based on the tournament occurrence and completed round. Manual play, Sim Hole and Sim Round SHALL share this boundary; Sim Event SHALL bypass intermediate review presentation and finish normally.

#### Scenario: Eligible round closes once

- **WHEN** the player finishes an eligible regulation round by manual play, Sim Hole or Sim Round
- **THEN** the player score and statistics SHALL be submitted once, the AI field SHALL complete that round, and the playable event SHALL wait at review with no next-round shot active

#### Scenario: Begin is guarded and repeat-safe

- **WHEN** Begin Next Round carries the current expected review identity
- **THEN** it SHALL construct exactly the next playable round without simulating any stroke
- **AND THEN** a repeated request for that consumed identity SHALL not begin another round, submit a score or change tournament results

#### Scenario: Stale play action at review

- **WHEN** a shot, putt, Sim Shot, Sim Hole or Sim Round request is submitted while review is pending, or Begin names an obsolete review
- **THEN** it SHALL be rejected or treated as a repeat-safe no-op as appropriate, with no scoring, shot or phase change

#### Scenario: Sim Event and final paths

- **WHEN** Sim Event is requested from active play or a supported review phase
- **THEN** it SHALL resolve the rest of the event without waiting at each intermediate review
- **AND THEN** missed-cut, final regulation round and playoff paths SHALL retain their accepted conclusion behavior
