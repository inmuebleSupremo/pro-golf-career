package com.progolf.app.api.dto;

import com.progolf.sim.economy.SponsorshipBook;
import java.util.List;

/** Explicit currency-unit projections; integer minor units remain authoritative in the engine. */
public record CommercialDto(int turn, int weeks, double standing, boolean checkpointPending,
        boolean decisionsAvailable, List<Offer> offers, List<Agreement> agreements,
        List<Notice> notices, Finance finance, String equipmentBrandId,List<Endorsement> equipmentHistory) {
    public record Endorsement(String id,String brandId,String mechanicalProfile,int startSeason,int endSeason,
                              double annual,double signing,String status,String reason) {}
    public record Goal(String kind, String role, double target, double bonus) {}
    public record Terms(String id, String brandId, String name, String sector, int start, int end,
                        int weeks, double annual, double signing, List<Goal> goals, boolean recoverable) {
        public static Terms of(SponsorshipBook.Terms t) {
            return new Terms(t.id(),t.brandId(),t.name(),t.sector(),t.start(),t.end(),t.weeks(),
                    t.annual()/100.0,t.signing()/100.0,t.goals().stream().map(g ->
                    new Goal(g.kind(),g.role(),g.target(),g.bonus()/100.0)).toList(),t.recoverable());
        }
    }
    public record Offer(Terms terms, int revision, int deadline, String status, boolean negotiated, String predecessor) {}
    public record Agreement(Terms terms, int revision, String status, String satisfaction, int warningTurn,
            int events, int cuts, int wins, int renewals, String reason, double releaseRecovery,
            double releaseEarned, double releaseBonus) {}
    public record Notice(String id, String text, int turn, boolean read) {}
    public record Entry(int sequence, String date, String type, double amount, double balance, String description) {}
    public record Finance(double sporting, double commercial, double commercialNet, double recoveries,
                          double income, double expenditure, double balance, List<Entry> ledger) {}
    public record Outcome(String requestId, String status, String message) {}
    public record Checkpoint(boolean checkpointPending) {}
}
