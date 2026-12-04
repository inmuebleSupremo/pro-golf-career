package com.progolf.sim.world;

import com.progolf.sim.core.Seeds;
import com.progolf.sim.course.EnvironmentClassification;
import com.progolf.sim.tournament.EventPrestige;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Permanent identities and lightweight, geographically eligible venue recipes for the standard Pro Tour. */
public final class ProTourCatalogue {
    public static final int VERSION = 1;
    public static final int VENUE_VERSION = 1;

    public enum HostPolicy { FIXED, ROTATING }

    public record Event(String id, String name, String location, int week, EventPrestige prestige,
                        EnvironmentClassification classification, HostPolicy hostPolicy,
                        List<String> eligibleRegions, String country) {
        public Event {
            eligibleRegions = List.copyOf(eligibleRegions);
            if (eligibleRegions.isEmpty()) throw new IllegalArgumentException("An event needs a host region");
        }
    }

    public record Venue(String id, String eventId, int ordinal, String region, String country,
                        EnvironmentClassification classification) { }

    private static final List<Event> EVENTS = List.of(
            event("pro-baja-peninsula", "Baja Peninsula Open", "Los Cabos, Baja California Sur, Mexico", 1, EventPrestige.REGULAR, EnvironmentClassification.DESERT, HostPolicy.ROTATING, "Mexico", "Los Cabos, Baja California Sur"),
            event("pro-lone-star", "Lone Star Invitational", "Texas, USA", 2, EventPrestige.REGULAR, EnvironmentClassification.PARKLAND, HostPolicy.ROTATING, "USA", "San Antonio, Texas", "Austin, Texas", "Dallas, Texas"),
            event("pro-sunshine-state", "Sunshine State Showdown", "Florida, USA", 4, EventPrestige.SIGNATURE, EnvironmentClassification.PARKLAND, HostPolicy.ROTATING, "USA", "Orlando, Florida", "Jacksonville, Florida", "Tampa, Florida"),
            event("pro-palmetto", "Palmetto Classic", "Aiken, South Carolina, USA", 5, EventPrestige.REGULAR, EnvironmentClassification.HEATHLAND, HostPolicy.ROTATING, "USA", "Aiken, South Carolina"),
            event("pro-grandmaster", "The Grandmaster Invitational", "Georgia, USA", 7, EventPrestige.MAJOR, EnvironmentClassification.PARKLAND, HostPolicy.FIXED, "USA", "Augusta area, Georgia"),
            event("pro-queen-city", "Queen City Championship", "Charlotte, North Carolina, USA", 8, EventPrestige.REGULAR, EnvironmentClassification.WOODLAND, HostPolicy.ROTATING, "USA", "Charlotte, North Carolina"),
            event("pro-great-lakes", "Great Lakes Classic", "Michigan, USA", 9, EventPrestige.REGULAR, EnvironmentClassification.HEATHLAND, HostPolicy.ROTATING, "USA", "Grand Rapids, Michigan", "Lansing, Michigan", "Traverse City, Michigan"),
            event("pro-prairie-state", "Prairie State Open", "Illinois, USA", 10, EventPrestige.REGULAR, EnvironmentClassification.PARKLAND, HostPolicy.ROTATING, "USA", "Chicago area, Illinois", "Peoria, Illinois", "Springfield, Illinois"),
            event("pro-canadian-national", "Canadian National Open", "Ontario, Canada", 11, EventPrestige.REGULAR, EnvironmentClassification.WOODLAND, HostPolicy.ROTATING, "Canada", "Toronto area, Ontario", "Ottawa, Ontario", "Muskoka, Ontario"),
            event("pro-new-england", "New England Invitational", "Cape Cod, Massachusetts, USA", 12, EventPrestige.REGULAR, EnvironmentClassification.LINKS, HostPolicy.ROTATING, "USA", "Cape Cod, Massachusetts"),
            event("pro-national-open", "The National Open", "USA", 14, EventPrestige.MAJOR, EnvironmentClassification.PARKLAND, HostPolicy.ROTATING, "USA", "New York, USA", "Virginia, USA", "North Carolina, USA"),
            event("pro-irish-links", "Irish Links Open", "Western coastal Ireland", 15, EventPrestige.REGULAR, EnvironmentClassification.LINKS, HostPolicy.ROTATING, "Ireland", "County Clare, Ireland", "County Kerry, Ireland", "County Galway, Ireland"),
            event("pro-berkshire", "Berkshire Classic", "Berkshire, England", 16, EventPrestige.REGULAR, EnvironmentClassification.HEATHLAND, HostPolicy.ROTATING, "England", "Berkshire, England"),
            event("pro-links-of-britain", "Links of Britain Championship", "Western Scotland / Ayrshire", 17, EventPrestige.SIGNATURE, EnvironmentClassification.LINKS, HostPolicy.ROTATING, "Scotland", "Ayrshire, Scotland", "Argyll, Scotland", "Dumfries and Galloway, Scotland"),
            event("pro-seaside-open", "The Seaside Open", "Great Britain and Ireland", 21, EventPrestige.MAJOR, EnvironmentClassification.LINKS, HostPolicy.ROTATING, "Great Britain and Ireland", "Ayrshire, Scotland", "Northumberland, England", "County Down, Northern Ireland"),
            event("pro-low-countries", "Low Countries Invitational", "Netherlands", 22, EventPrestige.SIGNATURE, EnvironmentClassification.HEATHLAND, HostPolicy.ROTATING, "Netherlands", "North Brabant, Netherlands", "Gelderland, Netherlands", "Utrecht, Netherlands"),
            event("pro-continental", "The Continental Championship", "Continental Europe", 24, EventPrestige.MAJOR, EnvironmentClassification.HEATHLAND, HostPolicy.ROTATING, "Continental Europe", "Netherlands", "Belgium", "Germany"),
            event("pro-desert-mountain", "Desert Mountain Challenge", "Southern Utah, USA", 27, EventPrestige.REGULAR, EnvironmentClassification.DESERT, HostPolicy.ROTATING, "USA", "St. George, Utah", "Hurricane, Utah", "Washington County, Utah"),
            event("pro-blue-ridge", "Blue Ridge Mountain Open", "Western North Carolina, USA", 28, EventPrestige.REGULAR, EnvironmentClassification.WOODLAND, HostPolicy.ROTATING, "USA", "Asheville area, North Carolina", "Hendersonville, North Carolina", "Boone, North Carolina"),
            event("pro-tour-championship", "Pro Tour Championship", "Georgia, USA", 30, EventPrestige.TOUR_CHAMPIONSHIP, EnvironmentClassification.PARKLAND, HostPolicy.FIXED, "USA", "Atlanta area, Georgia")
    );

