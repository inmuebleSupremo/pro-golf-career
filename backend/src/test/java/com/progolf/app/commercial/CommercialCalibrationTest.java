package com.progolf.app.commercial;

import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.core.*;
import com.progolf.sim.economy.*;
import com.progolf.sim.player.*;
import com.progolf.sim.world.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;

/** Bounded diagnostics, not fixed income-band acceptance tests. Seeds and all cohort sizes are printed. */
class CommercialCalibrationTest {
    static final List<CommercialBrand> BRANDS=new ArrayList<>(CommercialResources.bundled().brands().values());
    @Test void fiveSeasonCommercialCohortsIncludeDeclineLossRecoveryAndEquipmentIncome() {
        String[] names={"emerging","established-development","promoted-pro","established-pro","elite","loss-recovery","passive"};
        double[] standing={.05,.2,.4,.6,.9,.6,.2};
        for(int cohort=0;cohort<names.length;cohort++) {
            var incomes=new ArrayList<Double>();var portfolios=new ArrayList<Integer>();var tiers=new TreeMap<Integer,Integer>();int offers=0,closed=0,warnings=0,renewals=0;long started=System.nanoTime();
            for(int seed=1001;seed<=1032;seed++) {
                var a=new FinancialAccount("cohort-"+seed,50000,LocalDate.of(2026,1,1));var b=a.commercial();int peak=0;
                for(int k=0;k<150;k++) {
                    int year=k/30;double s=cohort==5?(year==1||year==2?.05:.6):standing[cohort];
                    if(k%30==0)b.generate(BRANDS,a.golferId(),k,30,s,new SplitMix64Rng(seed*100L+year),false);
                    if(cohort!=6)for(var o:b.offers())if(o.status().equals("OPEN")&&k<o.deadline()&&b.compatible(o.terms().sector(),Math.max(k,o.terms().start()),Math.max(k,o.terms().start())+o.terms().end()-o.terms().start()))
                        b.command("auto/"+o.terms().id(),o.terms().id(),o.revision(),"ACCEPT",k,a,LocalDate.of(2026+year,1,1));
                    // Injury cohort has a season with no results. Result-free periods are not failed obligations.
                    if(k%2==0&&!(cohort==5&&year==2))b.result(k,s>=.2,(s>.7&&k%20==0)?1:20,(int)(1000*(1-s)));
                    b.boundary(k+1,30,a,LocalDate.of(2026+year,1,1));
                    b.activate(k+1,a,LocalDate.of(2026+year,1,1));
                    if(b.transitionDue(k+1))b.transitions(BRANDS,a.golferId(),k+1,30,s,new SplitMix64Rng(seed*10000L+k));
                    peak=Math.max(peak,(int)b.agreements().stream().filter(c->c.status().equals("ACTIVE")).count());
                    if(k%30==29) {
                        a.charge(TransactionType.TRAVEL,12000,LocalDate.of(2026+year,1,1),"fixture expense");
                        if(cohort!=6)b.settleEquipment(a,"equipment/retainer/"+year,TransactionType.SPONSORSHIP_INCOME,90000,LocalDate.of(2026+year,1,1),"existing equipment fixture");
                    }
                }
                incomes.add(a.sponsorshipIncome()/5);portfolios.add(peak);offers+=b.offers().size();closed+=b.agreements().stream().filter(c->c.status().equals("CLOSED")).count();
                warnings+=b.notices().stream().filter(n->n.id().startsWith("warning/")).count();renewals+=b.agreements().stream().filter(c->c.predecessor()!=null).count();
                b.agreements().forEach(c->tiers.merge(CommercialResources.bundled().find(c.terms().brandId()).orElseThrow().tier(),1,Integer::sum));
                assertThat(b.agreements().stream().filter(c->c.status().equals("ACTIVE")).map(c->c.terms().sector()).distinct().count()).isEqualTo(b.agreements().stream().filter(c->c.status().equals("ACTIVE")).count());
                assertThat(a.availableFunds()).isCloseTo(50000+a.careerEarnings()-a.careerExpenses(),within(.001));
            }
            Collections.sort(incomes);Collections.sort(portfolios);
            System.out.printf(Locale.ROOT,"COHORT %s seeds=1001..1032 seasons=5 annualCommercialP10/50/90=%.2f/%.2f/%.2f peakPortfolioP10/50/90=%d/%d/%d offers=%d closures=%d warnings=%d renewals=%d tiers=%s ms=%.2f%n",names[cohort],incomes.get(3),incomes.get(16),incomes.get(28),portfolios.get(3),portfolios.get(16),portfolios.get(28),offers,closed,warnings,renewals,tiers,(System.nanoTime()-started)/1e6);
        }
    }
    @Test void realWorldEconomicAndPerformancePairsIncludePassivePlayerAndActualDebtRules() throws Exception {
        for(long seed:new long[]{1201,1202,1203}) {
            var config=new WorldConfig(16,3,1,8,2,0,0);
            var control=World.create(seed,config);var enabled=World.create(seed,config);
            String p=enabled.createPlayer("Passive","Cohort",Nationality.USA,20,Archetype.ALL_ROUNDER);
            control.createPlayer("Passive","Cohort",Nationality.USA,20,Archetype.ALL_ROUNDER);
            var sporting=enabled.snapshot().golfers();enabled.commercialCatalogue(BRANDS,true);
            assertThat(enabled.snapshot().golfers()).isEqualTo(sporting);
            // Catalog activation after player selection never auto-accepts the human's general offers.
            assertThat(enabled.playerCommercial().agreements()).isEmpty();
            long baseStart=System.nanoTime();for(int year=0;year<3;year++)control.advanceSeason();long base=System.nanoTime()-baseStart;
            long onStart=System.nanoTime();int debtTurns=0;
            for(int k=0;k<9;k++){enabled.advanceWeek();while(enabled.hasPendingPlayerEvent()){enabled.playerEvent().simEvent();enabled.completePlayerEvent();}if(enabled.financialAccountOf(p).availableFunds()<0)debtTurns++;}
            long on=System.nanoTime()-onStart;
            var a=enabled.financialAccountOf(p);
            assertThat(a.sponsorshipIncome()).isZero();assertThat(enabled.currentSeason()).isEqualTo(4);
            double aiIncome=enabled.activeGolferIds().stream().filter(id->!id.equals(p)).mapToDouble(id->enabled.financialAccountOf(id).sponsorshipIncome()).average().orElse(0);
            double aiPrize=enabled.activeGolferIds().stream().filter(id->!id.equals(p)).mapToDouble(id->enabled.financialAccountOf(id).tournamentEarnings()).average().orElse(0);
            long aiBagsChanged=enabled.activeGolferIds().stream().filter(id->!id.equals(p)&&control.careerOf(id)!=null).filter(id->!enabled.tournamentLoadoutOf(id).equals(control.tournamentLoadoutOf(id))).count();
            double controlPrize=control.activeGolferIds().stream().filter(id->!id.equals(p)).mapToDouble(id->control.financialAccountOf(id).tournamentEarnings()).average().orElse(0);
            double spending=enabled.activeGolferIds().stream().filter(id->!id.equals(p)).mapToDouble(id->enabled.financialAccountOf(id).careerExpenses()).average().orElse(0);
            double controlSpending=control.activeGolferIds().stream().filter(id->!id.equals(p)).mapToDouble(id->control.financialAccountOf(id).careerExpenses()).average().orElse(0);
            var mapper=com.fasterxml.jackson.databind.json.JsonMapper.builder().findAndAddModules().addModule(new com.progolf.app.persistence.SimSnapshotModule()).build();
            System.out.printf(Locale.ROOT,"WORLD_COMPARISON seed=%d controlAIPrize=%.2f enabledAIPrize=%.2f controlAISpend=%.2f enabledAISpend=%.2f controlSnapshotBytes=%d enabledSnapshotBytes=%d%n",seed,controlPrize,aiPrize,controlSpending,spending,mapper.writeValueAsBytes(control.snapshot()).length,mapper.writeValueAsBytes(enabled.snapshot()).length);
            System.out.printf(Locale.ROOT,"WORLD seed=%d population=16 seasons=3 passivePrize=%.2f passiveCommercial=%.2f passiveExpenses=%.2f passiveFunds=%.2f debtBoundaries=%d/9 AImeanCommercial=%.2f AImeanPrize=%.2f AIbagsChanged=%d controlMs=%.2f commercialMs=%.2f%n",seed,a.tournamentEarnings(),a.sponsorshipIncome(),a.careerExpenses(),a.availableFunds(),debtTurns,aiIncome,aiPrize,aiBagsChanged,base/1e6,on/1e6);
        }
    }
}
