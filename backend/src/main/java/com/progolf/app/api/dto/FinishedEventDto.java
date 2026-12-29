package com.progolf.app.api.dto;

import java.util.List;

/** Sporting facts for a DONE player event before its result is committed to the career. */
public record FinishedEventDto(
        long tournamentId, String catalogueId, String tournamentName, String location,
        String tourTier, String prestige, String courseType, String hostName, String hostRegion,
        int season, int week, int scheduledRounds, List<Round> rounds,
        String playerGolferId, String playerName, int playerPosition, boolean tiedPosition,
        boolean won, boolean madeCut, int playerScore, double prize,
        String winnerGolferId, String winnerName, int winnerScore,
        Integer winningMargin, Integer shotsBehindWinner,
        boolean cutApplied, Integer cutLineScore, String playoffOutcome, String milestone,
        List<Standing> standings, TournamentCommercialDto commercialIdentity) {
    public FinishedEventDto(
        long tournamentId, String catalogueId, String tournamentName, String location,
        String tourTier, String prestige, String courseType, String hostName, String hostRegion,
        int season, int week, int scheduledRounds, List<Round> rounds,
        String playerGolferId, String playerName, int playerPosition, boolean tiedPosition,
        boolean won, boolean madeCut, int playerScore, double prize,
        String winnerGolferId, String winnerName, int winnerScore,
        Integer winningMargin, Integer shotsBehindWinner,
        boolean cutApplied, Integer cutLineScore, String playoffOutcome, String milestone,
        List<Standing> standings) { this(tournamentId, catalogueId, tournamentName, location, tourTier, prestige, courseType, hostName, hostRegion, season, week, scheduledRounds, rounds, playerGolferId, playerName, playerPosition, tiedPosition, won, madeCut, playerScore, prize, winnerGolferId, winnerName, winnerScore, winningMargin, shotsBehindWinner, cutApplied, cutLineScore, playoffOutcome, milestone, standings, null); }


    public record Round(int number, int strokes, int toPar) {}

    public record Standing(int position, String golferId, String name, int score,
                           int roundsPlayed, boolean tied, boolean madeCut, String nationality) {
        public Standing(int position, String golferId, String name, int score, int roundsPlayed, boolean tied, boolean madeCut) { this(position, golferId, name, score, roundsPlayed, tied, madeCut, null); }
    }
}