    private static final Map<String, Event> BY_ID;
    private static final Map<Integer, Event> BY_WEEK;
    private static final List<Venue> VENUES;
    private static final Map<String, List<Integer>> ELIGIBLE_INDICES;

    static {
        Map<String, Event> byId = new LinkedHashMap<>();
        Map<Integer, Event> byWeek = new LinkedHashMap<>();
        Map<String, List<Integer>> eligible = new LinkedHashMap<>();
        List<Venue> venues = new ArrayList<>();
        for (Event event : EVENTS) {
            if (byId.put(event.id(), event) != null || byWeek.put(event.week(), event) != null) {
                throw new IllegalStateException("Duplicate Pro Tour catalogue identity");
            }
            int capacity = event.hostPolicy() == HostPolicy.FIXED ? 1 : 3;
            List<Integer> indices = new ArrayList<>();
            for (int ordinal = 0; ordinal < capacity; ordinal++) {
                indices.add(venues.size());
                String region = event.eligibleRegions().get(ordinal % event.eligibleRegions().size());
                venues.add(new Venue(event.id() + "-" + ordinal, event.id(), ordinal,
                        region, venueCountry(event, region), event.classification()));
            }
            eligible.put(event.id(), List.copyOf(indices));
        }
        if (venues.size() != 56) throw new IllegalStateException("Pro venue registry must have 56 recipes");
        BY_ID = Map.copyOf(byId);
        BY_WEEK = Map.copyOf(byWeek);
        VENUES = List.copyOf(venues);
        ELIGIBLE_INDICES = Map.copyOf(eligible);
    }

    private ProTourCatalogue() { }

    private static Event event(String id, String name, String location, int week, EventPrestige prestige,
                               EnvironmentClassification classification, HostPolicy hostPolicy,
                               String country, String... regions) {
        return new Event(id, name, location, week, prestige, classification, hostPolicy, List.of(regions), country);
    }

    private static String venueCountry(Event event, String region) {
        if (event.id().equals("pro-continental")) return region;
        if (event.id().equals("pro-seaside-open")) return region.substring(region.lastIndexOf(", ") + 2);
        return event.country();
    }

    public static List<Event> events() { return EVENTS; }
    public static List<Venue> venues() { return VENUES; }
    public static Event forWeek(int week) { return Objects.requireNonNull(BY_WEEK.get(week), "No Pro event for week " + week); }
    public static Event forId(String id) { return Objects.requireNonNull(BY_ID.get(id), "Unknown Pro event " + id); }
    public static Venue venue(int index) { return VENUES.get(index); }
    public static List<Integer> eligibleIndices(String eventId) {
        return Objects.requireNonNull(ELIGIBLE_INDICES.get(eventId), "Unknown Pro event " + eventId);
    }
    public static int selectedVenueIndex(Event event, long worldSeed, int season) {
        if (season < 1) throw new IllegalArgumentException("season must be positive");
        List<Integer> indices = eligibleIndices(event.id());
        int offset = Math.floorMod(Seeds.deriveSeed(worldSeed ^ 0x50524f484f5354L,
                event.id().hashCode()), indices.size());
        return indices.get((offset + season - 1) % indices.size());
    }
}
