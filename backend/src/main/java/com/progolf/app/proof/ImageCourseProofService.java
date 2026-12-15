package com.progolf.app.proof;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.app.api.ApiMapper;
import com.progolf.app.api.dto.*;
import com.progolf.sim.core.*;
import com.progolf.sim.course.*;
import com.progolf.sim.play.*;
import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.shot.*;
import com.progolf.sim.spatial.Surface;
import java.time.Instant;
import java.util.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** No World, career, event, user store or persistence dependency. Entirely transient. */
@Service
@Profile("image-course-proof")
@ConditionalOnProperty(name = "progolf.dev.image-course-enabled", havingValue = "true")
public final class ImageCourseProofService {
    public enum Start { TEE, APPROACH, SHORT_GAME, PUTTING }
    public record Snapshot(String sessionId, boolean complete, ShotSituationDto situation, JsonNode hole,
                           RoundScorecardDto scorecard, String scenario, boolean unsaved) { }
    public record Reply(Snapshot state, ShotSubmissionDto submission) { }
    private final ObjectMapper mapper;
    private final ImageCoursePackage source;
    private final List<HoleToPlay> holes;
    private final Map<String, Session> sessions = new HashMap<>();
    private static final Environment WEATHER = Environment.calm();

    public ImageCourseProofService(ObjectMapper mapper) {
        this.mapper = mapper;
        source = new ImageCoursePackage(mapper);
        Course support = CourseGenerator.generate(SeedCoordinate.ofWorld(109), EnvironmentClassification.LINKS, 10);
        List<HoleToPlay> slots = new ArrayList<>();
        for (int i = 0; i < 18; i++) {
            var model = i == 6 ? source.model() : support.holes().get(i).forRound(1, CourseSetup.standard(),
                    PinPlacementVersion.V5_EFFECTIVE_GREEN, PuttingPolicy.PHYSICAL_V1);
            slots.add(new HoleToPlay(model, i == 6 ? 5 : support.holes().get(i).par(), WEATHER));
        }
        holes = List.copyOf(slots);
    }

    public synchronized Snapshot create(String owner, Start start) {
        sessions.values().removeIf(Session::expired);
        if (sessions.size() >= 64) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Close an existing proof session first");
        var session = new Session(Objects.requireNonNull(owner), start == null ? Start.TEE : start);
        sessions.put(session.id, session);
        return session.snapshot();
    }
    public synchronized Snapshot state(String owner, String id) { return session(owner, id).snapshot(); }
    public synchronized void close(String owner, String id) { session(owner, id); sessions.remove(id); }
    public synchronized Reply strike(String owner, String id, BallStrikeIntentInput input) {
        var s = session(owner, id);
        if (s.stale(input == null ? null : input.expectedShotRevision())) return s.staleReply();
        return s.play(() -> s.round.playShot(ApiMapper.ballStrikeIntent(input)));
    }
    public synchronized Reply putt(String owner, String id, PhysicalPuttIntentInput input) {
        var s = session(owner, id);
        if (s.stale(input == null ? null : input.expectedShotRevision())) return s.staleReply();
        return s.play(() -> s.round.playPhysicalPutt(ApiMapper.physicalPuttIntent(input)));
    }
    public synchronized Reply simShot(String owner, String id, String expected) {
        var s = session(owner, id);
        if (s.stale(expected)) return s.staleReply();
        return s.play(s.round::simShot);
    }
    private Session session(String owner, String id) {
        Session s = sessions.get(id);
        if (s == null || !s.owner.equals(owner) || s.expired()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Proof session unavailable; start again");
        }
        s.touched = Instant.now(); return s;
    }

    private final class Session {
        final String id = UUID.randomUUID().toString();
        final String owner;
        final Start scenario;
        final PlayableRound round;
        Instant touched = Instant.now();
        ShotSituation lastSituation;
        ShotOutcome lastOutcome;
        Session(String owner, Start scenario) {
            this.owner = owner; this.scenario = scenario;
            round = new PlayableRound(Attributes.uniform(75), GolferState.fresh(), holes,
                    SeedCoordinate.ofWorld(19), Strategy.BALANCED);
            // Genuine generated support slots are structural only, never shown to the owner.
            while (round.currentHole() < 7) round.simHole();
            if (scenario == Start.APPROACH) { lastSituation = round.situation(); lastOutcome = round.simShot(); }
            if (scenario == Start.SHORT_GAME) {
                lastSituation = round.situation(); lastOutcome = round.playShot(new BallStrikeIntent(ClubId.DRIVER, new AimPoint(0, 240)));
                lastSituation = round.situation(); lastOutcome = round.playShot(new BallStrikeIntent(ClubId.THREE_WOOD, new AimPoint(0, 510)));
            }
            if (scenario == Start.PUTTING) {
                for (int i = 0; i < 12 && !complete() && round.situation().lie() != Surface.GREEN; i++) {
                    lastSituation = round.situation(); lastOutcome = round.simShot();
                }
                if (complete() || round.situation().lie() != Surface.GREEN)
                    throw new IllegalStateException("Deterministic putting setup did not reach a green lie");
            }
        }
        boolean complete() { return round.currentHole() > 7; }
        boolean expired() { return touched.plusSeconds(1800).isBefore(Instant.now()); }
        String revision() { return id + ":" + (complete() ? "complete" : round.situation().shotRevision()); }
        boolean stale(String expected) { return !Objects.equals(expected, revision()); }
        Reply staleReply() { return new Reply(snapshot(), new ShotSubmissionDto(null, true)); }
        Reply play(java.util.function.Supplier<ShotOutcome> action) {
            if (complete()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Hole 7 is complete; reset or exit");
            lastSituation = round.situation(); lastOutcome = action.get();
            return new Reply(snapshot(), new ShotSubmissionDto(ApiMapper.shotOutcome(lastOutcome), false));
        }
        Snapshot snapshot() {
            boolean done = complete();
            var s = ApiMapper.situation(done ? lastSituation : round.situation());
            BallState ball = done ? lastOutcome.settlement().ball() : round.ballState();
            var sit = new ShotSituationDto(7, 5, done ? s.shotNumber() + 1 : s.shotNumber(),
                    done ? round.holeScores().get(6) : s.strokesThisHole(),
                    ball.position().distanceTo(source.model().cupPosition()), ball.lie().name(), 0,
                    s.minReach(), s.maxReach(), s.reachable(), revision(), s.aimEnvelope(), s.guidance());
            ObjectNode hole = mapper.valueToTree(ApiMapper.playingHole(source.dimensions(), new PinPosition(0, 0),
                    "LINKS", "LINKS", 0, ball, source.model().geometry(), source.model().cupPosition(),
                    WEATHER.wind(), PuttingPolicy.PHYSICAL_V1, source.model().greenSurface(), "LINKS"));
            hole.putNull("courseGeneratorVersion"); hole.put("canonicalGeometrySource", ImageCoursePackage.SOURCE);
            int strokes = done ? round.holeScores().get(6) : 0;
            var card = new RoundScorecardDto(1, done ? 8 : 7, done ? strokes - 5 : 0, strokes,
                    done ? List.of(new RoundScorecardDto.HoleScoreDto(7, 5, strokes)) : List.of());
            return new Snapshot(id, done, sit, hole, card, scenario.name(), true);
        }
    }
}
