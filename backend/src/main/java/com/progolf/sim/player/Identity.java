package com.progolf.sim.player;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A golfer's permanent, immutable identity (REQ-002/015). Set once at creation. The versioned legacy AI migration is the sole controlled exception. Names
 * support international characters and must be 1-50 characters.
 */
public record Identity(String firstName, String lastName, Nationality nationality, LocalDate dateOfBirth, Archetype archetype, NameOrder nameOrder, String hometown, int namingRevision) {

    public Identity(String firstName, String lastName, Nationality nationality, LocalDate dateOfBirth, Archetype archetype) {
        this(firstName, lastName, nationality, dateOfBirth, archetype, NameOrder.GIVEN_FIRST, null, 0);
    }

    private static final int NAME_MIN = 1;
    private static final int NAME_MAX = 50;

    public Identity {
        nameOrder = nameOrder == null ? NameOrder.GIVEN_FIRST : nameOrder;
        if (namingRevision < 0 || (hometown != null && (hometown.isBlank() || hometown.length() > 100))) {
            throw new IllegalArgumentException("Invalid identity metadata");
        }
        firstName = requireName(firstName, "firstName");
        lastName = requireName(lastName, "lastName");
        Objects.requireNonNull(nationality, "nationality");
        Objects.requireNonNull(dateOfBirth, "dateOfBirth");
        Objects.requireNonNull(archetype, "archetype");
    }

    private static String requireName(String value, String field) {
        Objects.requireNonNull(value, field);
        int length = value.strip().length();
        if (length < NAME_MIN || value.length() > NAME_MAX) {
            throw new IllegalArgumentException(field + " must be " + NAME_MIN + "-" + NAME_MAX + " characters");
        }
        return value;
    }

    /** Compact presentation preserves the entire compound family name. */
    public String compactName() {
        String initial = new String(Character.toChars(firstName.codePointAt(0))) + ".";
        return nameOrder == NameOrder.FAMILY_FIRST ? lastName + " " + initial : initial + " " + lastName;
    }

    /** Full display name. */
    public String fullName() {
        return nameOrder == NameOrder.FAMILY_FIRST ? lastName + " " + firstName : firstName + " " + lastName;
    }
}
