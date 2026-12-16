package com.progolf.app.identity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.progolf.sim.core.Seeds;
import com.progolf.sim.core.SplitMix64Rng;
import com.progolf.sim.player.*;
import com.progolf.sim.population.GolferIdentityPolicy;
import java.io.IOException;
import java.text.Normalizer;
import java.util.*;

/** Bundled data is read here, never inside sim. Published choices live in immutable Identity records. */
public final class IdentityResources implements GolferIdentityPolicy {
    public record WeightedName(String text, int weight) {}
    public record Profile(String id, List<WeightedName> given, List<WeightedName> family, NameOrder order) {}
    public record Nation(String id, String label, String flag, int weight, String profile,
                         boolean humanAvailable, List<String> towns) {}
    /** Overrides are absolute component weights; unspecified components retain the shared pool weight. */
    public record NamingOption(String id, String profile, int weight,
                               Map<String, Integer> givenWeights, Map<String, Integer> familyWeights,
                               int secondFamilyPercent, Map<String, Integer> townWeights) {}
    public record Data(int revision, List<Nation> nationalities, List<Profile> profiles,
                       List<String> blockedFullNames, Map<String, List<NamingOption>> namingOptions) {}

    private final Data data;
    private final Map<String, Profile> profiles;
    private final Set<String> blocked;

    private static final class Holder { private static final IdentityResources INSTANCE = load(); }
    public static IdentityResources bundled() { return Holder.INSTANCE; }

    private static IdentityResources load() {
        try (var in = IdentityResources.class.getResourceAsStream("/identities/catalogue.json")) {
            if (in == null) throw new IllegalStateException("Missing identity catalogue");
            return new IdentityResources(new ObjectMapper().readValue(in, Data.class));
        } catch (IOException e) {
            throw new IllegalStateException("Invalid identity catalogue", e);
        }
    }

    public IdentityResources(Data input) {
        if (input.revision() != 1) throw new IllegalArgumentException("Unsupported identity catalogue revision");
        var ps = new LinkedHashMap<String, Profile>();
        for (Profile p : input.profiles()) {
            validateNames(p.given());
            validateNames(p.family());
            if (p.order() == null || ps.put(p.id(), new Profile(p.id(), List.copyOf(p.given()),
                    List.copyOf(p.family()), p.order())) != null)
                throw new IllegalArgumentException("Invalid profile");
        }
        var ns = new ArrayList<Nation>();
        var ids = new HashSet<String>();
        int total = 0;
        for (Nation n : input.nationalities()) {
            Nationality.valueOf(n.id());
            if (!ids.add(n.id()) || n.weight() < 0 || !ps.containsKey(n.profile()) || n.label().isBlank()
                    || !n.flag().matches("[a-z]{2}(?:-[a-z]{3})?"))
                throw new IllegalArgumentException("Invalid nationality " + n.id());
            if (n.weight() > 0 && n.towns().isEmpty()) throw new IllegalArgumentException("Missing towns");
            for (String town : n.towns())
                if (town.isBlank() || town.length() > 100) throw new IllegalArgumentException("Invalid town");
            total = Math.addExact(total, n.weight());
            ns.add(new Nation(n.id(), n.label(), n.flag(), n.weight(), n.profile(), n.humanAvailable(),
                    List.copyOf(n.towns())));
        }
        if (total <= 0 || ns.stream().filter(n -> n.weight() > 0).count() != 25
                || ns.stream().anyMatch(n -> n.id().equals("GBR") && n.weight() != 0))
            throw new IllegalArgumentException("Invalid AI eligibility");

        var options = new LinkedHashMap<String, List<NamingOption>>();
        if (input.namingOptions() != null) for (var entry : input.namingOptions().entrySet()) {
            Nation nation = ns.stream().filter(n -> n.id().equals(entry.getKey())).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown naming nationality " + entry.getKey()));
            if (entry.getValue().isEmpty()) throw new IllegalArgumentException("Empty naming options");
            var choices = new ArrayList<NamingOption>();
            var optionIds = new HashSet<String>();
            int optionTotal = 0;
            for (var choice : entry.getValue()) {
                Profile p = ps.get(choice.profile());
                if (p == null || choice.id().isBlank() || !optionIds.add(choice.id()) || choice.weight() <= 0
                        || choice.secondFamilyPercent() < 0 || choice.secondFamilyPercent() > 100)
                    throw new IllegalArgumentException("Invalid naming option " + choice.id());
                var given = validatedOverrides(choice.givenWeights(), p.given().stream().map(WeightedName::text).toList());
                var family = validatedOverrides(choice.familyWeights(), p.family().stream().map(WeightedName::text).toList());
                var towns = validatedOverrides(choice.townWeights(), nation.towns());
                totalWeight(p.given(), given);
                totalWeight(p.family(), family);
                int townTotal = 0;
                for (String town : nation.towns()) townTotal = Math.addExact(townTotal, towns.getOrDefault(town, 1));
                optionTotal = Math.addExact(optionTotal, choice.weight());
                choices.add(new NamingOption(choice.id(), choice.profile(), choice.weight(), given, family,
                        choice.secondFamilyPercent(), towns));
            }
            options.put(entry.getKey(), List.copyOf(choices));
        }
        this.profiles = Collections.unmodifiableMap(ps);
        this.data = new Data(input.revision(), List.copyOf(ns), List.copyOf(ps.values()),
                List.copyOf(input.blockedFullNames()), Collections.unmodifiableMap(options));
        this.blocked = new HashSet<>();
        input.blockedFullNames().forEach(x -> blocked.add(blockKey(x)));
    }

