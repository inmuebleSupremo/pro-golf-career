package com.progolf.sim.world;

import com.progolf.sim.career.Career;
import com.progolf.sim.career.CareerConstants;
import com.progolf.sim.career.CareerEventRecord;
import com.progolf.sim.career.CareerRecordBook;
import com.progolf.sim.achievement.Achievement;
import com.progolf.sim.achievement.AchievementDetector;
import com.progolf.sim.career.CareerStatistics;
import com.progolf.sim.career.HallOfFame;
import com.progolf.sim.career.HallOfFameCredentials;
import com.progolf.sim.career.HallOfFameInduction;
import com.progolf.sim.control.CareerGoal;
import com.progolf.sim.control.PlayerControl;
import com.progolf.sim.core.Attribute;
import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.Rng;
import com.progolf.sim.core.SeasonProfile;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.core.Seeds;
import com.progolf.sim.core.SplitMix64Rng;
import com.progolf.sim.economy.EconomyConstants;
import com.progolf.sim.economy.FinancialAccount;
import com.progolf.sim.economy.PerformanceSnapshot;
import com.progolf.sim.economy.SponsorshipAgreement;
import com.progolf.sim.economy.SponsorshipOffer;
import com.progolf.sim.economy.TransactionType;
import com.progolf.sim.equipment.AcquisitionPolicy;
import com.progolf.sim.equipment.EquipmentAcquisition;
import com.progolf.sim.equipment.EquipmentBrand;
import com.progolf.sim.equipment.EquipmentCatalogue;
import com.progolf.sim.equipment.EquipmentDeal;
import com.progolf.sim.equipment.EquipmentDealMarket;
import com.progolf.sim.equipment.EquipmentCategory;
import com.progolf.sim.equipment.EquipmentConstants;
import com.progolf.sim.equipment.EquipmentInventory;
import com.progolf.sim.equipment.EquipmentItem;
import com.progolf.sim.equipment.GolfBag;
import com.progolf.sim.equipment.TournamentLoadout;
import com.progolf.sim.health.HealthConstants;
import com.progolf.sim.health.HealthEvent;
import com.progolf.sim.health.HealthSystem;
import com.progolf.sim.health.PhysicalState;
import com.progolf.sim.media.CareerNarrative;
import com.progolf.sim.media.MediaConstants;
import com.progolf.sim.media.MediaSystem;
import com.progolf.sim.media.NewsEvent;
import com.progolf.sim.media.NewsFactory;
import com.progolf.sim.statistics.CareerComparison;
import com.progolf.sim.statistics.Championship;
import com.progolf.sim.statistics.EventOutcome;
import com.progolf.sim.statistics.RecordHolder;
import com.progolf.sim.statistics.RecordType;
import com.progolf.sim.statistics.StatLine;
import com.progolf.sim.statistics.StatisticsArchive;
import com.progolf.sim.player.AttributeChange;
import com.progolf.sim.staff.HiringPolicy;
import com.progolf.sim.staff.StaffConstants;
import com.progolf.sim.staff.StaffMarket;
import com.progolf.sim.staff.StaffPool;
import com.progolf.sim.staff.StaffMember;
import com.progolf.sim.staff.StaffRole;
import com.progolf.sim.staff.SupportTeam;
import com.progolf.sim.course.Course;
import com.progolf.sim.course.CourseIdentity;
import com.progolf.sim.course.CourseGenerator;
import com.progolf.sim.course.PinPlacementVersion;
import com.progolf.sim.course.CourseGenConstants;
import com.progolf.sim.course.EnvironmentClassification;
import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.player.ProfessionalGolfer;
import com.progolf.sim.play.PlayableEvent;
import com.progolf.sim.play.PlayedHole;
import com.progolf.sim.play.PlayerRoundRecord;
import com.progolf.sim.player.Archetype;
import com.progolf.sim.player.Nationality;
import com.progolf.sim.population.GolferFactory;
import com.progolf.sim.population.StartingBackground;
import com.progolf.sim.progression.ManualDevelopment;
import com.progolf.sim.progression.CareerPreparation;
import com.progolf.sim.progression.CareerPreparationOutcome;
import com.progolf.sim.progression.DevelopmentPoints;
import com.progolf.sim.progression.PreparationFocus;
import com.progolf.sim.progression.PlayableTrainingSession;
import com.progolf.sim.progression.TrainingAttempt;
import com.progolf.sim.progression.TrainingChallenge;
import com.progolf.sim.progression.TrainingChallengeGenerator;
import com.progolf.sim.progression.GreensideTraining;
import com.progolf.sim.progression.TrainingScoring;
import com.progolf.sim.progression.TrainingRatingChange;
import com.progolf.sim.practice.PracticeRange;
import com.progolf.sim.practice.PracticePuttingGreen;
import com.progolf.sim.shot.BallStrikeIntent;
import com.progolf.sim.shot.Club;
import com.progolf.sim.shot.ClubSpec;
import com.progolf.sim.putt.PhysicalPuttIntent;
import com.progolf.sim.population.PopulationGenerator;
import com.progolf.sim.population.StrategyDisposition;
import com.progolf.sim.progression.ProgressionConstants;
import com.progolf.sim.progression.ProgressionEngine;
import com.progolf.sim.ranking.RankingHistory;
import com.progolf.sim.ranking.RankingSnapshot;
import com.progolf.sim.ranking.WorldRanking;
import com.progolf.sim.tour.TourSystem;
import com.progolf.sim.tour.TourTier;
import com.progolf.sim.tournament.EntryRequirements;
import com.progolf.sim.tournament.EventPrestige;
import com.progolf.sim.tournament.PrizeStructure;
import com.progolf.sim.tournament.Tier;
import com.progolf.sim.tournament.TournamentConstants;
import com.progolf.sim.tournament.CoursePreparation;
import com.progolf.sim.tournament.Tournament;
import com.progolf.sim.tournament.TournamentDefinition;
import com.progolf.sim.tournament.TournamentFormat;
import com.progolf.sim.tournament.TournamentResult;
import com.progolf.sim.weather.EnvironmentalRecord;
import com.progolf.sim.weather.TournamentWeather;
import com.progolf.sim.weather.WeatherConstants;
import com.progolf.sim.weather.WeatherSystem;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Objects;
import java.util.EnumSet;
import java.util.Set;

/**
 * The persistent World (REQ-101–112): the top-level coordinator that owns the calendar and population and
 * drives the simulation forward. It advances week by week, resolves scheduled events automatically
 * through the shared Tournament engine, feeds results into the World Ranking, Tour Season Standings, and
 * each Career, and runs a seasonal transition that fires every domain seam.
 *
 * <p>Pure coordinator: it composes the owning domains through their public operations. It computes no
 * shot outcomes, ranking points, or finances (REQ-112); it never branches on control type (REQ-104); and
 * it progresses regardless of the player (REQ-102). Everything derives from the master seed, so an entire
 * world is reproducible (REQ-299).
 */
public final class World {

    private final long masterSeed;
    private final WorldConfig config;
    private com.progolf.sim.population.GolferIdentityPolicy identityPolicy = com.progolf.sim.population.GolferIdentityPolicy.LEGACY;
    private final int courseGeneratorVersion;
    private PinPlacementVersion defaultPinPlacementVersion;
    private final WorldCalendar calendar;

    private final List<Course> coursePool = new ArrayList<>();
    private final CoursePoolPolicy coursePoolPolicy;
    private final Integer developmentCatalogueVersion;
    private final Integer proCatalogueVersion;
    private final Integer proVenueRegistryVersion;
    /** Only selected Development venues acquire full 18-hole geometry. This cache belongs to one career world. */
    private final Map<Integer, Course> developmentCourses = new LinkedHashMap<>();
    private final Map<Integer, Course> proCourses = new LinkedHashMap<>();
    private final WeatherSystem weatherSystem;
    private final List<EnvironmentalRecord> environmentalHistory = new ArrayList<>();
    private final Map<String, FinancialAccount> accounts = new LinkedHashMap<>();
    private final Map<String, PhysicalState> physicalStates = new LinkedHashMap<>();
    private final Map<String, CareerPreparation> careerPreparation = new LinkedHashMap<>();
    public static final double TRAINING_PROGRESS_PER_WEEK = 0.95;
    public static final double SIMULATED_TRAINING_BONUS = 0.075;
    public static final double MAX_PLAYABLE_TRAINING_BONUS = 0.15;
    public static final double TOURNAMENT_READINESS = 0.04;
    private final List<HealthEvent> healthHistory = new ArrayList<>();
    private final Map<String, SupportTeam> supportTeams = new LinkedHashMap<>();
    private final StaffMarket staffMarket = new StaffMarket();
    private StaffPool staffPool; // the player's persistent hire pool; generated on create, restored on load
    private final Map<String, EquipmentInventory> equipment = new LinkedHashMap<>();
    private final Map<String, TournamentLoadout> loadouts = new LinkedHashMap<>();
    private MediaSystem media = new MediaSystem();
    private String previousNumberOne; // for detecting world number-one changes
    private final Set<String> announcedProspects = new LinkedHashSet<>(); // rising prospects reported once
    private StatisticsArchive statistics = new StatisticsArchive();
    private PlayerControl playerControl; // null = fully autonomous world (unchanged behaviour)
    private final List<SponsorshipOffer> playerPendingOffers = new ArrayList<>();
    private List<com.progolf.sim.economy.CommercialBrand> commercialCatalogue = List.of();
    private Map<String, TournamentCommercialIdentity> tournamentAssignments = Map.of();
    /** Only fresh unpublished schedules are decorated. Restored occurrences are never re-resolved. */
    public void tournamentCommercialAssignments(Map<String, TournamentCommercialIdentity> assignments, boolean fresh) {
        tournamentAssignments = Map.copyOf(assignments);
        if (fresh) {
            if (!archives.isEmpty() || calendar.currentWeek() != 1 || pendingEvent != null)
                throw new IllegalStateException("Cannot redecorate an existing career");
            schedule = schedule.stream().map(this::decorateTournament).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        }
    }
    private ScheduledTournament decorateTournament(ScheduledTournament event) {
        return event.commercialIdentity() != null || event.catalogueId() == null ? event
                : event.withCommercialIdentity(tournamentAssignments.get(event.catalogueId()));
    }
    public TournamentCommercialIdentity tournamentCommercialIdentity(long occurrenceId) {
        for (var e : schedule) if (e.tournamentId() == occurrenceId) return e.commercialIdentity();
        for (var a : archives) for (var e : a.schedule()) if (e.tournamentId() == occurrenceId) return e.commercialIdentity();
        return null;
    }
    public int commercialTurn() { return (calendar.currentSeason()-1)*calendar.weeksPerSeason()+calendar.currentWeek()-1; }
    public int commercialWeeks() { return calendar.weeksPerSeason(); }
    public void commercialCatalogue(List<com.progolf.sim.economy.CommercialBrand> brands, boolean bootstrap) {
        commercialCatalogue=List.copyOf(brands);
        accounts.forEach((id,account)->account.commercial().notifications(isPlayer(id)));
        if(bootstrap) issueSeasonalCommercial();
    }
    private void issueSeasonalCommercial() {
        var ranks=currentRanking();
        for(String id:activeGolfers)issueCommercial(id,false,ranks);
    }
    public double commercialStanding(String id) { return commercialStanding(id,currentRanking()); }
    private double commercialStanding(String id,RankingSnapshot ranks) {
        int rank=ranks.positionOf(id).orElse(Integer.MAX_VALUE);
        double position=rank==Integer.MAX_VALUE?0:1.0/(1+(rank-1)/60.0);
        var recent=buildPerformanceSnapshot(id,ranks);
        double form=recent.consistency();
        var stats=careers.get(id).statistics();
        return clamp01(.55*position+.1*form+.15*(tours.membershipOf(id).orElse(TourTier.DEVELOPMENT)==TourTier.PRO?1:0)
                +.15*Math.min(1,stats.wins()/10.0)+.05*Math.min(1,stats.majorsWon())+accounts.get(id).commercial().reliability());
    }
    private void issueCommercial(String id,boolean milestone) {issueCommercial(id,milestone,currentRanking());}
    private void issueCommercial(String id,boolean milestone,RankingSnapshot ranks) {
        if(commercialCatalogue.isEmpty()||careers.get(id).isRetired())return;
        var book=accounts.get(id).commercial();
        book.notifications(isPlayer(id));
        var rng=new SplitMix64Rng(Seeds.deriveSeed(Seeds.deriveSeed(masterSeed ^ 0x434f4d4d455243L,calendar.currentSeason()),id.hashCode()));
        book.generate(commercialCatalogue,id,commercialTurn(),commercialWeeks(),commercialStanding(id,ranks),rng,milestone,careers.get(id).player().identity().nationality().name());
        acceptAiCommercial(id);
    }
    private void acceptAiCommercial(String id) {
        var book=accounts.get(id).commercial();
        if(!isPlayer(id)) for(var o:book.offers()) if(o.status().equals("OPEN")&&commercialTurn()<o.deadline()&&book.compatible(o.terms().sector(),o.terms().start(),o.terms().end()))
        { book.command("ai/"+o.terms().id(),o.terms().id(),o.revision(),"ACCEPT",commercialTurn(),accounts.get(id),calendar.currentDate());
          announceCommercial(id,o.terms().id()); }
    }
    public com.progolf.sim.economy.SponsorshipBook playerCommercial() { return accounts.get(requirePlayer().golferId()).commercial(); }
    public String equipmentOfferId(com.progolf.sim.equipment.EquipmentDeal d) { return "equipment/"+d.startSeason()+"/"+d.brand().name(); }
    public String equipmentSponsor(com.progolf.sim.equipment.EquipmentDeal d) {
        return "GE0"+(1+Math.floorMod(Seeds.deriveSeed(masterSeed ^ 0x454e444f525345L,d.startSeason()*31L+d.brand().ordinal()),5));
    }
    /** Selective existing-news projection: first elite personal agreement, never routine renewals. */
    public void announceCommercial(String golferId,String agreementId) {
        var book=accounts.get(golferId).commercial();
        var agreement=book.agreements().stream().filter(a->a.terms().id().equals(agreementId)).findFirst().orElse(null);
        if(agreement==null||!agreement.status().equals("ACTIVE")||agreement.predecessor()!=null)return;
        boolean elite=commercialCatalogue.stream().anyMatch(b->b.id().equals(agreement.terms().brandId())&&b.tier()==1);
        if(elite&&(isPlayer(golferId)||currentRanking().positionOf(golferId).orElse(Integer.MAX_VALUE)<=10)&&book.agreements().stream().filter(a->commercialCatalogue.stream().anyMatch(b->b.id().equals(a.terms().brandId())&&b.tier()==1)).count()==1)
            media.publish(new NewsEvent(calendar.currentSeason(),com.progolf.sim.media.NewsType.COMMERCIAL_PARTNERSHIP,
                    java.util.Optional.of(golferId),nameOf(golferId)+" signs a leading partnership with "+agreement.terms().name(),55));
    }

    // For the player's golfer, staff hiring and equipment purchases defer to the human: the World generates
    // candidates/upgrades each season and holds them as pending offers (spec: player-control).
    private final List<StaffMember> playerPendingStaff = new ArrayList<>();
    private final List<EquipmentItem> playerPendingEquipment = new ArrayList<>();
    // Equipment brand deals (spec: equipment-influence) — the player's alternative to buying à la carte: a
    // brand pays a retainer and kits the whole bag, but locks the player in for the term. Offers are held for
    // a free-agent player to accept; one deal is active at a time (null = free agent, buying their own gear).
    private final List<EquipmentDeal> playerPendingEquipmentDeals = new ArrayList<>();
    private EquipmentDeal playerActiveEquipmentDeal;
    private PendingPlayerEvent pendingEvent; // non-null = the week is paused awaiting the player's event
    // Golfers already committed to an event this week — a golfer plays at most one event per week, so a
    // major's cross-tour field excludes them from concurrent tour events (spec: event-prestige).
    private final Set<String> committedThisWeek = new LinkedHashSet<>();
    // Career goals the player has already been congratulated for, so each is announced once (spec: career-goals).
    private final Set<CareerGoal> achievedGoals = new LinkedHashSet<>();
    // Achievements the player has unlocked, each mapped to the season it was earned (spec: career-achievements).
    // Announced once, then remembered for the career; iteration is in catalogue (enum) order for stable display.
    private final Map<Achievement, Integer> unlockedAchievements = new EnumMap<>(Achievement.class);
    // Major ordinals (0-3) the player has won in the CURRENT season — the running progress toward a single-season
    // Career Grand Slam. Reset at each season boundary.
    private final Set<Integer> majorsWonThisSeason = new LinkedHashSet<>();
    // The player's rich per-event records ledger (spec: career-records): captured only for the human player as
    // each of their events completes, so the career-records surface can show where/when/how of every result.
    private final CareerRecordBook playerCareerRecords = new CareerRecordBook();
    /** Salt for the retirement draw, keeping it independent of every other seeded stream. */
    private static final long RETIREMENT_SALT = 555_555_557L;
    /** Salt for marquee permanent-venue derivation, independent of every other seeded stream. */
    private static final long MARQUEE_VENUE_SALT = 0x4D_41_52_51_55_45_45L; // "MARQUEE"

    private TourSystem tours;
    private WorldRanking ranking = new WorldRanking();
    private final Map<String, ProfessionalGolfer> golfers = new LinkedHashMap<>();
    private final Map<String, Career> careers = new LinkedHashMap<>();
    private final Set<String> activeGolfers = new LinkedHashSet<>();

    private final List<SeasonArchive> archives = new ArrayList<>();
    private final List<RankingSnapshot> rankingSnapshots = new ArrayList<>();

    // Hall of Fame (spec: career-legacy): the permanent registry of inductions, the set of inducted ids
    // for O(1) membership, and the season each golfer retired (to derive seasons-since-retirement).
    private final List<HallOfFameInduction> hallOfFameInductions = new ArrayList<>();
    private final Set<String> hallOfFameMembers = new LinkedHashSet<>();
    private final Map<String, Integer> retirementSeason = new LinkedHashMap<>();

    private List<ScheduledTournament> schedule = new ArrayList<>();
    private List<TournamentResult> seasonResults = new ArrayList<>();
    private long nextTournamentId = 1;
    private int replenishCounter = 0;

    private World(long masterSeed, WorldConfig config, int courseGeneratorVersion, CoursePoolPolicy coursePoolPolicy,
                  Integer developmentCatalogueVersion, Integer proCatalogueVersion,
                  Integer proVenueRegistryVersion, CalendarPolicy calendarPolicy) {
        if (!CourseGenerator.supports(courseGeneratorVersion)) {
            throw new IllegalArgumentException("Unsupported course generator version: " + courseGeneratorVersion);
        }
        this.masterSeed = masterSeed;
        this.config = config;
        this.tours = new TourSystem(config.proCardTarget());
        this.courseGeneratorVersion = courseGeneratorVersion;
        this.coursePoolPolicy = Objects.requireNonNull(coursePoolPolicy, "coursePoolPolicy");
        if (developmentCatalogueVersion != null
                && developmentCatalogueVersion != DevelopmentTourCatalogue.ORIGINAL_NAMING_VERSION
                && developmentCatalogueVersion != DevelopmentTourCatalogue.CLASSIFICATION_NAMING_VERSION
                && developmentCatalogueVersion != DevelopmentTourCatalogue.VERSION) {
            throw new IllegalArgumentException("Unsupported Development Tour catalogue version: " + developmentCatalogueVersion);
        }
        this.developmentCatalogueVersion = developmentCatalogueVersion;
        if (proCatalogueVersion != null && proCatalogueVersion != ProTourCatalogue.VERSION) {
            throw new IllegalArgumentException("Unsupported Pro catalogue version: " + proCatalogueVersion);
        }
        if (proVenueRegistryVersion != null && proVenueRegistryVersion != ProTourCatalogue.VENUE_VERSION) {
            throw new IllegalArgumentException("Unsupported Pro venue registry version: " + proVenueRegistryVersion);
        }
        if ((proCatalogueVersion == null) != (proVenueRegistryVersion == null)) {
            throw new IllegalArgumentException("Pro catalogue and venue registry versions must be pinned together");
        }
        this.proCatalogueVersion = proCatalogueVersion;
        this.proVenueRegistryVersion = proVenueRegistryVersion;
        this.defaultPinPlacementVersion = PinPlacementVersion.V5_EFFECTIVE_GREEN;
        this.weatherSystem = new WeatherSystem(masterSeed);
        this.calendar = new WorldCalendar(config.weeksPerSeason(), WorldConstants.BASE_YEAR,
                calendarPolicy == null ? CalendarPolicy.LEGACY_CONSECUTIVE_WEEKS : calendarPolicy);
    }

