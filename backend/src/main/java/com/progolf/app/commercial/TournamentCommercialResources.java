package com.progolf.app.commercial;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.progolf.sim.world.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** One approved runtime assignment source. I/O and provenance checks stay outside the engine. */
public final class TournamentCommercialResources {
    public static final String APPROVED_CONTENT_SHA256 = "80df46db3dc68fe3cccfe6b66e8318c012bf9c647e7d22a23a779a396fbeee5d";
    private final Map<String, TournamentCommercialIdentity> assignments;
    private static final class Holder { static final TournamentCommercialResources INSTANCE = load(); }
    public static TournamentCommercialResources bundled() { return Holder.INSTANCE; }
    private static TournamentCommercialResources load() {
        try (var in = TournamentCommercialResources.class.getResourceAsStream("/commercial/tournament-assignments.json")) {
            if (in == null) throw new IllegalStateException("Missing tournament assignments");
            var source = new ObjectMapper().readTree(in);
            if (source.path("revision").asInt() != 1) throw new IllegalStateException("Unapproved bundled assignment revision");
            return new TournamentCommercialResources(source);
        } catch (java.io.IOException e) { throw new IllegalStateException("Invalid tournament assignments", e); }
    }
    /** Also accepts labelled later revisions for isolated compatibility tests; production bundles revision one. */
    public TournamentCommercialResources(JsonNode source) {
        int revision = source.path("revision").asInt();
        String fingerprint = sha256(source.toString().getBytes(StandardCharsets.UTF_8));
        if (source.path("schemaVersion").asInt() != 1 || revision < 1 || !source.path("assignments").isArray()
                || (revision == 1 && !fingerprint.equals(APPROVED_CONTENT_SHA256)))
            throw new IllegalArgumentException("Invalid or altered tournament assignment revision");
        var brands = CommercialResources.bundled().brands();
        var result = new LinkedHashMap<String, TournamentCommercialIdentity>();
        for (var row : source.path("assignments")) {
            String id = row.path("catalogueId").asText();
            var dev = DevelopmentTourCatalogue.events().stream().filter(e -> e.id().equals(id)).findFirst();
            var pro = ProTourCatalogue.events().stream().filter(e -> e.id().equals(id)).findFirst();
            if (dev.isEmpty() && pro.isEmpty()) throw new IllegalArgumentException("Unknown tournament: " + id);
            String name = dev.isPresent() ? dev.get().name() : pro.get().name();
            int week = dev.isPresent() ? dev.get().week() : pro.get().week();
            String tour = dev.isPresent() ? "DEVELOPMENT" : "PRO";
            if (!name.equals(row.path("sportingName").asText()) || week != row.path("week").asInt()
                    || !tour.equals(row.path("tour").asText()) || !row.path("officialPartnerIds").isArray())
                throw new IllegalArgumentException("Tournament assignment catalogue mismatch: " + id);
            var partners = new ArrayList<String>(); row.path("officialPartnerIds").forEach(p -> partners.add(p.asText()));
            var value = new TournamentCommercialIdentity(id, revision, fingerprint, row.path("displayTitle").asText(),
                    nullable(row, "titleBrandId"), nullable(row, "presentingBrandId"), partners);
            if (value.brandIds().stream().anyMatch(b -> !brands.containsKey(b)) || result.put(id, value) != null)
                throw new IllegalArgumentException("Invalid event commercial references: " + id);
            var prestige = dev.isPresent() ? dev.get().prestige() : pro.get().prestige();
            if ((prestige.isMajor() || prestige == com.progolf.sim.tournament.EventPrestige.TOUR_CHAMPIONSHIP)
                    && !name.equals(value.displayTitle())) throw new IllegalArgumentException("Protected tournament title changed");
        }
        if (result.size() != 40) throw new IllegalArgumentException("Expected all 40 tournament assignments");
        assignments = Collections.unmodifiableMap(result);
    }
    private static String nullable(JsonNode row, String name) { return row.path(name).isNull() ? null : row.path(name).asText(); }
    private static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    public Map<String, TournamentCommercialIdentity> assignments() { return assignments; }
}
