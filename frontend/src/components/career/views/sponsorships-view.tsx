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
import { commercialOutcomeLabel, commercialSectorLabel } from "@/lib/commercial/presentation";
import type { CommercialOverviewQuery } from "@/lib/graphql/generated/graphql";

type Data = CommercialOverviewQuery["commercialOverview"];
type Terms = Data["offers"][number]["terms"];
type Agreement = Data["agreements"][number];
type Notice = Data["notices"][number];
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
        Your sponsorship decision has taken effect, but saving has not been confirmed. Career
        changes are paused until this is resolved. Retry saving, or reload the last saved career;
        reloading may discard changes that were not saved.
      </p>
      <Button variant="secondary" disabled={retry.isPending} onClick={() => retry.mutate()}>
        Retry saving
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
  const count = d.agreements.filter((a) => a.status === "ACTIVE").length;
  return (
    <p className="text-muted-foreground text-sm">
      <Link className="text-info underline" href={`/career/${id}/sponsorships`}>
        Sponsorships
      </Link>{" "}
      · {count} active general {count === 1 ? "partnership" : "partnerships"} ·{" "}
      {d.notices.filter((n) => !n.read).length} sponsorship updates to review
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
  const pending = active.filter((a) => a.status === "PENDING");
  function noticeLink(n: Notice) {
    const target = [
      ...d!.agreements.map((a) => ({ terms: a.terms, kind: "agreement" })),
      ...d!.offers.map((o) => ({ terms: o.terms, kind: "offer" })),
    ].find(({ terms }) =>
      ["offer", "deadline", "concern", "warning", "nonrenewal", "closed"].some(
        (kind) => n.id === `${kind}/${terms.id}` || n.id.startsWith(`${kind}/${terms.id}/`),
      ),
    );
    return target ? `#commercial-${target.kind}-${target.terms.id}` : null;
  }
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
        <Figure label="Annual general retainer (active)" value={formatMoney(annual)} />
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
        . The annual rate excludes equipment, bonuses, signing payments and future agreements; it is
        not income already received. Partial seasons pay proportionately, whether you play or skip
        events.
      </p>
      <p className="text-muted-foreground text-sm">
        Commercial standing influences future opportunities; satisfaction describes each sponsor
        relationship.
        {pending.length > 0
          ? ` ${pending.length} signed future agreement${pending.length === 1 ? " is" : "s are"} excluded from the active annual rate.`
          : ""}
      </p>
      <a className="text-info text-sm underline" href="#commercial-opportunities">
        View opportunities and renewals ({opportunities.length})
      </a>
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
                  {noticeText(n, d.agreements)}{" "}
                  {noticeLink(n) ? (
                    <a className="text-info underline" href={noticeLink(n)!}>
                      View relationship or offer
                    </a>
                  ) : null}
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
              id={`commercial-agreement-${a.terms.id}`}
              aria-label={`${a.terms.name} agreement`}
              className="border-border bg-surface flex min-w-0 flex-col gap-3 rounded-xl border p-5"
            >
              <BrandLogo
                brandId={a.terms.brandId}
                decorative
                format="horizontal"
                className="bg-foreground text-background max-w-48 rounded-lg p-2"
              />
              <h3 className="font-semibold break-words">{a.terms.name}</h3>
              <p>
                {a.status === "PENDING"
                  ? "Signed future agreement — not yet active"
                  : "Active agreement"}{" "}
                · {commercialSectorLabel(a.terms.sector)}
              </p>
              <TermsSummary t={a.terms} showGoals={a.status === "PENDING"} />
              <TermsDetails t={a.terms} />
              {a.status === "PENDING" ? (
                <p className="text-muted-foreground text-sm">
                  No payments or objective assessment before commencement. This agreement is
                  excluded from current annual income.
                </p>
              ) : (
                <ObjectiveProgress a={a} notices={d.notices} />
              )}
              <details>
                <summary className="cursor-pointer text-sm underline">
                  Early release and settlement
                </summary>
                <p className="my-3 text-sm">
                  Earned retainer {formatMoney(a.releaseEarned)}; achieved bonuses{" "}
                  {formatMoney(a.releaseBonus)}; signing-payment recovery{" "}
                  {formatMoney(a.releaseRecovery)}. Net settlement{" "}
                  {formatMoney(a.releaseEarned + a.releaseBonus - a.releaseRecovery)}. A future
                  commitment closes without payment. Gear endorsements keep their separate existing
                  terms.
                </p>
                {release === a.terms.id ? (
                  <div className="flex flex-wrap gap-3">
                    <Button
                      disabled={busy}
                      className="h-auto min-h-[var(--control-md)] max-w-full text-left whitespace-normal"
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
      <section id="commercial-opportunities" className="flex flex-col gap-4">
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
              id={`commercial-offer-${o.terms.id}`}
              aria-label={`${o.terms.name} offer`}
              className="border-border bg-surface flex min-w-0 flex-col gap-3 rounded-xl border p-5"
            >
              <BrandLogo
                brandId={o.terms.brandId}
                decorative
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
              <TermsSummary
                t={{
                  ...o.terms,
                  start: Math.max(d.turn, o.terms.start),
                  end: Math.max(d.turn, o.terms.start) + (o.terms.end - o.terms.start),
                }}
              />
              <TermsDetails t={o.terms} offer />
              <div className="flex flex-wrap gap-3">
                <Button
                  className="h-auto min-h-[var(--control-md)] max-w-full whitespace-normal"
                  aria-label={`Accept offer from ${o.terms.name}`}
                  disabled={busy}
                  onClick={() => act(o.terms.id, o.revision, "ACCEPT")}
                >
                  Accept offer
                </Button>
                <Button
                  variant="secondary"
                  aria-label={`Decline offer from ${o.terms.name}`}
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
                        className="h-auto min-h-[var(--control-md)] max-w-full whitespace-normal"
                        aria-label={`${label} — ${o.terms.name}`}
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
              <summary className="cursor-pointer">
                Equipment endorsement · {commercialOutcomeLabel(e.reason)}
              </summary>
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
            <details
              id={`commercial-agreement-${a.terms.id}`}
              key={a.terms.id}
              className="border-border rounded-lg border p-4"
            >
              <summary className="cursor-pointer">
                {a.terms.name} · {commercialOutcomeLabel(a.reason)} · {a.satisfaction}
              </summary>
              <TermsSummary t={a.terms} />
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
                <li id={`commercial-offer-${o.terms.id}`} key={o.terms.id}>
                  {o.terms.name} — {commercialOutcomeLabel(o.status)}
                </li>
              ))}
          </ul>
        </details>
      </section>
    </SpokeShell>
  );
}
function noticeText(n: Notice, agreements: Agreement[]) {
  const closed = agreements.find((a) => n.id === `closed/${a.terms.id}`);
  return closed
    ? `Agreement closed: ${closed.terms.name} — ${commercialOutcomeLabel(closed.reason)}.`
    : n.text;
}
function goalText(g: Terms["goals"][number]) {
  if (g.kind === "CUT_RATIO")
    return `Make the cut in ${(g.target * 100).toFixed(0)}% of completed events`;
  if (g.kind === "WINS") return `Win ${g.target} ${g.target === 1 ? "event" : "events"}`;
  return `${commercialOutcomeLabel(g.kind)}: ${g.target}`;
}
function goalRole(g: Terms["goals"][number]) {
  return g.role === "INCENTIVE"
    ? "Optional performance bonus"
    : g.role === "EXPECTATION"
      ? "Sponsor expectation"
      : commercialOutcomeLabel(g.role);
}
function TermsSummary({ t, showGoals = true }: { t: Terms; showGoals?: boolean }) {
  return (
    <div className="flex min-w-0 flex-col gap-3 text-sm">
      <dl className="grid grid-cols-1 gap-3 sm:grid-cols-2">
        {[
          ["Contracted annual retainer", formatMoney(t.annual)],
          ["Signing payment (on activation)", formatMoney(t.signing)],
          ["Duration", `${(t.end - t.start) / t.weeks} seasonal equivalents`],
          ["Sector (one partner per sector)", commercialSectorLabel(t.sector)],
          ["Commencement", commercialDate(t.start, t.weeks)],
          ["Last contracted week", commercialDate(t.end - 1, t.weeks)],
        ].map(([label, value]) => (
          <div className="min-w-0" key={label}>
            <dt className="text-muted-foreground">{label}</dt>
            <dd className="break-words">{value}</dd>
          </div>
        ))}
      </dl>
      {showGoals ? (
        <ul aria-label="Sponsor objectives">
          {t.goals.map((g, i) => (
            <li className="py-1" key={i}>
              {goalRole(g)}: {goalText(g)}
              {g.bonus > 0 ? ` · ${formatMoney(g.bonus)}` : ""} per active season assessment period.
            </li>
          ))}
        </ul>
      ) : null}
      <p>
        Retainers are paid at season end or closure, proportionately for partial seasons. Signing
        payments are due only when the agreement starts.
      </p>
      <p>
        {t.recoverable
          ? "Voluntary early release or a disclosed binding breach can recover the unearned part of the signing payment."
          : "No signing-payment recovery."}{" "}
        No recovery on natural expiry, non-renewal, retirement or ordinary performance termination.
      </p>
    </div>
  );
}
function ObjectiveProgress({ a, notices }: { a: Agreement; notices: Notice[] }) {
  // Persisted notices carry the actual recovery window. Do not invent a next-review date from current results.
  const update = ["Concerned", "Dissatisfied"].includes(a.satisfaction)
    ? notices
        .filter(
          (n) =>
            n.id.startsWith(`concern/${a.terms.id}/`) || n.id.startsWith(`warning/${a.terms.id}/`),
        )
        .sort((x, y) => y.turn - x.turn)[0]
    : undefined;
  return (
    <div className="flex flex-col gap-2 text-sm">
      <p className="font-semibold">Sponsor satisfaction: {a.satisfaction}</p>
      <p className="text-muted-foreground">
        Satisfaction reflects sponsor reviews; current progress does not change it immediately.
      </p>
      <ul aria-label="Current objective progress">
        {a.terms.goals.map((g, i) => (
          <li className="py-1" key={i}>
            <p>
              {goalRole(g)}: {goalText(g)}
              {g.bonus > 0 ? ` · ${formatMoney(g.bonus)}` : ""}.
            </p>
            <p className="text-muted-foreground">
              {g.kind === "CUT_RATIO"
                ? `Current period: ${a.cuts} ${a.cuts === 1 ? "cut" : "cuts"} made from ${a.events} completed results${a.events ? ` (${((a.cuts / a.events) * 100).toFixed(0)}%)` : ""}.`
                : g.kind === "WINS"
                  ? `Current period: ${a.wins} of ${g.target} ${g.target === 1 ? "win" : "wins"}.`
                  : "See sponsor updates for assessed progress."}
            </p>
          </li>
        ))}
      </ul>
      <p className="text-muted-foreground">
        {a.events < 2
          ? "Expectations remain unassessed until at least two results have been completed."
          : "Reviews require new results and allow time to recover before consequences."}{" "}
        Missing an optional bonus does not itself end the agreement. Objectives use the current
        active calendar-season assessment period.
      </p>
      {update ? <p className="border-warning rounded-lg border p-3">{update.text}</p> : null}
    </div>
  );
}
function TermsDetails({ t, offer = false }: { t: Terms; offer?: boolean }) {
  return (
    <details>
      <summary className="cursor-pointer text-sm underline">
        Payment, review and closure details
      </summary>
      <div className="my-3 flex flex-col gap-3 text-sm">
        <p>
          {offer
            ? "For an immediate offer, commencement moves to acceptance if you accept later; the duration is retained. The summary shows the dates if accepted now."
            : `${commercialDate(t.start, t.weeks)} through ${commercialDate(t.end - 1, t.weeks)} inclusive. These are the signed contract dates.`}
        </p>
        <p>
          {formatMoney(t.annual)} annual retainer; {formatMoney(t.signing)} signing payment upon
          activation only. Retainers settle at season end or closure: annual amount × completed
          active turns ÷ playable turns per season, rounded once to cents. Attendance does not
          affect accrual.
        </p>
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
            ? "Voluntary early release or a disclosed binding breach recovers only the signing payment proportional to unserved contract turns."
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
