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
                             List<LeaderboardRowDto> leaderboard) {
    public record CompletedRoundDto(int roundNumber, int strokes, int toPar,
                                    List<RoundScorecardDto.HoleScoreDto> holes) {
    }
}