    /** Creates and bootstraps a World from a master seed and configuration. */
    public static World create(long masterSeed, WorldConfig config) {
        return create(masterSeed, config, CourseGenConstants.CURRENT_GENERATOR_VERSION);
    }

    /** Explicit provenance for a fresh world; restore always uses the version pinned in its snapshot. */
    public static World create(long masterSeed, WorldConfig config, int courseGeneratorVersion) {
        return create(masterSeed, config, courseGeneratorVersion, com.progolf.sim.population.GolferIdentityPolicy.LEGACY);
    }

    public static World create(long masterSeed, WorldConfig config, int courseGeneratorVersion, com.progolf.sim.population.GolferIdentityPolicy policy) {
        // The authored catalogue describes the standard 30-week cadence. Small/custom profiles retain their
        // proportional schedule until they have an authored catalogue of their own.
        Integer catalogueVersion = SeasonCadence.appliesTo(config) ? DevelopmentTourCatalogue.VERSION : null;
        World world = new World(masterSeed, config, courseGeneratorVersion, CoursePoolPolicy.FOUR_FAMILIES,
                catalogueVersion, catalogueVersion == null ? null : ProTourCatalogue.VERSION,
                catalogueVersion == null ? null : ProTourCatalogue.VENUE_VERSION,
                catalogueVersion == null ? CalendarPolicy.LEGACY_CONSECUTIVE_WEEKS : CalendarPolicy.ANNUAL_2026);
        world.identityPolicy = Objects.requireNonNull(policy, "identityPolicy");
        world.bootstrap();
        return world;
    }

    /** Generator provenance for this world's fixed course pool; not a player-facing configuration control. */
    public int courseGeneratorVersion() {
        return courseGeneratorVersion;
    }

    public Integer developmentCatalogueVersion() {
        return developmentCatalogueVersion;
    }

    /** Stable course-family interpretation pinned by this world's pool policy. */
    public String courseFamilyFor(EnvironmentClassification classification) {
        return coursePoolPolicy.familyFor(classification);
    }

    /** Policy that will be pinned to tournaments scheduled after the current boundary. */
    public PinPlacementVersion defaultPinPlacementVersion() {
        return defaultPinPlacementVersion;
    }

    /** The explicit-adoption state; completed archives are intentionally not counted or mutable here. */
    public PinPlacementMigrationStatus pinPlacementMigrationStatus() {
        int legacy = (int) schedule.stream()
                .filter(this::isUnstarted)
                .filter(event -> event.pinPlacementVersion() == PinPlacementVersion.LEGACY_V1).count();
        return new PinPlacementMigrationStatus(defaultPinPlacementVersion, legacy, pendingEvent == null);
    }

    /**
     * Explicitly adopts the corrected policy only for the current/future unstarted schedule. The command is
     * intentionally unavailable while interactive event state exists, is deterministic, and is idempotent.
     */
    public void adoptV5PinPlacementForFutureEvents() {
        if (pendingEvent != null) {
            throw new IllegalStateException("Cannot change pin placement while a player event is pending");
        }
        if (defaultPinPlacementVersion == PinPlacementVersion.V5_EFFECTIVE_GREEN
                && schedule.stream().filter(this::isUnstarted)
                .allMatch(event -> event.pinPlacementVersion() == PinPlacementVersion.V5_EFFECTIVE_GREEN)) {
            return;
        }
        List<ScheduledTournament> migrated = schedule.stream().map(event -> isUnstarted(event)
                ? new ScheduledTournament(event.week(), event.tier(), event.courseIndex(), event.prestige(),
                event.tournamentId(), PinPlacementVersion.V5_EFFECTIVE_GREEN, event.puttingPolicy(),
                event.catalogueId(), event.venueId(), event.commercialIdentity()) : event).toList();
        defaultPinPlacementVersion = PinPlacementVersion.V5_EFFECTIVE_GREEN;
        schedule = new ArrayList<>(migrated);
    }

    /** Current-season events remain in the schedule after resolution for calendar/history reads. */
    private boolean isUnstarted(ScheduledTournament event) {
        return seasonResults.stream().noneMatch(result -> result.tournamentId() == event.tournamentId());
    }

    /** Explicitly changes one upcoming event's putting policy; active and resolved events are immutable. */
    public void setPuttingPolicyForUnstartedEvent(long tournamentId, PuttingPolicy policy) {
        Objects.requireNonNull(policy, "policy");
        if (pendingEvent != null) {
            throw new IllegalStateException("Cannot change putting policy while a player event is pending");
        }
        boolean updated = false;
        List<ScheduledTournament> revised = new ArrayList<>(schedule.size());
        for (ScheduledTournament event : schedule) {
            if (event.tournamentId() == tournamentId) {
                if (!isUnstarted(event) || event.week() < calendar.currentWeek()) {
                    throw new IllegalArgumentException("Putting policy can only change for an upcoming unstarted event");
                }
                revised.add(new ScheduledTournament(event.week(), event.tier(), event.courseIndex(), event.prestige(),
                        event.tournamentId(), event.pinPlacementVersion(), policy, event.catalogueId(), event.venueId(), event.commercialIdentity()));
                updated = true;
            } else {
                revised.add(event);
            }
        }
        if (!updated) throw new IllegalArgumentException("Unknown scheduled tournament: " + tournamentId);
        schedule = revised;
    }

    /** Regenerates the seed-derived course pool (identical for the same seed/config); used by bootstrap and restore. */
    private void generateCoursePool() {
        for (int i = 0; i < config.coursePoolSize(); i++) {
            SeedCoordinate coord = new SeedCoordinate(masterSeed, 0, i, 0, 0, 0, 0);
            coursePool.add(CourseGenerator.generate(coord, coursePoolPolicy.classificationAt(i), courseGeneratorVersion));
        }
    }

    /** Package-visible for checking seed-derived pool provenance without changing the player-facing API. */
    Course courseAt(int index) {
        return coursePool.get(index);
    }

    /** The original shared pool occupies its unchanged prefix; catalogue indices address separate recipes. */
    Course courseFor(int index) {
        if (index < coursePool.size()) return coursePool.get(index);
        int proStart = coursePool.size() + DevelopmentTourCatalogue.venues().size();
        if (index >= proStart) {
            if (proCatalogueVersion == null) throw new IllegalArgumentException("Unknown Pro course index: " + index);
            int venueIndex = index - proStart;
            ProTourCatalogue.Venue venue = ProTourCatalogue.venue(venueIndex);
            return proCourses.computeIfAbsent(venueIndex, ignored -> {
                Course generated = CourseGenerator.generate(proVenueCoordinate(venueIndex), venue.classification(),
                        courseGeneratorVersion, venue.id());
                return new Course(proVenueIdentity(venueIndex), generated.holes(), generated.generatorVersion(),
                        generated.designProfile(), generated.coursePlan(), generated.architecturePlan());
            });
        }
        if (developmentCatalogueVersion == null) throw new IllegalArgumentException("Unknown course index: " + index);
        int venueIndex = index - coursePool.size();
        DevelopmentTourCatalogue.Venue venue = DevelopmentTourCatalogue.venue(venueIndex);
        return developmentCourses.computeIfAbsent(venueIndex, ignored -> {
            Course generated = CourseGenerator.generate(developmentVenueCoordinate(venueIndex), venue.classification(),
                    courseGeneratorVersion, venue.id());
            return new Course(developmentVenueIdentity(venueIndex), generated.holes(), generated.generatorVersion(), generated.designProfile(),
                    generated.coursePlan(), generated.architecturePlan());
        });
    }

    private SeedCoordinate developmentVenueCoordinate(int venueIndex) {
        return new SeedCoordinate(masterSeed, 0x44455656454e5545L, venueIndex, 0, 0, 0, 0);
    }

    private SeedCoordinate proVenueCoordinate(int venueIndex) {
        return new SeedCoordinate(masterSeed, 0x50524f56454e5545L, venueIndex, 0, 0, 0, 0);
    }

    private CourseIdentity proVenueIdentity(int venueIndex) {
        ProTourCatalogue.Venue venue = ProTourCatalogue.venue(venueIndex);
        CourseIdentity generated = CourseGenerator.identityFor(proVenueCoordinate(venueIndex), venue.classification());
        String name = catalogueVenueName(generated.name(), venue.classification());
        // The two fixed Georgia venues remain visibly distinct even if procedural names collide.
        if (venue.eventId().equals("pro-grandmaster") || venue.eventId().equals("pro-tour-championship")) {
            name += " (" + venue.region() + ")";
        }
        return new CourseIdentity(venue.id() + "-" + Long.toUnsignedString(masterSeed, 16),
                name, venue.region(), venue.classification(), generated.style());
    }

    private CourseIdentity developmentVenueIdentity(int venueIndex) {
        DevelopmentTourCatalogue.Venue venue = DevelopmentTourCatalogue.venue(venueIndex);
        CourseIdentity generated = CourseGenerator.identityFor(developmentVenueCoordinate(venueIndex), venue.classification());
        return new CourseIdentity(venue.id() + "-" + Long.toUnsignedString(masterSeed, 16),
                developmentCatalogueVersion >= DevelopmentTourCatalogue.CLASSIFICATION_NAMING_VERSION
                        ? catalogueVenueName(generated.name(), venue.classification()) : generated.name(),
                venue.region(), generated.classification(), generated.style());
    }

    /** Version 2 changes only catalogue-host display names; version 1 and the shared pool keep their exact names. */
    private static String catalogueVenueName(String generatedName, EnvironmentClassification classification) {
        if (classification == EnvironmentClassification.LINKS) return generatedName;
        if (generatedName.endsWith(" Golf Links")) {
            return generatedName.substring(0, generatedName.length() - " Golf Links".length()) + " Golf Club";
        }
        if (generatedName.endsWith(" Links")) {
            return generatedName.substring(0, generatedName.length() - " Links".length()) + " Country Club";
        }
        return generatedName;
    }

    /** Lightweight host identity for catalogue events; legacy event presentation remains unchanged. */
    public CourseIdentity hostIdentityFor(ScheduledTournament event) {
        if (event.catalogueId() == null) return null;
        if (event.tier() == TourTier.DEVELOPMENT) {
            return developmentVenueIdentity(event.courseIndex() - coursePool.size());
        }
        int venueIndex = event.courseIndex() - coursePool.size() - DevelopmentTourCatalogue.venues().size();
        ProTourCatalogue.Venue venue = ProTourCatalogue.venue(venueIndex);
        if (!venue.id().equals(event.venueId()) || !venue.eventId().equals(event.catalogueId())) {
            throw new IllegalStateException("Pro event/venue provenance mismatch");
        }
        return proVenueIdentity(venueIndex);
    }

    int generatedDevelopmentCourseCount() {
        return developmentCourses.size();
    }

    int generatedProCourseCount() { return proCourses.size(); }

    /** Creates a default-sized World. */
    public static World create(long masterSeed) {
        return create(masterSeed, WorldConfig.defaults());
    }

    // --- Snapshot / restore (spec: world-snapshot) ---

    /**
     * Captures the full state of this autonomous world as an immutable snapshot (spec: world-snapshot).
     * Permitted only at a clean boundary: rejects while a player event is pending, and (this slice) rejects a
     * player world — player-control capture is the next slice. The seed-derived parts (courses, weather,
     * markets) are not stored; they are regenerated on restore.
     */
    public WorldSnapshot snapshot() {
        WorldSnapshot.ReviewCheckpoint review = captureReviewCheckpoint();
        Map<String, Career.Snapshot> careerSnaps = new LinkedHashMap<>();
        careers.forEach((id, c) -> careerSnaps.put(id, c.snapshot()));
        Map<String, FinancialAccount.Snapshot> accountSnaps = new LinkedHashMap<>();
        accounts.forEach((id, a) -> accountSnaps.put(id, a.snapshot()));
        Map<String, SupportTeam.Snapshot> supportSnaps = new LinkedHashMap<>();
        supportTeams.forEach((id, t) -> supportSnaps.put(id, t.snapshot()));
        Map<String, EquipmentInventory.Snapshot> equipSnaps = new LinkedHashMap<>();
        equipment.forEach((id, e) -> equipSnaps.put(id, e.snapshot()));
        return new WorldSnapshot(
                calendar.currentSeason(), calendar.currentWeek(), nextTournamentId, replenishCounter, previousNumberOne,
                golfers.values().stream().map(ProfessionalGolfer::snapshot).toList(),
                careerSnaps, new LinkedHashSet<>(activeGolfers), accountSnaps, new LinkedHashMap<>(physicalStates),
                supportSnaps, equipSnaps, new LinkedHashMap<>(loadouts),
                tours.snapshot(), ranking.snapshot(), statistics.snapshot(), media.snapshot(),
                new ArrayList<>(hallOfFameInductions), new LinkedHashSet<>(hallOfFameMembers),
                new LinkedHashMap<>(retirementSeason),
                archives.stream().map(a -> new WorldSnapshot.ArchiveSnapshot(a.season(), List.copyOf(a.schedule()),
                        a.results().stream().map(TournamentResult.Snapshot::capture).toList())).toList(),
                new ArrayList<>(rankingSnapshots),
                new ArrayList<>(environmentalHistory), new ArrayList<>(healthHistory),
                seasonResults.stream().map(TournamentResult.Snapshot::capture).toList(), new ArrayList<>(schedule),
                new LinkedHashSet<>(announcedProspects),
                playerControl == null ? null : playerControl.snapshot(),
                new ArrayList<>(playerPendingOffers), new ArrayList<>(playerPendingStaff),
                new ArrayList<>(playerPendingEquipment), new LinkedHashSet<>(achievedGoals),
                staffPool.available(),
                playerActiveEquipmentDeal, new ArrayList<>(playerPendingEquipmentDeals),
                new EnumMap<>(unlockedAchievements), new LinkedHashSet<>(majorsWonThisSeason),
                playerCareerRecords.snapshot(), courseGeneratorVersion, defaultPinPlacementVersion, coursePoolPolicy,
                new LinkedHashMap<>(careerPreparation), developmentCatalogueVersion, review,
                proCatalogueVersion, proVenueRegistryVersion, calendar.policy());
    }

    private WorldSnapshot.ReviewCheckpoint captureReviewCheckpoint() {
        if (pendingEvent == null) return null;
        PlayableEvent playable = pendingEvent.event();
        synchronized (playable) {
            if (playable.phase() != PlayableEvent.Phase.REVIEW) {
                throw new IllegalStateException("Cannot snapshot while a player event is pending outside review");
            }
            int round = playable.reviewIdentity().completedRound();
            return new WorldSnapshot.ReviewCheckpoint(pendingEvent.built().event().tournamentId(),
                    pendingEvent.built().field().stream().map(g -> g.player().id()).toList(),
                    pendingEvent.built().playerFieldIndex(),
                    pendingEvent.weekEvents().stream().map(ScheduledTournament::tournamentId).toList(),
                    pendingEvent.cursor(), new LinkedHashSet<>(committedThisWeek),
                    pendingEvent.built().tournament().reviewSnapshot(round), playable.reviewSnapshot(),
                    pendingEvent.built().tournament().preparation());
        }
    }

    private void restoreReviewCheckpoint(WorldSnapshot.ReviewCheckpoint review) {
        if (playerControl == null || review.playerEvent() == null || review.tournament() == null
                || review.playerEvent().identity() == null
                || review.playerEvent().identity().tournamentId() != review.tournamentId()
                || review.fieldGolferIds().isEmpty() || review.fieldGolferIds().size() > config.fieldSize()
                || review.playerFieldIndex() < 0 || review.playerFieldIndex() >= review.fieldGolferIds().size()
                || review.tournament().interactiveFieldIndex() != review.playerFieldIndex()
                || !review.fieldGolferIds().get(review.playerFieldIndex()).equals(playerControl.golferId())) {
            throw new IllegalArgumentException("invalid saved player review checkpoint");
        }
        List<ScheduledTournament> weekEvents = schedule.stream()
                .filter(event -> event.week() == calendar.currentWeek())
                .sorted(Comparator.comparingInt((ScheduledTournament event) -> event.prestige().isMajor() ? 0 : 1))
                .toList();
        if (!weekEvents.stream().map(ScheduledTournament::tournamentId).toList().equals(review.weekEventIds())
                || review.weekCursor() < 0 || review.weekCursor() >= weekEvents.size()
                || weekEvents.get(review.weekCursor()).tournamentId() != review.tournamentId()
                || !review.committedThisWeek().containsAll(review.fieldGolferIds())
                || !golfers.keySet().containsAll(review.committedThisWeek())
                || review.fieldGolferIds().stream().distinct().count() != review.fieldGolferIds().size()) {
            throw new IllegalArgumentException("saved review week or field mismatch");
        }
        ScheduledTournament event = weekEvents.get(review.weekCursor());
        List<ProfessionalGolfer> field = review.fieldGolferIds().stream().map(golfers::get).toList();
        if (field.contains(null)) throw new IllegalArgumentException("missing saved review competitor");
        BuiltEvent built = rebuildReviewEvent(event, field, review.playerFieldIndex(), review.preparation());
        int round = review.playerEvent().identity().completedRound();
        built.tournament().restoreReview(review.tournament(), round);
        PlayableEvent playable = PlayableEvent.restoreReview(built.tournament(), field.get(review.playerFieldIndex()),
                review.playerFieldIndex(), built.course(), built.weather(), masterSeed, built.season(),
                review.tournamentId(), review.playerEvent());
        committedThisWeek.addAll(review.committedThisWeek());
        pendingEvent = new PendingPlayerEvent(playable, built, new ArrayList<>(weekEvents), review.weekCursor());
    }

    /** Recreates pinned venue/format/weather and the confirmed field without entry or preparation side effects. */
    private BuiltEvent rebuildReviewEvent(ScheduledTournament event, List<ProfessionalGolfer> field, int playerIndex,
                                         CoursePreparation savedPreparation) {
        int season = calendar.currentSeason();
        LocalDate date = calendar.dateFor(season, event.week());
        Course course = courseFor(event.courseIndex());
        Tier tier = mapTier(event.tier());
        int cutSize = Math.max(1, (int) Math.round(field.size() * TournamentConstants.CUT_FRACTION));
        TournamentFormat format = new TournamentFormat(TournamentConstants.ROUNDS, true, cutSize);
        TournamentDefinition def = new TournamentDefinition(nameFor(event), course, tier, event.prestige(),
                new EntryRequirements(config.fieldSize(), true), PrizeStructure.forEvent(tier, event.prestige(), cutSize),
                format, date, masterSeed, season, event.tournamentId(), event.pinPlacementVersion(), event.puttingPolicy());
        int weeksPerSeason = calendar.weeksPerSeason();
        double seasonPhase = weeksPerSeason > 1 ? (double) (event.week() - 1) / (weeksPerSeason - 1) : 0.0;
        TournamentWeather weather = weatherSystem.generate(season, event.tournamentId(), seasonPhase,
                course.identity().classification(), format.rounds());
        CoursePreparation preparation = savedPreparation == null
                ? CoursePreparation.forLegacyReview(tier, event.prestige()) : savedPreparation;
        Tournament tournament = new Tournament(def, weather, preparation);
        tournament.openRegistration();
        for (ProfessionalGolfer golfer : field) tournament.register(golfer);
        tournament.confirmField();
        return new BuiltEvent(event, tournament, field, def, tier, date, weather, course, season, playerIndex);
    }

