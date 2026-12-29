## ADDED Requirements

### Requirement: Exact approved event assignment resource
The application SHALL maintain one validated versioned runtime source for all 40 owner-approved tournament commercial assignments, keyed by permanent catalogue ID and traceable to Assignments V1.0. It SHALL preserve exact commercial headlines, title/presenting IDs and ordered official partner IDs, resolving names/assets through the approved 34-brand catalogue. Validation SHALL use the effective Development v3 and Pro v1 catalogues, including current weeks, without changing sporting names, prestige, host policy, emblems or brand metadata. Same-sector event partners SHALL remain valid; personal sector rules SHALL NOT filter them. Invalid, duplicate, missing or unknown curated references and changed content reusing a revision/fingerprint SHALL fail validation rather than be inferred or repaired.

#### Scenario: All approved assignments resolve (C01, C02)
- **WHEN** revision 1 is compared with the governing approved tables and effective tournament catalogues
- **THEN** all 20 Development and 20 Pro identities, names/weeks, exact titles and ordered roles SHALL match, with 18 title-led, 16 presenting-led and six official-only events
- **AND** all 34 referenced brands SHALL resolve, Development's adjusted weeks SHALL be 26/27/28, and all four major and both championship titles SHALL remain unchanged

#### Scenario: Curated reference errors fail closed
- **WHEN** an assignment contains an unresolved ID, incorrect approved title/order, duplicate event or altered same-revision content
- **THEN** validation/configuration SHALL fail with useful diagnostics before a fresh schedule is published, without fuzzy name/week/venue matching or a replacement brand

### Requirement: Immutable commercial identity per occurrence
A newly generated assigned occurrence SHALL capture a small immutable commercial identity containing its catalogue reference, assignment revision/fingerprint, exact headline and title/presenting/ordered official brand IDs. Current and archived schedules SHALL retain this state independently of the current assignment source. Every event projection SHALL use that captured identity. New source revisions SHALL affect only newly generated occurrences, not loaded schedules, pending rounds, recorded results or past appearances. The full brand catalogue and image data SHALL NOT be copied into every save.

#### Scenario: A future assignment revision preserves history (C03)
- **WHEN** an occurrence created under revision 1 is completed/saved and a synthetic later source revision is supplied for subsequent generation
- **THEN** the current occurrence and its retained results/history SHALL still show revision 1's headline/roles/order, while a newly generated occurrence MAY use the new revision
- **AND** reload and repeated read projections SHALL NOT recompute old identity from the newest source

#### Scenario: A historical revision is unavailable
- **WHEN** an old assignment resource revision is absent but a supported save contains a structurally valid complete frozen identity and approved brand references
- **THEN** that event's commercial identity SHALL render unchanged from persisted facts without requiring the old resource or substituting the current assignment
- **AND** an incomplete/inconsistent required curated identity SHALL be rejected as invalid saved state rather than reconstructed speculatively

### Requirement: Role-accurate credits and safe fallbacks
Commercial presentation SHALL use the exact approved headline and append a separate `Presented by [canonical brand name]` credit only when a presenting sponsor is specified. Official partners SHALL have generic ordered credits; no specialist role SHALL be inferred from sector. An event without an applicable assignment SHALL retain its sporting presentation, and an unavailable logo SHALL fall back to canonical brand text without fabricated artwork. Invalid curated data SHALL NOT be treated as an ordinary unassigned event.

#### Scenario: Presenting and official-only roles remain distinct (C04)
- **WHEN** presenting-led or official-only events are displayed
- **THEN** only the assigned presenting event SHALL receive the presenting credit, official partners SHALL retain their approved order, and neither event SHALL acquire an invented title sponsor or specialist credit

#### Scenario: Custom event or unavailable image
- **WHEN** a custom/null/unknown catalogue ID has no applicable assignment, or a valid brand image cannot load
- **THEN** the former SHALL use its existing sporting name without inferred sponsorship and the latter SHALL show the canonical brand name while retaining the event's recorded identity
