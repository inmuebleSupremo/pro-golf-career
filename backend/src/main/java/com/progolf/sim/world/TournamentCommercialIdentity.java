package com.progolf.sim.world;

import java.util.List;
import java.util.Objects;

/** Frozen event-time presentation only. Never an equipment, financial or sporting rule. */
public record TournamentCommercialIdentity(String catalogueId, int revision, String fingerprint,
        String displayTitle, String titleBrandId, String presentingBrandId, List<String> officialPartnerIds) {
    public TournamentCommercialIdentity {
        Objects.requireNonNull(catalogueId); Objects.requireNonNull(fingerprint); Objects.requireNonNull(displayTitle);
        officialPartnerIds = List.copyOf(officialPartnerIds);
        if (catalogueId.isBlank() || revision < 1 || !fingerprint.matches("[a-f0-9]{64}")
                || displayTitle.isBlank() || displayTitle.length() > 300)
            throw new IllegalArgumentException("Invalid frozen tournament commercial identity");
        if (titleBrandId != null) requireBrand(titleBrandId);
        if (presentingBrandId != null) requireBrand(presentingBrandId);
        officialPartnerIds.forEach(TournamentCommercialIdentity::requireBrand);
        if (officialPartnerIds.stream().distinct().count() != officialPartnerIds.size())
            throw new IllegalArgumentException("Duplicate official partner");
    }
    private static void requireBrand(String id) {
        if (!id.matches("[A-Z]{2}[0-9]{2}")) throw new IllegalArgumentException("Invalid commercial brand ID");
    }
    public List<String> brandIds() {
        var ids = new java.util.ArrayList<>(officialPartnerIds);
        if (titleBrandId != null) ids.add(titleBrandId);
        if (presentingBrandId != null) ids.add(presentingBrandId);
        return List.copyOf(ids);
    }
}