    /** Rebuilds an identical world from a snapshot, regenerating the seed-derived parts (spec: world-snapshot). */
    public static World restore(long masterSeed, WorldConfig config, WorldSnapshot s) {
        return restore(masterSeed, config, s, com.progolf.sim.population.GolferIdentityPolicy.LEGACY);
    }

    public static World restore(long masterSeed, WorldConfig config, WorldSnapshot s, com.progolf.sim.population.GolferIdentityPolicy policy) {
        int version = s.courseGeneratorVersion() == null
                ? CourseGenConstants.V1_GENERATOR_VERSION : s.courseGeneratorVersion();
        World w = new World(masterSeed, config, version, s.coursePoolPolicy() == null
                ? CoursePoolPolicy.LEGACY_SIX : s.coursePoolPolicy(), s.developmentCatalogueVersion(),
                s.proCatalogueVersion(), s.proVenueRegistryVersion(), s.calendarPolicy());
        w.identityPolicy = Objects.requireNonNull(policy, "identityPolicy");
        w.defaultPinPlacementVersion = s.defaultPinPlacementVersion() == null
                ? PinPlacementVersion.LEGACY_V1 : s.defaultPinPlacementVersion();
        w.generateCoursePool();
        w.staffPool = StaffPool.restore(s.staffPool()); // hires mutate it, so restore rather than regenerate
        w.calendar.restoreTo(s.season(), s.week());
        w.nextTournamentId = s.nextTournamentId();
        w.replenishCounter = s.replenishCounter();
        w.previousNumberOne = s.previousNumberOne();
        // 1) Golfers — the registry every golfer-referencing record re-links against.
        for (ProfessionalGolfer.Snapshot gs : s.golfers()) {
            ProfessionalGolfer g = ProfessionalGolfer.restore(gs);
            w.golfers.put(g.player().id(), g);
        }
        // 2) Careers, bound to the rebuilt players.
        s.careers().forEach((id, cs) -> w.careers.put(id, Career.restore(w.golfers.get(id).player(), cs)));
        // 3) Per-golfer maps.
        w.activeGolfers.addAll(s.activeGolfers());
        s.accounts().forEach((id, a) -> w.accounts.put(id, FinancialAccount.restore(a)));
        w.physicalStates.putAll(s.physicalStates());
        if (s.careerPreparation() != null) w.careerPreparation.putAll(s.careerPreparation());
        for (String id : w.golfers.keySet()) w.careerPreparation.putIfAbsent(id, CareerPreparation.initial());
        s.supportTeams().forEach((id, t) -> w.supportTeams.put(id, SupportTeam.restore(t)));
        s.equipment().forEach((id, e) -> w.equipment.put(id, EquipmentInventory.restore(e)));
        w.loadouts.putAll(s.loadouts());
        // 4) Registries.
        w.tours = TourSystem.restore(s.tours(), config.proCardTarget());
        w.ranking = WorldRanking.restore(s.ranking());
        w.statistics = StatisticsArchive.restore(s.statistics());
        w.media = MediaSystem.restore(s.media());
        w.hallOfFameInductions.addAll(s.hallOfFameInductions());
        w.hallOfFameMembers.addAll(s.hallOfFameMembers());
        w.retirementSeason.putAll(s.retirementSeason());
        w.rankingSnapshots.addAll(s.rankingSnapshots());
        w.environmentalHistory.addAll(s.environmentalHistory());
        w.healthHistory.addAll(s.healthHistory());
        // 5) Golfer-referencing history, re-linked by id against the rebuilt registry.
        for (WorldSnapshot.ArchiveSnapshot a : s.archives()) {
            w.archives.add(new SeasonArchive(a.season(), a.schedule(),
                    a.results().stream().map(r -> r.restore(w.golfers)).toList()));
        }
        for (TournamentResult.Snapshot r : s.seasonResults()) {
            w.seasonResults.add(r.restore(w.golfers));
        }
        w.schedule = s.schedule().stream().map(event -> event.pinPlacementVersion() == null
                ? new ScheduledTournament(event.week(), event.tier(), event.courseIndex(), event.prestige(),
                event.tournamentId(), PinPlacementVersion.LEGACY_V1, event.puttingPolicy(),
                event.catalogueId(), event.venueId(), event.commercialIdentity()) : event).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        w.announcedProspects.addAll(s.announcedProspects());
        // 6) Player-control state (null/empty for an autonomous world).
        if (s.playerControl() != null) {
            w.playerControl = PlayerControl.restore(s.playerControl());
        }
        w.playerPendingOffers.addAll(s.playerPendingOffers());
        w.playerPendingStaff.addAll(s.playerPendingStaff());
        w.playerPendingEquipment.addAll(s.playerPendingEquipment());
        w.achievedGoals.addAll(s.achievedGoals());
        w.playerActiveEquipmentDeal = s.playerActiveEquipmentDeal();
        w.playerPendingEquipmentDeals.addAll(s.playerPendingEquipmentDeals());
        if (s.unlockedAchievements() != null) {
            w.unlockedAchievements.putAll(s.unlockedAchievements());
        }
        if (s.majorsWonThisSeason() != null) {
            w.majorsWonThisSeason.addAll(s.majorsWonThisSeason());
        }
        // Player career records ledger (absent in pre-career-records saves → an empty ledger).
        if (s.playerCareerRecords() != null) {
            for (CareerEventRecord record : s.playerCareerRecords().records()) {
                w.playerCareerRecords.record(record);
            }
        }
        if (s.reviewCheckpoint() != null) w.restoreReviewCheckpoint(s.reviewCheckpoint());
        return w;
    }

    // --- Bootstrap ---

    private void bootstrap() {
        generateCoursePool();
        staffPool = StaffPool.generate(
                Seeds.deriveSeed(masterSeed, StaffConstants.STAFF_SALT), staffMarket, StaffConstants.POOL_PER_ROLE);

        // Population, distributed across tiers by initial skill (strongest to the top tiers).
        List<ProfessionalGolfer> population =
                PopulationGenerator.generate(new SeedCoordinate(masterSeed, 1, 0, 0, 0, 0, 0), config.populationSize(), identityPolicy);
        List<ProfessionalGolfer> ranked = new ArrayList<>(population);
        ranked.sort(Comparator.comparingDouble(World::meanAttribute).reversed()
                .thenComparing(g -> g.player().id()));

        int pop = ranked.size();
        int proN = tours.targetSize(TourTier.PRO, pop);
        for (int i = 0; i < pop; i++) {
            ProfessionalGolfer g = ranked.get(i);
            // The strongest golfers hold Pro cards; everyone else starts on the Development tour.
            TourTier tier = i < proN ? TourTier.PRO : TourTier.DEVELOPMENT;
            admit(g, tier);
        }

        schedule = generateSchedule(calendar.currentSeason());
    }

    /** Registers a golfer into the world: membership, career, active set. */
    private void admit(ProfessionalGolfer golfer, TourTier tier) {
        String id = golfer.player().id();
        golfers.put(id, golfer);
        careers.put(id, careerFor(golfer));
        accounts.put(id, new FinancialAccount(id, calendar.currentDate()));
        physicalStates.put(id, HealthSystem.initialState(
                new SplitMix64Rng(Seeds.deriveSeed(Seeds.deriveSeed(masterSeed, HealthConstants.HEALTH_SALT), id.hashCode()))));
        careerPreparation.put(id, CareerPreparation.initial());
        supportTeams.put(id, new SupportTeam());
        // Standard starting kit: one baseline item per category (owned), and a loadout selecting them.
        EquipmentInventory inventory = new EquipmentInventory();
        for (EquipmentCategory category : EquipmentCategory.values()) {
            inventory.add(EquipmentCatalogue.standardItem(category), calendar.currentSeason(),
                    EquipmentAcquisition.Method.INITIAL);
        }
        equipment.put(id, inventory);
        loadouts.put(id, TournamentLoadout.bestFrom(inventory));
        tours.register(id, tier);
        activeGolfers.add(id);
    }

    // --- Weekly progression ---

    /** A standing choice changes only future automatic preparation, never the current week's ledger. */
    public synchronized void setStandingPreparationFocus(PreparationFocus focus) {
        String id = requirePlayer().golferId();
        careerPreparation.put(id, careerPreparation.get(id).withStanding(focus));
    }

    public CareerPreparation playerPreparation() {
        return careerPreparation.get(requirePlayer().golferId());
    }

    public boolean playerPreparationAvailable() {
        return pendingEvent == null && activeGolfers.contains(requirePlayer().golferId())
                && !playerPreparation().consumed(calendar.currentSeason(), calendar.currentWeek());
    }

    public record TrainingPreview(double baseProgress, double simulatedBonusProgress, double totalProgress) {}

    public TrainingPreview playerTrainingPreview() {
        return trainingPreview(requirePlayer().golferId());
    }

    private TrainingPreview trainingPreview(String id) {
        double support = 1.0 + supportTeams.get(id).effects().developmentBonus();
        double base = TRAINING_PROGRESS_PER_WEEK * support;
        double total = TRAINING_PROGRESS_PER_WEEK * (1.0 + SIMULATED_TRAINING_BONUS) * support;
        return new TrainingPreview(base, total - base, total);
    }

    /** Returns false for an already spent week; no reward, fatigue or readiness is applied twice. */
    public synchronized boolean commitPlayerPreparation(PreparationFocus focus) {
        return commitPlayerPreparationWithOutcome(focus).committed();
    }

    public synchronized CareerPreparationOutcome commitPlayerPreparationWithOutcome(PreparationFocus focus) {
        String id = requirePlayer().golferId();
        Objects.requireNonNull(focus);
        if (!playerPreparationAvailable() || (focus == PreparationFocus.RECOVERY && !recoveryUseful(id)))
            return unavailablePreparation(id, focus);
        return commitPreparation(id, focus);
    }

    /** The stored session is the receipt for this week's exclusive playable commitment. */
    public synchronized PlayableTrainingSession startPlayerTraining(PreparationFocus focus) {
        String id = requirePlayer().golferId();
        Objects.requireNonNull(focus);
        if (!focus.technical()) throw new IllegalArgumentException("playable training requires a technical focus");
        PlayableTrainingSession existing = playerPreparation().playableSession();
        if (existing != null && existing.season() == calendar.currentSeason()
                && existing.week() == calendar.currentWeek() && existing.focus() == focus) return existing;
        if (!playerPreparationAvailable()) throw new IllegalStateException("weekly preparation is unavailable");
        long seed = trainingSessionSeed(id);
        var golfer = golfers.get(id).player();
        var challenges = focus == PreparationFocus.WEDGES
                ? GreensideTraining.generate(coursePool, golfer.attributes(), golfer.toGolferState(0), seed, 8)
                : TrainingChallengeGenerator.generate(focus, golfer.attributes(),
                        golfer.toGolferState(0), golfer.handedness(), seed);
        Attributes ratingsBefore = golfers.get(id).player().attributes();
        CareerPreparationOutcome base = commitPreparation(id, focus, false);
        if (!base.committed()) throw new IllegalStateException("weekly preparation was already used");
        PlayableTrainingSession session = new PlayableTrainingSession(Long.toUnsignedString(seed, 16), focus,
                base.season(), base.week(), challenges, List.of(), PlayableTrainingSession.Status.ACTIVE,
                base.baseProgress(), 0, false, base.attributeImprovements(), base.fatigueBefore(),
                base.fatigueAfter(), trainingRatingChanges(ratingsBefore, golfers.get(id).player().attributes(), focus));
        careerPreparation.put(id, careerPreparation.get(id).withPlayableSession(session));
        return session;
    }

    public PlayableTrainingSession playerTrainingSession() {
        return playerPreparation().playableSession();
    }

    public synchronized boolean playerTrainingChallengePlayable() {
        PlayableTrainingSession session = playerTrainingSession();
        if (session == null || session.status() != PlayableTrainingSession.Status.ACTIVE
                || session.season() != calendar.currentSeason() || session.week() != calendar.currentWeek()
                || pendingEvent != null) return false;
        var player = golfers.get(requirePlayer().golferId()).player();
        return trainingChallengeCompatible(session.focus(), session.challenges().get(session.nextChallenge() - 1),
                player.attributes(), player.toGolferState(0));
    }

    /** A saved locator reconstructs the same generated hole; older range challenges have no locator. */
    public synchronized GreensideTraining.Scene playerTrainingGreensideScene() {
        PlayableTrainingSession session = playerTrainingSession();
        if (session == null || session.status() != PlayableTrainingSession.Status.ACTIVE) return null;
        TrainingChallenge challenge = session.challenges().get(session.nextChallenge() - 1);
        return challenge.greenside() ? GreensideTraining.scene(coursePool, challenge) : null;
    }

    public synchronized List<com.progolf.sim.shot.ShotGuidance.ClubReach> playerTrainingGreensideClubs() {
        var scene = playerTrainingGreensideScene();
        return scene == null ? List.of() : com.progolf.sim.shot.ShotGuidance.clubReaches(
                golfers.get(requirePlayer().golferId()).player().attributes(), scene.ball().lie());
    }

    public synchronized PlayableTrainingSession abandonPlayerTraining(String sessionId) {
        String id = requirePlayer().golferId();
        PlayableTrainingSession session = requireTrainingSession(id, sessionId);
        if (session.status() != PlayableTrainingSession.Status.ACTIVE) return session;
        PlayableTrainingSession abandoned = session.abandon();
        careerPreparation.put(id, careerPreparation.get(id).withPlayableSession(abandoned));
        return abandoned;
    }

    public record TrainingShotResult(PlayableTrainingSession session, TrainingAttempt attempt,
                                     PracticeRange.Result rangeShot, PracticePuttingGreen.Result putt) { }

    public synchronized TrainingShotResult playerTrainingRangeShot(String sessionId, int challengeNumber,
                                                                    BallStrikeIntent intent) {
        String id = requirePlayer().golferId();
        PlayableTrainingSession session = requireTrainingSession(id, sessionId);
        TrainingAttempt previous = previousTrainingAttempt(session, challengeNumber);
        if (previous != null) return new TrainingShotResult(session, previous, null, null);
        TrainingChallenge challenge = currentTrainingChallenge(session, challengeNumber);
        if (challenge.putting()) throw new IllegalArgumentException("this challenge uses the putting green");
        Club family = ClubSpec.of(intent.club()).family();
        if (session.focus() == PreparationFocus.DRIVING && family != Club.DRIVER
                || session.focus() == PreparationFocus.IRONS && family != Club.IRON
                || session.focus() == PreparationFocus.WEDGES && family != Club.WEDGE)
            throw new IllegalArgumentException("club does not match the training focus");
        var golfer = golfers.get(id);
        long seed = Seeds.deriveSeed(trainingSessionSeed(id), challengeNumber);
        PracticeRange.Result shot;
        if (challenge.greenside()) {
            shot = GreensideTraining.hit(GreensideTraining.scene(coursePool, challenge), challenge, intent,
                    golfer.player().attributes(), golfer.player().toGolferState(0), golfer.player().handedness(), seed);
        } else {
            PracticeRange range = new PracticeRange(golfer.player().attributes(), golfer.player().toGolferState(0),
                    golfer.player().handedness(), seed);
            shot = range.hit(intent, PracticeRange.bays().indexOf(challenge.start()) + 1, "0");
        }
        var finish = shot.outcome().trace().finalPoint();
        TrainingAttempt attempt = new TrainingAttempt(challengeNumber, TrainingScoring.range(challenge, shot),
                challenge.target().distanceTo(finish), shot.totalDistance(), challenge.greenside() && shot.outcome().holed(), finish);
        return new TrainingShotResult(recordTrainingAttempt(id, session, attempt), attempt, shot, null);
    }

    public synchronized TrainingShotResult playerTrainingPutt(String sessionId, int challengeNumber,
                                                               PhysicalPuttIntent intent) {
        String id = requirePlayer().golferId();
        PlayableTrainingSession session = requireTrainingSession(id, sessionId);
        TrainingAttempt previous = previousTrainingAttempt(session, challengeNumber);
        if (previous != null) return new TrainingShotResult(session, previous, null, null);
        TrainingChallenge challenge = currentTrainingChallenge(session, challengeNumber);
        if (!challenge.putting()) throw new IllegalArgumentException("this challenge uses the range");
        var golfer = golfers.get(id);
        PracticePuttingGreen green = new PracticePuttingGreen(golfer.player().attributes(),
                golfer.player().toGolferState(0), Seeds.deriveSeed(trainingSessionSeed(id), challengeNumber));
        green.placeBall(challenge.start(), "0");
        PracticePuttingGreen.Result shot = green.putt(challenge.cupNumber(), intent, "1");
        var finish = shot.outcome().finalPosition();
        TrainingAttempt attempt = new TrainingAttempt(challengeNumber, TrainingScoring.putt(challenge, shot),
                challenge.target().distanceTo(finish), challenge.start().distanceTo(finish),
                shot.holedCup() != null && shot.holedCup() == challenge.cupNumber(), finish);
        return new TrainingShotResult(recordTrainingAttempt(id, session, attempt), attempt, null, shot);
    }

    private PlayableTrainingSession requireTrainingSession(String id, String sessionId) {
        PlayableTrainingSession session = careerPreparation.get(id).playableSession();
        if (session == null || !session.id().equals(sessionId))
            throw new IllegalArgumentException("unknown training session");
        return session;
    }

    private TrainingAttempt previousTrainingAttempt(PlayableTrainingSession session, int number) {
        if (number < 1 || number > 8) throw new IllegalArgumentException("unknown training challenge");
        return number <= session.attempts().size() ? session.attempts().get(number - 1) : null;
    }

    private TrainingChallenge currentTrainingChallenge(PlayableTrainingSession session, int number) {
        if (session.status() != PlayableTrainingSession.Status.ACTIVE
                || session.season() != calendar.currentSeason() || session.week() != calendar.currentWeek()
                || pendingEvent != null || number != session.nextChallenge())
            throw new IllegalStateException("training challenge is unavailable or out of order");
        TrainingChallenge challenge = session.challenges().get(number - 1);
        var player = golfers.get(requirePlayer().golferId()).player();
        if (!trainingChallengeCompatible(session.focus(), challenge,
                player.attributes(), player.toGolferState(0)))
            throw new IllegalStateException("saved training challenge is incompatible; abandon the session to retain base progress");
        return challenge;
    }

    private boolean trainingChallengeCompatible(PreparationFocus focus, TrainingChallenge challenge,
                                                 Attributes attributes, com.progolf.sim.shot.GolferState state) {
        if (!challenge.greenside()) return TrainingChallengeGenerator.compatible(focus, challenge, attributes, state);
        if (focus != PreparationFocus.WEDGES) return false;
        try { GreensideTraining.scene(coursePool, challenge); return true; }
        catch (IllegalArgumentException incompatible) { return false; }
    }

    private long trainingSessionSeed(String id) {
        long weekKey = ((long) calendar.currentSeason() << 32) | calendar.currentWeek();
        return Seeds.deriveSeed(Seeds.deriveSeed(masterSeed, id.hashCode()), weekKey ^ 0x545241494e494e47L);
    }

