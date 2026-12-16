package com.progolf.app.identity;
import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.tour.*;
import com.progolf.sim.world.WorldConstants;
import java.util.*;
import org.junit.jupiter.api.Test;
/** Bounded membership-only exercise: no tournament/scoring simulation or production-policy change. */
class PopulationAllocationStudyTest {
    @Test void bootstrapOnlyRetainedProAllocationDoesNotSurviveExistingAnnualPolicy() {
        assertThat(WorldConstants.INITIAL_POPULATION).isEqualTo(640);
        assertThat(TourConstants.PRO_FRACTION).isEqualTo(.16);
        for(int total:new int[]{640,480,400}){
            var tours=new TourSystem();for(int i=0;i<total;i++)tours.register(String.format("g-%04d",i),i<102?TourTier.PRO:TourTier.DEVELOPMENT);
            var counts=new ArrayList<Integer>();counts.add(tours.standings(TourTier.PRO).size());
            for(int i=0;i<4;i++){tours.reviewSeasonEnd();counts.add(tours.standings(TourTier.PRO).size());}
            assertThat(counts).isEqualTo(total==640?List.of(102,102,102,102,102):total==480?List.of(102,92,82,77,77):List.of(102,92,82,72,64));
            System.out.println("Population membership study "+total+": "+counts+"; no event simulation");
        }
    }
}
