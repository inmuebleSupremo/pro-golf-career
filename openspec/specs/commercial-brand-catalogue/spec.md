# commercial-brand-catalogue Specification

## Purpose
Define the approved static commercial identities and original asset provenance independently of gameplay tuning and career relationships. Preserve exact catalogue metadata, stable IDs and original image integrity for subsequent authorised commercial work.
## Requirements
### Requirement: Approved canonical commercial identities
The foundation SHALL represent exactly the 34 approved brands by stable catalogue IDs and SHALL preserve exact names, sector tokens, origins, commercial identities, numeric prestige values and source asset metadata from the definitive catalogue. It SHALL preserve all nine sectors and four tiers, interpreting Tier 1 as highest prestige and Tier 4 as most accessible. It SHALL keep static identity separate from gameplay tuning and career agreements and SHALL NOT use existing reputation/equipment enum ordinals as brand identity.

#### Scenario: Exact approved portfolio resolves (A01, A02)
- **WHEN** the catalogue is loaded and compared with the pinned authoritative source
- **THEN** all 34 unique IDs and exact metadata SHALL match, sector counts SHALL be 5/4/4/4/3/4/3/4/3 and tier counts SHALL be 6/10/12/6 for tiers 1/2/3/4
- **AND** all five GE identities SHALL resolve independently of mechanical equipment profiles

#### Scenario: Invalid catalogue is rejected
- **WHEN** a resource contains duplicate IDs, an invalid sector/tier or an unresolved or unsafe asset reference
- **THEN** loading or verification SHALL report invalid data rather than inventing a substitute approved identity

### Requirement: Approved original asset integrity and provenance
The foundation SHALL account for exactly 102 approved original PNGs, three per brand, retaining bytes, filenames and provenance without artistic modification. Primary dimensions SHALL be 1200x1200, horizontal 1800x600 and symbol 640x640. Verification SHALL compare catalogue, manifest, archive and imported hashes and SHALL decode dimensions, real transparency and nonempty visible bounds. One editable original collection SHALL be retained; the archive and duplicate master trees SHALL NOT also be committed unnecessarily.

#### Scenario: Complete original asset set (A03)
- **WHEN** the authorised original collection is imported and verified
- **THEN** all 102 unique brand/format pairs SHALL match approved hashes, dimensions and transparency checks, with source/status/method provenance retained
- **AND** verification SHALL fail for missing, altered, incorrectly sized or nontransparent assets

#### Scenario: Runtime variants require evidence and traceability
- **WHEN** derived runtime images are justified by recorded delivery or rendering evidence
- **THEN** originals SHALL remain unchanged and each derivative SHALL preserve proportions, transparency and visual identity and record input/output hashes, tool settings, dimensions and format
- **AND** ordinary builds SHALL NOT regenerate artwork or load all original assets at startup