    private PlayableTrainingSession recordTrainingAttempt(String id, PlayableTrainingSession session,
                                                          TrainingAttempt attempt) {
        if (attempt.number() < 8) {
            session = session.addAttempt(attempt);
            careerPreparation.put(id, careerPreparation.get(id).withPlayableSession(session));
            return session;
        }
        double aggregate = (session.attempts().stream().mapToDouble(TrainingAttempt::score).sum()
                + attempt.score()) / 8.0;
        double bonus = session.baseProgress() * TrainingScoring.bonusFraction(aggregate);
        var player = golfers.get(id).player();
        int changeCount = player.attributeChanges().size();
        Attributes ratingsBefore = player.attributes();
        double remaining = awardTrainingProgress(id, session.focus(),
                careerPreparation.get(id).progressFor(session.focus()) + bonus, calendar.currentSeason());
        List<AttributeChange> changes = player.attributeChanges();
        session = session.complete(attempt, bonus, changes.subList(changeCount, changes.size()),
                trainingRatingChanges(ratingsBefore, player.attributes(), session.focus()));
        careerPreparation.put(id, careerPreparation.get(id).withProgress(session.focus(), remaining)
                .withPlayableSession(session));
        return session;
    }

    private List<TrainingRatingChange> trainingRatingChanges(Attributes before, Attributes after,
                                                              PreparationFocus focus) {
        return focus.attributes().stream().filter(attribute -> after.get(attribute) > before.get(attribute))
                .map(attribute -> new TrainingRatingChange(attribute, before.get(attribute), after.get(attribute)))
                .toList();
    }

    private boolean recoveryUseful(String id) {
        // Preparation recovery only lowers fatigue. Injury rehabilitation advances at the normal week boundary.
        return physicalStates.get(id).fatigue() > 0.0;
    }

    private CareerPreparationOutcome unavailablePreparation(String id, PreparationFocus focus) {
        double fatigue = physicalStates.get(id).fatigue();
        return new CareerPreparationOutcome(false, focus, calendar.currentSeason(), calendar.currentWeek(),
                0, 0, 0, List.of(), fatigue, fatigue, careerPreparation.get(id).ready());
    }

    private CareerPreparationOutcome commitPreparation(String id, PreparationFocus focus) {
        return commitPreparation(id, focus, true);
    }

    private CareerPreparationOutcome commitPreparation(String id, PreparationFocus focus, boolean simulated) {
        CareerPreparation preparation = careerPreparation.get(id);
        int season = calendar.currentSeason();
        int week = calendar.currentWeek();
        if (preparation.consumed(season, week) || (focus == PreparationFocus.RECOVERY && !recoveryUseful(id)))
            return unavailablePreparation(id, focus);
        var player = golfers.get(id).player();
        int changeCount = player.attributeChanges().size();
        double fatigueBefore = physicalStates.get(id).fatigue();
        double baseProgress = 0;
        double simulatedBonusProgress = 0;
        double progressAwarded = 0;
        double remaining = preparation.progressFor(focus);
        if (focus.technical()) {
            TrainingPreview preview = trainingPreview(id);
            baseProgress = preview.baseProgress();
            simulatedBonusProgress = simulated ? preview.simulatedBonusProgress() : 0;
            progressAwarded = baseProgress + simulatedBonusProgress;
            remaining += progressAwarded;
            remaining = awardTrainingProgress(id, focus, remaining, season);
            physicalStates.put(id, HealthSystem.afterTraining(physicalStates.get(id)));
        } else if (focus == PreparationFocus.RECOVERY) {
            physicalStates.put(id, HealthSystem.afterPreparationRecovery(physicalStates.get(id)));
        }
        CareerPreparation committed = preparation.committed(season, week, focus, remaining);
        careerPreparation.put(id, committed);
        List<AttributeChange> changes = player.attributeChanges();
        return new CareerPreparationOutcome(true, focus, season, week, baseProgress, simulatedBonusProgress,
                progressAwarded, changes.subList(changeCount, changes.size()),
                fatigueBefore, physicalStates.get(id).fatigue(), committed.ready());
    }

    private double awardTrainingProgress(String id, PreparationFocus focus, double remaining, int season) {
        var player = golfers.get(id).player();
        // The same purchase options enforce potential, rating cost and the human's shared +6 limit.
        // The cap also bounds weekly AI gains without changing their separate season-end allocation.
        while (remaining >= DevelopmentPoints.costToRaise(0)) {
            double availableProgress = remaining;
            var option = ManualDevelopment.options(player.attributes(), player.potential(), Integer.MAX_VALUE,
                    player.attributeChanges(), season).stream()
                    .filter(o -> focus.attributes().contains(o.attribute()) && o.purchasable()
                            && o.nextCost() <= availableProgress)
                    .min(Comparator.comparingInt(ManualDevelopment.PurchaseOption::rating)
                            .thenComparing(o -> o.attribute().ordinal())).orElse(null);
            if (option == null) break;
            player.evolveAttributes(ProgressionEngine.applyRaises(player.attributes(), player.potential(),
                    Map.of(option.attribute(), 1)), AttributeChange.Reason.DEVELOPMENT, season);
            remaining -= DevelopmentPoints.costToRaise(option.rating());
        }
        return remaining;
    }

    private PreparationFocus aiPreparationFocus(String id) {
        PhysicalState condition = physicalStates.get(id);
        if (condition.injury().isPresent() || condition.fatigue() >= 0.35) return PreparationFocus.RECOVERY;
        var tier = tours.membershipOf(id).orElse(null);
        boolean eventWeek = schedule.stream().anyMatch(e -> e.week() == calendar.currentWeek()
                && (e.tier() == tier || e.prestige().isMajor()));
        if (eventWeek && Math.floorMod(id.hashCode() + calendar.currentWeek(), 4) == 0)
            return PreparationFocus.TOURNAMENT_PREPARATION;
        var player = golfers.get(id).player();
        PreparationFocus best = bestTechnicalFocus(id);
        return best.attributes().stream().anyMatch(a -> player.potential().get(a) > player.attributes().get(a))
                ? best : PreparationFocus.RECOVERY;
    }

    private PreparationFocus bestTechnicalFocus(String id) {
        var player = golfers.get(id).player();
        return java.util.Arrays.stream(PreparationFocus.values()).filter(PreparationFocus::technical)
                .max(Comparator.comparingInt((PreparationFocus f) -> f.attributes().stream()
                        .mapToInt(a -> Math.max(0, player.potential().get(a) - player.attributes().get(a))).sum())
                        .thenComparingInt(f -> -f.ordinal())).orElse(PreparationFocus.DRIVING);
    }

    private PreparationFocus effectiveAutomaticFocus(String id, PreparationFocus requested) {
        return requested == PreparationFocus.RECOVERY && !recoveryUseful(id) ? bestTechnicalFocus(id) : requested;
    }

    /**
     * Advances the world by one week (REQ-105): resolves this week's scheduled events; on the final week
     * of the season runs the seasonal transition. Progresses with or without any player action.
     */
    public synchronized void advanceWeek() {
        if (pendingEvent != null) {
            throw new IllegalStateException("A player event is in progress; complete it before advancing");
        }
        if (playerControl != null && playerPreparation().playableSession() != null
                && playerPreparation().playableSession().status() == PlayableTrainingSession.Status.ACTIVE) {
            abandonPlayerTraining(playerPreparation().playableSession().id());
        }
        for (String id : activeGolfers) {
            CareerPreparation preparation = careerPreparation.get(id);
            if (!preparation.consumed(calendar.currentSeason(), calendar.currentWeek())) {
                PreparationFocus requested = isPlayer(id) ? preparation.standingFocus() : aiPreparationFocus(id);
                commitPreparation(id, effectiveAutomaticFocus(id, requested));
            }
        }
        int week = calendar.currentWeek();
        List<ScheduledTournament> weekEvents = new ArrayList<>();
        for (ScheduledTournament event : schedule) {
            if (event.week() == week) {
                weekEvents.add(event);
            }
        }
        // Majors resolve first each week: they are the marquee events, and a golfer plays at most one event
        // per week — a major's cross-tour field is committed before the concurrent tour events draw theirs
        // (spec: event-prestige). Ordering is otherwise the stable schedule order.
        weekEvents.sort(Comparator.comparingInt((ScheduledTournament e) -> e.prestige().isMajor() ? 0 : 1));
        committedThisWeek.clear();
        resumeWeek(weekEvents, 0);
    }

    /**
     * Resolves this week's events from index {@code from} onward. Non-player events resolve automatically;
     * when the designated player is entered in an event this yields — building a pending interactive event
     * and returning before recovery/transition/advance (spec: playable-event) — to be resumed by
     * {@link #completePlayerEvent}. When all events are resolved it finishes the week.
     */
    private void resumeWeek(List<ScheduledTournament> weekEvents, int from) {
        for (int i = from; i < weekEvents.size(); i++) {
            ScheduledTournament event = weekEvents.get(i);
            if (isPlayerEntered(event)) {
                BuiltEvent built = buildEvent(event);
                if (built != null && built.playerFieldIndex() >= 0) {
                    if (built.event() != event) {
                        schedule.replaceAll(scheduled -> scheduled.tournamentId() == event.tournamentId()
                                ? built.event() : scheduled);
                        weekEvents.set(i, built.event());
                    }
                    built.tournament().designateInteractiveCompetitor(built.playerFieldIndex());
                    // The player's own risk approach (their choice, or the one their build implies), resolved
                    // to a shot strategy in the population layer so the World never names the shot engine.
                    var disposition = StrategyDisposition.resolve(playerControl.riskApproach(),
                            golfers.get(playerControl.golferId()).player().attributes());
                    built.tournament().setInteractiveDisposition(disposition);
                    PlayableEvent playable = SeasonProfile.time(SeasonProfile.Metric.EVENT_SETUP,
                            () -> new PlayableEvent(built.tournament(),
                                    golfers.get(playerControl.golferId()), built.playerFieldIndex(),
                                    built.course(), built.weather(), masterSeed, built.season(), event.tournamentId(),
                                    true));
                    pendingEvent = new PendingPlayerEvent(playable, built, weekEvents, i);
                    return; // pause the week until the player's event completes
                }
                if (built != null) {
                    feedConsumers(built, built.tournament().playToCompletion());
                }
                continue;
            }
            resolveEvent(event);
        }
        finishWeek();
    }

    /** Weekly wrap-up after all of this week's events: recovery, any seasonal transition, then the calendar. */
    private void finishWeek() {
        int completed = commercialTurn()+1;
        for(String id:activeGolfers) accounts.get(id).commercial().boundary(completed,commercialWeeks(),accounts.get(id),calendar.currentDate());
        var transitionIds=activeGolfers.stream().filter(id->accounts.get(id).commercial().transitionDue(completed)).toList();
        if(!commercialCatalogue.isEmpty()&&!transitionIds.isEmpty()) {
            var ranks=currentRanking();
            for(String id:transitionIds)accounts.get(id).commercial().transitions(commercialCatalogue,id,completed,commercialWeeks(),commercialStanding(id,ranks),
                    new SplitMix64Rng(Seeds.deriveSeed(Seeds.deriveSeed(masterSeed^0x5452414e534954L,completed),id.hashCode())));
        }
        for(String id:activeGolfers) acceptAiCommercial(id);
        recoverHealth(); // fatigue recovers and rehabilitation advances each week (REQ-218/220)
        if (calendar.isSeasonEnd()) {
            seasonalTransition();
        }
        calendar.advance();
        for(String id:activeGolfers)accounts.get(id).commercial().activate(commercialTurn(),accounts.get(id),calendar.currentDate());
        if(calendar.currentWeek()==1&&!commercialCatalogue.isEmpty()) issueSeasonalCommercial();
    }

    /**
     * Completes the player's pending interactive event (spec: playable-event): its result feeds every
     * consumer exactly as an automatic resolution would, and the paused week resumes to completion. The
     * event's play (all rounds and any playoff) must be finished first.
     */
    public void completePlayerEvent() {
        if (pendingEvent == null) {
            throw new IllegalStateException("No player event is pending");
        }
        PlayableEvent playable = pendingEvent.event();
        if (!playable.isComplete()) {
            throw new IllegalStateException("The player's event is not finished");
        }
        feedConsumers(pendingEvent.built(), playable.result());
        SeasonProfile.time(SeasonProfile.Metric.EVENT_RESULTS,
                () -> detectPlayerEventAchievements(playable, pendingEvent.built()));
        List<ScheduledTournament> weekEvents = pendingEvent.weekEvents();
        int next = pendingEvent.cursor() + 1;
        pendingEvent = null;
        resumeWeek(weekEvents, next);
    }

    /** Advances every active golfer's recovery by one week, recording comebacks from significant injuries. */
    private void recoverHealth() {
        int season = calendar.currentSeason();
        for (String id : activeGolfers) {
            PhysicalState before = physicalStates.get(id);
            // Competing this week freezes rehab — grinding through an injury prolongs it (spec: injury-recovery
            // play-through). committedThisWeek holds exactly this week's field members.
            PhysicalState after = HealthSystem.recoverWeek(before, careers.get(id).age(), committedThisWeek.contains(id));
            // Fitness coach / physiotherapist add extra weekly recovery (REQ-197).
            double recoveryBonus = supportTeams.get(id).effects().recoveryBonus();
            if (recoveryBonus > 0) {
                after = after.withFatigue(Math.max(0.0, after.fatigue() - recoveryBonus));
            }
            physicalStates.put(id, after);
            if (before.injury().isPresent() && after.injury().isEmpty()
                    && before.injury().get().severity().significant()) {
                String description = "Returned from " + before.injury().get().severity() + " " + before.injury().get().type();
                healthHistory.add(new HealthEvent(season, id, HealthEvent.Type.COMEBACK, description));
                media.publish(NewsFactory.comeback(season, id, nameOf(id), description));
            }
        }
    }

    /** Advances a whole season (its remaining weeks). Any pending player event is simmed so a bulk advance
     * runs the world unattended (spec: playable-event; the player can still play events week by week). */
    public void advanceSeason() {
        int startSeason = calendar.currentSeason();
        while (calendar.currentSeason() == startSeason) {
            advanceWeek();
            while (pendingEvent != null) {
                pendingEvent.event().simEvent();
                completePlayerEvent();
            }
        }
    }

    /** Automatically resolves an event end to end (unchanged behaviour): build, play, feed every consumer. */
    private void resolveEvent(ScheduledTournament event) {
        BuiltEvent built = buildEvent(event);
        if (built == null) {
            return; // no eligible field this week
        }
        feedConsumers(built, built.tournament().playToCompletion());
    }

    /**
     * Field-entry priority (spec: competitive-entry): season standings first, then — where points are equal
     * (e.g. at season start, when standings reset to zero) — attribute-based ability, so talent rather than
     * an arbitrary id order decides who plays before results have separated the field. This lets a competent
     * new golfer enter on merit rather than being buried by id order. Deterministic (id breaks any remaining
     * tie). Ability uses attributes (not the live form rating, which starts uniform for everyone).
     */
    private java.util.Comparator<String> fieldPriority() {
        // An exemption comes first: a golfer promoted last season holds a card for this one, so a field can
        // never be drawn without them (spec: TourSystem#isExempt). Then season standings, then ability to
        // break the season-opening tie when every golfer's points are still zero.
        return java.util.Comparator.comparing(tours::isExempt, java.util.Comparator.reverseOrder())
                .thenComparing(tours::seasonPointsOf, java.util.Comparator.reverseOrder())
                .thenComparing((String id) -> abilityOf(id), java.util.Comparator.reverseOrder())
                .thenComparing(java.util.Comparator.naturalOrder());
    }

    /**
     * Caps an eligible, priority-sorted list to the field size — but guarantees the entered player a slot on
     * their own tour even when they rank below the cut (spec: player-control / competitive-entry). The
     * schedule is the player's decision surface, so an event they chose to enter must actually be played: a
     * created golfer on a large lower tour no longer sits out whole seasons until development lifts them above
     * a full field's cut. If the player is below the cut they take the last in-field slot (displacing the
     * weakest AI, who would sit that week regardless). Autonomous worlds (no player) are unaffected — the list
     * is simply truncated, byte-identical to before.
     */
    private List<String> capFieldGuaranteeingPlayer(List<String> eligible, ScheduledTournament event) {
        int cap = config.fieldSize();
        if (playerControl == null || !isPlayerEntered(event)) {
            return eligible.stream().limit(cap).toList();
        }
        int index = eligible.indexOf(playerControl.golferId());
        if (index < 0 || index < cap) {
            return eligible.stream().limit(cap).toList(); // not in this field, or already within the cut
        }
        List<String> capped = new ArrayList<>(eligible.subList(0, Math.max(0, cap - 1)));
        capped.add(playerControl.golferId());
        return capped;
    }

    /** A golfer's overall attribute-based ability — the merit signal for field entry when standings are tied. */
    private double abilityOf(String golferId) {
        Attributes attrs = golfers.get(golferId).player().attributes();
        int sum = 0;
        for (Attribute a : Attribute.values()) {
            sum += attrs.get(a);
        }
        return (double) sum / Attribute.values().length;
    }

    /**
     * Builds an event up to a confirmed Tournament ready to play: draws and gates the field, generates the
     * weather, syncs each competitor's fatigue and equipment into the shot engine, and registers the field.
     * Returns {@code null} when no eligible field exists. Shared by automatic resolution and the player's
     * interactive event (spec: playable-event); it computes no results and feeds no consumer.
     */
    private BuiltEvent buildEvent(ScheduledTournament event) {
        return SeasonProfile.time(SeasonProfile.Metric.EVENT_SETUP, () -> buildEventBody(event));
    }

    private BuiltEvent buildEventBody(ScheduledTournament event) {
        int season = calendar.currentSeason();
        LocalDate date = calendar.dateFor(season, event.week());

        // A major draws the strongest field across all tiers (cross-tour); regular/signature events draw
        // from their own tour's standings (spec: event-prestige).
        List<ProfessionalGolfer> field;
        if (event.prestige().isMajor()) {
            field = majorField(event);
        } else {
            List<String> eligible = tours.standings(event.tier()).stream()
                    .filter(activeGolfers::contains)
                    .filter(this::canEnterField) // availability gates entry; the player may play through (REQ-221)
                    .filter(id -> !committedThisWeek.contains(id)) // one event per week (spec: event-prestige)
                    .filter(id -> !(isPlayer(id) && playerSitsOut(event))) // player skipped/rested (player-control)
                    .sorted(fieldPriority()) // ability breaks equal-standings ties so new golfers can enter
                    .toList();
            field = capFieldGuaranteeingPlayer(eligible, event).stream()
                    .map(golfers::get)
                    .toList();
        }
        if (field.isEmpty()) {
            return null; // no eligible field this week
        }
        // Commit this field: no golfer here may be drawn into another event the same week.
        for (ProfessionalGolfer g : field) {
            committedThisWeek.add(g.player().id());
        }

        Course course = courseFor(event.courseIndex());
        Tier tier = mapTier(event.tier());
        boolean playable = isPlayerEntered(event) && field.stream().anyMatch(g -> isPlayer(g.player().id()));
        ScheduledTournament effectiveEvent = playable && event.puttingPolicy() != PuttingPolicy.PHYSICAL_V1
                ? new ScheduledTournament(event.week(), event.tier(), event.courseIndex(), event.prestige(),
                        event.tournamentId(), event.pinPlacementVersion(), PuttingPolicy.PHYSICAL_V1,
                        event.catalogueId(), event.venueId(), event.commercialIdentity())
                : event;

        // The cut is sized to the actual field so it bites at any scale (~45% make the weekend); making the
        // cut is the pay line — only the made-cut positions earn, on a tier/prestige-scaled purse (spec:
        // add-world-scale / financial-strategy).
        int cutSize = Math.max(1, (int) Math.round(field.size() * TournamentConstants.CUT_FRACTION));
        TournamentFormat format = new TournamentFormat(TournamentConstants.ROUNDS, true, cutSize);
        TournamentDefinition def = new TournamentDefinition(
                nameFor(event), course, tier, event.prestige(),
                new EntryRequirements(config.fieldSize(), true),
                PrizeStructure.forEvent(tier, event.prestige(), cutSize), format, date,
                masterSeed, season, event.tournamentId(), event.pinPlacementVersion(), effectiveEvent.puttingPolicy());

        // Weather is generated before play from the course's climate and the point in the season; the
        // whole field plays under the same per-round conditions (REQ-228/231/232).
        int weeksPerSeason = calendar.weeksPerSeason();
        double seasonPhase = weeksPerSeason > 1 ? (double) (event.week() - 1) / (weeksPerSeason - 1) : 0.0;
        TournamentWeather weather = weatherSystem.generate(
                season, event.tournamentId(), seasonPhase,
                course.identity().classification(), def.format().rounds());

        // Before play, sync each competitor's temporary state into the shot engine: accumulated fatigue
        // (REQ-225), the active Golf Bag's characteristics (REQ-206), and the Support Team's shot influence
        // (caddie/psychologist, spec: staff-influence) — all read via toGolferState.
        int playerFieldIndex = -1;
        for (int i = 0; i < field.size(); i++) {
            ProfessionalGolfer g = field.get(i);
            String id = g.player().id();
            g.player().state().setFatigue(physicalStates.get(id).fatigue());
            // Injury impairment if playing through a recovering injury (spec: injury-recovery play-through).
            // Only a controlled player who chose to grind is in a field while recovering at all, so this is 0
            // for everyone else and the field is otherwise unaffected.
            g.player().state().setInjuryImpairment(
                    isPlayer(id) && playerGrindsThroughInjury() ? physicalStates.get(id).injuryImpairment() : 0.0);
            GolfBag bag = GolfBag.fromLoadout(loadouts.get(id));
            g.player().state().setEquipment(bag.forgivenessBonus(), bag.powerBonus(),
                    bag.workabilityBonus(), bag.feelBonus());
            var effects = supportTeams.get(id).effects();
            g.player().state().setSupport(effects.mentalSupport(), effects.strategicSupport());
            CareerPreparation preparation = careerPreparation.get(id);
            g.player().state().setPreparation(preparation.ready() ? TOURNAMENT_READINESS : 0.0);
            if (preparation.ready()) careerPreparation.put(id, preparation.withoutReadiness());
            if (isPlayer(id)) {
                playerFieldIndex = i;
            }
        }

        // Select new preparation only when this event begins; future unresolved rounds share this choice.
        Tournament tournament = new Tournament(def, weather, CoursePreparation.forNewEvent(tier, def.prestige()));
        tournament.openRegistration();
        for (ProfessionalGolfer g : field) {
            tournament.register(g);
        }
        tournament.confirmField();
        return new BuiltEvent(effectiveEvent, tournament, field, def, tier, date, weather, course, season, playerFieldIndex);
    }

