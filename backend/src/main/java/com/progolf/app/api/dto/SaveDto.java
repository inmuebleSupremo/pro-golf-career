package com.progolf.app.api.dto;

/**
 * The GraphQL view of a stored saved game's metadata (capability graphql-api): the save id, the ISO-8601
 * instant it was saved, the season and week it captured, and available saved golfer identity, tour and
 * lineage. Projects {@code com.progolf.app.persistence.SaveMetadata}.
 */
public record SaveDto(String saveId, String savedAt, int season, int week, String playerGolferId,
                      String playerName, String currentTour, String careerLineageId, int formatVersion, boolean compatible) {
}
