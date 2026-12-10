## ADDED Requirements

### Requirement: Permanent terrain and event playing terrain share one authority

Generated canonical course geometry SHALL remain the immutable permanent venue terrain under its pinned generator provenance. A newly started tournament using the uncompressed preparation SHALL expose that same terrain and playable boundary as its effective active geometry; pin position MAY vary by round through the retained pin policy. A tournament already begun under retained legacy lateral preparation SHALL continue to use its original effective variant. In either mode, the active hole's effective geometry SHALL be the single authority for surface lookup, contact and settlement, pin validation, strategic option evaluation, human guidance and gameplay terrain projection. Neither a client nor a separate strategy model SHALL fabricate or override sporting surfaces.

#### Scenario: New preparation has identity terrain

- **WHEN** an active hole belongs to a newly started tournament under uncompressed preparation
- **THEN** every permanent region and playable-boundary vertex SHALL equal its generated base-course counterpart
- **AND THEN** `surfaceAt` SHALL classify the same positions on base and active effective terrain.

#### Scenario: Legacy effective terrain remains playable

- **WHEN** an in-progress legacy tournament resumes with non-neutral lateral setup
- **THEN** its effective terrain and boundary SHALL continue using the original transform
- **AND THEN** settlement and projected gameplay terrain SHALL agree with that same effective geometry.

#### Scenario: Strategy remains advisory

- **WHEN** a golfer aims at a valid strategic point under either preparation mode but execution contacts rough, bunker, water or out of bounds
- **THEN** the active canonical terrain and existing settlement rules SHALL determine the consequence without a strategy-specific safety exception.