    /**
     * Feeds a completed event's result to every consumer — ranking, tour standings, careers, media,
     * statistics, economy, and health — each owning its own computation (REQ-112). Identical whether the
     * result came from automatic resolution or the player's interactive event (spec: playable-event).
     */
    private void feedConsumers(BuiltEvent built, TournamentResult result) {
        SeasonProfile.time(SeasonProfile.Metric.EVENT_RESULTS, () -> feedConsumersBody(built, result));
    }

    private void feedConsumersBody(BuiltEvent built, TournamentResult result) {
        ScheduledTournament event = built.event();
        TournamentDefinition def = built.def();
        Tier tier = built.tier();
        LocalDate date = built.date();
        TournamentWeather weather = built.weather();
        List<ProfessionalGolfer> field = built.field();
        int season = built.season();

        EventPrestige prestige = def.prestige();
        ProfessionalGolfer winner = result.winner();
        String winnerId = winner.player().id();
        // The winner's ranking BEFORE this event feeds the upset test (a low-ranked winner is an upset).
        LocalDate rankingDate = calendar.rankingDateFor(season, event.week());
        int winnerRankBefore = ranking.rankingAsOf(rankingDate).positionOf(winnerId).orElse(Integer.MAX_VALUE);

        // Preserve historically significant environmental context (REQ-235) and report it (REQ-241).
        if (weather.severity() >= WeatherConstants.SEVERITY_THRESHOLD) {
            environmentalHistory.add(new EnvironmentalRecord(
                    season, event.tournamentId(), weather.severity(),
                    def.name() + " played in severe conditions"));
            media.publish(NewsFactory.severeWeather(season, def.name()));
        }

        // Feed the one result to every consumer (each owns its own computation), weighted by prestige.
        ranking.record(result, tier, prestige, rankingDate, event.tournamentId());
        tours.recordResult(result, event.tier());
        for (ProfessionalGolfer g : field) {
            careers.get(g.player().id()).recordTournament(result, prestige, tier, date);
        }

        // Career records (spec: career-records): retain the player's rich per-event detail (venue, score,
        // round card, metrics) so their career-records surface can show the where/when/how of every result.
        capturePlayerRecord(built, result, prestige, tier, season);

        // Media: the win (a major victory is the biggest news), any maiden title, and any upset (REQ-241/242).
        String winnerName = winner.player().identity().fullName();
        media.publish(prestige.isMajor()
                ? NewsFactory.majorVictory(season, winnerId, winnerName, def.name())
                : NewsFactory.tournamentVictory(season, winnerId, winnerName, def.name()));
        if (careers.get(winnerId).statistics().wins() == 1) {
            media.publish(NewsFactory.maidenVictory(season, winnerId, winnerName, def.name()));
        }
        // An upset needs an established ranking: in the opening season the ranking is still empty/forming,
        // so every winner reads as "unranked" and would flood the feed with false upsets. Only report one
        // once at least one full season of ranking exists (a season-ending snapshot has been taken).
        boolean rankingEstablished = !rankingSnapshots.isEmpty();
        if (rankingEstablished && winnerRankBefore > MediaConstants.UPSET_RANKING_THRESHOLD) {
            media.publish(NewsFactory.majorUpset(season, winnerId, winnerName, def.name(), winnerRankBefore));
        }

        RankingSnapshot commercialRanks=commercialCatalogue.isEmpty()?null:currentRanking();
        // Statistics: record every finish and the champion (with its prestige) into the archive (REQ-251/254/256).
        for (TournamentResult.Finish finish : result.finishingOrder()) {
            String id = finish.golfer().player().id();
            var shots = finish.shotStats(); // shot-level stats (spec: competitive-statistics)
            EventOutcome outcome = new EventOutcome(season, id, finish.position(), finish.score(),
                    finish.madeCut(), finish.withdrawn(), finish.prize(),
                    shots.fairwaysHit(), shots.fairwaysPossible(), shots.greensInRegulation(),
                    shots.holesPlayed(), shots.putts());
            statistics.observeEvent(outcome, def.name(), tier.name(), prestige.name(), id.equals(winnerId));
            if(commercialRanks!=null&&!finish.withdrawn()) accounts.get(id).commercial().result(result.tournamentId(),commercialTurn(),finish.madeCut(),finish.position(),commercialRanks.positionOf(id).orElse(Integer.MAX_VALUE));
            if(commercialRanks!=null&&finish.position()==1&&(careers.get(id).statistics().wins()==1||prestige.isMajor()))issueCommercial(id,true,commercialRanks);
        }

        // Economy: competing costs entry + travel; a paying finish awards prize money (REQ-178/182).
        double entryFee = entryFeeFor(event.tier());
        for (ProfessionalGolfer g : field) {
            FinancialAccount account = accounts.get(g.player().id());
            account.charge(TransactionType.ENTRY_FEE, entryFee, date, "Entry: " + def.name());
            account.charge(TransactionType.TRAVEL, EconomyConstants.TRAVEL_COST, date, "Travel: " + def.name());
        }
        for (TournamentResult.Finish finish : result.finishingOrder()) {
            if (finish.prize() > 0) {
                accounts.get(finish.golfer().player().id())
                        .award(TransactionType.PRIZE_MONEY, finish.prize(), date, "Prize: " + def.name());
            }
        }

        // Health: competing accrues fatigue and may cause an injury (REQ-217/219).
        for (ProfessionalGolfer g : field) {
            String id = g.player().id();
            PhysicalState before = physicalStates.get(id);
            SplitMix64Rng rng = new SplitMix64Rng(Seeds.deriveSeed(Seeds.deriveSeed(
                    Seeds.deriveSeed(Seeds.deriveSeed(masterSeed, HealthConstants.HEALTH_SALT), season),
                    event.tournamentId()), id.hashCode()));
            PhysicalState after = HealthSystem.afterParticipation(before, careers.get(id).age(), rng);
            physicalStates.put(id, after);
            if (before.injury().isEmpty() && after.injury().isPresent()
                    && after.injury().get().severity().significant()) {
                String description = after.injury().get().severity() + " " + after.injury().get().type() + " injury";
                healthHistory.add(new HealthEvent(season, id, HealthEvent.Type.INJURY, description));
                media.publish(NewsFactory.injury(season, id, nameOf(id), description));
            }
        }

        seasonResults.add(result);
        checkCareerGoals(); // a win/major/ranking move may complete a player goal (spec: career-goals)
        checkAchievements(); // ...and may unlock a metric-based achievement (spec: career-achievements)
        for (ProfessionalGolfer g : field) g.player().state().setPreparation(0.0);
        SeasonProfile.eventProcessed(def.puttingPolicy().usesPhysicalPutting());
    }

    /**
     * Captures the human player's rich record for a completed event, if they competed in it (spec:
     * career-records). No-op for an autonomous world, or an event the player skipped. The round-by-round card
     * is read from the tournament standings so it is retained for both simmed and interactively-played events.
     */
    private void capturePlayerRecord(BuiltEvent built, TournamentResult result, EventPrestige prestige,
                                     Tier tier, int season) {
        if (playerControl == null) {
            return;
        }
        String playerId = playerControl.golferId();
        TournamentResult.Finish finish = result.finishingOrder().stream()
                .filter(f -> f.golfer().player().id().equals(playerId))
                .findFirst()
                .orElse(null);
        if (finish == null) {
            return; // the player did not compete in this event
        }
        var shots = finish.shotStats();
        CourseIdentity hostIdentity = hostIdentityFor(built.event());
        playerCareerRecords.record(new CareerEventRecord(
                built.def().name(), locationFor(built.event()), prestige.name(), tier.name(),
                built.event().tier().name(), season, built.event().week(), finish.position(), finish.score(),
                finish.position() == 1 && !finish.withdrawn(), finish.madeCut(), finish.prize(),
                shots.fairwaysHit(), shots.fairwaysPossible(), shots.greensInRegulation(), shots.holesPlayed(),
                shots.putts(), built.tournament().roundScoresOf(playerId), built.event().catalogueId(),
                hostIdentity == null ? null : hostIdentity.name(), hostIdentity == null ? null : hostIdentity.region()));
    }

    /** Per-event entry fee by tour tier (the top tour costs more to enter). */
    private static double entryFeeFor(TourTier tier) {
        return switch (tier) {
            case PRO -> EconomyConstants.ENTRY_FEE_ELITE;
            case DEVELOPMENT -> EconomyConstants.ENTRY_FEE_DEVELOPMENT;
        };
    }

    // --- Seasonal transition ---

    private void seasonalTransition() {
        SeasonProfile.time(SeasonProfile.Metric.SEASON_END, this::seasonalTransitionBody);
    }

    private void seasonalTransitionBody() {
        int season = calendar.currentSeason();
        LocalDate date = calendar.dateFor(season, calendar.weeksPerSeason());

        // 1. Season-ending ranking snapshot; report a change at the very top (REQ-241/246).
        LocalDate rankingDate = calendar.rankingDateFor(season, calendar.weeksPerSeason());
        RankingSnapshot snapshot = SeasonProfile.time(SeasonProfile.Metric.SEASON_RANKING,
                () -> ranking.rankingAsOf(rankingDate));
        rankingSnapshots.add(snapshot);
        snapshot.leader().ifPresent(leader -> {
            if (!leader.golferId().equals(previousNumberOne)) {
                media.publish(NewsFactory.worldNumberOne(season, leader.golferId(), nameOf(leader.golferId())));
                previousNumberOne = leader.golferId();
            }
        });

        // 2. Tour promotion/relegation; report promotions (REQ-241).
        for (var movement : tours.reviewSeasonEnd().promotions()) {
            media.publish(NewsFactory.promotion(season, movement.golferId(), nameOf(movement.golferId()),
                    movement.toTier().name()));
        }

        // 3. Advance every active Career one season; collect retirees; evolve survivors' attributes.
        List<String> retirees = new ArrayList<>();
        SeasonProfile.time(SeasonProfile.Metric.DEVELOPMENT, () -> {
            for (String id : new ArrayList<>(activeGolfers)) {
                Career career = careers.get(id);
                career.advanceSeason(date); // retires at the mandatory age
                if (!career.isRetired() && retiresByChoice(id, career.age(), season)) {
                    career.retireEarly(date);
                }
                if (career.isRetired()) {
                    accounts.get(id).commercial().retire(commercialTurn()+1,accounts.get(id),date);
                    if(isPlayer(id) && playerActiveEquipmentDeal!=null && playerActiveEquipmentDeal.isActiveIn(season))
                        accounts.get(id).commercial().settleEquipment(accounts.get(id),accounts.get(id).commercial().equipmentId()+"/retainer/"+season,
                            TransactionType.SPONSORSHIP_INCOME,playerActiveEquipmentDeal.perSeasonRetainer(),date,"Equipment final retainer");
                    if(isPlayer(id)&&playerActiveEquipmentDeal!=null){accounts.get(id).commercial().endEquipment("RETIREMENT");playerActiveEquipmentDeal=null;}
                    retirees.add(id);
                    retirementSeason.putIfAbsent(id, season); // for seasons-since-retirement (spec: career-legacy)
                    media.publish(NewsFactory.retirement(season, id, nameOf(id), career.statistics().wins()));
                } else {
                    evolveGolfer(golfers.get(id), career.age(), season);
                    // Fitness drifts toward its age-based target each season, lifted by a fitness coach — so the
                    // long-term Condition value evolves over a career rather than staying at its seeded value.
                    double conditioning = supportTeams.get(id).effects().conditioningBonus();
                    physicalStates.put(id,
                            HealthSystem.evolveFitness(physicalStates.get(id), career.age(), conditioning));
                }
            }
        });

        // 3.5. Financial season for every surviving golfer: pay/evaluate sponsors, then sign new offers.
        // No ranking awards or eligibility change after the snapshot above; reuse its date and positions.
        SeasonProfile.time(SeasonProfile.Metric.FINANCE, () -> {
            for (String id : new ArrayList<>(activeGolfers)) {
                if (!careers.get(id).isRetired()) {
                    runStaffSeason(id, season, date);
                    runEquipmentSeason(id, season, date, snapshot);
                }
            }
        });

        // 3.6. Media: announce rising prospects the first time they crack the top ranks (REQ-248).
        RankingSnapshot standings = SeasonProfile.time(SeasonProfile.Metric.SEASON_RANKING,
                () -> ranking.rankingAsOf(rankingDate));
        for (String id : activeGolfers) {
            Career career = careers.get(id);
            if (career.isRetired() || announcedProspects.contains(id)) {
                continue;
            }
            int position = standings.positionOf(id).orElse(Integer.MAX_VALUE);
            if (career.age() <= MediaConstants.PROSPECT_MAX_AGE && career.statistics().wins() == 0
                    && position <= MediaConstants.PROSPECT_RANKING) {
                media.publish(NewsFactory.risingProspect(season, id, nameOf(id), position));
                announcedProspects.add(id);
            }
        }

        // 4. Replenish departures so the population stays sufficient.
        for (String id : retirees) {
            activeGolfers.remove(id);
            tours.deregister(id);
            ProfessionalGolfer replacement = PopulationGenerator.generateOne(
                    new SeedCoordinate(masterSeed, 7, 0, 0, 0, 0, 0), config.populationSize() + replenishCounter++, identityPolicy,
                    activeGolfers.stream().map(g -> golfers.get(g).player().identity().fullName()).collect(java.util.stream.Collectors.toSet()));
            admit(replacement, TourTier.DEVELOPMENT);
        }

        // 4.5. Hall of Fame: every election cycle, induct the single highest-scored eligible golfer.
        runHallOfFameElection(season);

        // 5. Announce any player goal reached this season (tour promotion, year-end #1, longevity/HoF).
        checkCareerGoals();
        checkAchievements(); // year-end metric achievements (world number one, Hall of Fame induction, etc.)

        // 6. Archive the completed season and generate the next season's schedule.
        archives.add(new SeasonArchive(season, schedule, seasonResults));
        seasonResults = new ArrayList<>();
        majorsWonThisSeason.clear(); // the single-season Grand Slam progress resets each year

        schedule = generateSchedule(season + 1);
    }

    /**
     * The Hall-of-Fame biennial election (spec: career-legacy). Runs only on an election-cycle season. It
     * gathers every not-yet-inducted golfer — active or retired — that meets the baseline eligibility,
     * ranks them by prestige-weighted score (ties broken by id for determinism), and inducts only the top
     * candidate(s) for the cycle. Non-selected eligibles simply remain candidates next cycle. Pure and
     * deterministic — no randomness — so same-seed worlds induct identically.
     */
    private void runHallOfFameElection(int season) {
        if (season % CareerConstants.HOF_ELECTION_CYCLE_SEASONS != 0) {
            return;
        }
        record Candidate(String id, double score) {
        }
        List<Candidate> ballot = new ArrayList<>();
        for (String id : careers.keySet()) {
            if (hallOfFameMembers.contains(id)) {
                continue;
            }
            HallOfFameCredentials credentials = hallOfFameCredentials(id, season);
            if (HallOfFame.meetsBaseline(credentials)) {
                ballot.add(new Candidate(id, HallOfFame.score(credentials)));
            }
        }
        ballot.sort(Comparator.comparingDouble(Candidate::score).reversed().thenComparing(Candidate::id));
        int inductees = Math.min(CareerConstants.HOF_INDUCTEES_PER_CYCLE, ballot.size());
        for (int i = 0; i < inductees; i++) {
            Candidate c = ballot.get(i);
            hallOfFameMembers.add(c.id());
            hallOfFameInductions.add(new HallOfFameInduction(c.id(), season, c.score()));
            media.publish(NewsFactory.hallOfFameInduction(season, c.id(), nameOf(c.id())));
        }
    }

    /** Builds a golfer's Hall-of-Fame credentials: career stats + age + seasons since retirement (if retired). */
    private HallOfFameCredentials hallOfFameCredentials(String id, int season) {
        Career career = careers.get(id);
        boolean retired = career.isRetired();
        int seasonsSinceRetirement = retired ? season - retirementSeason.getOrDefault(id, season) : 0;
        // Ranking dominance over the season-ending snapshot history feeds the score (spec: career-legacy).
        int careerHighRanking = RankingHistory.careerHighPosition(id, rankingSnapshots)
                .orElse(CareerConstants.HOF_UNRANKED);
        int seasonsAtNumberOne = (int) RankingHistory.weeksAtNumberOne(id, rankingSnapshots);
        return HallOfFameCredentials.of(career.statistics(), career.age(), seasonsSinceRetirement, retired,
                careerHighRanking, seasonsAtNumberOne);
    }

    /**
     * Runs one golfer's end-of-season staff cycle (REQ-195/196/198): pay employed staff salaries through
     * the Economy, release the costliest member while in the red, then hire one new member per the
     * deterministic policy if affordable. Deterministic from an isolated per-golfer/season seed.
     */
    private void runStaffSeason(String id, int season, LocalDate date) {
        SupportTeam team = supportTeams.get(id);
        FinancialAccount account = accounts.get(id);

        // 1. Salaries are a mandatory ongoing commitment (may drive funds negative).
        for (StaffMember member : team.members()) {
            account.charge(TransactionType.STAFF_SALARY, member.seasonalSalary(), date, "Salary: " + member.role());
        }
        // 2. Under financial pressure, release the costliest member (a recorded departure), one per season.
        if (account.availableFunds() < StaffConstants.RELEASE_THRESHOLD && team.size() > 0) {
            team.release(team.mostExpensiveRole(), season);
        }
        // 3. The discretionary hire: the player decides (candidates held as pending offers); the AI auto-hires.
        if (isPlayer(id)) {
            offerPlayerStaff(id, season, team);
            return;
        }
        int age = careers.get(id).age();
        HiringPolicy.chooseRole(team, age).ifPresent(role -> {
            StaffMember candidate = staffMarket.generate(role, staffRng(id, season, role));
            if (HiringPolicy.canAfford(account.availableFunds(), candidate)
                    && account.spend(TransactionType.STAFF_HIRING, candidate.hiringCost(), date, "Hire: " + role)) {
                team.hire(candidate, season);
            }
        });
    }

