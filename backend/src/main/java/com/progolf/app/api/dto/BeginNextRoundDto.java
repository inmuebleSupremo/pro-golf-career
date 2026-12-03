package com.progolf.app.api.dto;

/** Typed guarded progression outcome plus the authoritative current session status. */
public record BeginNextRoundDto(String outcome, WorldStatusDto status) {
}
