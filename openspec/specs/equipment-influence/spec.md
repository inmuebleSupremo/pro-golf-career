# equipment-influence Specification

## Purpose
TBD - created by archiving change add-equipment. Update Purpose after archive.
## Requirements
### Requirement: Equipment Characteristics

Equipment MAY possess gameplay characteristics (for example forgiveness, workability, launch profile, spin profile, or feel). The simulation SHALL define the existence of equipment characteristics on items; their detailed implementation is not prescribed.

#### Scenario: Items carry characteristics

- **WHEN** an equipment item exists
- **THEN** it SHALL expose gameplay characteristics

### Requirement: Characteristics Influence Play Within the Boundary

The active Golf Bag's characteristics SHALL be able to influence shot resolution — forgiveness reduces dispersion, power extends reach, **workability improves ball-flight control in wind, and feel improves distance control** — consistently for all golfers. The Equipment domain SHALL NOT itself perform shot calculations, financial transactions, tournament scoring, or player progression, and SHALL NOT directly modify player attributes or tournament results.

#### Scenario: Better equipment measurably helps play

- **WHEN** a golfer plays with a bag of stronger characteristics versus a baseline bag
- **THEN** their shot dispersion SHALL be no worse and their reach no shorter, so equipment influence is felt

#### Scenario: All four characteristics are felt

- **WHEN** a golfer plays with a bag stronger in workability or feel versus a baseline bag
- **THEN** workability SHALL improve their control in wind and feel SHALL improve their distance control, so no characteristic is inert

#### Scenario: Equipment stays within its responsibilities

- **WHEN** equipment influences play
- **THEN** the influence SHALL be applied by the shot engine reading the bag's characteristics, and the Equipment domain SHALL not compute shots or modify attributes, scores, rankings, or finances

### Requirement: Catalogue-family equipment compatibility
The equipment model SHALL support static individual shot-club catalogue entries by mapping each stable club ID to an existing equipment family. Existing aggregate bag/loadout effects SHALL remain the sole equipment influence on an individual strike in this change.

#### Scenario: Selected iron uses current family influence
- **WHEN** a player selects a numbered iron from the catalogue
- **THEN** its base calibration is combined with the current irons-family equipment effects
- **AND THEN** the player is not required to own or separately equip that individual iron.

### Requirement: No equipment progression expansion
Spatial club selection SHALL NOT introduce per-club inventory, individual purchase/upgrade, rarity, durability, or loadout redesign.

#### Scenario: Existing loadout remains valid
- **WHEN** a pre-change loadout is used in a playable round
- **THEN** it continues to provide its existing family-level effects to eligible catalogue clubs.

### Requirement: Independent equipment endorsement identity
The existing human equipment-deal path SHALL support all five approved GE sponsor identities independently of the four paid mechanical profiles, using a separate commercial identity/reference and stable endorsement identity. Mechanical generation, gear characteristics, owned item identity/history, loadouts, monetary package, accepted shot effects and sporting/equipment RNG SHALL remain unchanged for the same equipment input vector. General attractiveness/reliability recalibration SHALL NOT flow into equipment pricing/quality inputs. Cross-system sector intervals and command/settlement safeguards SHALL apply without a second active bag or general GE bypass. No new AI equipment endorsement/bag machinery SHALL be introduced.

#### Scenario: Sponsor is not manufacturer (B09)
- **WHEN** a new equipment endorsement is accepted through the existing path
- **THEN** approved partner identity SHALL be shown separately from actual inventory/manufacturer identity, without renaming or replacing owned items on commercial identity grounds
- **AND** original gear provision, payments and selection behaviour SHALL remain intact

#### Scenario: All five identities without mechanical expansion
- **WHEN** representative seasonal offers are generated across deterministic career windows
- **THEN** all five GE IDs SHALL be independently usable without replacing four mechanical profiles or consuming their RNG stream
- **AND** frozen input differential tests SHALL retain original equipment money/gear/draw outcomes

#### Scenario: General and equipment commitments cannot overlap a sector
- **WHEN** an active/future equipment endorsement would conflict with another personal equipment-sector commitment
- **THEN** the shared interval check SHALL reject the overlap before payment/provision
- **AND** unchanged AI purchases SHALL NOT be converted into sponsored deals

