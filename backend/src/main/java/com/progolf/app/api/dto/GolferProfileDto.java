package com.progolf.app.api.dto;
import java.util.List;
/** Read-only public sporting facts; no DOB, hidden potential, biographies or new tracking. */
public record GolferProfileDto(String golferId, String name, String compactName, String nationality,
        int age, String hometown, String tour, boolean retired, String handedness,
        Integer worldRanking, Integer tourStanding, Integer tourSeasonPoints, boolean tourStandingTied, int wins, int majors, double careerEarnings,
        List<String> playingCharacteristics, List<RecentResult> recentResults, List<Partner> partners) {
    public record Partner(String brandId, String name, String sector) {}
    public record RecentResult(String eventName, int season, Integer week, int position, int score,
                               boolean madeCut, boolean withdrawn, double earnings) {}
}
