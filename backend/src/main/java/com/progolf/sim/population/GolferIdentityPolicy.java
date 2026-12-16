package com.progolf.sim.population;
import com.progolf.sim.player.Identity;
import java.util.Set;
/** Immutable resource-backed policy supplied by the app. No I/O or sporting randomness. */
@FunctionalInterface
public interface GolferIdentityPolicy {
    GolferIdentityPolicy LEGACY = (identity, id, reserved, preserveNationality) -> identity;
    Identity assign(Identity legacy, String id, Set<String> reserved, boolean preserveNationality);
}
