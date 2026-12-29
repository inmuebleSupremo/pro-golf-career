package com.progolf.sim.world;

import com.progolf.sim.tournament.EventPrestige;
import com.progolf.sim.course.PinPlacementVersion;
import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.tour.TourTier;
import java.util.Objects;

/**
 * One tournament allocated in a season schedule (REQ-101/106): the week it is played, the tour tier whose
 * members contest it (for a major, the tier of its base competitive level — its field is cross-tour), the
 * course (by shared-pool or tour venue-registry index) it is played on, its {@link EventPrestige},
 * unique occurrence id, and optional permanent catalogue and venue identities.
 */
public record ScheduledTournament(int week, TourTier tier, int courseIndex, EventPrestige prestige,
                                   long tournamentId, PinPlacementVersion pinPlacementVersion, PuttingPolicy puttingPolicy,
                                    String catalogueId, String venueId, TournamentCommercialIdentity commercialIdentity) {

    public ScheduledTournament {
        Objects.requireNonNull(tier, "tier");
        Objects.requireNonNull(prestige, "prestige");
        if (commercialIdentity != null && !commercialIdentity.catalogueId().equals(catalogueId))
            throw new IllegalArgumentException("Commercial identity does not match sporting catalogue ID");
        // Jackson supplies null for pre-policy save files; that is explicitly historical LEGACY_V1.
        pinPlacementVersion = pinPlacementVersion == null ? PinPlacementVersion.LEGACY_V1 : pinPlacementVersion;
        puttingPolicy = puttingPolicy == null ? PuttingPolicy.LEGACY : puttingPolicy;
        if (week < 1) {
            throw new IllegalArgumentException("week must be >= 1: " + week);
        }
    }

    public ScheduledTournament(int week, TourTier tier, int courseIndex, EventPrestige prestige,
            long tournamentId, PinPlacementVersion pinPlacementVersion, PuttingPolicy puttingPolicy,
            String catalogueId, String venueId) {
        this(week, tier, courseIndex, prestige, tournamentId, pinPlacementVersion, puttingPolicy,
                catalogueId, venueId, null);
    }

    public ScheduledTournament withCommercialIdentity(TournamentCommercialIdentity identity) {
        return new ScheduledTournament(week, tier, courseIndex, prestige, tournamentId,
                pinPlacementVersion, puttingPolicy, catalogueId, venueId, identity);
    }

    /** Historical schedules have no permanent catalogue or venue identity. */
    public ScheduledTournament(int week, TourTier tier, int courseIndex, EventPrestige prestige,
                               long tournamentId, PinPlacementVersion pinPlacementVersion, PuttingPolicy puttingPolicy) {
        this(week, tier, courseIndex, prestige, tournamentId, pinPlacementVersion, puttingPolicy, null, null);
    }

    /** Development catalogue and historical source-compatible construction. */
    public ScheduledTournament(int week, TourTier tier, int courseIndex, EventPrestige prestige,
                               long tournamentId, PinPlacementVersion pinPlacementVersion, PuttingPolicy puttingPolicy,
                               String catalogueId) {
        this(week, tier, courseIndex, prestige, tournamentId, pinPlacementVersion, puttingPolicy,
                catalogueId, null);
    }

    /** A regular tour event of the given tier (the common case). */
    public ScheduledTournament(int week, TourTier tier, int courseIndex, long tournamentId) {
        this(week, tier, courseIndex, EventPrestige.REGULAR, tournamentId, PinPlacementVersion.LEGACY_V1, PuttingPolicy.LEGACY);
    }

    /** Source-compatible constructor for historical schedule fixtures. */
    public ScheduledTournament(int week, TourTier tier, int courseIndex, EventPrestige prestige, long tournamentId) {
        this(week, tier, courseIndex, prestige, tournamentId, PinPlacementVersion.LEGACY_V1, PuttingPolicy.LEGACY);
    }

    /** Source-compatible pin-policy constructor; putting remains legacy unless explicitly opted in. */
    public ScheduledTournament(int week, TourTier tier, int courseIndex, EventPrestige prestige, long tournamentId,
                               PinPlacementVersion pinPlacementVersion) {
        this(week, tier, courseIndex, prestige, tournamentId, pinPlacementVersion, PuttingPolicy.LEGACY);
    }

    /** Explicit construction seam for a new event that has been deliberately approved for physical putting. */
    public static ScheduledTournament physicalV1(int week, TourTier tier, int courseIndex, EventPrestige prestige,
                                                 long tournamentId, PinPlacementVersion pinPlacementVersion) {
        return new ScheduledTournament(week, tier, courseIndex, prestige, tournamentId, pinPlacementVersion,
                PuttingPolicy.PHYSICAL_V1);
    }
}
