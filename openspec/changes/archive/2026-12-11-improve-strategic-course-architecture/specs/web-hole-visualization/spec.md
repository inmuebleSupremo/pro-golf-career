## MODIFIED Requirements

### Requirement: Premium Parkland V2 selection in normal play

Normal gameplay SHALL select the existing Premium Parkland V2 renderer for a live hole in the Parkland family (open Parkland or new Woodland variation), a Parkland-resolved scene type, matching supported Generator 8, 9 or 10 canonical provenance, and a valid canonical playable boundary. Supported Generator 10 Links, Heathland and Desert holes SHALL retain their established premium family renderers under matching provenance and valid canonical geometry; Heathland and Desert additionally require a valid green polygon. Generator 10 coastal Links holes SHALL retain the existing open-ocean presentation of their canonical ocean region. These renderers SHALL consume the supplied playing-hole geometry and layout seed without changing aiming, terrain classification, shot outcomes or save data. Unsupported provenance or incomplete geometry SHALL retain the Current canonical renderer when playable canonical geometry is available. Current, V1 and V2 comparison controls MAY remain available in development only.

#### Scenario: Supported Parkland hole plays with V2

- **WHEN** normal play displays an eligible Generator 8, 9 or 10 Parkland hole
- **THEN** the stage SHALL render Premium Parkland V2 from that hole's authoritative geometry
- **AND THEN** decorative property scenery SHALL not accept aim targets or affect shot resolution

#### Scenario: Woodland variation shares the accepted V2 renderer

- **WHEN** normal play displays a new-world Woodland hole eligible for Parkland V2
- **THEN** the same V2 renderer SHALL show denser deterministic canopies only within canonical tree regions and denser distant woodland outside the playable boundary
- **AND THEN** Open Parkland SHALL retain the accepted tree artwork, surfaces, lighting, targeting and gameplay while using fewer decorative crowns and larger managed grassland openings

#### Scenario: Desktop property access stays connected

- **WHEN** Premium Parkland V2 displays a generated hole on a sufficiently wide stage
- **THEN** its cart path SHALL follow a clear tee-to-green access route where one can avoid maintained surfaces and hazards, including on par-3 holes without fairway polygons
- **AND THEN** up to two authentic-scale neighbouring holes MAY appear only when each secondary cart path has a visible, clear junction with the active route
- **AND THEN** decorative property paths and neighbouring turf SHALL remain outside aiming and shot-resolution geometry

#### Scenario: Generator 10 retains accepted family presentation

- **WHEN** normal play displays a Generator 10 Parkland/Woodland, Links, Heathland or Desert hole with matching provenance and valid canonical geometry
- **THEN** its existing premium family renderer SHALL use the unchanged canonical surfaces, boundaries, hazards and layout seed
- **AND THEN** a coastal Links ocean SHALL retain its established open-ocean treatment

#### Scenario: Historical or unsupported hole retains Current

- **WHEN** normal play displays an unsupported older-generator hole, an incomplete hole, or a historical Woodland hole outside the supported Parkland family
- **THEN** the stage SHALL use the Current canonical renderer without changing the saved course
