package com.progolf.app.api.dto;
/** Existing archived sporting facts, projected without new tracking or invented venue/date data. */
public record HistoricalResultDto(long tournamentId, String name, int season, Integer week, EventResultDto result, TournamentCommercialDto commercialIdentity) {
    public HistoricalResultDto(long tournamentId, String name, int season, Integer week, EventResultDto result) { this(tournamentId, name, season, week, result, null); }
}
