"use client";

import Link from "next/link";
import { SpokeShell, SpokeEmpty, useSpokeGate } from "@/components/career/spoke";
import { useCommercial } from "@/lib/api/commercial";
import { useCareerOverview, usePlayerProfile } from "@/lib/api/queries";
import { formatCommercialMoney as formatMoney } from "@/lib/commercial/money";
import { commercialOutcomeLabel } from "@/lib/commercial/presentation";

type SeasonStat = {
  season: number;
  events: number;
  wins: number;
  earnings: number;
};
/** Finances spoke: available funds, career earnings, and a per-season earnings ledger. */
export function FinancesView({ id }: { id: string }) {
  const query = usePlayerProfile(id);
  const commercial = useCommercial(id);
  const f = commercial.data?.commercialOverview.finance;
  const overview = useCareerOverview(id);
  const gate = useSpokeGate(query);
  if (gate) return gate;

  const profile = query.data?.playerProfile ?? null;
  const seasons: SeasonStat[] = overview.data?.playerSeasonStats ?? [];

  if (!profile) {
    return (
      <SpokeShell title="Finances">
        <SpokeEmpty>No golfer is assigned to this career.</SpokeEmpty>
      </SpokeShell>
    );
  }

  return (
    <SpokeShell title="Finances" description="What you’ve earned and what you can spend.">
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <FigureCard
          label="Available funds"
          value={formatMoney(f?.balance ?? profile.availableFunds)}
          accent
        />
        <FigureCard
          label="Sporting income received (career)"
          value={formatMoney(f?.sporting ?? profile.careerEarnings)}
        />
        {f ? (
          <>
            <FigureCard
              label="Sponsorship income received (gross, career)"
              value={formatMoney(f.commercial)}
            />
            <FigureCard
              label="Sponsorship income less recoveries (career)"
              value={formatMoney(f.commercialNet)}
            />
            <FigureCard
              label="Total income received (career, excludes opening funds)"
              value={formatMoney(f.income)}
            />
            <FigureCard
              label="Total expenditure (career, includes recoveries)"
              value={formatMoney(f.expenditure)}
            />
          </>
        ) : null}
      </div>
      <p className="text-muted-foreground text-sm">
        These are payments received and expenses recorded, not annual contract rates or future
        payments. Sponsorship receipts include general and equipment deals. Opening funds are not
        income. Sporting records remain prize-money only.
      </p>
      <p className="text-muted-foreground text-sm">
        See active annual rates and signed future agreements in{" "}
        <Link className="text-info underline" href={`/career/${id}/sponsorships`}>
          Sponsorships
        </Link>
        , and separate equipment payment terms in{" "}
        <Link className="text-info underline" href={`/career/${id}/equipment`}>
          Equipment
        </Link>
        . Recoveries reduce funds and count as expenditure; the net sponsorship figure also shows
        their effect, without deducting them twice from your balance.
      </p>
      {commercial.isError ? (
        <p role="alert">Commercial financial reporting could not be loaded.</p>
      ) : null}
      {f ? (
        <details>
          <summary className="cursor-pointer text-sm underline">
            Latest 100 transactions · signing-payment recoveries {formatMoney(f.recoveries)}
          </summary>
          <ul className="divide-divider divide-y text-sm">
            {[...f.ledger].reverse().map((e) => (
              <li key={e.sequence} className="flex flex-wrap justify-between gap-3 py-3">
                <span className="min-w-0 break-words">
                  {e.date} · {e.description} · {commercialOutcomeLabel(e.type)}
                </span>
                <span className="font-mono break-words tabular-nums">
                  Payment / charge {formatMoney(e.amount)} · funds after transaction{" "}
                  {formatMoney(e.balance)}
                </span>
              </li>
            ))}
          </ul>
        </details>
      ) : null}

      <section className="flex flex-col gap-4">
        <h2 className="text-muted-foreground text-[0.6875rem] font-bold tracking-[0.12em] uppercase">
          Sporting earnings by season
        </h2>
        {seasons.length === 0 ? (
          <SpokeEmpty>No prize money yet — earnings appear once you’ve played.</SpokeEmpty>
        ) : (
          <ul className="divide-divider border-border bg-surface flex flex-col divide-y overflow-hidden rounded-lg border">
            {[...seasons].reverse().map((s) => (
              <li key={s.season} className="flex items-center justify-between gap-4 px-5 py-4">
                <div className="flex min-w-0 flex-col gap-1">
                  <span className="font-medium">Season {s.season}</span>
                  <span className="text-muted-foreground text-sm">
                    {s.events} {s.events === 1 ? "event" : "events"} · {s.wins}{" "}
                    {s.wins === 1 ? "win" : "wins"}
                  </span>
                </div>
                <span className="text-foreground shrink-0 font-mono tabular-nums">
                  {formatMoney(s.earnings)}
                </span>
              </li>
            ))}
          </ul>
        )}
      </section>
    </SpokeShell>
  );
}

function FigureCard({ label, value, accent }: { label: string; value: string; accent?: boolean }) {
  return (
    <div className="border-border from-surface-elevated to-surface flex flex-col gap-2 rounded-xl border bg-gradient-to-b p-5 shadow-[var(--shadow-md)]">
      <span className="text-muted-foreground text-[0.6875rem] font-bold tracking-[0.12em] uppercase">
        {label}
      </span>
      <span
        className={`text-[2rem] leading-none font-bold tracking-[-0.03em] break-words tabular-nums ${accent ? "text-info" : ""}`}
      >
        {value}
      </span>
    </div>
  );
}
