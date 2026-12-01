## ADDED Requirements

### Requirement: Automatic playable camera selection

The tournament stage SHALL select its playable camera automatically from the displayed authoritative ball state and canonical green geometry. An eligible `PHYSICAL_V1` ball on `GREEN` SHALL use Putting regardless of distance to the cup. Otherwise, a ball on `FAIRWAY`, `FRINGE`, `FIRST_CUT`, `PRIMARY_ROUGH`, `DEEP_ROUGH`, `BUNKER`, `WASTE_AREA`, `RECOVERY_AREA`, or playable `TREES` SHALL use Around the Green when outside the green polygon and at most 40 yards from its boundary. `TEE_BOX` SHALL use Full Hole. Other off-green balls beyond 40 yards SHALL use Full Hole. Club, technique, aim, device size, and previously selected camera SHALL not change settled-state eligibility or legal shot options.

#### Scenario: Fairway ball close to the green

- **WHEN** a settled fairway ball is 40 yards or less from the target green boundary and has supported rendering geometry
- **THEN** the stage SHALL use Around the Green even if Full Hole art uses the Current presentation

#### Scenario: Tee and distant ball

- **WHEN** the lie is `TEE_BOX` or an off-green ball is more than 40 yards from the green boundary
- **THEN** the stage SHALL use Full Hole

#### Scenario: Putting takes precedence

- **WHEN** the ball is on `GREEN` and the existing physical putting eligibility is satisfied
- **THEN** the stage SHALL use Putting without a distance limit

#### Scenario: Device parity

- **WHEN** the same settled hole is shown at desktop and mobile widths
- **THEN** the selected camera SHALL be identical while each view retains its established framing

### Requirement: Safe camera fallback

Around the Green SHALL use canonical ball, cup, green, fringe, and playable-boundary geometry and a supported terrain family. When required data is unavailable, invalid, or unsupported, it SHALL retain a safe Full Hole fallback with an identifiable reason. It SHALL not invent geometry or modify the putting policy, shot mechanics, or eligible techniques.

#### Scenario: Unsupported green rendering data

- **WHEN** an off-green ball is within 40 yards but required short-game geometry is invalid or unavailable
- **THEN** the stage SHALL retain Full Hole and identify the fallback reason

### Requirement: Camera handoff after authoritative playback

The stage SHALL preserve the originating camera through its existing shot trace, physical putt trajectory, and result observation timing. After playback completes, it SHALL select a camera from the resulting authoritative ball state, including green arrival, off-green putt results, shots that finish farther from the green, penalty relief, and loading or resuming play. The shot information shown with the camera SHALL use the same displayed ball lie and position.

#### Scenario: Approach reaches green

- **WHEN** a Full Hole or Around the Green shot settles on the putting surface
- **THEN** its originating camera SHALL remain through authoritative playback
- **AND THEN** Putting SHALL appear after the existing playback handoff

#### Scenario: Recovery moves the ball away

- **WHEN** a shot settles at a penalty relief position beyond 40 yards from the green boundary
- **THEN** the originating camera SHALL remain through playback
- **AND THEN** Full Hole SHALL appear for the next shot
