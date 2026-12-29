package com.progolf.app.api.dto;

import com.progolf.sim.world.TournamentCommercialIdentity;
import java.util.List;

/** Captured event-time title and roles; canonical brand names/art remain in the approved catalogue. */
public record TournamentCommercialDto(String catalogueId, int revision, String fingerprint,
        String displayTitle, String titleBrandId, String presentingBrandId, List<String> officialPartnerIds) {
    public static TournamentCommercialDto of(TournamentCommercialIdentity value) {
        return value == null ? null : new TournamentCommercialDto(value.catalogueId(), value.revision(),
                value.fingerprint(), value.displayTitle(), value.titleBrandId(), value.presentingBrandId(), value.officialPartnerIds());
    }
}
