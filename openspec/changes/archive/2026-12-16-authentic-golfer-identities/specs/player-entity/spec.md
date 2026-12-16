## MODIFIED Requirements
### Requirement: Immutable Identity

Every Player SHALL have an Identity comprising first name, last name, nationality, date of birth, and archetype. Identity SHALL include stable optional name-order/locality metadata and durable naming revision where assigned. Identity SHALL ordinarily be immutable after creation; the sole exception is the controlled versioned legacy AI restoration migration specified below, preserving both HUMAN control types and the designated player ID and all unrelated sporting state. First and last names SHALL be 1–50 characters and support international characters.

#### Scenario: Identity fields are required and bounded

- **WHEN** a Player is created with a first or last name outside 1–50 characters, or with any required identity field missing
- **THEN** creation SHALL be rejected

#### Scenario: Identity does not change after creation

- **WHEN** a change to a created Player's identity is attempted
- **THEN** it SHALL be rejected and identity SHALL remain as created, except for the explicitly authorised legacy AI restoration migration

## ADDED Requirements
### Requirement: Controlled legacy AI identity migration
Ordinary identity SHALL remain immutable. A single versioned restoration migration MAY replace legacy AI names, assign legacy GBR AI a sporting home nation, and add stable locality/name-order metadata. It SHALL preserve designated player identity and HUMAN control types, all permanent IDs, sporting state and collection order.
#### Scenario: Active and retired legacy AI
- **WHEN** an unmigrated supported save is restored
- **THEN** eligible active and retired AI identities SHALL migrate deterministically, subject-linked historical headlines SHALL be consistently updated, and a later restore SHALL not repeat or alter the assignment.
#### Scenario: Adopted simulation player
- **WHEN** the designated player retains simulation control type
- **THEN** the designated ID SHALL still be excluded from identity migration.
