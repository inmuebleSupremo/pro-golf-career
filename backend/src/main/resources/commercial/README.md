# Approved commercial identity resources

Source: `pro-golf-career-commercial-library-final-102-of-102.zip`, approved final release,
12 December 2026. SHA-256: `e7d972c9d939974b1578eb8dc1f67d583d045314e1901ee7391d3f439de1e259`.

`catalogue.json`, `catalogue.md` and `asset-manifest.csv` are unchanged archive entries.
They retain exact IDs, names, origin, sector, numeric tier, identity, original asset paths,
source/method/status and per-asset SHA-256 provenance. Tier 1 is highest prestige; Tier 4
most accessible (owner-confirmed product specification V1.2).

The single original PNG collection is in `frontend/public/commercial-brands/assets/`,
with archive paths retained. No ZIP copy or runtime derivatives are committed. Assets total
24,899,603 bytes. All three PNG formats retain approved transparency and dimensions.
Creative approval does not constitute formal trademark clearance.

Explicit maintenance from repository root:

```
python scripts/commercial-library.py verify
python scripts/commercial-library.py generate
python scripts/commercial-library.py import --archive <path-to-approved-zip>
```

Import validates the pinned archive and every catalogue/manifest asset before writing.
Generate rewrites only the frontend lookup from verified source resources; verify is read-only.
Neither ordinary builds nor career creation run these operations. Full PNG decoding/alpha
verification is in `CommercialResourcesTest` (Java ImageIO).

These are static identity resources, not commercial gameplay configuration. Package A does
not connect this catalogue to current offers, equipment deals, contracts, finances or saves.
Approved tournament commercial assignments remain Package C content and are not imported.
