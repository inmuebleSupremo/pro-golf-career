## ADDED Requirements

### Requirement: Proportionate wind response for short ball strikes
The shared non-putting resolver SHALL apply meaningful headwind, tailwind, signed crosswind displacement, and applicable wind uncertainty in proportion to the intended shot's relevant travel and technique. Its response SHALL remain finite and continuous from very short carries into ordinary full-shot ranges, without a sudden distance threshold. The correction SHALL apply to eligible FULL, CONTROLLED, PITCH, CHIP, and BUNKER strikes through the same human/AI path. It SHALL preserve satisfactory longer wedge, iron, and driver wind behavior and SHALL NOT alter putting or add player wind controls.

#### Scenario: Short carry does not inherit long-shot absolute wind offset
- **WHEN** equivalent compatible short and longer strikes face the same non-calm wind and otherwise matched inputs
- **THEN** the short strike SHALL retain a measurable wind effect appropriate to its relevant travel
- **AND THEN** it SHALL not receive nearly the same absolute carry or lateral displacement solely because the same wind vector was supplied.

#### Scenario: Wind direction and transition remain coherent
- **WHEN** intended carry changes gradually through the short-to-ordinary range under headwind, tailwind, or signed crosswind
- **THEN** the resulting mean carry and lateral displacement SHALL vary continuously with the intended travel and retain their correct directional signs
- **AND THEN** the longer-shot response SHALL remain within its established calibration envelope.

#### Scenario: Calm seeded behavior remains compatible
- **WHEN** an otherwise unchanged non-putting strike resolves in calm wind with the same seed
- **THEN** wind correction SHALL be neutral and SHALL not consume an additional random sample.

### Requirement: Specialist pitch effectiveness
PITCH SHALL remain a wedge-only, first-contact-aimed short-game family with bounded carry and a coherent soft-release response. In representative short-carry situations requiring carry and limited subsequent release, an appropriately aimed PITCH SHALL demonstrate a meaningful practical advantage over a same-wedge CONTROLLED alternative in final proximity or final playable surface, without making PITCH universally preferable across eligible contexts. PITCH execution SHALL continue to reflect existing `WEDGES` and other applicable golfer inputs. CONTROLLED SHALL not be degraded to manufacture this distinction.

#### Scenario: Carry and limited release favor a pitch
- **WHEN** compatible PITCH, CONTROLLED, and CHIP shots use the same wedge and matched golfer, lie, conditions, and seeds in a representative carry-required short-game situation
- **AND WHEN** each family receives a feasible first-contact target chosen before sampling for the same intended finish
- **THEN** PITCH SHALL provide a demonstrable specialist benefit in final proximity or playable final surface while retaining outcome variability.

#### Scenario: Pitch does not dominate every greenside situation
- **WHEN** the same families are compared on an open green with ample release room and on a constrained green
- **THEN** CHIP and CONTROLLED SHALL retain meaningful situations in which their existing sporting purposes remain useful
- **AND THEN** PITCH SHALL not receive a blanket advantage independent of distance and context.

### Requirement: Learnable running-chip behavior
CHIP SHALL retain a distinct, bounded running release greater than a comparable PITCH in its intended context. Its final position SHALL reflect authoritative first-contact error, club, playable contact surface, ground firmness, and applicable physical-green slope without introducing unexplained random rollout. With a reasonable pre-shot landing target and green available, its final proximity SHALL remain competitive in appropriate cases. Any calibration SHALL retain meaningful soft-versus-firm differences and the existing bounded settlement rules.

#### Scenario: Reasonable landing target yields a useful running shot
- **WHEN** a compatible CHIP is aimed before sampling to finish near the same hole as a comparable PITCH and CONTROLLED shot on an open green
- **THEN** the CHIP SHALL retain its greater release and a meaningful opportunity for competitive final proximity
- **AND THEN** contact and final lateral dispersion SHALL remain separately measurable.

#### Scenario: Firmness and slope remain physical inputs
- **WHEN** matched CHIP shots differ only in ground firmness or an applicable physical-green gradient
- **THEN** their authoritative release and final positions SHALL reflect those conditions deterministically
- **AND THEN** the response SHALL not become identical across materially different supported conditions.

## MODIFIED Requirements

### Requirement: Existing family rollout boundaries are preserved
The resolver SHALL preserve bounded, authoritative post-contact response for eligible FULL, CONTROLLED, PITCH, and CHIP strikes on supported playable surfaces. FULL and CONTROLLED MAY produce calibrated release; PITCH SHALL retain controlled release and CHIP its distinct running release. BUNKER and putts SHALL remain outside this non-putting ground response. First contact, recovery/replay, and final settlement SHALL remain distinct; release SHALL not extend into arbitrary terrain traversal.

#### Scenario: Family rollout remains authoritative and bounded
- **WHEN** an observable eligible FULL, CONTROLLED, PITCH, or CHIP strike produces positive post-contact movement without a recovery transition
- **THEN** its trace SHALL contain the resolver-authored release from first contact to final settlement
- **AND THEN** the final point and final surface SHALL equal the authoritative settled ball state.

#### Scenario: No release is not invented
- **WHEN** a supported strike has zero calculated release or a BUNKER strike resolves
- **THEN** its trace SHALL not invent a roll segment
- **AND THEN** any recovery/replay transition SHALL remain distinct from ground response.
