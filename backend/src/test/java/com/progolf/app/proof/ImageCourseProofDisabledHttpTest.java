package com.progolf.app.proof;

import com.progolf.app.auth.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers=ImageCourseProofController.class, properties={
        "progolf.dev.image-course-enabled=false", "progolf.auth.jwt.secret=proof-http-test-secret-at-least-thirty-two-characters"})
@ActiveProfiles("image-course-proof")
@Import(SecurityConfig.class)
class ImageCourseProofDisabledHttpTest {
    @Autowired MockMvc mvc;
    @Test void evenAuthenticatedCallerCannotStartWhenDisabled() throws Exception {
        mvc.perform(post("/dev/image-course-proof").with(jwt().jwt(t->t.subject("proof-owner")))
                .contentType("application/json").content("{\"scenario\":\"TEE\"}"))
                .andExpect(status().isNotFound());
    }
}
