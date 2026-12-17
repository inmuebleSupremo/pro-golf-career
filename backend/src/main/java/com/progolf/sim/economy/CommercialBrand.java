package com.progolf.sim.economy;

import java.util.Map;
import java.util.Objects;

/** Static approved identity only. Tier 1 is highest prestige; tier 4 most accessible. */
public record CommercialBrand(String id, String name, CommercialSector sector, String origin,
                              int tier, String commercialIdentity, Map<String, Asset> assets) {
    public record Asset(String path, int width, int height, String sha256) {
        public Asset {
            if (path == null || !path.matches("assets/[a-z0-9-]+/[a-z0-9-]+\\.png")
                    || width < 1 || height < 1 || sha256 == null || !sha256.matches("[a-f0-9]{64}"))
                throw new IllegalArgumentException("Invalid commercial asset: " + path);
        }
    }
    public CommercialBrand {
        if (id == null || !id.matches("GE0[1-5]|(SA|AU|FS|TH|FB)0[1-4]|(LG|TT|IE)0[1-3]")
                || name == null || name.isBlank() || origin == null || origin.isBlank()
                || commercialIdentity == null || commercialIdentity.isBlank() || tier < 1 || tier > 4)
            throw new IllegalArgumentException("Invalid commercial identity: " + id);
        Objects.requireNonNull(sector, "sector");
        assets = Map.copyOf(assets);
        if (!assets.keySet().equals(java.util.Set.of("primary", "horizontal", "symbol")))
            throw new IllegalArgumentException("Expected three commercial asset formats: " + id);
    }
}
