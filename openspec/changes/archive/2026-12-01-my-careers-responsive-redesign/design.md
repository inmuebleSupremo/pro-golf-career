## Decision

My Careers uses the approved desktop and mobile composition within the existing command-centre shell and design tokens. The header reuses the project parkland photograph. The featured recovery card and seven square decorative thumbnails use the approved compressed assets. Images do not assert anything about the generated golfer, equipment or current course.

The application captures the assigned golfer's saved display name and available tour alongside the existing save lineage, season, week, timestamp and slot ID when writing a save. The GraphQL list projection exposes optional fields from the existing metadata read. Supported historical saves keep null display fields and are not rewritten. If a golfer name is absent, the card title uses the recorded Season and Week once; absent tour information is omitted. A recorded lineage selects one deterministic thumbnail across that career's save points. Without lineage, the save slot selects a stable thumbnail without implying shared career identity.

The saved-card grid measures its available width and height and paginates every named save without a count limit. Ordinary supported desktop and mobile viewports fit the screen. The featured mobile action row wraps when its grid column is too narrow, removing the demonstrated horizontal overflow. Exceptionally short viewports or enlarged accessibility text may scroll vertically to keep controls readable and pagination reachable.

Existing owner scope, named-save revision checks, autosave generations, ambiguous legacy recovery protection, confirmation before Delete, and Continue/Resume/New career behavior remain governed by their existing contracts. The listing adds no save-payload reads and introduces no persistence index or session redesign.

## Verification boundary

Focused backend and frontend regression checks, TypeScript, targeted lint and integrated-shell browser measurements passed during implementation; details are in `docs/project-status.md`. The owner accepted desktop and mobile, including the final overflow and historical-save refinements, and confirms manual metadata and save/recovery checks passed. The owner reports the implementation merged and pushed to `develop`.
