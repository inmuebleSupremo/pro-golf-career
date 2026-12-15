package com.progolf.app.proof;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.progolf.sim.course.*;
import com.progolf.sim.shot.HoleModel;
import com.progolf.sim.spatial.Surface;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/** Bundled, immutable Gate A input. Only instantiated by the explicitly enabled proof service. */
public final class ImageCoursePackage {
    public static final String SOURCE = "AUTHORED_IMAGE_PROOF_GATE_A_CORRECTED";
    private final GeneratedHole dimensions;
    private final HoleModel model;
    private final JsonNode accepted;

    public ImageCoursePackage(ObjectMapper mapper) {
        try {
            byte[] bytes = resource("hole-package.json");
            JsonNode provenance = mapper.readTree(resource("provenance.json"));
            String actual = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            if (!actual.equals(provenance.path("packageSha256").asText())) {
                throw new IllegalStateException("Image course proof package integrity failed");
            }
            accepted = mapper.readTree(bytes);
            JsonNode g = accepted.required("geometry");
            List<TerrainRegion> regions = new ArrayList<>();
            for (JsonNode r : g.required("regions")) {
                regions.add(new TerrainRegion(Surface.valueOf(r.required("surface").asText()), polygon(r.required("boundary"))));
            }
            CourseGeometry geometry = new CourseGeometry(point(g.required("tee")), point(g.required("greenCenter")),
                    polygon(g.required("playableBoundary")), regions);
            JsonNode summary = provenance.required("compatibilitySummary");
            dimensions = new GeneratedHole(7, 5, 572, summary.path("fairwayHalfWidth").asDouble(),
                    summary.path("greenHalfWidth").asDouble(), summary.path("greenDepth").asDouble(),
                    true, true, false, 0, 99613L, geometry, null);
            model = AuthoredHoleFactory.fixedPin(dimensions, point(g.required("cup")));
            verifyPhysicalField();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load accepted image course proof: " + e.getMessage(), e);
        }
    }

    private void verifyPhysicalField() {
        var field = model.greenSurface();
        JsonNode expected = accepted.required("physicalGreen");
        if (field.columns() != expected.path("columns").asInt() || field.rows() != expected.path("rows").asInt())
            throw new IllegalStateException("Physical green dimensions differ from Gate A");
        int index = 0;
        for (int row = 0; row < field.rows(); row++) for (int column = 0; column < field.columns(); column++) {
            JsonNode sample = expected.required("samples").get(index++);
            var location = field.gridPoint(column, row);
            var slope = field.gradientAt(location);
            if (location.distanceTo(point(sample.required("position"))) > 1e-12
                    || Math.abs(field.gridElevation(column, row) - sample.path("elevationYards").asDouble()) > 1e-12
                    || Math.abs(slope.x() - sample.path("gradientX").asDouble()) > 1e-12
                    || Math.abs(slope.y() - sample.path("gradientY").asDouble()) > 1e-12)
                throw new IllegalStateException("Physical green sample differs from Gate A at " + column + "," + row);
        }
    }

    private static byte[] resource(String name) throws IOException {
        try (var in = ImageCoursePackage.class.getResourceAsStream("/fixtures/image-course-proof/" + name)) {
            if (in == null) throw new IOException("Missing bundled " + name);
            return in.readAllBytes();
        }
    }
    private static Position2d point(JsonNode p) { return new Position2d(p.required("x").asDouble(), p.required("y").asDouble()); }
    private static List<Position2d> polygon(JsonNode p) {
        List<Position2d> points = new ArrayList<>(); p.forEach(v -> points.add(point(v))); return List.copyOf(points);
    }
    public GeneratedHole dimensions() { return dimensions; }
    public HoleModel model() { return model; }
    public JsonNode accepted() { return accepted.deepCopy(); }
}
