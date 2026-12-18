package com.progolf.sim.economy;

import static org.assertj.core.api.Assertions.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;

class SponsorshipBookTest {
    static final LocalDate DATE=LocalDate.of(2026,1,1);
    static SponsorshipBook book(SponsorshipBook.Terms... terms) {
        return SponsorshipBook.restore(new SponsorshipBook.Snapshot(1,terms.length,
                Arrays.stream(terms).map(t->new SponsorshipBook.Offer(t,1,1000,"OPEN",false,null)).toList(),
                List.of(),Map.of(),Map.of(),Set.of(),List.of(),0,null,null,0));
    }
    static SponsorshipBook.Terms terms(String id,String sector,int start,int end,int weeks) {
        return new SponsorshipBook.Terms(id,"AP01","Test",sector,start,end,weeks,12000001,3000000,List.of(),true);
    }
    @Test void roundingAndAllPartialSeasonClosuresReconcileWithoutSigningReleaseGain() {
        int w=6;
        for(int start=0;start<w;start++)for(int duration=1;duration<=5;duration++)for(int served=0;served<=duration*w;served++) {
            var t=terms("a","apparel",start,start+duration*w,w);var b=book(t);var a=new FinancialAccount("p",0,DATE);
            b.command("accept","a",1,"ACCEPT",start,a,DATE);
            for(int k=start+1;k<start+served;k++)b.boundary(k,w,a,DATE);
            int close=start+served;
            int revision=b.agreements().getFirst().revision();b.command("release","a",revision,"RELEASE",close,a,DATE);
            long earned=0;for(int s=start/w;s<=(close-1)/w;s++)earned+=SponsorshipBook.fraction(t.annual(),Math.max(0,Math.min(close,(s+1)*w)-Math.max(start,s*w)),w);
            long recovery=SponsorshipBook.fraction(t.signing(),duration*w-served,duration*w);
            assertThat(a.sponsorshipIncome()).isCloseTo((t.signing()+earned)/100.0,within(.00001));
            assertThat(a.availableFunds()).isCloseTo((t.signing()+earned-recovery)/100.0,within(.00001));
            var ledger=a.ledger();b.command("release","a",revision,"RELEASE",close,a,DATE);
            b.boundary(close,w,a,DATE);assertThat(a.ledger()).isEqualTo(ledger);
        }
        assertThat(SponsorshipBook.fraction(1,1,2)).isEqualTo(1);
    }
    @Test void receiptsRevisionsNegotiationAndPayloadConflictsAreStableAcrossRestore() {
        var b=book(terms("a","apparel",0,12,6));var a=new FinancialAccount("p",0,DATE);
        b.command("counter","a",1,"COUNTER_MONEY",0,a,DATE);
        var s=b.snapshot();var restored=SponsorshipBook.restore(s);
        restored.command("counter","a",1,"COUNTER_MONEY",0,a,DATE);assertThat(restored.snapshot()).isEqualTo(s);
        assertThatThrownBy(()->restored.command("counter","a",1,"DECLINE",0,a,DATE)).hasMessageContaining("payload conflict");
        assertThatThrownBy(()->restored.command("other","a",1,"ACCEPT",0,a,DATE)).isInstanceOf(IllegalArgumentException.class);
        var o=b.offers().getFirst();if(o.status().equals("OPEN"))assertThatThrownBy(()->b.command("again","a",2,"COUNTER_DURATION",0,a,DATE)).hasMessageContaining("one counterproposal");
    }
    @Test void halfOpenReservationsPermitFutureTransitionsWithoutEarlySigning() {
        var b=book(terms("a","apparel",0,6,6),terms("b","apparel",6,12,6),terms("c","apparel",5,11,6));var a=new FinancialAccount("p",0,DATE);
        b.command("a","a",1,"ACCEPT",0,a,DATE);b.command("b","b",1,"ACCEPT",0,a,DATE);
        assertThat(a.sponsorshipIncome()).isEqualTo(30000);
        assertThat(b.agreements().get(1).status()).isEqualTo("PENDING");
        assertThatThrownBy(()->b.command("c","c",1,"ACCEPT",0,a,DATE)).isInstanceOf(IllegalArgumentException.class);
        b.boundary(6,6,a,DATE);assertThat(b.agreements().get(1).status()).isEqualTo("PENDING");
        b.activate(6,a,DATE.plusWeeks(6));assertThat(b.agreements().get(1).status()).isEqualTo("ACTIVE");
        var ledger=a.ledger();b.boundary(6,6,a,DATE);assertThat(a.ledger()).isEqualTo(ledger);
        assertThat(b.snapshot().settlements().get("b/activation").cents()).isEqualTo(3000000);
    }
    @Test void allEightGeneralSectorsCanBeSignedWithoutThreePartnerCap() {
        var sectors=Arrays.stream(CommercialSector.values()).filter(s->s!=CommercialSector.GOLF_EQUIPMENT).toList();
        var b=book(sectors.stream().map(s->terms(s.id(),s.id(),0,6,6)).toArray(SponsorshipBook.Terms[]::new));var a=new FinancialAccount("p",0,DATE);
        for(var s:sectors)b.command(s.id(),s.id(),1,"ACCEPT",0,a,DATE);
        assertThat(b.agreements()).hasSize(8);
    }
    @Test void retirementAndNaturalExpiryNeverRecoverSupportAndMissingOpportunitiesAreNotFailure() {
        for(String reason:List.of("RETIREMENT","PERFORMANCE","EXPIRED")) {
            var t=terms("a","apparel",0,12,6);var b=book(t);var a=new FinancialAccount("p",0,DATE);b.command("a","a",1,"ACCEPT",0,a,DATE);
            b.boundary(3,6,a,DATE);assertThat(b.agreements().getFirst().satisfaction()).isEqualTo("Neutral");
            b.close(b.agreements().getFirst(),reason,3,a,DATE);assertThat(a.careerExpenses()).isZero();
            assertThat(a.sponsorshipIncome()).isCloseTo(90000.01,within(.00001));
        }
    }
    @Test void concernWarningRecoveryAndTerminationRequireSustainedReviewedPoorPerformance() {
        var t=new SponsorshipBook.Terms("a","AP01","Test","apparel",0,30,6,120000,1000,
                List.of(new SponsorshipBook.Goal("CUT_RATIO","EXPECTATION",.5,0),new SponsorshipBook.Goal("WINS","INCENTIVE",1,10000)),true);
        var b=book(t);var a=new FinancialAccount("p",0,DATE);b.command("a","a",1,"ACCEPT",0,a,DATE);
        b.result(0,false,70,100);b.result(1,false,70,100);b.boundary(3,6,a,DATE);
        assertThat(b.agreements().getFirst().satisfaction()).isEqualTo("Concerned");
        b.result(3,true,1,10);b.result(4,true,2,10);b.boundary(6,6,a,DATE);
        assertThat(b.agreements().getFirst().satisfaction()).isEqualTo("Delighted");
        assertThat(a.ledger().stream().filter(e->e.type()==TransactionType.SPONSORSHIP_BONUS)).hasSize(1);
        for(int k=6;k<15;k++){b.result(k,false,70,100);b.boundary(k+1,6,a,DATE);}
        assertThat(b.agreements().getFirst().status()).isEqualTo("CLOSED");
        assertThat(b.agreements().getFirst().reason()).isEqualTo("PERFORMANCE");assertThat(a.careerExpenses()).isZero();
        assertThat(b.notices().stream().filter(n->n.id().startsWith("warning/"))).hasSize(1);
    }
    @Test void conflictingSettlementsFailWithoutASecondPayment() {
        var b=new SponsorshipBook();var a=new FinancialAccount("p",0,DATE);b.settle(a,"x",TransactionType.SPONSORSHIP_SIGNING,500,DATE,"sign");
        assertThatThrownBy(()->b.settle(a,"x",TransactionType.SPONSORSHIP_SIGNING,501,DATE,"sign")).isInstanceOf(IllegalStateException.class);
        assertThat(a.ledger()).hasSize(2);
    }
    @Test void injuryOrUnavailableRecoveryOpportunitiesDeferEscalation() {
        var t=new SponsorshipBook.Terms("a","AP01","Test","apparel",0,30,6,120000,1000,
                List.of(new SponsorshipBook.Goal("CUT_RATIO","EXPECTATION",.5,0)),true);
        var b=book(t);var a=new FinancialAccount("p",0,DATE);b.command("a","a",1,"ACCEPT",0,a,DATE);
        b.result(0,false,70,100);b.result(1,false,70,100);b.boundary(3,6,a,DATE);
        b.boundary(6,6,a,DATE);b.boundary(9,6,a,DATE);
        assertThat(b.agreements().getFirst().satisfaction()).isEqualTo("Concerned");
        assertThat(b.agreements().getFirst().status()).isEqualTo("ACTIVE");
        assertThat(b.notices()).noneMatch(n->n.id().startsWith("warning/"));
    }
    @Test void retirementAtThePriorSeasonEndDoesNotActivateOrPayAFutureAgreement() {
        var b=book(terms("future","apparel",6,12,6));var a=new FinancialAccount("p",0,DATE);
        b.command("future","future",1,"ACCEPT",4,a,DATE);
        b.boundary(6,6,a,DATE.plusWeeks(5));b.retire(6,a,DATE.plusWeeks(5));b.activate(6,a,DATE.plusWeeks(6));
        assertThat(a.sponsorshipIncome()).isZero();assertThat(a.careerExpenses()).isZero();
        assertThat(b.agreements().getFirst().reason()).isEqualTo("RETIREMENT");
    }
    @Test void negotiationRejectsAnIncompatibleDurationWithoutConsumingTheCounter() {
        var b=book(terms("a","apparel",0,6,6),terms("future","apparel",6,12,6));var a=new FinancialAccount("p",0,DATE);
        b.command("future","future",1,"ACCEPT",0,a,DATE);
        assertThatThrownBy(()->b.command("counter","a",1,"COUNTER_DURATION",0,a,DATE)).hasMessageContaining("overlaps");
        assertThat(b.offers().getFirst().negotiated()).isFalse();assertThat(b.receipt("counter")).isNull();
    }
}
