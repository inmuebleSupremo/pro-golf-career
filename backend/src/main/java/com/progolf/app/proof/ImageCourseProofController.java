package com.progolf.app.proof;

import com.progolf.app.api.dto.BallStrikeIntentInput;
import com.progolf.app.api.dto.PhysicalPuttIntentInput;
import com.progolf.app.auth.AuthenticatedUser;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Existing JWT boundary applies. No career ID is accepted by any proof endpoint. */
@RestController
@RequestMapping("/dev/image-course-proof")
@Profile("image-course-proof")
@ConditionalOnProperty(name = "progolf.dev.image-course-enabled", havingValue = "true")
public class ImageCourseProofController {
    public record StartRequest(ImageCourseProofService.Start scenario) { }
    public record Revision(String expectedShotRevision) { }
    private final ImageCourseProofService service;
    public ImageCourseProofController(ImageCourseProofService service) { this.service = service; }
    @PostMapping public ImageCourseProofService.Snapshot start(@RequestBody StartRequest body) {
        return service.create(AuthenticatedUser.requireId(), body.scenario());
    }
    @GetMapping("/{id}") public ImageCourseProofService.Snapshot state(@PathVariable String id) {
        return service.state(AuthenticatedUser.requireId(), id);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> exit(@PathVariable String id) {
        service.close(AuthenticatedUser.requireId(), id); return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/shot") public ImageCourseProofService.Reply shot(@PathVariable String id, @RequestBody BallStrikeIntentInput body) {
        return service.strike(AuthenticatedUser.requireId(), id, body);
    }
    @PostMapping("/{id}/putt") public ImageCourseProofService.Reply putt(@PathVariable String id, @RequestBody PhysicalPuttIntentInput body) {
        return service.putt(AuthenticatedUser.requireId(), id, body);
    }
    @PostMapping("/{id}/sim-shot") public ImageCourseProofService.Reply simShot(@PathVariable String id, @RequestBody Revision body) {
        return service.simShot(AuthenticatedUser.requireId(), id, body.expectedShotRevision());
    }
    @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String, String>> invalid(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("message", error.getMessage() == null ? "Invalid proof request" : error.getMessage()));
    }
}