    private static Map<String, Integer> validatedOverrides(Map<String, Integer> overrides, List<String> allowed) {
        if (overrides == null) return Map.of();
        for (var entry : overrides.entrySet())
            if (!allowed.contains(entry.getKey()) || entry.getValue() == null || entry.getValue() <= 0)
                throw new IllegalArgumentException("Invalid naming override " + entry.getKey());
        return Map.copyOf(overrides);
    }

    private static void validateNames(List<WeightedName> names) {
        if (names.isEmpty()) throw new IllegalArgumentException("Empty names");
        var seen = new HashSet<String>();
        int sum = 0;
        for (var n : names) {
            if (n.text().isBlank() || !n.text().equals(n.text().strip()) || n.text().length() > 50
                    || n.weight() <= 0 || !Normalizer.isNormalized(n.text(), Normalizer.Form.NFC)
                    || !seen.add(key(n.text())))
                throw new IllegalArgumentException("Invalid name: " + n.text());
            sum = Math.addExact(sum, n.weight());
        }
    }

    public Data data() { return data; }
    public Nation nation(String id) {
        return data.nationalities().stream().filter(n -> n.id().equals(id)).findFirst().orElseThrow();
    }
    public static String key(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFC).replace('’', '\'').strip()
                .replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
    private static String blockKey(String name) {
        return Normalizer.normalize(key(name), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
    boolean isBlocked(String fullName) { return blocked.contains(blockKey(fullName)); }
    private static long seed(String id, long salt) {
        long seed = salt;
        for (int c : id.codePoints().toArray()) seed = Seeds.deriveSeed(seed, c);
        return seed;
    }

    private Nation choose(String id, boolean british) {
        var options = data.nationalities().stream().filter(n -> n.weight() > 0
                && (!british || Set.of("ENG", "SCO", "WAL", "NIR").contains(n.id()))).toList();
        int total = options.stream().mapToInt(Nation::weight).sum();
        int draw = (int) Math.floorMod(new SplitMix64Rng(seed(id, british ? 0x484f4d45L : 0x4e4154494f4eL)).nextLong(), total);
        for (var n : options) { draw -= n.weight(); if (draw < 0) return n; }
        throw new IllegalStateException("Nationality selection");
    }

    /** Selected once outside collision retries, on its own cosmetic stream. Not a stored demographic field. */
    NamingOption namingOption(String id, Nation nation) {
        var options = data.namingOptions().get(nation.id());
        if (options == null) return new NamingOption(nation.profile(), nation.profile(), 1, Map.of(), Map.of(),
                nation.profile().equals("spanish") ? 25 : 0, Map.of());
        int draw = (int) Math.floorMod(new SplitMix64Rng(seed(id, 0x50524f46494c45L)).nextLong(),
                options.stream().mapToInt(NamingOption::weight).sum());
        for (var option : options) { draw -= option.weight(); if (draw < 0) return option; }
        throw new IllegalStateException("Naming profile selection");
    }

    private static int totalWeight(List<WeightedName> pool, Map<String, Integer> overrides) {
        int total = 0;
        for (var name : pool) total = Math.addExact(total, overrides.getOrDefault(name.text(), name.weight()));
        return total;
    }
    private static String pick(List<WeightedName> pool, Map<String, Integer> overrides, SplitMix64Rng rng) {
        int draw = (int) Math.floorMod(rng.nextLong(), totalWeight(pool, overrides));
        for (var n : pool) {
            draw -= overrides.getOrDefault(n.text(), n.weight());
            if (draw < 0) return n.text();
        }
        throw new IllegalStateException("Name selection");
    }
    private static String town(Nation nation, NamingOption option, String id) {
        int total = 0;
        for (String town : nation.towns()) total += option.townWeights().getOrDefault(town, 1);
        int draw = (int) Math.floorMod(new SplitMix64Rng(seed(id, 0x544f574eL)).nextLong(), total);
        for (String town : nation.towns()) {
            draw -= option.townWeights().getOrDefault(town, 1);
            if (draw < 0) return town;
        }
        throw new IllegalStateException("Hometown selection");
    }

    @Override public Identity assign(Identity legacy, String id, Set<String> reserved, boolean preserveNationality) {
        if (legacy.namingRevision() > 0) return legacy;
        Nation nation = preserveNationality
                ? legacy.nationality() == Nationality.GBR ? choose(id, true) : nation(legacy.nationality().name())
                : choose(id, false);
        NamingOption option = namingOption(id, nation);
        Profile profile = profiles.get(option.profile());
        String town = town(nation, option, id);
        Set<String> used = new HashSet<>();
        reserved.forEach(n -> used.add(key(n)));
        for (int attempt = 0; attempt < 2048; attempt++) {
            var rng = new SplitMix64Rng(Seeds.deriveSeed(seed(id, 0x4e414d45L), attempt));
            String given = pick(profile.given(), option.givenWeights(), rng);
            String family = pick(profile.family(), option.familyWeights(), rng);
            if (option.secondFamilyPercent() > 0 && Math.floorMod(rng.nextLong(), 100) < option.secondFamilyPercent()) {
                String second = pick(profile.family(), option.familyWeights(), rng);
                if (!second.equals(family) && (family + " " + second).length() <= 50) family += " " + second;
            }
            var identity = new Identity(given, family, Nationality.valueOf(nation.id()), legacy.dateOfBirth(),
                    legacy.archetype(), profile.order(), town, data.revision());
            if (!used.contains(key(identity.fullName())) && !isBlocked(identity.fullName())) return identity;
        }
        throw new IllegalStateException("Naming resource exhausted for " + nation.id());
    }
}
