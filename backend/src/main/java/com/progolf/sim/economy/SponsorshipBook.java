package com.progolf.sim.economy;

import com.progolf.sim.core.Rng;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/** Career-owned commercial state. Periods are half-open career-turn coordinates; money is integer cents.
 * No I/O, wall clock, sporting mutation or equipment RNG. Existing gear payments retain source precision. */
public final class SponsorshipBook {
    public record Terms(String id, String brandId, String name, String sector, int start, int end,
                        int weeks, long annual, long signing, List<Goal> goals, boolean recoverable) {
        public Terms {
            goals = List.copyOf(goals);
            if (start < 0 || end <= start || weeks < 1 || annual < 0 || signing < 0
                    || (end-start) > 5*weeks) throw new IllegalArgumentException("Invalid contract period/money");
        }
    }
    public record Goal(String kind, String role, double target, long bonus) {}
    public record Offer(Terms terms, int revision, int deadline, String status, boolean negotiated, String predecessor) {}
    public record Progress(int events, int cuts, int wins, int ranking) {
        static Progress empty() { return new Progress(0,0,0,Integer.MAX_VALUE); }
    }
    public record Agreement(Terms terms, String status, String satisfaction, int warningTurn,
                            int lastReview, Progress progress, String predecessor, int renewals, String reason,
                            int reviewedEvents, int revision) {}
    public record Settlement(String type, long cents, int ledgerSequence, double sourceAmount) {
        public Settlement(String type,long cents,int ledgerSequence){this(type,cents,ledgerSequence,cents/100.0);}
    }
    public record Decision(String requestId, String payload, String outcome, String agreementId) {}
    public record Notice(String id, String text, int turn, boolean read) {}
    /** Historical commercial association only; World remains the authority for gear and its payments. */
    public record Endorsement(String id,String brandId,String mechanicalProfile,int startSeason,int endSeason,
                              double annual,double signing,String status,String reason) {}
    public record Snapshot(int rules, int sequence, List<Offer> offers, List<Agreement> agreements,
                           Map<String,Settlement> settlements, Map<String,Decision> decisions,
                           Set<String> issued, List<Notice> notices, double reliability,
                           String equipmentBrandId, String equipmentId, int lastBoundary,List<Endorsement> equipmentHistory) {
        public Snapshot(int rules,int sequence,List<Offer> offers,List<Agreement> agreements,Map<String,Settlement> settlements,
                        Map<String,Decision> decisions,Set<String> issued,List<Notice> notices,double reliability,
                        String equipmentBrandId,String equipmentId,int lastBoundary){
            this(rules,sequence,offers,agreements,settlements,decisions,issued,notices,reliability,equipmentBrandId,equipmentId,lastBoundary,List.of());
        }
    }
    private int sequence;
    private final Map<String,Offer> offers = new LinkedHashMap<>();
    private final Map<String,Agreement> agreements = new LinkedHashMap<>();
    private final Map<String,Settlement> settlements = new LinkedHashMap<>();
    private final Map<String,Decision> decisions = new LinkedHashMap<>();
    private final Set<String> issued = new LinkedHashSet<>();
    private final Map<String,Notice> notices = new LinkedHashMap<>();
    private final List<Endorsement> equipmentHistory=new ArrayList<>();
    public List<Endorsement> equipmentHistory(){return List.copyOf(equipmentHistory);}
    private double reliability;
    private int lastBoundary;
    private boolean notifications=true;
    public void notifications(boolean enabled){notifications=enabled;}
    private String equipmentBrandId, equipmentId;
    public Snapshot snapshot() { return new Snapshot(1,sequence,List.copyOf(offers.values()),List.copyOf(agreements.values()),
            Map.copyOf(settlements),Map.copyOf(decisions),Set.copyOf(issued),List.copyOf(notices.values()),reliability,equipmentBrandId,equipmentId,lastBoundary,List.copyOf(equipmentHistory)); }
    public static SponsorshipBook restore(Snapshot s) {
        if (s == null || s.rules()!=1) throw new IllegalArgumentException("Unsupported/missing commercial state");
        if(s.sequence()<0||s.lastBoundary()<0||!Double.isFinite(s.reliability())||Math.abs(s.reliability())>.2)
            throw new IllegalArgumentException("Invalid commercial continuation counters");
        var b=new SponsorshipBook(); b.sequence=s.sequence();
        s.offers().forEach(o->{if(o.revision<1||b.offers.put(o.terms.id,o)!=null
                ||!Set.of("OPEN","ACCEPTED","DECLINED","EXPIRED","WITHDRAWN","INCOMPATIBLE").contains(o.status))throw new IllegalArgumentException("Invalid offer identity/revision");});
        s.agreements().forEach(a->{if(a.revision<1||b.agreements.put(a.terms.id,a)!=null
                ||!Set.of("ACTIVE","PENDING","CLOSED").contains(a.status)
                ||!Set.of("Delighted","Satisfied","Neutral","Concerned","Dissatisfied").contains(a.satisfaction)
                ||a.progress.events<0||a.progress.cuts<0||a.progress.cuts>a.progress.events||a.reviewedEvents<0||a.reviewedEvents>a.progress.events)
            throw new IllegalArgumentException("Invalid agreement continuation");});
        for(var a:b.agreements.values())for(var other:b.agreements.values())if(a!=other&&!a.status.equals("CLOSED")&&!other.status.equals("CLOSED")
                &&a.terms.sector.equals(other.terms.sector)&&a.terms.start<other.terms.end&&other.terms.start<a.terms.end)
            throw new IllegalArgumentException("Conflicting saved sector reservations");
        b.settlements.putAll(s.settlements());
        b.decisions.putAll(s.decisions()); b.issued.addAll(s.issued()); s.notices().forEach(n->b.notices.put(n.id,n));
        b.reliability=s.reliability(); b.equipmentBrandId=s.equipmentBrandId();b.equipmentId=s.equipmentId();b.lastBoundary=s.lastBoundary();b.equipmentHistory.addAll(s.equipmentHistory());return b;
    }
    public double reliability(){return reliability;}
    public List<Offer> offers(){return List.copyOf(offers.values());}
    public List<Agreement> agreements(){return List.copyOf(agreements.values());}
    public List<Notice> notices(){return List.copyOf(notices.values());}
    public String equipmentBrandId(){return equipmentBrandId;}
    public String equipmentId(){return equipmentId;}
    public Decision receipt(String id){return decisions.get(id);}
    public boolean compatible(String sector,int start,int end){return agreements.values().stream().noneMatch(a->
            !a.status.equals("CLOSED") && a.terms.sector.equals(sector) && start<a.terms.end && a.terms.start<end);}
    public boolean transitionDue(int completed){return agreements.values().stream().anyMatch(a->a.status.equals("ACTIVE")&&a.terms.end>completed&&a.terms.end-completed<=2&&!issued.contains("transition/"+a.terms.id));}
    /** A simple alternative to renewal, offered before expiry without reserving or paying anything. */
    public void transitions(List<CommercialBrand> catalogue,String golfer,int completed,int weeks,double standing,Rng rng){
        for(var a:List.copyOf(agreements.values())) {
            if(!a.status.equals("ACTIVE")||a.terms.end<=completed||a.terms.end-completed>2||!issued.add("transition/"+a.terms.id))continue;
            renewal(a,catalogue,completed,weeks,standing);
            var alternatives=catalogue.stream().filter(b->b.sector().id().equals(a.terms.sector)&&!b.id().equals(a.terms.brandId)
                    &&standing+.25>=(5-b.tier())*.19).toList();
            if(alternatives.isEmpty()||rng.nextDouble()>.5)continue;
            var brand=alternatives.get((int)Math.floorMod(rng.nextLong(),alternatives.size()));
            int duration=1+(int)(rng.nextDouble()*5),start=a.terms.end,end=start+duration*weeks;
            if(!compatible(a.terms.sector,start,end))continue;
            long annual=rate(brand,standing);String id=golfer+"/commercial/"+(++sequence);
            var t=new Terms(id,brand.id(),brand.name(),brand.sector().id(),start,end,weeks,annual,fraction(annual,1,4),
                    List.of(new Goal("CUT_RATIO","EXPECTATION",.4+standing*.25,0),new Goal("WINS","INCENTIVE",1,fraction(annual,1,5))),true);
            offers.put(id,new Offer(t,1,start+1,"OPEN",false,null));notice("offer/"+id,"Future partnership opportunity: "+brand.name(),completed);
        }
    }
    private static long rate(CommercialBrand brand,double standing){return Math.round((EconomyConstants.COMMERCIAL_BASE_RETAINER+Math.pow(standing,3)*EconomyConstants.COMMERCIAL_STANDING_SCALE)*(0.4+(5-brand.tier())*0.2)*100);}
    private void renewal(Agreement a,List<CommercialBrand> catalogue,int completed,int weeks,double standing){
        var t=a.terms;
        int chance=a.satisfaction.equals("Delighted")?90:a.satisfaction.equals("Satisfied")?80:a.satisfaction.equals("Concerned")?30:60;
        if(a.satisfaction.equals("Dissatisfied")||Math.floorMod((t.id+"/renewal").hashCode(),100)>=chance){notice("nonrenewal/"+t.id,"No renewal expected: "+t.name,completed);return;}
        var brand=catalogue.stream().filter(b->b.id().equals(t.brandId)).findFirst().orElseThrow();
        // A new proposal reflects current market standing, with restrained movement from the prior terms.
        long market=rate(brand,standing);
        long annual=Math.max(fraction(t.annual,60,100),Math.min(fraction(t.annual,115,100),market));
        annual=fraction(annual,a.satisfaction.equals("Delighted")?110:a.satisfaction.equals("Concerned")?80:100,100);
        annual=fraction(annual,100+Math.min(3,a.renewals+Math.max(1,(t.end-t.start)/weeks)),100);
        String id=t.id+"/renewal";
        var nt=new Terms(id,t.brandId,t.name,t.sector,t.end,t.end+(t.end-t.start),weeks,annual,fraction(annual,1,4),t.goals,t.recoverable);
        offers.put(id,new Offer(nt,1,t.end+1,"OPEN",false,t.id));notice("offer/"+id,"Renewal opportunity: "+t.name,completed);
    }
    private void notice(String id,String text,int turn){if(notifications)notices.putIfAbsent(id,new Notice(id,text,turn,false));}
    public void acknowledge(){notices.replaceAll((id,n)->new Notice(id,n.text,n.turn,true));}
    private void reviewedOffer(String target){notices.replaceAll((id,n)->id.equals("offer/"+target)||id.equals("deadline/"+target)?new Notice(id,n.text,n.turn,true):n);}
    private static String reviewDate(int completed,int weeks){int last=Math.max(0,completed-1);return "end of Season "+(last/weeks+1)+", Week "+(last%weeks+1);}
    private static String marketCountry(String nationality){return switch(nationality){
        case "GBR","ENG","SCO","WAL","NIR"->"UK";case "ESP"->"Spain";case "FRA"->"France";
        case "GER"->"Germany";case "ITA"->"Italy";case "SWE"->"Sweden";case "AUS"->"Australia";
        case "JPN"->"Japan";case "KOR"->"South Korea";case "CAN"->"Canada";default->nationality;};}
    public static long fraction(long cents,int numerator,int denominator){
        return BigDecimal.valueOf(cents).multiply(BigDecimal.valueOf(numerator)).divide(BigDecimal.valueOf(denominator),0,RoundingMode.HALF_UP).longValueExact();
    }
    public void settle(FinancialAccount account,String key,TransactionType type,long cents,LocalDate date,String description){
        if(cents<0)throw new IllegalArgumentException("Negative settlement");
        var old=settlements.get(key);
        if(old!=null){if(!old.type.equals(type.name())||old.cents!=cents)throw new IllegalStateException("Settlement mismatch: "+key);return;}
        if(cents>0){if(type.isEarning())account.award(type,cents/100.0,date,description);else account.charge(type,cents/100.0,date,description);}
        settlements.put(key,new Settlement(type.name(),cents,account.ledgerSequence()));
    }
    /** Existing equipment values retain their original precision; no general-contract rounding policy. */
    public void settleEquipment(FinancialAccount account,String key,TransactionType type,double amount,LocalDate date,String description){
        if(!Double.isFinite(amount)||amount<0||!type.isEarning())throw new IllegalArgumentException("Invalid equipment settlement");
        var old=settlements.get(key);
        if(old!=null){if(!old.type.equals(type.name())||Double.compare(old.sourceAmount,amount)!=0)throw new IllegalStateException("Equipment settlement mismatch");return;}
        if(amount>0)account.award(type,amount,date,description);
        settlements.put(key,new Settlement(type.name(),Math.round(amount*100),account.ledgerSequence(),amount));
    }
    public void generate(List<CommercialBrand> catalogue,String golfer,int turn,int weeks,double standing,Rng rng,boolean milestone){
        generate(catalogue,golfer,turn,weeks,standing,rng,milestone,"");
    }
    public void generate(List<CommercialBrand> catalogue,String golfer,int turn,int weeks,double standing,Rng rng,boolean milestone,String nationality){
        String window=(milestone?"milestone/":"season/")+turn/weeks;
        if(!issued.add(window))return;
        long occupied=agreements.values().stream().filter(a->!a.status.equals("CLOSED")).count();
        // Availability only: no reduction to standing and no hard portfolio ceiling.
        if(occupied>0&&rng.nextDouble()>1.0/(1+occupied*.5))return;
        int limit=milestone?(rng.nextDouble()<.35+standing*.4?1:0):
                (rng.nextDouble()<.15+standing*.25?2:1);
        if(!milestone&&standing>.75&&rng.nextDouble()<.1)limit=3;
        var pool=new ArrayList<>(catalogue.stream().filter(b->b.sector()!=CommercialSector.GOLF_EQUIPMENT).toList());
        for(int i=pool.size()-1;i>0;i--)Collections.swap(pool,i,(int)Math.floorMod(rng.nextLong(),i+1));
        var sectors=new HashSet<String>(); int count=0;
        for(var brand:pool){
            if(count>=limit)break;
            int prestige=5-brand.tier();
            double geography=brand.origin().equalsIgnoreCase(marketCountry(nationality))?.025:0;
            if(standing+0.25<prestige*0.19 || rng.nextDouble()>0.35+0.6*standing+geography || !sectors.add(brand.sector().id()))continue;
            int start=turn;
            if(!compatible(brand.sector().id(),start,start+weeks))continue;
            int duration=1+(int)(rng.nextDouble()*5);
            long annual=rate(brand,standing);
            String id=golfer+"/commercial/"+(++sequence);
            var goals=List.of(new Goal("CUT_RATIO","EXPECTATION",0.4+standing*0.25,0),
                    new Goal("WINS","INCENTIVE",1,fraction(annual,1,5)));
            var t=new Terms(id,brand.id(),brand.name(),brand.sector().id(),start,start+duration*weeks,weeks,annual,fraction(annual,1,4),goals,true);
            offers.put(id,new Offer(t,1,turn+3,"OPEN",false,null));notice("offer/"+id,"New opportunity: "+brand.name(),turn);count++;
        }
    }
    public Decision command(String request,String target,int revision,String action,int turn,FinancialAccount account,LocalDate date){
        if(request==null||request.isBlank()||request.length()>120)throw new IllegalArgumentException("Request ID required");
        String payload=target+"/"+revision+"/"+action;
        var previous=decisions.get(request);
        if(previous!=null){if(!previous.payload.equals(payload))throw new IllegalArgumentException("Request ID payload conflict");return previous;}
        String agreementId=null;
        if(action.equals("ACKNOWLEDGE")){acknowledge();}
        else if(action.equals("RELEASE")){
            var a=agreements.get(target);if(a==null||a.status.equals("CLOSED"))throw new IllegalArgumentException("Agreement unavailable");
            if(revision!=a.revision)throw new IllegalArgumentException("Stale agreement revision");close(a,"VOLUNTARY",turn,account,date);agreementId=target;
        }else{
            var o=offers.get(target);
            if(o==null||!o.status.equals("OPEN")||turn>=o.deadline)throw new IllegalArgumentException("Offer expired/unavailable");
            if(o.revision!=revision)throw new IllegalArgumentException("Stale offer revision");
            if(action.equals("DECLINE"))offers.put(target,new Offer(o.terms,o.revision+1,o.deadline,"DECLINED",o.negotiated,o.predecessor));
            else if(action.startsWith("COUNTER_")){
                if(o.negotiated)throw new IllegalArgumentException("Only one counterproposal is permitted");
                if(!Set.of("COUNTER_MONEY","COUNTER_FLEXIBILITY","COUNTER_DURATION").contains(action))throw new IllegalArgumentException("Unknown negotiation choice");
                var t=o.terms;
                int proposedEnd=action.equals("COUNTER_DURATION")?t.start+(t.end-t.start>=5*t.weeks?4*t.weeks:Math.min(5*t.weeks,t.end-t.start+t.weeks)):t.end;
                int commencement=Math.max(turn,t.start);
                if(!compatible(t.sector,commencement,commencement+proposedEnd-t.start))throw new IllegalArgumentException("Alternative overlaps a signed sector commitment; choose another request");
                long draw=Math.floorMod((requestStable(target)+action).hashCode(),10);
                if(draw==0)offers.put(target,new Offer(t,o.revision+1,o.deadline,"WITHDRAWN",true,o.predecessor));
                else {
                    long annual=t.annual;int end=proposedEnd;var goals=t.goals;
                    switch(action){case "COUNTER_MONEY"->annual=fraction(annual,draw>4?110:103,100);
                        case "COUNTER_FLEXIBILITY"->goals=t.goals.stream().map(g->new Goal(g.kind,g.role,g.kind.equals("CUT_RATIO")?Math.max(.25,g.target-.1):g.target,g.bonus)).toList();
                        case "COUNTER_DURATION"->{} // feasible alternative period was calculated before response
                        default->throw new IllegalArgumentException("Unknown negotiation choice");}
                    var changed=new Terms(t.id,t.brandId,t.name,t.sector,t.start,end,t.weeks,annual,t.signing,goals,t.recoverable);
                    offers.put(target,new Offer(changed,o.revision+1,o.deadline,"OPEN",true,o.predecessor));
                }
            }else if(action.equals("ACCEPT")){
                var t=o.terms;int start=Math.max(turn,t.start);
                int shiftedEnd=start+(t.end-t.start);
                if(!compatible(t.sector,start,shiftedEnd))throw new IllegalArgumentException("Sector already reserved");
                if(start>=t.end)throw new IllegalArgumentException("Contract ended");
                if(start!=t.start)t=new Terms(t.id,t.brandId,t.name,t.sector,start,start+(t.end-t.start),t.weeks,t.annual,t.signing,t.goals,t.recoverable);
                int renewals=o.predecessor==null?0:agreements.get(o.predecessor).renewals+1;
                agreements.put(target,new Agreement(t,start<=turn?"ACTIVE":"PENDING","Neutral",-1,turn,Progress.empty(),o.predecessor,renewals,"",0,1));
                offers.put(target,new Offer(t,o.revision+1,o.deadline,"ACCEPTED",o.negotiated,o.predecessor));
                final Terms signed=t;
                offers.replaceAll((id,alternative)->alternative.status.equals("OPEN")&&alternative.terms.sector.equals(signed.sector)
                        &&alternative.terms.start<signed.end&&signed.start<alternative.terms.end
                        ?new Offer(alternative.terms,alternative.revision+1,alternative.deadline,"INCOMPATIBLE",alternative.negotiated,alternative.predecessor):alternative);
                if(start<=turn)settle(account,target+"/activation",TransactionType.SPONSORSHIP_SIGNING,t.signing,date,"Signing: "+t.name);
                agreementId=target;
            }else throw new IllegalArgumentException("Unknown commercial action");
        }
        String outcome="Decision applied";
        if(action.equals("ACCEPT")||action.equals("DECLINE"))reviewedOffer(target);
        if(action.startsWith("COUNTER_")){
            boolean withdrawn=offers.get(target).status.equals("WITHDRAWN");
            outcome=withdrawn?"Sponsor withdrew the offer":"Final sponsor response: review the revised terms";
            if(withdrawn)reviewedOffer(target);
        }
        offers.values().stream().filter(o->!o.status.equals("OPEN")).forEach(o->reviewedOffer(o.terms.id));
        var result=new Decision(request,payload,outcome,agreementId);decisions.put(request,result);return result;
    }
    private String requestStable(String target){return target;} // outcome never depends on caller retry ID
    public void result(long eventId,int turn,boolean cut,int position,int ranking){
        if(agreements.values().stream().noneMatch(a->a.status.equals("ACTIVE")&&turn>=a.terms.start&&turn<a.terms.end))return;
        if(!issued.add("result/"+eventId))return;
        result(turn,cut,position,ranking);
    }
    public void result(int turn,boolean cut,int position,int ranking){
        agreements.replaceAll((id,a)->{if(!a.status.equals("ACTIVE")||turn<a.terms.start||turn>=a.terms.end)return a;
            var p=a.progress;return new Agreement(a.terms,a.status,a.satisfaction,a.warningTurn,a.lastReview,
                    new Progress(p.events+1,p.cuts+(cut?1:0),p.wins+(position==1?1:0),ranking),a.predecessor,a.renewals,a.reason,a.reviewedEvents,a.revision+1);});
    }
    private boolean met(Goal g,Progress p){return switch(g.kind){case "WINS"->p.wins>=g.target;case "CUT_RATIO"->p.events>=2&&(double)p.cuts/p.events>=g.target;case "RANKING"->p.ranking<=g.target;default->false;};}
    /** Start-of-turn activation follows retirement/calendar rollover, using the commencement date. */
    public void activate(int turn,FinancialAccount account,LocalDate date){
        for(var a:List.copyOf(agreements.values()))if(a.status.equals("PENDING")&&turn>=a.terms.start){
            if(turn>=a.terms.end){close(a,"EXPIRED",turn,account,date);continue;}
            var t=a.terms;
            agreements.put(t.id,new Agreement(t,"ACTIVE",a.satisfaction,a.warningTurn,turn,Progress.empty(),a.predecessor,a.renewals,"",0,a.revision+1));
            settle(account,t.id+"/activation",TransactionType.SPONSORSHIP_SIGNING,t.signing,date,"Signing: "+t.name);
        }
    }
    public void boundary(int completed,int weeks,FinancialAccount account,LocalDate date){
        if(completed<=lastBoundary)return;
        for(var o:offers.values())if(o.status.equals("OPEN")&&completed==o.deadline-1)
            notice("deadline/"+o.terms.id,"Opportunity closes next turn: "+o.terms.name,completed);
        offers.replaceAll((id,o)->o.status.equals("OPEN")?new Offer(o.terms,o.revision+1,o.deadline,completed>=o.deadline?"EXPIRED":"OPEN",o.negotiated,o.predecessor):o);
        offers.values().stream().filter(o->!o.status.equals("OPEN")).forEach(o->reviewedOffer(o.terms.id));
        for(var a:new ArrayList<>(agreements.values())){
            if(a.status.equals("CLOSED"))continue;var t=a.terms;
            a=new Agreement(t,a.status,a.satisfaction,a.warningTurn,a.lastReview,a.progress,a.predecessor,a.renewals,a.reason,a.reviewedEvents,a.revision+1);agreements.put(t.id,a);
            if(a.status.equals("PENDING"))continue;
            if(completed<t.start)continue;
            boolean year=completed%weeks==0, end=completed>=t.end;
            if(completed-a.lastReview>=Math.max(3,weeks/2)||year||end){
                boolean assess=a.progress.events>=2&&a.progress.events>a.reviewedEvents;
                var progress=a.progress;
                boolean good=t.goals.stream().filter(g->g.role.equals("EXPECTATION")).allMatch(g->met(g,progress));
                String state=a.satisfaction;int warning=a.warningTurn;
                if(assess){if(good){state=a.progress.wins>0?"Delighted":"Satisfied";warning=-1;
                        notices.replaceAll((id,n)->id.startsWith("concern/"+t.id+"/")||id.startsWith("warning/"+t.id+"/")?new Notice(id,n.text,n.turn,true):n);}
                    else if(warning<0){state="Concerned";warning=completed;notice("concern/"+t.id+"/"+completed,"Concern: "+t.name+" — cut expectation below target. Improve results before the next review, no earlier than "+reviewDate(completed+Math.max(3,weeks/2),weeks)+". Missing opportunities defer consequences.",completed);}
                    else if(completed-warning>=3){state="Dissatisfied";if(!a.satisfaction.equals("Dissatisfied"))notice("warning/"+t.id+"/"+completed,"Warning: "+t.name+" — improve cut results. A further failed review with new opportunities, no earlier than "+reviewDate(completed+Math.max(3,weeks/2),weeks)+", may permit termination. No signing recovery for performance termination.",completed);}}
                if(year||end){accrue(a,completed,account,date);for(int i=0;i<t.goals.size();i++){var g=t.goals.get(i);if(g.role.equals("INCENTIVE")&&met(g,a.progress))settle(account,t.id+"/bonus/"+((completed-1)/weeks)+"/"+i,TransactionType.SPONSORSHIP_BONUS,g.bonus,date,"Bonus: "+t.name);}}
                var next=new Agreement(t,a.status,state,warning,completed,year&&!end?Progress.empty():a.progress,a.predecessor,a.renewals,"",year&&!end?0:a.progress.events,a.revision);agreements.put(t.id,next);
                reliability=Math.max(-.2,Math.min(.2,reliability+(assess?(good?.01:-.01):0)));
                if(!end&&a.satisfaction.equals("Dissatisfied")&&state.equals("Dissatisfied")&&completed-a.lastReview>=3&&assess){close(next,"PERFORMANCE",completed,account,date);continue;}
                a=next;
            }
            if(completed>=t.end){close(a,"EXPIRED",t.end,account,date);continue;}
        }
        lastBoundary=completed;
    }
    private void accrue(Agreement a,int boundary,FinancialAccount account,LocalDate date){
        var t=a.terms;int last=Math.min(boundary,t.end);if(last<=t.start)return;
        for(int season=t.start/t.weeks;season<=(last-1)/t.weeks;season++){
            int n=Math.max(0,Math.min(last,(season+1)*t.weeks)-Math.max(t.start,season*t.weeks));
            settle(account,t.id+"/retainer/"+season,TransactionType.SPONSORSHIP_INCOME,fraction(t.annual,n,t.weeks),date,"Retainer: "+t.name);
        }
    }
    public long recovery(String id,int turn){var a=agreements.get(id);if(a==null||!a.status.equals("ACTIVE")||!a.terms.recoverable)return 0;return fraction(a.terms.signing,Math.min(a.terms.end-a.terms.start,Math.max(0,a.terms.end-turn)),a.terms.end-a.terms.start);}
    public long earnedRetainer(String id,int turn){
        var a=agreements.get(id);if(a==null||!a.status.equals("ACTIVE"))return 0;
        var t=a.terms;int last=Math.min(turn,t.end);long total=0;
        for(int season=t.start/t.weeks;season<=(last-1)/t.weeks;season++) {
            if(settlements.containsKey(id+"/retainer/"+season))continue;
            int n=Math.max(0,Math.min(last,(season+1)*t.weeks)-Math.max(t.start,season*t.weeks));
            total+=fraction(t.annual,n,t.weeks);
        }
        return total;
    }
    public long earnedBonus(String id,int turn){
        var a=agreements.get(id);if(a==null||!a.status.equals("ACTIVE"))return 0;long total=0;
        for(int i=0;i<a.terms.goals.size();i++){var g=a.terms.goals.get(i);
            String key=id+"/bonus/"+(Math.max(a.terms.start,turn-1)/a.terms.weeks)+"/"+i;
            if(g.role.equals("INCENTIVE")&&met(g,a.progress)&&!settlements.containsKey(key))total+=g.bonus;
        }return total;
    }
    public void close(Agreement a,String reason,int turn,FinancialAccount account,LocalDate date){
        if(agreements.get(a.terms.id).status.equals("CLOSED"))return;
        if(a.status.equals("ACTIVE")){
            accrue(a,turn,account,date);
            for(int i=0;i<a.terms.goals.size();i++){var g=a.terms.goals.get(i);if(g.role.equals("INCENTIVE")&&met(g,a.progress))settle(account,a.terms.id+"/bonus/"+(Math.max(a.terms.start,turn-1)/a.terms.weeks)+"/"+i,TransactionType.SPONSORSHIP_BONUS,g.bonus,date,"Bonus: "+a.terms.name);}
            if(reason.equals("VOLUNTARY")||reason.equals("BREACH"))settle(account,a.terms.id+"/recovery",TransactionType.COMMERCIAL_RECOVERY,recovery(a.terms.id,turn),date,"Unearned signing recovery: "+a.terms.name);
        }
        agreements.put(a.terms.id,new Agreement(a.terms,"CLOSED",a.satisfaction,a.warningTurn,a.lastReview,a.progress,a.predecessor,a.renewals,reason,a.reviewedEvents,a.revision+1));
        notice("closed/"+a.terms.id,"Agreement closed: "+a.terms.name+" ("+reason+")",turn);
    }
    public void retire(int turn,FinancialAccount account,LocalDate date){for(var a:new ArrayList<>(agreements.values()))if(!a.status.equals("CLOSED"))close(a,"RETIREMENT",turn,account,date);}
    public void equipment(String id,String brand,String profile,int start,int end,double annual,double signing){
        equipmentId=id;equipmentBrandId=brand;
        if(equipmentHistory.stream().noneMatch(e->e.id.equals(id)))equipmentHistory.add(new Endorsement(id,brand,profile,start,end,annual,signing,"ACTIVE",""));
    }
    public void endEquipment(String reason){
        equipmentHistory.replaceAll(e->e.id.equals(equipmentId)&&e.status.equals("ACTIVE")?new Endorsement(e.id,e.brandId,e.mechanicalProfile,e.startSeason,e.endSeason,e.annual,e.signing,"CLOSED",reason):e);
    }
    public void receipt(Decision receipt){decisions.put(receipt.requestId(),receipt);}
}
