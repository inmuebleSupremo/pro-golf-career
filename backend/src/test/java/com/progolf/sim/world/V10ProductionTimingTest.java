package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.course.Course;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Fixed-seed, in-memory timing probe. Durations are reported, never brittle acceptance thresholds. */
class V10ProductionTimingTest {
    @Test
    void defaultWorldAndNamedHostGenerationRemainDeterministic() {
        WorldConfig config = WorldConfig.defaults();
        int fixed = indexOf("pro-grandmaster-0");
        int rotating = indexOf("pro-seaside-open-1");
        for (int version : List.of(9, 10)) {
            long start = System.nanoTime();
            World world = World.create(287L, config, version);
            long creation = System.nanoTime() - start;
            var snapshot = world.snapshot();
            start = System.nanoTime();
            World restored = World.restore(287L, config, snapshot);
            long restoration = System.nanoTime() - start;
            assertThat(restored.snapshot()).isEqualTo(snapshot);
            int proStart = config.coursePoolSize() + DevelopmentTourCatalogue.venues().size();
            start = System.nanoTime();
            Course fixedCourse = world.courseFor(proStart + fixed);
            long fixedGeneration = System.nanoTime() - start;
            start = System.nanoTime();
            Course rotatingCourse = world.courseFor(proStart + rotating);
            long rotatingGeneration = System.nanoTime() - start;
            assertThat(restored.courseFor(proStart + fixed)).isEqualTo(fixedCourse);
            assertThat(restored.courseFor(proStart + rotating)).isEqualTo(rotatingCourse);
            System.out.println("PRODUCTION TIMING v" + version + " createMs=" + creation / 1_000_000
                    + " restoreMs=" + restoration / 1_000_000 + " fixedVenueMs=" + fixedGeneration / 1_000_000
                    + " rotatingVenueMs=" + rotatingGeneration / 1_000_000);
        }
    }

    private static int indexOf(String id) {
        for (int i = 0; i < ProTourCatalogue.venues().size(); i++) {
            if (ProTourCatalogue.venue(i).id().equals(id)) return i;
        }
        throw new IllegalArgumentException("Unknown venue " + id);
    }
}
