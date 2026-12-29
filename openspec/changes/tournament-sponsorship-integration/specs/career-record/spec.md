## ADDED Requirements

### Requirement: Event-time commercial history without sporting regrouping
Results and career history for supported C careers SHALL expose each occurrence's captured commercial identity while preserving recorded sporting names, result facts, prizes, dates, venue information and modern catalogue-based recurring-event grouping. The application SHALL resolve the retained occurrence reliably by its ID or existing season/catalogue/week references, not by today's assignment or commercial headline. Group headers MAY retain permanent sporting names; individual appearances/highlights SHALL retain their own event-time commercial presentation. Legacy name-based helper grouping SHALL remain unrelated to new commercial identity; production old-career migration is excluded.

#### Scenario: Recurring event changes commercial revision (C03, C08)
- **WHEN** a player appears in two editions of the same catalogue event with different captured commercial identities
- **THEN** both SHALL remain one sporting recurring-event group, each result SHALL retain its own headline/credits, and aggregates/scoring highlights SHALL retain correct sporting facts
- **AND** save/reload or a missing old resource revision SHALL not rename the earlier edition or alter recorded news/financial descriptions
