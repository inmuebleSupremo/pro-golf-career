package com.progolf.app.proof;

import com.progolf.app.auth.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.progolf.app.world.WorldService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.verifyNoInteractions;

@WebMvcTest(controllers=ImageCourseProofController.class, properties={
        "progolf.dev.image-course-enabled=true", "progolf.auth.jwt.secret=proof-http-test-secret-at-least-thirty-two-characters"})
@ActiveProfiles("image-course-proof")
@Import({SecurityConfig.class,ImageCourseProofService.class})
class ImageCourseProofHttpTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @MockBean WorldService world;
    @Test void existingJwtBoundaryAppliesAndAuthenticatedUserNeedsNoCareer() throws Exception {
        mvc.perform(post("/dev/image-course-proof").contentType("application/json").content("{\"scenario\":\"TEE\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/dev/image-course-proof").with(jwt().jwt(t->t.subject("proof-owner")))
                .contentType("application/json").content("{\"scenario\":\"TEE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.unsaved").value(true))
                .andExpect(jsonPath("$.situation.holeNumber").value(7))
                .andExpect(jsonPath("$.hole.canonicalGeometrySource").value(ImageCoursePackage.SOURCE))
                .andExpect(jsonPath("$.scorecard.holes").isEmpty());
        verifyNoInteractions(world);
    }
    @Test void actualHttpContractsCarryAuthoritativeStrikeAndPhysicalPuttResults() throws Exception {
        var owner=jwt().jwt(t->t.subject("http-player"));
        var start=mapper.readTree(mvc.perform(post("/dev/image-course-proof").with(owner)
                .contentType("application/json").content("{\"scenario\":\"TEE\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        var strike=mapper.createObjectNode().put("club","DRIVER").put("shotFamily","FULL").put("shotShape","STRAIGHT")
                .put("expectedShotRevision",start.path("situation").path("shotRevision").asText());
        strike.putObject("aimPoint").put("x",0).put("y",240);
        mvc.perform(post("/dev/image-course-proof/"+start.path("sessionId").asText()+"/shot").with(owner)
                .contentType("application/json").content(mapper.writeValueAsString(strike)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.submission.stale").value(false))
                .andExpect(jsonPath("$.submission.outcome.trace").isNotEmpty())
                .andExpect(jsonPath("$.state.situation.strokesThisHole").value(1));
        var putting=mapper.readTree(mvc.perform(post("/dev/image-course-proof").with(owner)
                .contentType("application/json").content("{\"scenario\":\"PUTTING\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        var ball=putting.path("hole").path("ball").path("position");
        double dx=-ball.path("x").asDouble(),dy=572-ball.path("y").asDouble(),d=Math.hypot(dx,dy);
        var putt=mapper.createObjectNode().put("intendedRollFeet",d*3)
                .put("expectedShotRevision",putting.path("situation").path("shotRevision").asText());
        putt.putObject("direction").put("x",dx/d).put("y",dy/d);
        mvc.perform(post("/dev/image-course-proof/"+putting.path("sessionId").asText()+"/putt").with(owner)
                .contentType("application/json").content(mapper.writeValueAsString(putt)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.submission.stale").value(false))
                .andExpect(jsonPath("$.submission.outcome.physicalPutt.trajectory").isNotEmpty());
        verifyNoInteractions(world);
    }

}
