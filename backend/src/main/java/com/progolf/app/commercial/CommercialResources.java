package com.progolf.app.commercial;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.progolf.sim.economy.CommercialBrand;
import com.progolf.sim.economy.CommercialSector;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Resource I/O stays in app; the approved static projection has no live market or RNG connection. */
public final class CommercialResources {
    private final Map<String, CommercialBrand> brands;
    private static final class Holder { private static final CommercialResources INSTANCE = load(); }
    public static CommercialResources bundled() { return Holder.INSTANCE; }
    private static CommercialResources load() {
        try (var in = CommercialResources.class.getResourceAsStream("/commercial/catalogue.json")) {
            if (in == null) throw new IllegalStateException("Missing commercial catalogue");
            return new CommercialResources(new ObjectMapper().readTree(in));
        } catch (IOException e) { throw new IllegalStateException("Invalid commercial catalogue", e); }
    }
    public CommercialResources(JsonNode catalogue) {
        if (catalogue.path("schema_version").asInt() != 1 || !catalogue.path("brands").isArray())
            throw new IllegalArgumentException("Unsupported commercial catalogue");
        var result = new LinkedHashMap<String, CommercialBrand>();
        for (var b : catalogue.path("brands")) {
            var assets = new LinkedHashMap<String, CommercialBrand.Asset>();
            for (String format : new String[]{"primary", "horizontal", "symbol"}) {
                var a = b.path("assets").path(format);
                int width = format.equals("horizontal") ? 1800 : format.equals("primary") ? 1200 : 640;
                int height = format.equals("horizontal") ? 600 : width;
                if (a.path("width").asInt() != width || a.path("height").asInt() != height)
                    throw new IllegalArgumentException("Invalid commercial dimensions: " + b.path("id"));
                assets.put(format, new CommercialBrand.Asset(a.path("path").asText(), width, height,
                        a.path("sha256").asText()));
            }
            var brand = new CommercialBrand(b.path("id").asText(), b.path("name").asText(),
                    CommercialSector.fromId(b.path("sector").asText()), b.path("origin").asText(),
                    b.path("tier").asInt(), b.path("commercial_identity").asText(), assets);
            if (result.put(brand.id(), brand) != null)
                throw new IllegalArgumentException("Duplicate commercial ID: " + brand.id());
        }
        if (result.size() != 34) throw new IllegalArgumentException("Expected 34 approved commercial brands");
        brands = Collections.unmodifiableMap(result);
    }
    public Map<String, CommercialBrand> brands() { return brands; }
    public Optional<CommercialBrand> find(String id) { return Optional.ofNullable(id == null ? null : brands.get(id)); }
}
