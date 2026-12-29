package com.progolf.app.api.dto;

import java.util.List;

/** Completed-field-round facts only; never mixes an active shot or a future round into review. */
public record RoundReviewDto(long tournamentId, String catalogueId, String tournamentName, String location,
                             String tourTier, String prestige, String courseType, String hostName, String hostRegion,
                             int formatRounds, boolean formatHasCut, int completedRound, int nextRound,
                             int remainingRounds, int holesInNextRound, int totalRemainingHoles,
                             String standingsLabel, String playerGolferId, int roundStrokes, int roundToPar,
                             int cumulativeToPar, int position, boolean tiedPosition, int strokesBehind,
                             int leadMargin, String cutStatus, String checkpointState,
                             List<CompletedRoundDto> completedRounds,
                             List<LeaderboardRowDto> leaderboard, TournamentCommercialDto commercialIdentity) {
    public RoundReviewDto(long tournamentId, String catalogueId, String tournamentName, String location,
                             String tourTier, String prestige, String courseType, String hostName, String hostRegion,
                             int formatRounds, boolean formatHasCut, int completedRound, int nextRound,
                             int remainingRounds, int holesInNextRound, int totalRemainingHoles,
                             String standingsLabel, String playerGolferId, int roundStrokes, int roundToPar,
                             int cumulativeToPar, int position, boolean tiedPosition, int strokesBehind,
                             int leadMargin, String cutStatus, String checkpointState,
                             List<CompletedRoundDto> completedRounds,
                             List<LeaderboardRowDto> leaderboard) { this(tournamentId, catalogueId, tournamentName, location, tourTier, prestige, courseType, hostName, hostRegion, formatRounds, formatHasCut, completedRound, nextRound, remainingRounds, holesInNextRound, totalRemainingHoles, standingsLabel, playerGolferId, roundStrokes, roundToPar, cumulativeToPar, position, tiedPosition, strokesBehind, leadMargin, cutStatus, checkpointState, completedRounds, leaderboard, null); }

    public record CompletedRoundDto(int roundNumber, int strokes, int toPar,
                                    List<RoundScorecardDto.HoleScoreDto> holes) {
    }
}