    /** The isolated per-golfer/season/role RNG for staff-candidate generation (shared by AI and player paths). */
    private Rng staffRng(String id, int season, StaffRole role) {
        return new SplitMix64Rng(Seeds.deriveSeed(Seeds.deriveSeed(Seeds.deriveSeed(
                Seeds.deriveSeed(masterSeed, StaffConstants.STAFF_SALT), season), id.hashCode()), role.ordinal()));
    }

    /**
     * Surfaces this season's staff offers: a rotating, variety-weighted subset of the persistent hire pool,
     * limited to roles the player has not already filled (a role holds one member at a time). Drawn from the
     * pool so a passed-over candidate can reappear next season, and a hired one is gone for good.
     */
    private void offerPlayerStaff(String id, int season, SupportTeam team) {
        playerPendingStaff.clear();
        Set<StaffRole> unfilled = EnumSet.allOf(StaffRole.class);
        for (StaffMember m : team.members()) {
            unfilled.remove(m.role());
        }
        Rng rng = new SplitMix64Rng(Seeds.deriveSeed(
                Seeds.deriveSeed(masterSeed, StaffConstants.STAFF_SALT), season));
        playerPendingStaff.addAll(staffPool.offer(unfilled, StaffConstants.OFFERS_PER_SEASON, rng));
    }

    /**
     * Runs one golfer's end-of-season equipment acquisition (REQ-210): a deterministic policy proposes an
     * upgrade for the weakest category; if affordable, it is purchased through the Economy, added to the
     * inventory, and selected into the loadout. Deterministic from an isolated per-golfer/season seed.
     */
    private void runEquipmentSeason(String id, int season, LocalDate date, RankingSnapshot rankingSnapshot) {
        // The player decides purchases (upgrades held as pending offers) and brand deals; the AI auto-buys.
        if (isPlayer(id)) {
            runPlayerEquipmentSeason(id, season, date, rankingSnapshot);
            return;
        }
        EquipmentInventory inventory = equipment.get(id);
        FinancialAccount account = accounts.get(id);
        Rng rng = new SplitMix64Rng(Seeds.deriveSeed(
                Seeds.deriveSeed(Seeds.deriveSeed(masterSeed, EquipmentConstants.EQUIPMENT_SALT), season),
                id.hashCode()));
        AcquisitionPolicy.chooseUpgrade(inventory, rng).ifPresent(item -> {
            if (AcquisitionPolicy.canAfford(account.availableFunds(), item)
                    && account.spend(TransactionType.EQUIPMENT_PURCHASE, item.cost(), date, "Equipment: " + item.category())) {
                inventory.add(item, season, EquipmentAcquisition.Method.PURCHASE);
                loadouts.put(id, loadouts.get(id).with(item));
            }
        });
    }

    /**
     * The player's end-of-season equipment cycle (spec: equipment-influence). Under an active brand deal the
     * brand pays the retainer and the player is locked in (no à-la-carte upgrades, no new deals) until the
     * term ends; as a free agent the player is offered both à-la-carte upgrades and fresh brand deals for the
     * upcoming season.
     */
    private void runPlayerEquipmentSeason(String id, int season, LocalDate date, RankingSnapshot rankingSnapshot) {
        EquipmentDeal active = playerActiveEquipmentDeal;
        if (active != null && active.isActiveIn(season)) {
            accounts.get(id).commercial().settleEquipment(accounts.get(id),accounts.get(id).commercial().equipmentId()+"/retainer/"+season,
                    TransactionType.SPONSORSHIP_INCOME,active.perSeasonRetainer(),date,"Equipment deal: "+active.brand().displayName());
            if (season < active.lastActiveSeason()) {
                // Still locked in next season: no offers of any kind.
                playerPendingEquipment.clear();
                playerPendingEquipmentDeals.clear();
                return;
            }
            accounts.get(id).commercial().endEquipment("EXPIRED");
            playerActiveEquipmentDeal = null; // the deal ends this season → a free agent for the next
        }

        // Free agent: à-la-carte upgrades AND brand-deal offers for the upcoming season.
        offerPlayerEquipment(id, season);
        Rng rng = new SplitMix64Rng(Seeds.deriveSeed(Seeds.deriveSeed(
                Seeds.deriveSeed(masterSeed, EquipmentConstants.DEAL_SALT), season), id.hashCode()));
        playerPendingEquipmentDeals.clear();
        playerPendingEquipmentDeals.addAll(
                EquipmentDealMarket.generateOffers(competitiveReputation(id, rankingSnapshot), season + 1, rng));
    }

    /**
     * Generates the player's equipment offers: two candidates per category from two DISTINCT brands, so each
     * category presents a real trade-off (a power option vs a forgiveness option, etc.) rather than a single
     * take-it-or-leave-it upgrade. Held as pending offers for the player to buy.
     */
    private void offerPlayerEquipment(String id, int season) {
        playerPendingEquipment.clear();
        EquipmentBrand[] brands = EquipmentBrand.UPGRADE_BRANDS;
        for (EquipmentCategory category : EquipmentCategory.values()) {
            Rng rng = new SplitMix64Rng(Seeds.deriveSeed(Seeds.deriveSeed(Seeds.deriveSeed(
                    Seeds.deriveSeed(masterSeed, EquipmentConstants.EQUIPMENT_SALT), season), id.hashCode()),
                    category.ordinal()));
            int first = (int) Math.floorMod(rng.nextLong(), brands.length);
            int second = (first + 1 + (int) Math.floorMod(rng.nextLong(), brands.length - 1)) % brands.length;
            playerPendingEquipment.add(EquipmentCatalogue.generateUpgrade(category, brands[first], rng));
            playerPendingEquipment.add(EquipmentCatalogue.generateUpgrade(category, brands[second], rng));
        }
    }

    /** Builds a golfer's season performance from this season's results and the current ranking. */
    private PerformanceSnapshot buildPerformanceSnapshot(String id, RankingSnapshot rankingSnapshot) {
        int events = 0;
        int wins = 0;
        int madeCuts = 0;
        int best = Integer.MAX_VALUE;
        for (TournamentResult result : seasonResults) {
            for (TournamentResult.Finish finish : result.finishingOrder()) {
                if (finish.golfer().player().id().equals(id) && !finish.withdrawn()) {
                    events++;
                    if (finish.madeCut()) {
                        madeCuts++;
                    }
                    if (finish.position() == 1) {
                        wins++;
                    }
                    best = Math.min(best, finish.position());
                    break;
                }
            }
        }
        int rankingPosition = rankingSnapshot.positionOf(id).orElse(Integer.MAX_VALUE);
        int careerWins = careers.get(id).statistics().wins();
        return new PerformanceSnapshot(events, wins, madeCuts, best, rankingPosition, careerWins);
    }

    /**
     * The retained equipment valuation input from the original ranking/wins coefficients.
     * General commercial standing is independent; former shared momentum is deliberately neutral.
     */
    private double competitiveReputation(String id, RankingSnapshot rankingSnapshot) {
        int size = Math.max(1, rankingSnapshot.size());
        double positionReputation = rankingSnapshot.positionOf(id)
                .map(p -> 1.0 - (p - 1.0) / size)
                .orElse(0.0);
        int wins = careers.get(id).statistics().wins();
        double winReputation = Math.min(1.0, wins * EconomyConstants.WIN_REPUTATION_WEIGHT);
        double base = clamp01(EconomyConstants.POSITION_REPUTATION_WEIGHT * positionReputation
                + EconomyConstants.WINS_REPUTATION_WEIGHT * winReputation);
        return base; // TD-B05: neutral former shared momentum; equipment coefficients/draws are unchanged.
    }

    private static double clamp01(double v) {
        return v < 0 ? 0 : Math.min(v, 1.0);
    }

