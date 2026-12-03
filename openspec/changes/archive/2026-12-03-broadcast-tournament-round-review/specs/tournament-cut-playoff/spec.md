## ADDED Requirements

### Requirement: Cut Truth at Interactive Review

The completed-round review SHALL report cut state from the Tournament's actual format and evaluated cut result. `NOT_APPLICABLE` SHALL mean no cut applies, `PENDING` SHALL mean the decision has not occurred, and `MADE` or `MISSED` SHALL be reported only after evaluation. Pausing for review or restoring a saved review SHALL NOT reapply the cut, alter field eligibility or change a playoff route.

#### Scenario: Player makes the cut

- **WHEN** the cut is evaluated after the applicable round and the player advances
- **THEN** the review SHALL report `MADE` and the after-round board SHALL reflect the evaluated field

#### Scenario: Cut has not been decided or does not apply

- **WHEN** the event has no cut or a cut-bearing event has not reached evaluation
- **THEN** the review SHALL report `NOT_APPLICABLE` or `PENDING` respectively, never a default false missed-cut result

#### Scenario: Player misses the cut

- **WHEN** the player fails the evaluated cut
- **THEN** the accepted tournament conclusion flow SHALL be used without an invitation to Begin Next Round

#### Scenario: Restored cut remains final

- **WHEN** a saved post-cut review is loaded and play continues
- **THEN** the cut SHALL remain evaluated exactly once, with the same eligible field and standings
