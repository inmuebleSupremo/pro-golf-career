package com.progolf.app.proof;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.progolf.app.api.dto.*;
import com.progolf.sim.course.*;
import com.progolf.sim.spatial.Surface;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class ImageCourseProofTest {
    static ImageCourseProofService service;
    @BeforeAll static void load() { service = new ImageCourseProofService(new ObjectMapper()); }

    @Test void importsAcceptedGeometryAndExactPhysicalRecipeWithoutMovingCup() {
        var source = new ImageCoursePackage(new ObjectMapper());
        assertEquals(new Position2d(0, 0), source.model().geometry().tee());
        assertEquals(new Position2d(0, 572), source.model().cupPosition());
        assertEquals(Surface.TEE_BOX, source.model().geometry().surfaceAt(source.model().geometry().tee()));
        assertEquals(Surface.GREEN, source.model().geometry().surfaceAt(source.model().cupPosition()));
        assertSame(source.dimensions().geometry(), source.model().geometry());
        assertEquals(49, source.model().greenSurface().columns());
        assertEquals(45, source.model().greenSurface().rows());
    }
    @Test void sessionIsOwnedTransientAndNeverPublishesGeneratedProvenance() {
        var state = service.create("alice", ImageCourseProofService.Start.TEE);
        assertEquals(7, state.situation().holeNumber());
        assertEquals("TEE_BOX", state.situation().lie());
        assertEquals(572, state.situation().distanceToPin(), 1e-12);
        assertTrue(state.unsaved());
        assertTrue(state.hole().get("courseGeneratorVersion").isNull());
        assertEquals(ImageCoursePackage.SOURCE, state.hole().path("canonicalGeometrySource").asText());
        assertThrows(ResponseStatusException.class, () -> service.state("bob", state.sessionId()));
        service.close("alice", state.sessionId());
        assertThrows(ResponseStatusException.class, () -> service.state("alice", state.sessionId()));
    }
    @Test void genuineStrikeIsRevisionGuardedAndRepeatableAcrossFreshSessions() {
        var a = service.create("a", ImageCourseProofService.Start.TEE);
        var b = service.create("a", ImageCourseProofService.Start.TEE);
        var ra = service.strike("a", a.sessionId(), driver(a.situation().shotRevision()));
        var rb = service.strike("a", b.sessionId(), driver(b.situation().shotRevision()));
        assertNotNull(ra.submission().outcome().trace());
        assertNotNull(ra.submission().outcome().settlement());
        assertEquals(ra.submission().outcome(), rb.submission().outcome());
        var stale = service.strike("a", a.sessionId(), driver(a.situation().shotRevision()));
        assertTrue(stale.submission().stale());
        assertEquals(ra.state().situation().shotRevision(), stale.state().situation().shotRevision());
    }
    @Test void genuineRoundStopsAfterHole7AndReportsItsOwnScoreOnly() {
        var s = service.create("round", ImageCourseProofService.Start.TEE);
        ShotOutcomeDto finalOutcome = null;
        for (int i = 0; i < 20 && !s.complete(); i++) {
            var reply = service.simShot("round", s.sessionId(), s.situation().shotRevision());
            assertNotNull(reply.submission().outcome());
            finalOutcome = reply.submission().outcome();
            s = reply.state();
        }
        assertTrue(s.complete());
        assertNotNull(finalOutcome);
        assertTrue(finalOutcome.holed(), "Completion evidence must be a genuine hole-out, not the stroke cap");
        assertNotNull(finalOutcome.physicalPutt(), "The finishing shot must use physical putting");
        System.out.println("Authored hole genuine physical hole-out: " + s.scorecard().totalStrokes() + " strokes");
        assertEquals(7, s.hole().path("holeNumber").asInt());
        assertEquals(7, s.scorecard().holes().getFirst().holeNumber());
        assertEquals(1, s.scorecard().holes().size());
        assertTrue(s.scorecard().totalStrokes() >= 3);
        var finished = s;
        assertThrows(ResponseStatusException.class, () -> service.simShot("round", finished.sessionId(), finished.situation().shotRevision()));
    }
    @Test void puttingPresetUsesRealPreviousShotsThenThePhysicalSolver() {
        var s = service.create("putt", ImageCourseProofService.Start.PUTTING);
        assertEquals("GREEN", s.situation().lie());
        assertTrue(s.situation().strokesThisHole() > 0);
        assertFalse(s.hole().path("physicalGreen").path("slopeSamples").isEmpty());
        var ball = s.hole().path("ball").path("position");
        double dx = -ball.path("x").asDouble(), dy = 572-ball.path("y").asDouble(), length = Math.hypot(dx,dy);
        var reply = service.putt("putt", s.sessionId(), new PhysicalPuttIntentInput(new AimPointInput(dx/length, dy/length), length*3, s.situation().shotRevision()));
        assertNotNull(reply.submission().outcome().physicalPutt());
        assertFalse(reply.submission().outcome().physicalPutt().trajectory().isEmpty());
    }
    @Test void shortGamePreparationUsesRealShotsAndEndsInAnEligibleOffGreenPosition() {
        var s = service.create("short", ImageCourseProofService.Start.SHORT_GAME);
        var pos = s.hole().path("ball").path("position");
        var p = new Position2d(pos.path("x").asDouble(), pos.path("y").asDouble());
        var g = new ImageCoursePackage(new ObjectMapper()).model().geometry().regions().stream()
                .filter(r->r.surface()==Surface.GREEN).findFirst().orElseThrow().boundary();
        double d=Double.POSITIVE_INFINITY;
        for(int i=0;i<g.size();i++){var a=g.get(i);var b=g.get((i+1)%g.size());double dx=b.x()-a.x(),dy=b.y()-a.y(),den=dx*dx+dy*dy;
            double t=Math.max(0,Math.min(1,((p.x()-a.x())*dx+(p.y()-a.y())*dy)/den));d=Math.min(d,p.distanceTo(new Position2d(a.x()+t*dx,a.y()+t*dy)));}
        System.out.println("Prepared short-game position="+p+" lie="+s.situation().lie()+" green-edge yards="+d);
        assertNotEquals("GREEN",s.situation().lie());assertTrue(d<=40,"Prepared position must support the production short-game rule");
        assertEquals(2,s.situation().strokesThisHole());
    }
    @Test void authoredWaterAndOobUseRealSettlementAndPenalties() {
        var oob = service.create("hazard", ImageCourseProofService.Start.TEE);
        var replay = service.strike("hazard",oob.sessionId(),new BallStrikeIntentInput("DRIVER",new AimPointInput(-300,0),"FULL","STRAIGHT",oob.situation().shotRevision()));
        assertEquals("OUT_OF_BOUNDS",replay.submission().outcome().settlement().contact().surface());
        assertEquals(1,replay.submission().outcome().penaltyStrokes());
        assertEquals(0,replay.state().hole().path("ball").path("position").path("x").asDouble(),1e-12);
        assertEquals(0,replay.state().hole().path("ball").path("position").path("y").asDouble(),1e-12);
        assertEquals("TEE_BOX",replay.state().situation().lie());
        var water = service.create("water", ImageCourseProofService.Start.TEE);
        var first = service.strike("water",water.sessionId(),new BallStrikeIntentInput("DRIVER",new AimPointInput(360,0),"FULL","STRAIGHT",water.situation().shotRevision()));
        var entered=first;
        if(!first.submission().outcome().hazardEntered())entered=service.strike("water",water.sessionId(),new BallStrikeIntentInput("GAP_WEDGE",new AimPointInput(360,0),"FULL","STRAIGHT",first.state().situation().shotRevision()));
        System.out.println("Water fixture contact="+entered.submission().outcome().settlement().contact()+" final="+entered.state().situation().lie());
        assertEquals("WATER",entered.submission().outcome().settlement().contact().surface());
        assertEquals(1,entered.submission().outcome().penaltyStrokes());
        assertNotEquals("WATER",entered.state().situation().lie());
    }
    @Test void realShortGameShotCanTransitionToThePhysicalPuttingSurface() {
        var start=service.create("chip",ImageCourseProofService.Start.SHORT_GAME);
        var result=service.strike("chip",start.sessionId(),new BallStrikeIntentInput("SAND_WEDGE",new AimPointInput(0,572),"PITCH","STRAIGHT",start.situation().shotRevision()));
        System.out.println("Short-game pitch final="+result.state().situation().lie()+" remaining="+result.state().situation().distanceToPin());
        assertNotNull(result.submission().outcome().trace());
        assertEquals("GREEN",result.state().situation().lie());
    }
    @Test void bothExplicitProfileAndFlagAreRequired() {
        for (String profile : List.of("", "image-course-proof")) {
            for (boolean flag : List.of(false, true)) {
                if (!profile.isEmpty() && flag) continue;
                new ApplicationContextRunner().withBean(ObjectMapper.class, ObjectMapper::new)
                        .withUserConfiguration(ImageCourseProofService.class, ImageCourseProofController.class)
                        .withPropertyValues("spring.profiles.active="+profile, "progolf.dev.image-course-enabled="+flag)
                        .run(context -> {
                            assertTrue(context.getBeansOfType(ImageCourseProofController.class).isEmpty());
                            assertTrue(context.getBeansOfType(ImageCourseProofService.class).isEmpty());
                        });
            }
        }
    }
    private static BallStrikeIntentInput driver(String rev) { return new BallStrikeIntentInput("DRIVER", new AimPointInput(0,240), "FULL", "STRAIGHT", rev); }
    private static String sId(ImageCourseProofService.Snapshot s) { return s.sessionId(); }
}
