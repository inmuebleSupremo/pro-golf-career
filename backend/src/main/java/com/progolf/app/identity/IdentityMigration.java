package com.progolf.app.identity;
import com.progolf.sim.player.*;
import com.progolf.sim.media.*;
import com.progolf.sim.world.WorldSnapshot;
import java.util.*;

/** Versioned identity-only transformation. No saved file writes and no world advancement. */
public final class IdentityMigration {
    private IdentityMigration() {}
    public static WorldSnapshot migrate(WorldSnapshot s, IdentityResources resources) {
        String playerId = s.playerControl() == null ? null : s.playerControl().golferId();
        var assigned = new HashMap<String, Identity>(); var oldNames = new HashMap<String, String>();
        var reserved = new HashSet<String>();
        s.golfers().forEach(g -> { if (g.controlType() == ControlType.HUMAN || g.player().id().equals(playerId) || g.player().identity().namingRevision() > 0) reserved.add(g.player().identity().fullName()); });
        // The retained insertion-order registry is a stable prefix across career saves;
        // retirement or later arrivals must not reorder collision allocation for incumbents.
        s.golfers().stream().filter(g -> g.controlType() != ControlType.HUMAN && !g.player().id().equals(playerId) && g.player().identity().namingRevision() == 0)
                .forEach(g -> { Identity next = resources.assign(g.player().identity(), g.player().id(), reserved, true); assigned.put(g.player().id(), next); oldNames.put(g.player().id(), g.player().identity().fullName()); reserved.add(next.fullName()); });
        if (assigned.isEmpty()) return s;
        var golfers = s.golfers().stream().map(g -> {
            Identity next = assigned.get(g.player().id()); if (next == null) return g;
            var p = g.player();
            return new ProfessionalGolfer.Snapshot(g.id(), new Player.Snapshot(p.id(), next, p.attributes(), p.potential(), p.handedness(), p.status(), p.attributeChanges(), p.state()), g.careerRef(), g.controlType(), g.strategy());
        }).toList();
        var media = new MediaSystem.Snapshot(s.media().feed().stream().map(n -> {
            String id = n.subjectGolferId().orElse(null); if (!assigned.containsKey(id)) return n;
            String old = oldNames.get(id), headline = n.headline(); int at = headline.indexOf(old);
            boolean supported = at == 0 || (n.type() == NewsType.MAJOR_UPSET && headline.startsWith("Upset: ") && at > 0) || (n.type() == NewsType.RISING_PROSPECT && headline.startsWith("Rising star: ") && at == 13);
            if (!supported || at < 0 || headline.indexOf(old, at + old.length()) >= 0)
                throw new IllegalStateException("Unsupported legacy subject headline for " + id + " (" + n.type() + "); migration was not persisted");
            String next = headline.substring(0, at) + assigned.get(id).fullName() + headline.substring(at + old.length());
            return new NewsEvent(n.season(), n.type(), n.subjectGolferId(), next, n.prominence());
        }).toList());
        return new WorldSnapshot(
                s.season(),
                s.week(),
                s.nextTournamentId(),
                s.replenishCounter(),
                s.previousNumberOne(),
                golfers,
                s.careers(),
                s.activeGolfers(),
                s.accounts(),
                s.physicalStates(),
                s.supportTeams(),
                s.equipment(),
                s.loadouts(),
                s.tours(),
                s.ranking(),
                s.statistics(),
                media,
                s.hallOfFameInductions(),
                s.hallOfFameMembers(),
                s.retirementSeason(),
                s.archives(),
                s.rankingSnapshots(),
                s.environmentalHistory(),
                s.healthHistory(),
                s.seasonResults(),
                s.schedule(),
                s.announcedProspects(),
                s.playerControl(),
                s.playerPendingOffers(),
                s.playerPendingStaff(),
                s.playerPendingEquipment(),
                s.achievedGoals(),
                s.staffPool(),
                s.playerActiveEquipmentDeal(),
                s.playerPendingEquipmentDeals(),
                s.unlockedAchievements(),
                s.majorsWonThisSeason(),
                s.playerCareerRecords(),
                s.courseGeneratorVersion(),
                s.defaultPinPlacementVersion(),
                s.coursePoolPolicy(),
                s.careerPreparation(),
                s.developmentCatalogueVersion(),
                s.reviewCheckpoint(),
                s.proCatalogueVersion(),
                s.proVenueRegistryVersion(),
                s.calendarPolicy());
    }
}
