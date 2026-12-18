package com.progolf.app.identity;
import com.progolf.app.api.dto.GolferProfileDto;
import com.progolf.sim.core.Attribute;
import com.progolf.sim.tournament.TournamentResult;
import com.progolf.sim.world.*;
import java.util.*;
/** Aggregates existing records without advancing, caching mutable state or creating synthetic history. */
public final class GolferProfiles {
    private GolferProfiles() {}
    public static GolferProfileDto read(World world, String id) {
        var career = world.careerOf(id); if (career == null) return null;
        var golfer = world.golferOf(id); var identity = career.player().identity();
        var characteristics = new ArrayList<String>();
        golfer.policy().ifPresent(p -> characteristics.add(label(p.defaultStrategy().name()) + " approach"));
        Arrays.stream(Attribute.values()).sorted(Comparator.comparingInt((Attribute a) -> career.player().attributes().get(a)).reversed())
                .limit(3).forEach(a -> characteristics.add(label(a.name())));
        var recent = new ArrayList<GolferProfileDto.RecentResult>();
        var current = world.currentSchedule().stream().map(e -> world.resultOf(e.tournamentId()).orElse(null)).filter(Objects::nonNull).toList();
        addResults(recent, current, world.currentSchedule(), world.currentSeason(), id);
        var archives = world.archives();
        for (int i = archives.size() - 1; i >= 0 && recent.size() < 5; i--) {
            var archive = archives.get(i); addResults(recent, archive.results(), archive.schedule(), archive.season(), id);
        }
        recent.sort(Comparator.comparingInt(GolferProfileDto.RecentResult::season).thenComparing(GolferProfileDto.RecentResult::week, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
        var tour = career.isRetired() ? Optional.<com.progolf.sim.tour.TourTier>empty() : world.tourOf(id);
        Integer seasonPoints = null, seasonPlace = null;
        boolean seasonTied = false;
        if (tour.isPresent()) {
            var points = world.tourSeasonPoints(tour.get());
            seasonPoints = points.getOrDefault(id, 0);
            if (seasonPoints > 0) {
                final int earned = seasonPoints;
                // Joint points-place is a profile projection only. Do not change the engine's ID tie-break.
                seasonPlace = 1 + (int) points.values().stream().filter(p -> p > earned).count();
                seasonTied = points.values().stream().filter(p -> p == earned).count() > 1;
            }
        }
        return new GolferProfileDto(id, identity.fullName(), identity.compactName(), identity.nationality().name(),
                career.age(), identity.hometown(), tour.map(Enum::name).orElse(null), career.isRetired(), career.player().handedness().name(),
                career.isRetired() ? null : world.currentRanking().positionOf(id).orElse(null), seasonPlace, seasonPoints, seasonTied, career.statistics().wins(), career.statistics().majorsWon(),
                world.financialAccountOf(id).tournamentEarnings(), List.copyOf(characteristics), recent.stream().limit(5).toList(),world.financialAccountOf(id).commercial().agreements().stream()
                    .filter(a->a.status().equals("ACTIVE")).map(a->new GolferProfileDto.Partner(a.terms().brandId(),a.terms().name(),a.terms().sector())).toList());
    }
    private static void addResults(List<GolferProfileDto.RecentResult> output, List<TournamentResult> results, List<ScheduledTournament> schedule, int season, String id) {
        var weeks = new HashMap<Long,Integer>(); schedule.forEach(e -> weeks.put(e.tournamentId(), e.week()));
        for (var r : results) r.finishingOrder().stream().filter(f -> f.golfer().player().id().equals(id)).findFirst().ifPresent(f ->
            output.add(new GolferProfileDto.RecentResult(r.tournamentName(), season, weeks.get(r.tournamentId()), f.position(), f.score(), f.madeCut(), f.withdrawn(), f.prize())));
    }
    private static String label(String value) { String s=value.toLowerCase(Locale.ROOT).replace('_',' '); return Character.toUpperCase(s.charAt(0))+s.substring(1); }
}
