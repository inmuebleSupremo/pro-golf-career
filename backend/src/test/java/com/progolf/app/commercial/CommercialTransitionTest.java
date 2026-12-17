package com.progolf.app.commercial;
import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.core.Rng;
import com.progolf.sim.economy.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
class CommercialTransitionTest {
    @Test void differentBrandSuccessorReservesSectorWithoutEarlyRewardAndBlocksStaleReleaseQuote() {
        var catalogue=new ArrayList<>(CommercialResources.bundled().brands().values());var brand=catalogue.stream().filter(b->b.sector()==CommercialSector.APPAREL).findFirst().orElseThrow();
        var t=new SponsorshipBook.Terms("first",brand.id(),brand.name(),brand.sector().id(),0,6,6,120000,30000,List.of(),true);
        var b=SponsorshipBook.restore(new SponsorshipBook.Snapshot(1,1,List.of(new SponsorshipBook.Offer(t,1,3,"OPEN",false,null)),List.of(),Map.of(),Map.of(),Set.of(),List.of(),0,null,null,0));
        var a=new FinancialAccount("p",0,LocalDate.of(2026,1,1));var date=LocalDate.of(2026,1,1);
        b.command("first","first",1,"ACCEPT",0,a,date);b.boundary(4,6,a,date);
        assertThatThrownBy(()->b.command("stale","first",1,"RELEASE",4,a,date)).hasMessageContaining("Stale agreement");
        Rng rng=new Rng(){public long nextLong(){return 0;}public double nextDouble(){return .1;}public double nextGaussian(){return 0;}};
        b.transitions(catalogue,"p",4,6,1,rng);
        var next=b.offers().stream().filter(o->!o.terms().brandId().equals(brand.id())).findFirst().orElseThrow();
        b.command("future",next.terms().id(),1,"ACCEPT",4,a,date);assertThat(a.sponsorshipIncome()).isEqualTo(300);
        var before=b.snapshot();b.transitions(catalogue,"p",4,6,1,rng);assertThat(b.snapshot()).isEqualTo(before);
        b.boundary(6,6,a,date);b.activate(6,a,date.plusWeeks(6));assertThat(b.agreements()).anyMatch(c->c.terms().id().equals(next.terms().id())&&c.status().equals("ACTIVE"));
        assertThat(b.agreements()).anyMatch(c->c.terms().id().equals("first")&&c.status().equals("CLOSED"));
    }
}
