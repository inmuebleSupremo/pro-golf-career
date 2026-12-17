"use client";
import { useState } from "react";
import Link from "next/link";
import { BrandLogo } from "@/components/app/brand-logo";
import { Button } from "@/components/ui/button";
import { SpokeEmpty, SpokeShell, useSpokeGate } from "@/components/career/spoke";
import {
  useCommercial,
  useCommercialCheckpoint,
  useCommercialDecision,
  useRetryCommercial,
} from "@/lib/api/commercial";
import { formatCommercialMoney as formatMoney } from "@/lib/commercial/money";
import type { CommercialOverviewQuery } from "@/lib/graphql/generated/graphql";

type Data = CommercialOverviewQuery["commercialOverview"];
type Terms = Data["offers"][number]["terms"];
export function commercialDate(turn: number, weeks: number) {
  return `Season ${Math.floor(turn / weeks) + 1}, Week ${(turn % weeks) + 1}`;
}
export function CommercialCheckpointNotice({ id }: { id: string }) {
  const q = useCommercialCheckpoint(id);
  const retry = useRetryCommercial(id);
  if (!q.data?.commercialCheckpoint.checkpointPending) return null;
  return (
    <div role="alert" className="border-warning text-warning rounded-lg border p-4">
      <p>
        A commercial change is applied in memory but its checkpoint is unconfirmed. Further career
        changes are blocked. Retry saving or reload the last saved career.
      </p>
      <Button variant="secondary" disabled={retry.isPending} onClick={() => retry.mutate()}>
        Retry checkpoint
      </Button>
      {retry.data ? <p role="status">{retry.data.retryCommercialCheckpoint.message}</p> : null}
      {retry.isError ? <p>{retry.error.message}</p> : null}
    </div>
  );
}
export function CommercialSummary({ id }: { id: string }) {
  const q = useCommercial(id);
  const d = q.data?.commercialOverview;
  if (!d) return null;
  return (
    <p className="text-muted-foreground text-sm">
      <Link className="text-info underline" href={`/career/${id}/sponsorships`}>
        Sponsorships
      </Link>{" "}
      · {d.agreements.filter((a) => a.status === "ACTIVE").length} active partnerships ·{" "}
      {d.notices.filter((n) => !n.read).length} developments to review
    </p>
  );
}
export function SponsorshipsView({ id }: { id: string }) {
  const query = useCommercial(id);
  const decide = useCommercialDecision(id);
  const [release, setRelease] = useState<string | null>(null);
  const gate = useSpokeGate(query);
  if (gate) return gate;
  const d = query.data?.commercialOverview;
  if (!d) return null;
  const active = d.agreements.filter((a) => a.status !== "CLOSED");
  const opportunities = d.offers.filter((o) => o.status === "OPEN");
  const history = d.agreements.filter((a) => a.status === "CLOSED");
  const busy = decide.isPending || !d.decisionsAvailable;
  function act(targetId: string, revision: number, action: string) {
    decide.mutate({ targetId, revision, action });
  }
  const annual = active
    .filter((a) => a.status === "ACTIVE")
    .reduce((n, a) => n + a.terms.annual, 0);
  return (
    <SpokeShell
      title="Sponsorships"
      description="Your commercial partnerships. Opportunities are optional; your golfing career comes first."
    >
      <section aria-label="Commercial overview" className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <Figure
          label="Commercial standing"
          value={d.standing >= 0.7 ? "Leading" : d.standing >= 0.35 ? "Established" : "Developing"}
        />
        <Figure
          label="Active general partnerships"
          value={String(active.filter((a) => a.status === "ACTIVE").length)}
        />
        <Figure label="Annual contracted general retainer" value={formatMoney(annual)} />
      </section>
      <p className="text-muted-foreground text-sm">
        One personal partner per sector. Equipment endorsements remain in{" "}
        <Link className="text-info underline" href={`/career/${id}/equipment`}>
          Equipment
        </Link>
        ; actual payments and all income appear in{" "}
        <Link className="text-info underline" href={`/career/${id}/finances`}>
          Finance
        </Link>
        . Partial seasons pay proportionately, whether you play or skip events.
      </p>
      {!d.decisionsAvailable && !d.checkpointPending ? (
        <p role="status">Complete your current event before making commercial decisions.</p>
      ) : null}
      {decide.isError ? (
        <p role="alert" className="text-destructive">
          {decide.error.message} Refresh the current terms before retrying.
        </p>
      ) : null}
      {decide.data ? <p role="status">{decide.data.message}</p> : null}
      {d.notices.some((n) => !n.read) ? (
        <section className="flex flex-col gap-3" aria-label="Commercial developments">
          <h2 className="text-lg font-semibold">Developments requiring attention</h2>
          <ul className="text-sm">
            {d.notices
              .filter((n) => !n.read)
              .map((n) => (
                <li className="py-1" key={n.id}>
                  {n.text}
                </li>
              ))}
          </ul>
          <Button
            variant="secondary"
            disabled={busy}
            onClick={() => act("notices", 1, "ACKNOWLEDGE")}
          >
            Mark developments reviewed
          </Button>
        </section>
      ) : null}
      <section className="flex flex-col gap-4">
        <h2 className="text-lg font-semibold">Active agreements and future commitments</h2>
        {!active.length ? (
          <SpokeEmpty>
            No general agreements. You can continue playing without accepting any.
          </SpokeEmpty>
        ) : (
          active.map((a) => (
            <article
              key={a.terms.id}
              className="border-border bg-surface flex min-w-0 flex-col gap-3 rounded-xl border p-5"
            >
              <BrandLogo
                brandId={a.terms.brandId}
                format="horizontal"
                className="bg-foreground text-background max-w-48 rounded-lg p-2"
              />
              <h3 className="font-semibold break-words">{a.terms.name}</h3>
              <p>
                {a.status === "PENDING" ? "Future commitment" : a.satisfaction} ·{" "}
                {a.terms.sector.replaceAll("-", " ")}
              </p>
              <TermsDetails t={a.terms} />
              <p className="text-muted-foreground text-sm">
                Current assessment period: {a.events} completed results, {a.cuts} cuts, {a.wins}{" "}
                wins.{" "}
                {a.events < 2
                  ? "Expectations remain unassessed until sufficient opportunities have been completed."
                  : "Reviews allow time to recover before consequences."}
              </p>
              <details>
                <summary className="cursor-pointer text-sm underline">
                  Early release and settlement
                </summary>
                <p className="my-3 text-sm">
                  Earned retainer {formatMoney(a.releaseEarned)}; achieved bonuses{" "}
                  {formatMoney(a.releaseBonus)}; unearned signing recovery{" "}
                  {formatMoney(a.releaseRecovery)}. Net settlement{" "}
                  {formatMoney(a.releaseEarned + a.releaseBonus - a.releaseRecovery)}. A future
                  commitment closes without payment. Gear endorsements keep their separate existing
                  terms.
                </p>
                {release === a.terms.id ? (
                  <div className="flex flex-wrap gap-3">
                    <Button
                      disabled={busy}
                      onClick={() => {
                        act(a.terms.id, a.revision, "RELEASE");
                        setRelease(null);
                      }}
                    >
                      Confirm release and settlement
                    </Button>
                    <Button variant="secondary" onClick={() => setRelease(null)}>
                      Cancel
                    </Button>
                  </div>
                ) : (
                  <Button
                    variant="secondary"
                    disabled={busy}
                    onClick={() => setRelease(a.terms.id)}
                  >
                    Review release
                  </Button>
                )}
              </details>
            </article>
          ))
        )}
        {d.equipmentBrandId ? (
          <p className="text-sm">
            Your equipment sector is occupied by{" "}
            <BrandLogo
              brandId={d.equipmentBrandId}
              format="horizontal"
              className="bg-foreground text-background max-w-48 rounded-lg p-2"
            />
            . Manage its unchanged gear benefits in Equipment.
          </p>
        ) : null}
      </section>
      <section className="flex flex-col gap-4">
        <h2 className="text-lg font-semibold">Opportunities and renewals</h2>
        {!opportunities.length ? (
          <SpokeEmpty>
            No open general opportunities. New offers may arrive at seasonal boundaries or
            significant milestones.
          </SpokeEmpty>
        ) : (
          opportunities.map((o) => (
            <article
              key={o.terms.id}
              className="border-border bg-surface flex min-w-0 flex-col gap-3 rounded-xl border p-5"
            >
              <BrandLogo
                brandId={o.terms.brandId}
                format="horizontal"
                className="bg-foreground text-background max-w-48 rounded-lg p-2"
              />
              <h3 className="font-semibold break-words">
                {o.predecessor ? "Renewal: " : ""}
                {o.terms.name}
              </h3>
              <p className="text-sm">
                Respond before {commercialDate(o.deadline, d.weeks)}.{" "}
                {o.negotiated
                  ? "Final sponsor response — no further counters."
                  : "Accept directly, decline or request one alternative."}
              </p>
              <TermsDetails
                t={{
                  ...o.terms,
                  start: Math.max(d.turn, o.terms.start),
                  end: Math.max(d.turn, o.terms.start) + (o.terms.end - o.terms.start),
                }}
              />
              <div className="flex flex-wrap gap-3">
                <Button disabled={busy} onClick={() => act(o.terms.id, o.revision, "ACCEPT")}>
                  Accept {o.terms.name}
                </Button>
                <Button
                  variant="secondary"
                  disabled={busy}
                  onClick={() => act(o.terms.id, o.revision, "DECLINE")}
                >
                  Decline
                </Button>
              </div>
              {!o.negotiated ? (
                <details>
                  <summary className="cursor-pointer text-sm underline">
                    Optional negotiation
                  </summary>
                  <p className="my-3 text-sm">
                    Choose one request. The sponsor may improve the alternative, make a final
                    counter or withdraw. Reloading does not change the response.
                  </p>
                  <div className="flex flex-wrap gap-3">
                    {[
                      ["MONEY", "Improved finances"],
                      ["FLEXIBILITY", "More flexibility"],
                        ["DURATION", "Different duration"],
                    ].map(([key, label]) => (
                      <Button
                        variant="secondary"
                        key={key}
                        disabled={busy}
                        onClick={() => act(o.terms.id, o.revision, `COUNTER_${key}`)}
                      >
                        {label}
                      </Button>
                    ))}
                  </div>
                </details>
              ) : null}
            </article>
          ))
        )}
      </section>
      <section className="flex flex-col gap-3">
        <h2 className="text-lg font-semibold">Commercial history</h2>
        {d.equipmentHistory
          ?.filter((e) => e.status === "CLOSED")
          .map((e) => (
            <details className="border-border rounded-lg border p-4" key={e.id}>
              <summary className="cursor-pointer">Equipment endorsement · {e.reason}</summary>
              <BrandLogo
                brandId={e.brandId}
                format="horizontal"
                className="bg-foreground text-background max-w-48 rounded-lg p-2"
              />
              <p className="text-sm">
                Equipment profile: {e.mechanicalProfile} · Seasons {e.startSeason}–{e.endSeason}.
                Original annual retainer {formatMoney(e.annual)}; signing {formatMoney(e.signing)}.
                Payments are recorded in Finance; inventory and loadout retain their own identities.
              </p>
            </details>
          ))}
        {!history.length ? (
          <SpokeEmpty>No concluded general agreements.</SpokeEmpty>
        ) : (
          history.map((a) => (
            <details key={a.terms.id} className="border-border rounded-lg border p-4">
              <summary className="cursor-pointer">
                {a.terms.name} · {a.reason.replaceAll("_", " ")} · {a.satisfaction}
              </summary>
              <TermsDetails t={a.terms} />
            </details>
          ))
        )}
        <details>
          <summary className="cursor-pointer text-sm">Past opportunities</summary>
          <ul className="text-muted-foreground text-sm">
            {d.offers
              .filter((o) => o.status !== "OPEN")
              .map((o) => (
                <li key={o.terms.id}>
                  {o.terms.name} — {o.status.replaceAll("_", " ")}
                </li>
              ))}
          </ul>
        </details>
      </section>
    </SpokeShell>
  );
}
function TermsDetails({ t }: { t: Terms }) {
  return (
    <details>
      <summary className="cursor-pointer text-sm underline">Contract terms and objectives</summary>
      <div className="my-3 flex flex-col gap-3 text-sm">
        <p>
          {commercialDate(t.start, t.weeks)} through {commercialDate(t.end - 1, t.weeks)} inclusive
          ({(t.end - t.start) / t.weeks} seasonal equivalents). Sector:{" "}
          {t.sector.replaceAll("-", " ")}. Commencement shifts to acceptance if an immediate offer
          is accepted later.
        </p>
        <p>
          {formatMoney(t.annual)} annual retainer; {formatMoney(t.signing)} signing support upon
          activation only. Retainers settle at season end or closure: annual amount × completed
          active turns ÷ playable turns per season, rounded once to cents. Attendance does not
          affect accrual.
        </p>
        <ul>
          {t.goals.map((g, i) => (
            <li className="py-1" key={i}>
              {g.role === "INCENTIVE" ? "Performance incentive" : "Commercial expectation"}:{" "}
              {g.kind === "CUT_RATIO"
                ? `make ${(g.target * 100).toFixed(0)}% of cuts across completed results`
                : `${g.target} ${g.kind.toLowerCase()}`}
              {g.bonus > 0 ? ` · bonus ${formatMoney(g.bonus)}` : ""} per active calendar-season
              assessment period.
            </li>
          ))}
        </ul>
        <p>
          Unmet incentives earn no bonus. Expectations influence satisfaction and renewal. Fewer
          than two completed results leave expectations unassessed. Repeated poor assessments after
          a concern, warning and recovery period permit performance termination; one missed
          objective does not end a contract. There are no appearance or tournament attendance
          obligations.
        </p>
        <p>
          Closure settles earned retainers and achieved incentives.{" "}
          {t.recoverable
            ? "Voluntary early release or a disclosed binding breach recovers only signing support proportional to unserved contract turns."
            : "No signing recovery."}{" "}
          Natural expiry, non-renewal, retirement and ordinary performance termination have no
          signing recovery. No sporting attribute penalties apply.
        </p>
      </div>
    </details>
  );
}
function Figure({ label, value }: { label: string; value: string }) {
  return (
    <div className="border-border bg-surface rounded-xl border p-5">
      <p className="text-muted-foreground text-xs">{label}</p>
      <p className="mt-2 text-xl font-semibold tabular-nums">{value}</p>
    </div>
  );
}
