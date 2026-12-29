package com.progolf.app.persistence;

import java.time.Instant;

/**
 * Display metadata for a save (spec: save-persistence): enough to list saves without inspecting the whole
 * world. Optional display identity and lineage are captured only by newer saves; historical saves leave
 * them null. {@code playerGolferId} is null for an autonomous world.
 */
public record SaveMetadata(String saveId, Instant savedAt, int season, int week, String playerGolferId,
                           String playerName, String currentTour, String careerLineageId,
                           int formatVersion, boolean compatible) {
    public SaveMetadata(String saveId, Instant savedAt, int season, int week, String playerGolferId,
                        String playerName, String currentTour, String careerLineageId) {
        this(saveId,savedAt,season,week,playerGolferId,playerName,currentTour,careerLineageId,10,true);
    }
    /** Retains source and test compatibility; older persisted metadata deserializes missing fields as null. */
    public SaveMetadata(String saveId, Instant savedAt, int season, int week, String playerGolferId) {
        this(saveId, savedAt, season, week, playerGolferId, null, null, null);
    }
}