    private List<ScheduledTournament> generateSchedule(int season) {
        // At the standard scale, use the designed tier-specific cadence (majors at chapter weeks, signature
        // spotlights, rest weeks, a per-tour championship finale); otherwise a simple proportional schedule
        // (spec: world-schedule). Both are deterministic — courses/ids are assigned here from the seed order.
        var generated = SeasonCadence.appliesTo(config) ? generateStructuredSchedule(season) : generateProportionalSchedule();
        return generated.stream().map(this::decorateTournament).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    /** The designed 30-week cadence (spec: world-schedule structured cadence). */
    private List<ScheduledTournament> generateStructuredSchedule(int season) {
        List<ScheduledTournament> generated = new ArrayList<>();
        Set<String> developmentHosts = new LinkedHashSet<>();
        List<SeasonCadence.Placement> placements = proCatalogueVersion == null
                ? SeasonCadence.forSeason(config.weeksPerSeason())
                : SeasonCadence.approvedAnnualSeason(developmentCatalogueVersion == null
                        ? DevelopmentTourCatalogue.VERSION : developmentCatalogueVersion);
        for (SeasonCadence.Placement p : placements) {
            DevelopmentTourCatalogue.Event catalogueEvent = developmentCatalogueVersion != null
                    && p.tier() == TourTier.DEVELOPMENT
                    ? DevelopmentTourCatalogue.forWeek(p.week(), developmentCatalogueVersion) : null;
            ProTourCatalogue.Event proEvent = proCatalogueVersion != null && p.tier() == TourTier.PRO
                    ? ProTourCatalogue.forWeek(p.week()) : null;
            if (catalogueEvent != null && catalogueEvent.prestige() != p.prestige()) {
                throw new IllegalStateException("Development catalogue prestige differs at week " + p.week());
            }
            if (proEvent != null && proEvent.prestige() != p.prestige()) {
                throw new IllegalStateException("Pro catalogue prestige differs at week " + p.week());
            }
            // Legacy marquee events keep a permanent shared-pool venue; legacy regular/signature
            // events keep rotating by the occurrence id. Catalogue Development hosts use their own registry.
            int courseIndex = catalogueEvent != null ? catalogueHostIndex(catalogueEvent, season)
                    : proEvent != null ? proCatalogueHostIndex(proEvent, season)
                    : switch (p.prestige()) {
                        case MAJOR -> marqueeCourseIndex(EventPrestige.MAJOR, p.week());
                        case TOUR_CHAMPIONSHIP -> marqueeCourseIndex(EventPrestige.TOUR_CHAMPIONSHIP, p.tier().ordinal());
                        default -> (int) (nextTournamentId % coursePool.size());
                    };
            if (catalogueEvent != null && !developmentHosts.add(DevelopmentTourCatalogue
                    .venue(courseIndex - coursePool.size()).id())) {
                throw new IllegalStateException("Duplicate Development Tour host in season " + season);
            }
            String venueId = proEvent == null ? null : ProTourCatalogue.venue(
                    courseIndex - coursePool.size() - DevelopmentTourCatalogue.venues().size()).id();
            generated.add(new ScheduledTournament(p.week(), p.tier(), courseIndex, p.prestige(), nextTournamentId++,
                    defaultPinPlacementVersion, PuttingPolicy.LEGACY,
                    catalogueEvent != null ? catalogueEvent.id() : proEvent != null ? proEvent.id() : null,
                    venueId));
        }
        if (developmentCatalogueVersion != null && developmentHosts.size() != DevelopmentTourCatalogue.events().size()) {
            throw new IllegalStateException("Development Tour schedule does not cover the full catalogue");
        }
        return generated;
    }

    /** A seeded offset followed by a three-season cycle visits every eligible host and permits later returns. */
    private int catalogueHostIndex(DevelopmentTourCatalogue.Event event, int season) {
        return coursePool.size() + DevelopmentTourCatalogue.selectedVenueIndex(event, masterSeed, season);
    }

    private int proCatalogueHostIndex(ProTourCatalogue.Event event, int season) {
        return coursePool.size() + DevelopmentTourCatalogue.venues().size()
                + ProTourCatalogue.selectedVenueIndex(event, masterSeed, season);
    }

    /**
     * The permanent venue (course-pool index) for a marquee event, derived from the world seed and a stable
     * marquee identity so the same named marquee returns to the same course every season (spec: world-schedule
     * permanent venues). {@code prestige} namespaces majors from championships; {@code key} is the marquee's
     * stable identity within that prestige (a major's fixed week, a championship's tour-tier ordinal). Pure and
     * reproducible from {@code masterSeed}, independent of the running tournament id.
     */
    private int marqueeCourseIndex(EventPrestige prestige, int key) {
        long derived = Seeds.deriveSeed(masterSeed ^ MARQUEE_VENUE_SALT,
                ((long) prestige.ordinal() << 32) ^ (key & 0xffffffffL));
        return (int) Math.floorMod(derived, coursePool.size());
    }

    /** The proportional fallback for non-standard (e.g. small test) seasons (spec: world-schedule degradation). */
    private List<ScheduledTournament> generateProportionalSchedule() {
        List<ScheduledTournament> generated = new ArrayList<>();
        int events = config.eventsPerTierPerSeason();
        int signature = config.signatureEventsPerTier();
        for (TourTier tier : TourTier.values()) {
            for (int e = 0; e < events; e++) {
                int week = 1 + (int) ((long) e * config.weeksPerSeason() / events);
                int courseIndex = (int) (nextTournamentId % coursePool.size());
                // The first events of each tour's season are its elevated signature events (spec: event-prestige).
                EventPrestige prestige = e < signature ? EventPrestige.SIGNATURE : EventPrestige.REGULAR;
                generated.add(new ScheduledTournament(week, tier, courseIndex, prestige, nextTournamentId++,
                        defaultPinPlacementVersion));
            }
        }
        // Cross-tour majors: the season's marquee events, spread across the calendar, contested by the
        // strongest field across all tiers (spec: event-prestige).
        int majors = config.majorsPerSeason();
        for (int m = 0; m < majors; m++) {
            int week = 1 + (int) ((long) m * config.weeksPerSeason() / Math.max(1, majors));
            // Each major keeps a permanent venue across seasons, keyed by its stable ordinal (spec:
            // world-schedule permanent venues); the running id still advances so regular indices are unchanged.
            int courseIndex = marqueeCourseIndex(EventPrestige.MAJOR, m);
            generated.add(new ScheduledTournament(week, TourTier.PRO, courseIndex, EventPrestige.MAJOR,
                    nextTournamentId++, defaultPinPlacementVersion));
        }
        return generated;
    }

    /** A major draws the strongest active golfers across all tiers, deterministically (spec: event-prestige). */
    private List<ProfessionalGolfer> majorField(ScheduledTournament event) {
        RankingSnapshot snapshot = ranking.rankingAsOf(
                calendar.rankingDateFor(calendar.currentSeason(), event.week()));
        return activeGolfers.stream()
                .filter(this::canEnterField)
                .filter(id -> !committedThisWeek.contains(id)) // one event per week (spec: event-prestige)
                .filter(id -> !(isPlayer(id) && playerSitsOut(event))) // player skipped/rested (player-control)
                .sorted(Comparator
                        .comparingInt((String id) -> snapshot.positionOf(id).orElse(Integer.MAX_VALUE))
                        .thenComparing(Comparator.comparingDouble((String id) -> meanAttribute(golfers.get(id))).reversed())
                        .thenComparing(id -> id))
                .limit(config.fieldSize())
                .map(golfers::get)
                .toList();
    }

    /**
     * The realistic display name for a scheduled event (spec: world-schedule) — deterministic, so an event
     * reads the same on the upcoming schedule and in its completed result. Majors carry fixed fictional names
     * ordered by their place in the season; catalogue events use permanent names; legacy events use the venue.
     */
    public String nameFor(ScheduledTournament event) {
        if (event.catalogueId() != null) return event.tier() == TourTier.PRO
                ? ProTourCatalogue.forId(event.catalogueId()).name()
                : DevelopmentTourCatalogue.forId(event.catalogueId()).name();
        Course course = coursePool.get(event.courseIndex());
        return EventNaming.name(event.prestige(), event.tier(), course, majorOrdinal(event), proEventOrdinal(event));
    }

    /**
     * The display location for a scheduled event (spec: world-schedule): a major's or Pro event's fixed place,
     * a catalogue event's permanent geography, or a legacy Development host region.
     */
    public String locationFor(ScheduledTournament event) {
        if (event.catalogueId() != null) return event.tier() == TourTier.PRO
                ? ProTourCatalogue.forId(event.catalogueId()).location()
                : DevelopmentTourCatalogue.forId(event.catalogueId()).location();
        Course course = coursePool.get(event.courseIndex());
        return EventNaming.location(event.prestige(), event.tier(), course, majorOrdinal(event),
                proEventOrdinal(event));
    }

    /** The scene backdrop token for an event (spec: play-event imagery) — authored for curated Pro events, from the host course's environment for the Development tour. */
    public String courseTypeFor(ScheduledTournament event) {
        if (event.catalogueId() != null) {
            var classification = event.tier() == TourTier.PRO
                    ? ProTourCatalogue.forId(event.catalogueId()).classification()
                    : DevelopmentTourCatalogue.forId(event.catalogueId()).classification();
            if (event.tier() == TourTier.PRO) hostIdentityFor(event); // validate pinned venue provenance
            return classification.name();
        }
        Course course = coursePool.get(event.courseIndex());
        return EventNaming.courseType(event.prestige(), event.tier(), course, majorOrdinal(event),
                proEventOrdinal(event), coursePoolPolicy);
    }

    /**
     * An event's 0-based position among the Pro tour's non-major, non-championship events (-1 when it is not
     * one), stable by week then id — the index into the fixed {@link EventNaming#PRO_EVENTS} calendar, so the
     * top tour's stops read the same name/place every season.
     */
    private int proEventOrdinal(ScheduledTournament event) {
        if (event.tier() != TourTier.PRO || event.prestige().isMajor()
                || event.prestige() == EventPrestige.TOUR_CHAMPIONSHIP) {
            return -1;
        }
        List<ScheduledTournament> proEvents = schedule.stream()
                .filter(e -> e.tier() == TourTier.PRO && !e.prestige().isMajor()
                        && e.prestige() != EventPrestige.TOUR_CHAMPIONSHIP)
                .sorted(Comparator.comparingInt(ScheduledTournament::week)
                        .thenComparingLong(ScheduledTournament::tournamentId))
                .toList();
        return proEvents.indexOf(event);
    }

    /** An event's 0-based position among the season's majors (-1 when it is not a major), stable by week then id. */
    private int majorOrdinal(ScheduledTournament event) {
        if (event.prestige() != EventPrestige.MAJOR) {
            return -1;
        }
        List<ScheduledTournament> majors = schedule.stream()
                .filter(e -> e.prestige() == EventPrestige.MAJOR)
                .sorted(Comparator.comparingInt(ScheduledTournament::week)
                        .thenComparingLong(ScheduledTournament::tournamentId))
                .toList();
        return majors.indexOf(event);
    }

    // --- Accessors (read-only) ---

    /** The sizing configuration this world was created with (a restore input for persistence). */
    public WorldConfig config() {
        return config;
    }

    public int currentSeason() {
        return calendar.currentSeason();
    }

    public int currentWeek() {
        return calendar.currentWeek();
    }

    public LocalDate currentDate() { return calendar.currentDate(); }

    public int activePopulationSize() {
        return activeGolfers.size();
    }

    /** The ids of currently active (non-retired) golfers, in a stable order. */
    public List<String> activeGolferIds() {
        return List.copyOf(activeGolfers);
    }

    public List<ScheduledTournament> currentSchedule() {
        return List.copyOf(schedule);
    }

    public List<SeasonArchive> archives() {
        return List.copyOf(archives);
    }

    /** The completed result of a tournament by id, from the current season or any archived season; empty if unplayed. */
    public Optional<TournamentResult> resultOf(long tournamentId) {
        for (TournamentResult r : seasonResults) {
            if (r.tournamentId() == tournamentId) {
                return Optional.of(r);
            }
        }
        for (SeasonArchive archive : archives) {
            for (TournamentResult r : archive.results()) {
                if (r.tournamentId() == tournamentId) {
                    return Optional.of(r);
                }
            }
        }
        return Optional.empty();
    }

    public List<RankingSnapshot> rankingSnapshots() {
        return List.copyOf(rankingSnapshots);
    }

    /** The Hall-of-Fame inductions in order (spec: career-legacy). */
    public List<HallOfFameInduction> hallOfFameInductions() {
        return List.copyOf(hallOfFameInductions);
    }

    /** The ids of all golfers inducted into the Hall of Fame. */
    public Set<String> hallOfFameMembers() {
        return Set.copyOf(hallOfFameMembers);
    }

    /** Whether the golfer has been inducted into the Hall of Fame. */
    public boolean isInHallOfFame(String golferId) {
        return hallOfFameMembers.contains(golferId);
    }

    /** Significant environmental history: events played under severe/record conditions (REQ-235). */
    public List<EnvironmentalRecord> environmentalHistory() {
        return List.copyOf(environmentalHistory);
    }

    /** A golfer's financial identity (funds, earnings, expenses, ledger, sponsorships) (REQ-177). */
    public FinancialAccount financialAccountOf(String golferId) {
        return accounts.get(golferId);
    }

    /** A golfer's current Physical State (fitness, fatigue, injury, availability) (REQ-215). */
    public PhysicalState physicalStateOf(String golferId) {
        return physicalStates.get(golferId);
    }

    /** Test seam (package-private): force a golfer's Physical State, e.g. to stage a recovering injury. */
    void injectPhysicalStateForTest(String golferId, PhysicalState state) {
        physicalStates.put(golferId, state);
    }

    /** Significant health events (major injuries and comebacks) across the world (REQ-223). */
    public List<HealthEvent> healthHistory() {
        return List.copyOf(healthHistory);
    }

    /** A golfer's Support Team (current staff plus relationship history) (REQ-191). */
    public SupportTeam supportTeamOf(String golferId) {
        return supportTeams.get(golferId);
    }

    /** A golfer's Equipment Inventory (owned items + ownership history) (REQ-203). */
    public EquipmentInventory equipmentInventoryOf(String golferId) {
        return equipment.get(golferId);
    }

    /** A golfer's current Tournament Loadout (REQ-205). */
    public TournamentLoadout tournamentLoadoutOf(String golferId) {
        return loadouts.get(golferId);
    }

    /** The World Narrative: the full media news feed in publication order (REQ-245). */
    public List<NewsEvent> newsFeed() {
        return media.feed();
    }

    /** Historically significant news, which remains discoverable (REQ-246). */
    public List<NewsEvent> significantNews() {
        return media.significantNews();
    }

    /** All news about a particular golfer. */
    public List<NewsEvent> newsForGolfer(String golferId) {
        return media.newsForGolfer(golferId);
    }

    /** A golfer's complete career statistics from the archive, permanent after retirement (REQ-253). */
    public StatLine careerStatisticsOf(String golferId) {
        return statistics.careerStatistics(golferId);
    }

    /** A golfer's preserved statistics for a specific season (REQ-252). */
    public StatLine seasonStatisticsOf(String golferId, int season) {
        return statistics.seasonStatistics(golferId, season);
    }

    /** The champions of a given season from the historical archive (REQ-256/258). */
    public List<Championship> championsOfSeason(int season) {
        return statistics.championsOfSeason(season);
    }

    /** The current holders of every world record (REQ-254). */
    public Map<RecordType, RecordHolder> records() {
        return statistics.records();
    }

    /** The full progression of a record, each successive holder preserved (REQ-255). */
    public List<RecordHolder> recordProgression(RecordType type) {
        return statistics.recordProgression(type);
    }

    /** A read-only comparison of two golfers' careers (REQ-259). */
    public CareerComparison compareCareers(String golferA, String golferB) {
        return statistics.compareCareers(golferA, golferB);
    }

    // --- Player control (spec: player-control) ---

    /** Designates a golfer as human-controlled; the world otherwise runs autonomously. */
    public void assignPlayer(String golferId) {
        if (playerControl != null) {
            throw new IllegalStateException("A player has already been assigned to this world");
        }
        if (!golfers.containsKey(golferId)) {
            throw new IllegalArgumentException("No such golfer: " + golferId);
        }
        this.playerControl = new PlayerControl(golferId);
        accounts.get(golferId).commercial().notifications(true);
        this.playerPendingOffers.clear();
        this.playerPendingStaff.clear();
        this.playerPendingEquipment.clear();
        this.playerPendingEquipmentDeals.clear();
        this.playerActiveEquipmentDeal = null;
        this.achievedGoals.clear();
        this.unlockedAchievements.clear();
        this.majorsWonThisSeason.clear();
    }

    /**
     * Creates a custom golfer for the player (spec: golfer-creation): a chosen identity and playing-style
     * archetype build. The created golfer is human-controlled, enters at the entry (Development) tier to
     * climb from the bottom, and becomes the world's single designated player. Returns its id.
     */
    public String createPlayer(String firstName, String lastName, Nationality nationality, int startAge,
                               Archetype archetype) {
        return createPlayer(firstName, lastName, nationality, startAge, archetype,
                com.progolf.sim.core.Handedness.RIGHT, StartingBackground.ELITE_AMATEUR);
    }
    public String createPlayer(String firstName, String lastName, Nationality nationality, int startAge,
                               Archetype archetype, com.progolf.sim.core.Handedness handedness) {
        return createPlayer(firstName, lastName, nationality, startAge, archetype,
                handedness, StartingBackground.ELITE_AMATEUR);
    }

    public String createPlayer(String firstName, String lastName, Nationality nationality, int startAge,
                               Archetype archetype, com.progolf.sim.core.Handedness handedness,
                               StartingBackground background) {
        if (playerControl != null) {
            throw new IllegalStateException("A player has already been assigned to this world");
        }
        String id = "player-" + Long.toUnsignedString(masterSeed, 16);
        ProfessionalGolfer golfer = GolferFactory.createHuman(id, firstName, lastName, nationality, startAge,
                archetype, WorldConstants.BASE_YEAR, handedness, background);
        admit(golfer, TourTier.DEVELOPMENT);
        assignPlayer(id);
        issueCommercial(id,false);
        return id;
    }

    /** The designated player-controlled golfer, if any. */
    public java.util.Optional<String> playerGolferId() {
        return playerControl == null ? java.util.Optional.empty() : java.util.Optional.of(playerControl.golferId());
    }

    /** Sets the player's development focus (attribute priority) for their golfer. */
    public void setDevelopmentFocus(List<Attribute> focus) {
        requirePlayer().setDevelopmentFocus(focus);
    }

    /** The player's current development focus (empty when unset or no player is assigned). */
    public List<Attribute> playerDevelopmentFocus() {
        return playerControl == null ? List.of() : playerControl.developmentFocus();
    }

    /** The player's banked Development Points (0 when no player is assigned). */
    public int playerDevelopmentPoints() {
        return playerControl == null ? 0 : playerControl.developmentPoints();
    }

    /** Current-season purchase availability for the player, shared by spending, reads, and Inbox. */
    public List<ManualDevelopment.PurchaseOption> playerDevelopmentOptions() {
        if (playerControl == null) {
            return List.of();
        }
        var player = golfers.get(playerControl.golferId()).player();
        return ManualDevelopment.options(player.attributes(), player.potential(), playerControl.developmentPoints(),
                player.attributeChanges(), calendar.currentSeason());
    }

    /**
     * Spends banked Development Points to raise the player's attributes (spec: player-development): each raise
     * is potential- and season-bounded, then priced on the cost curve. An invalid request is rejected before
     * anything changes. The gains record as DEVELOPMENT changes for the report and future allowance checks.
     */
    public void spendDevelopmentPoints(Map<Attribute, Integer> raises) {
        requirePlayer();
        ProfessionalGolfer golfer = golfers.get(playerControl.golferId());
        Attributes current = golfer.player().attributes();
        Attributes potential = golfer.player().potential();
        int cost = ManualDevelopment.costOfPurchase(raises, playerDevelopmentOptions(),
                playerControl.developmentPoints());
        playerControl.spendDevelopmentPoints(cost); // validates affordability first (throws if too few)
        Attributes developed = ProgressionEngine.applyRaises(current, potential, raises);
        golfer.player().evolveAttributes(developed, AttributeChange.Reason.DEVELOPMENT, calendar.currentSeason());
    }

    /**
     * The player's golfer's development gains from its most recently developed season (spec:
     * player-development): the DEVELOPMENT attribute changes of the latest season any occurred, for the
     * end-of-season report. Empty when no player is assigned or nothing has developed yet.
     */
    public List<AttributeChange> playerDevelopmentReport() {
        if (playerControl == null) {
            return List.of();
        }
        List<AttributeChange> changes = careers.get(playerControl.golferId()).player().attributeChanges();
        int latest = changes.stream()
                .filter(c -> c.reason() == AttributeChange.Reason.DEVELOPMENT)
                .mapToInt(AttributeChange::season)
                .max().orElse(Integer.MIN_VALUE);
        return changes.stream()
                .filter(c -> c.reason() == AttributeChange.Reason.DEVELOPMENT && c.season() == latest)
                .toList();
    }

    /** Sets whether the player's golfer is resting (a blanket sit-out of all events to recover). */
    public void setResting(boolean resting) {
        requirePlayer().setResting(resting);
    }

    /** The player's standing blanket sit-out decision, distinct from physical availability. */
    public boolean isPlayerResting() {
        return requirePlayer().isResting();
    }

    /**
     * Sets whether the player's golfer competes through a recovering injury instead of sitting it out
     * (spec: injury-recovery play-through). Off by default — grinding costs real shot impairment, and every
     * AI golfer rests a recovering injury, so this is a risk the player opts into, never one taken for them.
     */
    public void setPlayingThroughInjury(boolean playThrough) {
        requirePlayer().setPlayingThroughInjury(playThrough);
    }

    /** Whether the player's golfer is set to compete through a recovering injury. */
    public boolean isPlayingThroughInjury() {
        return requirePlayer().isPlayingThroughInjury();
    }

    /**
     * Sets the player's risk approach for their rounds (spec: player-control): a steady balanced game, a
     * conservative one that protects position, or an aggressive one that hunts pins — higher variance, more
     * birdies and more blow-ups, the play that wins tournaments. Null clears the choice back to the
     * disposition the golfer's build implies.
     */
    public void setPlayerRiskApproach(com.progolf.sim.core.RiskApproach approach) {
        requirePlayer().setRiskApproach(approach);
    }

    /** The player's chosen risk approach, if they have set one. */
    public java.util.Optional<com.progolf.sim.core.RiskApproach> playerRiskApproach() {
        return requirePlayer().riskApproach();
    }

    /** Skips a specific upcoming event by tournament id (the player is entered in eligible events by default). */
    public void skipEvent(long tournamentId) {
        requirePlayer().skipEvent(tournamentId);
    }

    /** Re-enters a previously skipped event, restoring default entry. */
    public void enterEvent(long tournamentId) {
        requirePlayer().enterEvent(tournamentId);
    }

    // --- Career goals (spec: career-goals) ---

    /** Sets the player's self-chosen career goals (their own framing; never gates play). */
    public void setCareerGoals(List<CareerGoal> goals) {
        requirePlayer().setCareerGoals(goals);
    }

    /** The player's career goals with live progress toward each (current value, target, achieved). */
    public List<CareerGoalProgress> careerGoals() {
        String id = requirePlayer().golferId();
        List<CareerGoalProgress> out = new ArrayList<>();
        for (CareerGoal goal : playerControl.careerGoals()) {
            out.add(evaluateGoal(id, goal));
        }
        return out;
    }

    /** Evaluates one goal against the golfer's live career state (purely observational). */
    private CareerGoalProgress evaluateGoal(String playerId, CareerGoal goal) {
        CareerStatistics stats = careers.get(playerId).statistics();
        long current;
        long target = goal.target();
        switch (goal.type()) {
            case REACH_TOP_TOUR -> {
                current = tours.membershipOf(playerId).map(t -> t == TourTier.PRO ? 1L : 0L).orElse(0L);
                target = 1;
            }
            case WIN_A_MAJOR -> current = stats.majorsWon();
            case WORLD_NUMBER_ONE -> {
                current = ranking.rankingAsOf(calendar.rankingDate()).positionOf(playerId)
                        .map(p -> p == 1 ? 1L : 0L).orElse(0L);
                target = 1;
            }
            case CAREER_WINS -> current = stats.wins();
            case CAREER_EARNINGS -> current = (long) stats.totalEarnings();
            case HALL_OF_FAME -> {
                // Achieved only on actual induction (the marquee lifetime achievement), not mere eligibility.
                current = hallOfFameMembers.contains(playerId) ? 1L : 0L;
                target = 1;
            }
            default -> throw new IllegalStateException("unhandled goal type " + goal.type());
        }
        return new CareerGoalProgress(goal, current, target, current >= target);
    }

    /** Announces any of the player's goals that have newly become achieved (once each) into the narrative. */
    private void checkCareerGoals() {
        if (playerControl == null || playerControl.careerGoals().isEmpty()) {
            return;
        }
        String id = playerControl.golferId();
        int season = calendar.currentSeason();
        for (CareerGoal goal : playerControl.careerGoals()) {
            if (achievedGoals.contains(goal)) {
                continue;
            }
            if (evaluateGoal(id, goal).achieved()) {
                achievedGoals.add(goal);
                media.publish(NewsFactory.goalAchieved(season, id, nameOf(id), describeGoal(goal)));
            }
        }
    }

    /** A human phrase for a goal, for the achievement headline. */
    private static String describeGoal(CareerGoal goal) {
        return switch (goal.type()) {
            case REACH_TOP_TOUR -> "reached the Elite tour";
            case WIN_A_MAJOR -> goal.target() > 1 ? "won " + goal.target() + " majors" : "won a major";
            case WORLD_NUMBER_ONE -> "became world number one";
            case CAREER_WINS -> "won " + goal.target() + " tournaments";
            case CAREER_EARNINGS -> "surpassed " + goal.target() + " in career earnings";
            case HALL_OF_FAME -> "reached Hall-of-Fame standard";
        };
    }

    // --- Achievements (spec: career-achievements) ---

    /**
     * The player's achievements: every one in the catalogue with, for those unlocked, the season it was
     * earned (a {@code null} season means still locked). Iteration is in catalogue order, so callers can
     * group by category for display. Empty for an autonomous world with no designated player.
     */
    public Map<Achievement, Integer> playerAchievements() {
        Map<Achievement, Integer> out = new EnumMap<>(Achievement.class);
        if (playerControl == null) {
            return out;
        }
        for (Achievement a : Achievement.values()) {
            out.put(a, unlockedAchievements.get(a)); // null when locked
        }
        return out;
    }

    /**
     * The player's rich per-event records ledger (spec: career-records): every event the player has competed
     * in, in chronological order, with its venue, finishing score, round card, and metrics. Empty for an
     * autonomous world with no designated player. Read-only; grouping/summarising is left to callers.
     */
    public List<CareerEventRecord> playerCareerRecords() {
        return playerCareerRecords.all();
    }

    /**
     * Unlocks (once) every metric-based achievement whose condition the player's live career now meets:
     * the career milestones, peak development, and a first sponsorship. The play-based feats are detected
     * separately as an event completes ({@link #detectPlayerEventAchievements}).
     */
    private void checkAchievements() {
        if (playerControl == null) {
            return;
        }
        String id = playerControl.golferId();
        int season = calendar.currentSeason();
        CareerStatistics stats = careers.get(id).statistics();
        if (tours.membershipOf(id).map(t -> t == TourTier.PRO).orElse(false)) {
            unlockAchievement(Achievement.PRO_CARD, season);
        }
        if (stats.wins() >= 1) {
            unlockAchievement(Achievement.FIRST_SILVERWARE, season);
        }
        if (stats.majorsWon() >= 1) {
            unlockAchievement(Achievement.MAJOR_MOMENT, season);
        }
        if (ranking.rankingAsOf(calendar.rankingDate()).positionOf(id).map(p -> p == 1).orElse(false)) {
            unlockAchievement(Achievement.TOP_OF_THE_WORLD, season);
        }
        if (hallOfFameMembers.contains(id)) {
            unlockAchievement(Achievement.HALL_OF_FAMER, season);
        }
        if (allAttributesMaxed(id)) {
            unlockAchievement(Achievement.PEAK_CONDITION, season);
        }
        if (!accounts.get(id).sponsorshipHistory().isEmpty()) {
            unlockAchievement(Achievement.FRESH_KICKS_AND_STICKS, season);
        }
    }

    /**
     * Detects the play-based achievements from a completed player event (spec: career-achievements): the
     * on-course feats and round feats read off the shot record, the clutch drama read off the standings, and
     * the single-season Career Grand Slam tracked across the season's majors.
     */
    private void detectPlayerEventAchievements(PlayableEvent event, BuiltEvent built) {
        int season = built.season();
        Set<Achievement> earned = new LinkedHashSet<>();
        for (PlayerRoundRecord round : event.playerRounds()) {
            AchievementDetector.detectRoundFeats(round, earned);
            for (PlayedHole hole : round.holes()) {
                AchievementDetector.detectHoleFeats(hole, earned);
            }
        }
        String playerId = playerControl.golferId();
        boolean playerWon = event.result().winner().player().id().equals(playerId);
        AchievementDetector.detectEventFeats(event.playerRounds(), playerWon, earned);
        if (event.wonViaPlayoff()) {
            earned.add(Achievement.ICE_IN_THE_VEINS);
        }
        // Career Grand Slam: accumulate the season's player major wins; unlock when all four are in.
        if (playerWon && built.event().prestige().isMajor()) {
            majorsWonThisSeason.add(majorOrdinal(built.event()));
            if (majorsWonThisSeason.size() >= EventNaming.MAJOR_NAMES.length) {
                earned.add(Achievement.CAREER_GRAND_SLAM);
            }
        }
        for (Achievement a : earned) {
            unlockAchievement(a, season);
        }
    }

    /** Whether all nine of the player's development attributes are at their maximum. */
    private boolean allAttributesMaxed(String id) {
        Attributes attrs = golfers.get(id).player().attributes();
        for (Attribute a : Attribute.values()) {
            if (attrs.get(a) < Attributes.MAX) {
                return false;
            }
        }
        return true;
    }

    /** Records an achievement as unlocked (once) in the given season and announces it into the narrative. */
    private void unlockAchievement(Achievement achievement, int season) {
        if (unlockedAchievements.containsKey(achievement)) {
            return;
        }
        unlockedAchievements.put(achievement, season);
        String id = playerControl.golferId();
        media.publish(NewsFactory.achievementUnlocked(season, id, nameOf(id), achievement.title()));
    }

    /**
     * The player's reviewable schedule (spec: player-control): every upcoming event they are eligible for —
     * their tour's events plus all majors (which are cross-tour) — with its prestige and whether the player
     * is currently entered (not resting and not skipped). The reward side of the fatigue/travel trade-off is
     * the prestige; the cost side is read from the player's physical state and the standard travel/entry costs.
     */
    public List<PlayerScheduleEntry> playerSchedule() {
        String playerId = requirePlayer().golferId();
        var tier = tours.membershipOf(playerId);
        List<PlayerScheduleEntry> out = new ArrayList<>();
        for (ScheduledTournament event : schedule) {
            boolean eligibleByTour = event.prestige().isMajor()
                    || tier.map(t -> t == event.tier()).orElse(false);
            if (eligibleByTour) {
                CourseIdentity hostIdentity = hostIdentityFor(event);
                out.add(new PlayerScheduleEntry(event.tournamentId(), event.week(), event.tier(),
                        event.prestige(), !playerSitsOut(event), nameFor(event), locationFor(event),
                        courseTypeFor(event), event.puttingPolicy(),
                        hostIdentity == null ? null : hostIdentity.name(), hostIdentity == null ? null : hostIdentity.region(),
                        calendar.dateFor(calendar.currentSeason(), event.week()).toString(),
                        event.catalogueId(), event.venueId(), event.commercialIdentity()));
            }
        }
        return out;
    }

    /** The player's golfer's sponsorship offers awaiting an accept/decline decision. */
    public List<SponsorshipOffer> pendingSponsorships() {
        return List.copyOf(playerPendingOffers);
    }

    /** Accepts a pending sponsorship offer by index, signing it within the concurrent-agreement limit. */
    public boolean acceptSponsorship(int index) {
        throw new IllegalStateException("Use stable commercial decision IDs; index acceptance is retired");
    }

    /** The player's currently-active (signed) sponsorship agreements this season. */
    public List<SponsorshipAgreement> activeSponsorships() {
        return accounts.get(requirePlayer().golferId()).activeAgreements(calendar.currentSeason());
    }

    /** The maximum number of sponsorships a golfer may hold at once (the concurrent-agreement cap). */
    public int maxConcurrentSponsorships() {
        return com.progolf.sim.economy.CommercialSector.values().length;
    }

    // --- Staff (spec: player-control) ---

    /** The player's golfer's staff candidates awaiting a hire decision. */
    public List<StaffMember> pendingStaffOffers() {
        return List.copyOf(playerPendingStaff);
    }

    /** Hires a pending staff candidate by index, if the player can afford it (charged to their account). */
    public void hireStaff(int index) {
        requirePlayer();
        if (index < 0 || index >= playerPendingStaff.size()) {
            throw new IndexOutOfBoundsException("No pending staff candidate at index " + index);
        }
        StaffMember candidate = playerPendingStaff.get(index);
        String id = playerControl.golferId();
        FinancialAccount account = accounts.get(id);
        if (HiringPolicy.canAfford(account.availableFunds(), candidate)
                && account.spend(TransactionType.STAFF_HIRING, candidate.hiringCost(),
                        calendar.currentDate(), "Hire: " + candidate.role())) {
            supportTeams.get(id).hire(candidate, calendar.currentSeason());
            playerPendingStaff.remove(index);
            staffPool.remove(candidate); // a hired member leaves the pool for good
        }
    }

    /** Releases a current member of the player's support team by role (a recorded, voluntary departure). */
    public void releaseStaff(StaffRole role) {
        requirePlayer();
        SupportTeam team = supportTeams.get(playerControl.golferId());
        if (team.has(role)) {
            team.release(role, calendar.currentSeason());
        }
    }

    // --- Equipment (spec: player-control) ---

    /** The player's golfer's equipment upgrade offers awaiting a purchase decision. */
    public List<EquipmentItem> pendingEquipmentOffers() {
        return List.copyOf(playerPendingEquipment);
    }

    /** Buys a pending equipment upgrade by index, if affordable; adds it and selects it into the loadout. */
    public void buyEquipment(int index) {
        requirePlayer();
        if (index < 0 || index >= playerPendingEquipment.size()) {
            throw new IndexOutOfBoundsException("No pending equipment upgrade at index " + index);
        }
        EquipmentItem item = playerPendingEquipment.get(index);
        String id = playerControl.golferId();
        FinancialAccount account = accounts.get(id);
        if (AcquisitionPolicy.canAfford(account.availableFunds(), item)
                && account.spend(TransactionType.EQUIPMENT_PURCHASE, item.cost(),
                        calendar.currentDate(), "Equipment: " + item.category())) {
            equipment.get(id).add(item, calendar.currentSeason(), EquipmentAcquisition.Method.PURCHASE);
            loadouts.put(id, loadouts.get(id).with(item));
            playerPendingEquipment.remove(index);
        }
    }

    /** Sets the player's tournament loadout for a category to one of their owned items. */
    public void selectLoadoutItem(EquipmentItem item) {
        requirePlayer();
        String id = playerControl.golferId();
        if (!equipment.get(id).owns(item)) {
            throw new IllegalArgumentException("The player does not own " + item.category() + " item " + item.name());
        }
        loadouts.put(id, loadouts.get(id).with(item));
    }

    // --- Equipment brand deals (spec: equipment-influence) ---

    /** The player's brand-deal offers awaiting an accept decision (empty while under an active deal). */
    public List<EquipmentDeal> pendingEquipmentDeals() {
        return List.copyOf(playerPendingEquipmentDeals);
    }

    /** The player's active equipment brand deal, or null when they are a free agent. */
    public EquipmentDeal activeEquipmentDeal() {
        return playerActiveEquipmentDeal;
    }

    /**
     * Signs a pending brand deal by index: pays the signing bonus now (the retainer accrues each active
     * season), kits the player's whole bag with the brand's gear and equips it, and locks the player in for
     * the term. Throws if the player is already under a deal (only one at a time).
     */
    public void acceptEquipmentDeal(int index) {
        requirePlayer();
        if (playerActiveEquipmentDeal != null) {
            throw new IllegalStateException("The player is already under an equipment deal");
        }
        if (index < 0 || index >= playerPendingEquipmentDeals.size()) {
            throw new IndexOutOfBoundsException("No pending equipment deal at index " + index);
        }
        EquipmentDeal deal = playerPendingEquipmentDeals.get(index);
        String id = playerControl.golferId();
        String equipmentId=equipmentOfferId(deal);
        accounts.get(id).commercial().equipment(equipmentId,equipmentSponsor(deal),deal.brand().displayName(),deal.startSeason(),deal.lastActiveSeason(),deal.perSeasonRetainer(),deal.signingBonus());
        accounts.get(id).commercial().settleEquipment(accounts.get(id),equipmentId+"/activation",TransactionType.SPONSORSHIP_SIGNING,
                deal.signingBonus(),calendar.currentDate(),"Equipment endorsement signing: "+equipmentSponsor(deal));

        EquipmentInventory inventory = equipment.get(id);
        Map<EquipmentCategory, EquipmentItem> loadout = new java.util.EnumMap<>(EquipmentCategory.class);
        for (EquipmentItem item : EquipmentCatalogue.dealBag(deal.brand(), deal.gearTier(), deal.startSeason())) {
            inventory.add(item, calendar.currentSeason(), EquipmentAcquisition.Method.SPONSORSHIP);
            loadout.put(item.category(), item);
        }
        loadouts.put(id, new TournamentLoadout(loadout));

        playerActiveEquipmentDeal = deal;
        playerPendingEquipmentDeals.clear();
        playerPendingEquipment.clear(); // à-la-carte offers are withdrawn while under contract
    }

    private PlayerControl requirePlayer() {
        if (playerControl == null) {
            throw new IllegalStateException("No player has been assigned to this world");
        }
        return playerControl;
    }

    /** Whether the given golfer is the world's designated player. */
    private boolean isPlayer(String golferId) {
        return playerControl != null && playerControl.golferId().equals(golferId);
    }

    // --- Playable event (spec: playable-event): the player plays their own tournament ---

    /**
     * Whether the designated player would be entered in an event: assigned, active, not resting, able to
     * compete, and a member of the event's tour. Whether they actually make the field (within its size) is
     * confirmed when the event is built.
     */
    private boolean isPlayerEntered(ScheduledTournament event) {
        return isPlayerEligible(event) && !playerSitsOut(event);
    }

    /** Whether the player has opted to compete through a recovering injury (spec: player-control). */
    private boolean playerGrindsThroughInjury() {
        return playerControl != null && playerControl.isPlayingThroughInjury();
    }

    /**
     * Whether a golfer may be entered into a field: available, or — only for the controlled player, and only
     * when they have chosen to grind — able to play through a recovering injury (spec: injury-recovery
     * play-through). Every AI golfer rests a recovering injury and heals, so this must be the player's own
     * choice and must default off: taken automatically it entered them impaired in every event an AI would
     * have sat out, a permanent handicap against the entire field that no amount of ability could pay for.
     */
    private boolean canEnterField(String id) {
        PhysicalState ps = physicalStates.get(id);
        return ps.canCompete() || (isPlayer(id) && playerGrindsThroughInjury() && ps.canPlayThroughInjury());
    }

    /** Whether the player is eligible for an event (the hard gates they cannot override). */
    private boolean isPlayerEligible(ScheduledTournament event) {
        if (playerControl == null) {
            return false;
        }
        String id = playerControl.golferId();
        if (!activeGolfers.contains(id) || !canEnterField(id)) {
            return false;
        }
        if (event.prestige().isMajor()) {
            return true; // majors are cross-tour; buildEvent's field/playerFieldIndex decides if they qualify
        }
        return tours.membershipOf(id).map(t -> t == event.tier()).orElse(false);
    }

    /** Whether the player has chosen to sit an event out — a blanket rest or a per-event skip (spec: player-control). */
    private boolean playerSitsOut(ScheduledTournament event) {
        return playerControl != null
                && (playerControl.isResting() || playerControl.isSkipped(event.tournamentId()));
    }

    /** Whether the world is paused awaiting the player to complete their interactive event. */
    public boolean hasPendingPlayerEvent() {
        return pendingEvent != null;
    }

    /**
     * Whether the pending event has been played to its end but not yet completed (spec: playable-event) — the
     * "finish event" window. In this state the primary next action is to complete the event, not to play it.
     */
    public boolean playerEventAwaitingCompletion() {
        return pendingEvent != null && pendingEvent.event().isComplete();
    }

    /** The player's pending interactive event handle (play or sim it, then {@link #completePlayerEvent}). */
    public PlayableEvent playerEvent() {
        if (pendingEvent == null) {
            throw new IllegalStateException("No player event is pending");
        }
        return pendingEvent.event();
    }

    /**
     * Presentation context for the player's pending interactive event (spec: playable-event) — its display
     * name and place (the same deterministic name/location the schedule shows) and its scene-backdrop token,
     * which the play screen uses to pick a scene backdrop. Empty when no event is pending.
     */
    public Optional<PendingEventScene> currentEventScene() {
        if (pendingEvent == null) {
            return Optional.empty();
        }
        ScheduledTournament event = pendingEvent.built().event();
        CourseIdentity hostIdentity = hostIdentityFor(event);
        return Optional.of(new PendingEventScene(nameFor(event), locationFor(event), courseTypeFor(event),
                hostIdentity == null ? null : hostIdentity.name(), hostIdentity == null ? null : hostIdentity.region(),
                calendar.dateFor(calendar.currentSeason(), event.week()).toString(),
                event.catalogueId(), event.venueId(), event.commercialIdentity()));
    }

    /** The pinned scheduled occurrence behind the pending event, for review identity and catalogue context. */
    public Optional<ScheduledTournament> currentScheduledTournament() {
        return pendingEvent == null ? Optional.empty() : Optional.of(pendingEvent.built().event());
    }

    /** Descriptive context for a pending interactive event: display name, place, and course-type name. */
    public record PendingEventScene(String name, String location, String courseType, String hostName, String hostRegion,
                                    String date, String catalogueId, String venueId, TournamentCommercialIdentity commercialIdentity) {
        public PendingEventScene(String name, String location, String courseType, String hostName, String hostRegion,
                                    String date, String catalogueId, String venueId) { this(name, location, courseType, hostName, hostRegion, date, catalogueId, venueId, null); }

    }

    /** The event built for the player, plus the paused week's position, held while the event is in progress. */
    private record PendingPlayerEvent(PlayableEvent event, BuiltEvent built,
                                      List<ScheduledTournament> weekEvents, int cursor) {
    }

    /** An event built up to a confirmed Tournament, carrying everything {@link #feedConsumers} needs. */
    private record BuiltEvent(ScheduledTournament event, Tournament tournament, List<ProfessionalGolfer> field,
                              TournamentDefinition def, Tier tier, LocalDate date, TournamentWeather weather,
                              Course course, int season, int playerFieldIndex) {
    }

    /** A golfer's current descriptive Career Narrative (REQ-244). */
    public CareerNarrative careerNarrativeOf(String golferId) {
        Career career = careers.get(golferId);
        int position = ranking.rankingAsOf(calendar.rankingDate()).positionOf(golferId).orElse(Integer.MAX_VALUE);
        return media.careerNarrative(golferId, career.age(), career.seasons().size(),
                career.statistics().wins(), position, calendar.currentSeason());
    }

    /** A golfer's full display name, for news headlines. */
    private String nameOf(String golferId) {
        return golfers.get(golferId).player().identity().fullName();
    }

    /** The current World Ranking as of the playable-turn ranking clock. */
    public RankingSnapshot currentRanking() {
        return ranking.rankingAsOf(calendar.rankingDate());
    }

    /** A golfer's current tour tier, if they are an active member. */
    public java.util.Optional<TourTier> tourOf(String golferId) {
        return tours.membershipOf(golferId);
    }

    /** A golfer's career, if present (retired golfers' careers remain retrievable). */
    public ProfessionalGolfer golferOf(String golferId) { return golfers.get(golferId); }

    /** Read-only current-season points for profile presentation; sporting ordering is unchanged. */
    public Map<String, Integer> tourSeasonPoints(TourTier tier) {
        Map<String, Integer> points = new LinkedHashMap<>();
        for (String id : tours.standings(tier)) points.put(id, tours.seasonPointsOf(id));
        return java.util.Collections.unmodifiableMap(points);
    }

    public Integer tourStandingOf(String golferId) {
        return tours.membershipOf(golferId).map(t -> tours.standings(t).indexOf(golferId) + 1).orElse(null);
    }

    public Career careerOf(String golferId) {
        return careers.get(golferId);
    }

    // --- Helpers ---

    /** Applies one season of development then aging to a golfer's attributes (REQ-152/159). */
    private void evolveGolfer(ProfessionalGolfer golfer, int age, int season) {
        // A coach enhances development by scaling the season's Development Points (REQ-197).
        double developmentFactor = 1.0 + supportTeams.get(golfer.player().id()).effects().developmentBonus();
        // The player directs their golfer's development to a chosen focus (spec: player-control); everyone
        // else (and every unassigned world) uses the automatic allocation.
        Attributes potential = golfer.player().potential();
        // Playing well develops you faster (spec: player-development). A golfer who competes and contends
        // improves more than one who misses cuts, so progress is earned on the course rather than issued.
        developmentFactor *= performanceFactor(golfer.player().id(), season);
        // The human player is the generational-talent protagonist: they realise several development
        // increments a season where an AI realises one, so a well-played career reaches elite level during
        // its prime instead of long after it (spec: player-development). Each increment is a normal capped,
        // cost-curved, ceiling-bounded step — talent is realised faster, never past its potential.
        if (isPlayer(golfer.player().id())) {
            // The player earns Development Points from the season's play (scaled by coach and performance) into
            // a bank they spend themselves (spec: player-development) — development is a deliberate choice, not
            // an automatic allocation. Their aging still applies below.
            playerControl.addDevelopmentPoints(ProgressionEngine.playerSeasonAward(age, developmentFactor));
        } else {
            Attributes developed = ProgressionEngine.develop(golfer.player().attributes(), potential, age, developmentFactor);
            golfer.player().evolveAttributes(developed, AttributeChange.Reason.DEVELOPMENT, season);
        }
        Attributes aged = ProgressionEngine.age(golfer.player().attributes(), age);
        golfer.player().evolveAttributes(aged, AttributeChange.Reason.AGING, season);
    }

    /**
     * How much the season's play is worth to a golfer's development (spec: player-development), scaling the
     * Development Points they earn. Read from how the golfer FINISHED against their field — cut-making and
     * top-ten rate — rather than their raw score to par. Relative finishing is what "playing well" means and,
     * unlike an absolute score, it does not shift when the scoring calibration changes, so a golfer who
     * contends is rewarded whether winning scores are -15 or -25. A golfer who did not compete gets the
     * neutral factor — an injured or rested season neither accelerates nor punishes development.
     */
    private double performanceFactor(String golferId, int season) {
        StatLine line = seasonStatisticsOf(golferId, season);
        if (line.events() == 0) {
            return 1.0;
        }
        double cutRate = line.cutMakeRate();
        double topTenRate = (double) line.topTens() / line.events();
        // Making cuts is competence; contending (top-tens) is excellence. A golfer who tops-ten at the target
        // rate and makes their cuts earns the full acceleration.
        double performance = ProgressionConstants.PERFORMANCE_CUT_WEIGHT * cutRate
                + (1.0 - ProgressionConstants.PERFORMANCE_CUT_WEIGHT)
                        * Math.min(1.0, topTenRate / ProgressionConstants.PERFORMANCE_TOP_TEN_TARGET);
        return ProgressionConstants.PERFORMANCE_DP_MIN
                + (ProgressionConstants.PERFORMANCE_DP_MAX - ProgressionConstants.PERFORMANCE_DP_MIN) * performance;
    }

    private static Tier mapTier(TourTier tier) {
        return switch (tier) {
            case DEVELOPMENT -> Tier.STANDARD; // a real developmental tour, not a soft one
            case PRO -> Tier.ELITE;            // the pinnacle: strongest field, hardest setup, richest purse
        };
    }

    /**
     * Whether a golfer walks away this season (spec: golfer-population). The chance is zero until the
     * consider-age and rises toward certainty at the mandatory age, so careers end across a spread of ages
     * and the tour keeps an age structure — veterans leave, rookies come through, and the field is never one
     * cohort. Seeded from the world seed, the season and the golfer, so it is reproducible.
     *
     * <p>The player is never retired by the world: their career ends when the mandatory age says so, or when
     * they choose to stop. A career game must not delete the career out from under them.
     */
    private boolean retiresByChoice(String golferId, int age, int season) {
        if (isPlayer(golferId) || age < CareerConstants.RETIREMENT_CONSIDER_AGE) {
            return false;
        }
        double span = CareerConstants.RETIREMENT_AGE - CareerConstants.RETIREMENT_CONSIDER_AGE;
        double progress = (age - CareerConstants.RETIREMENT_CONSIDER_AGE) / span;
        double chance = Math.pow(Math.min(1.0, progress), CareerConstants.RETIREMENT_CURVE);
        SplitMix64Rng rng = new SplitMix64Rng(Seeds.deriveSeed(
                Seeds.deriveSeed(Seeds.deriveSeed(masterSeed, RETIREMENT_SALT), season), golferId.hashCode()));
        return rng.nextDouble() < chance;
    }

    private static int ageOf(ProfessionalGolfer golfer) {
        return WorldConstants.BASE_YEAR - golfer.player().identity().dateOfBirth().getYear();
    }

    /**
     * The Career for a golfer entering the world at whatever age they are. A rookie's career starts now; a
     * veteran seeded into the opening field turned professional at the latest age they plausibly could have,
     * and is already that many seasons into a career whose competitive record starts empty.
     */
    private static Career careerFor(ProfessionalGolfer golfer) {
        int age = ageOf(golfer);
        int turnedProAt = Math.max(CareerConstants.MIN_START_AGE,
                Math.min(age, CareerConstants.MAX_START_AGE));
        return Career.inProgress(golfer.player(), turnedProAt, age);
    }

    private static double meanAttribute(ProfessionalGolfer golfer) {
        double sum = 0;
        for (Attribute a : Attribute.values()) {
            sum += golfer.player().attributes().get(a);
        }
        return sum / Attribute.values().length;
    }
}
