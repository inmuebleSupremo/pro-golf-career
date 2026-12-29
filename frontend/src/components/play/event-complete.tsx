"use client";
import { BrandLogo } from "@/components/app/brand-logo";
import { horizontalSponsorContrast } from "@/components/app/sponsor-contrast";
import { eventDisplayName, eventPresentingCredit, type EventCommercialIdentity } from "@/components/app/event-commercial";

import { GolferName } from "@/components/career/golfer-profile";

import { useEffect, useRef, useState } from "react";
import Image from "next/image";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ArrowLeft, ArrowRight, Flag } from "lucide-react";

import { TournamentEmblem } from "@/components/app/tournament-emblem";
import { useForegroundOperation } from "@/components/loading/foreground-loading-provider";
import { FinishEventRecoveryPanel, useFinishEventRecovery } from "@/components/play/finish-event-recovery";
import { formatScore, ordinal } from "@/components/play/play-shared";
import { Button } from "@/components/ui/button";
import { useCompleteEvent } from "@/lib/api/play";
import { GraphQLRequestError } from "@/lib/api/graphql-client";
import type { PlayStateQuery } from "@/lib/graphql/generated/graphql";
import { applyRoundReviewFallback, roundReviewBackdrop } from "@/lib/play/scene";

import styles from "./event-complete.module.css";

export type FinishedResult = NonNullable<PlayStateQuery["finishedEvent"]>;
export type ConclusionVariant = "missed" | "ordinary" | "strong" | "development" | "pro" | "signature" | "major" | "championship";

export function conclusionVariant(result: Pick<FinishedResult, "madeCut" | "won" | "playerPosition" | "tourTier" | "prestige">): ConclusionVariant {
  if (!result.madeCut) return "missed";
  if (!result.won) return result.playerPosition <= 10 ? "strong" : "ordinary";
  if (result.prestige === "MAJOR") return "major";
  if (result.prestige === "TOUR_CHAMPIONSHIP") return "championship";
  if (result.prestige === "SIGNATURE") return "signature";
  return result.tourTier === "DEVELOPMENT" ? "development" : "pro";
}

export function resultHeadline(result: Pick<FinishedResult, "madeCut" | "won" | "playerPosition" | "tiedPosition">): string {
  if (!result.madeCut) return "Missed the cut";
  if (result.won) return "Champion";
  return result.tiedPosition ? `Tied ${ordinal(result.playerPosition)}` : `Finished ${ordinal(result.playerPosition)}`;
}

export function compactFinalRows(result: Pick<FinishedResult, "standings" | "playerGolferId">, limit = 10) {
  const top = result.standings.slice(0, limit);
  const player = result.standings.find((row) => row.golferId === result.playerGolferId);
  const gap = Boolean(player && !top.some((row) => row.golferId === player.golferId));
  return { rows: gap && player ? [...top, player] : top, gap };
}

export function eventClassification(result: Pick<FinishedResult, "prestige" | "tourTier">): string {
  if (result.prestige === "MAJOR") return "Major championship";
  if (result.prestige === "TOUR_CHAMPIONSHIP") return result.tourTier === "DEVELOPMENT" ? "Development Tour Championship" : "Pro Tour Championship";
  if (result.prestige === "SIGNATURE") return "Signature event";
  return result.tourTier === "DEVELOPMENT" ? "Development Tour" : "Pro Tour";
}

export function conclusionVenue(result: Pick<FinishedResult, "hostName" | "hostRegion" | "location">): string | null {
  const region = result.hostRegion || result.location;
  if (!result.hostName) return region || null;
  // Fixed catalogue hosts can carry the region as an exact suffix in their authoritative name.
  if (!region || result.hostName.endsWith(` (${region})`)) return result.hostName;
  return `${result.hostName} · ${region}`;
}

function sportingContext(result: FinishedResult): { label: string; value: string; detail?: string; copy: string; numeric?: boolean } | null {
  if (!result.madeCut) {
    if (!result.cutApplied || result.cutLineScore == null) return null;
    const outside = Math.max(0, result.playerScore - result.cutLineScore);
    const detail = `${outside} ${outside === 1 ? "shot" : "shots"} outside`;
    return { label: "Cut line", value: formatScore(result.cutLineScore), detail, numeric: true,
      copy: `Cut line ${formatScore(result.cutLineScore)} · ${detail}` };
  }
  if (result.playoffOutcome === "WON") return { label: "Playoff", value: "Won", copy: "Won in a playoff" };
  if (result.playoffOutcome === "LOST") return { label: "Playoff", value: "Lost", copy: "Lost in a playoff" };
  if (result.won && result.winningMargin != null) {
    const shots = `${result.winningMargin} ${result.winningMargin === 1 ? "shot" : "shots"}`;
    return { label: "Winning margin", value: String(result.winningMargin), detail: result.winningMargin === 1 ? "shot" : "shots", copy: `Won by ${shots}`, numeric: true };
  }
  if (result.shotsBehindWinner != null) {
    const shots = `${result.shotsBehindWinner} ${result.shotsBehindWinner === 1 ? "shot" : "shots"}`;
    return { label: "Behind winner", value: String(result.shotsBehindWinner), detail: `${result.shotsBehindWinner === 1 ? "shot" : "shots"} · ${result.winnerName}`, numeric: true,
      copy: `${shots} behind ${result.winnerName}` };
  }
  if (!result.won) return { label: "Champion", value: result.winnerName, copy: `Champion: ${result.winnerName}` };
  return null;
}

function milestoneLabel(value: string | null | undefined): string | null {
  if (value === "FIRST_MAJOR") return "First major championship victory";
  if (value === "FIRST_VICTORY") return "First professional tournament victory";
  if (value === "CAREER_BEST") return "New career-best finish";
  return null;
}

function RoundPerformance({ result }: { result: FinishedResult }) {
  return (
    <section className={styles.rounds} aria-label="Round performance">
      <h2>Round by round <span>{result.rounds.length} of {result.scheduledRounds} played</span></h2>
      <div className={styles.roundGrid}>
        {Array.from({ length: result.scheduledRounds }, (_, index) => {
          const round = result.rounds.find((item) => item.number === index + 1);
          return <div key={index} className={`${styles.roundCell} ${round ? "" : styles.unplayed}`}>
            <span>R{index + 1}</span>
            {round ? <><strong>{round.strokes}</strong><em>{formatScore(round.toPar)}</em></> : <strong>—</strong>}
            {!round ? <em>Not played</em> : null}
          </div>;
        })}
        <div className={`${styles.roundCell} ${styles.totalCell}`}>
          <span>{result.madeCut ? "Total" : "Through cut"}</span>
          <strong>{formatScore(result.playerScore)}</strong>
        </div>
      </div>
    </section>
  );
}

function StandingRow({ row, result }: { row: FinishedResult["standings"][number]; result: FinishedResult }) {
  return <div className={`${styles.boardRow} ${row.golferId === result.playerGolferId ? styles.playerRow : ""} ${row.golferId === result.winnerGolferId ? styles.championRow : ""}`}>
    <span>{!row.madeCut ? "CUT" : `${row.tied ? "T" : ""}${row.position}`}</span>
    <span className={styles.boardName}><GolferName golferId={row.golferId} name={row.name} nationality={row.nationality} />{row.golferId === result.playerGolferId ? " · You" : ""}{row.golferId === result.winnerGolferId ? " · Champion" : ""}</span>
    <span>{formatScore(row.score)}{!row.madeCut ? <small> after {row.roundsPlayed} rounds</small> : null}</span>
  </div>;
}

function FinalStandings({ result }: { result: FinishedResult }) {
  const { rows, gap } = compactFinalRows(result);
  const boardRef = useRef<HTMLOListElement>(null);
  const playerIndex = rows.findIndex((row) => row.golferId === result.playerGolferId);
  const pinnedPlayer = playerIndex > 6 && result.playerGolferId !== result.winnerGolferId ? rows[playerIndex] : null;
  const leaders = pinnedPlayer ? rows.filter((row) => row.golferId !== result.playerGolferId) : rows;

  useEffect(() => { if (boardRef.current) boardRef.current.scrollTop = 0; }, [result.tournamentId]);

  return <section className={styles.standings} aria-label="Final standings">
    <div className={styles.standingsHead}><h2>Final standings</h2><span>Event complete</span></div>
    <ol ref={boardRef} className={styles.boardRows}>
      {leaders.map((row) => <li key={row.golferId}><StandingRow row={row} result={result} /></li>)}
    </ol>
    {pinnedPlayer ? <div className={styles.pinnedPlayer} aria-label="Your final position">
      <span className={styles.boardGap}>{gap ? "Other positions omitted" : "Your result"}</span>
      <StandingRow row={pinnedPlayer} result={result} />
    </div> : null}
  </section>;
}

function ConclusionSponsors({ identity }: { identity?: EventCommercialIdentity | null }) {
  if (!identity) return null;
  const lead = identity.titleBrandId ?? identity.presentingBrandId;
  const partners = identity.officialPartnerIds;
  if (!lead && !partners.length) return null;
  const credit = eventPresentingCredit(identity);

  return <section className={styles.sponsors} aria-label="Tournament sponsors">
    {lead ? <div className={styles.principal}>
      {credit ? <span className={styles.credit}>
        <span aria-hidden="true">Presented by</span>
        <span className="sr-only">{credit}</span>
      </span> : null}
      <BrandLogo brandId={lead} format="horizontal" loading="eager" decorative={Boolean(credit)}
        className={horizontalSponsorContrast(lead)} />
    </div> : null}
    {partners.length ? <ol aria-label="Official partners" className={styles.partners}>
      {partners.map((id) => <li key={id}>
        <BrandLogo brandId={id} format="horizontal" loading="eager" className={horizontalSponsorContrast(id)} />
      </li>)}
    </ol> : null}
  </section>;
}

export function EventComplete({ id, season, week, result }: { id: string; season: number; week: number; result: FinishedResult | null }) {
  const router = useRouter();
  const complete = useCompleteEvent(id);
  const foreground = useForegroundOperation();
  const recovery = useFinishEventRecovery(id, season, week);
  const [finishError, setFinishError] = useState<string | null>(null);
  const [completedUnsaved, setCompletedUnsaved] = useState(false);
  const finishing = complete.isPending || foreground.isPending;
  const variant = result ? conclusionVariant(result) : "ordinary";
  const backdrop = roundReviewBackdrop(result?.courseType, result?.tournamentName, { season, round: result?.scheduledRounds ?? 1 });
  const context = result ? sportingContext(result) : null;
  const venue = result ? conclusionVenue(result) : null;
  const prizeText = result ? new Intl.NumberFormat("en-US", { style: "currency", currency: "USD", maximumFractionDigits: 0 }).format(result.prize) : null;

  useEffect(() => {
    const previous = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => { document.body.style.overflow = previous; };
  }, []);

  async function onFinish() {
    setFinishError(null);
    recovery.capture();
    try {
      const completed = await foreground.run({ label: "Finalizing tournament", presentation: "immediate" }, () => complete.mutateAsync());
      if (!completed) return;
      if (completed.completeEvent.season > season) {
        router.push(`/career/${id}/offseason`);
        router.refresh();
        return;
      }
      router.push(`/career/${id}`);
      router.refresh();
    } catch (error) {
      if (error instanceof GraphQLRequestError && error.classification === "COMPLETED_UNSAVED") {
        setCompletedUnsaved(true);
        setFinishError("The event completed, but its recovery autosave was not updated. Do not finish it again. Open Career and use Save & Return if available; review the autosave in Saves before deleting it.");
      } else {
        recovery.begin();
      }
    }
  }

  return <main className={`${styles.root} ${styles[variant]}`} aria-label="Tournament conclusion">
    <Image src={backdrop.src} alt="" fill priority sizes="100vw" className={styles.photo} onError={(event) => applyRoundReviewFallback(event.currentTarget, backdrop)} />
    <div className={styles.scrim} aria-hidden="true" />
    <header className={styles.topbar}>
      <Link href={`/career/${id}`} aria-disabled={finishing} tabIndex={finishing ? -1 : undefined} onClick={(event) => { if (finishing) event.preventDefault(); }} className={styles.leave}><ArrowLeft size={17} aria-hidden="true" /> Career</Link>
      <span>Tournament conclusion</span>
      <span>Season {season} · Week {week}</span>
    </header>
    <div className={styles.layout}>
      <div className={styles.eventHeader}>
        <section className={styles.identity} aria-label="Tournament identity">
          <div className={styles.identityEmblem}><TournamentEmblem catalogueId={result?.catalogueId} className={styles.emblem} sizes="(max-width: 700px) 112px, (max-width: 1050px) 200px, 14vw" loading="eager" fallback={<Flag className={styles.emblemFallback} aria-hidden="true" />} /></div>
          <div className={styles.identityText}>
            <span className={styles.kicker}>{result ? eventClassification(result) : "Event complete"}</span>
            <p className={styles.identityTitle}>{result ? eventDisplayName(result.tournamentName, result.commercialIdentity) : "Tournament complete"}</p>
            {venue ? <p>{venue}</p> : null}
          </div>
        </section>
        <ConclusionSponsors identity={result?.commercialIdentity} />
      </div>
      <section className={styles.hero} aria-label="Your result">
        {result?.won && variant !== "major" ? <div className={styles.victoryEmblem} aria-hidden="true"><TournamentEmblem catalogueId={result.catalogueId} className={styles.emblem} sizes="(max-width: 950px) 160px, (max-width: 1050px) 240px, 17vw" loading="eager" fallback={<Flag className={styles.emblemFallback} aria-hidden="true" />} /></div> : null}
        <p className={styles.heroLabel}>{variant === "missed" ? "Tournament result" : variant === "ordinary" ? "Your finish" : "Your tournament"}</p>
        <h1>{result ? resultHeadline(result) : "Event complete"}</h1>
        {result ? <>
          <p className={styles.playerName}>{result.playerName}</p>
          <div className={styles.metricsDesktop} aria-label="Tournament result metrics">
            <div className={styles.metric}><span>{result.madeCut ? "Final score" : "Score at elimination"}</span><strong className={styles.numericValue}>{formatScore(result.playerScore)}</strong></div>
            {context ? <div className={styles.metric}><span>{context.label}</span><strong className={context.numeric ? styles.numericValue : undefined}>{context.label === "Champion" ? <GolferName golferId={result.winnerGolferId} name={result.winnerName} nationality={result.standings.find((row) => row.golferId === result.winnerGolferId)?.nationality} /> : context.value}</strong>{context.detail ? <small>{context.detail}</small> : null}</div> : null}
            <div className={`${styles.metric} ${styles.prizeMetric}`}><span>Tournament prize</span><strong className={styles.numericValue}>{prizeText}</strong><small>Credited after Finish Event</small></div>
          </div>
          <div className={styles.metricsMobile}>
            <div className={styles.scoreLine}><strong>{formatScore(result.playerScore)}</strong><span>{result.madeCut ? "Final score" : "Score at elimination"}</span></div>
            {context ? <p className={styles.context}>{context.copy}</p> : null}
            <div className={styles.prize}><span>Tournament prize</span><strong>{prizeText}</strong><small>Credited after Finish Event</small></div>
          </div>
          {!result.madeCut ? <p className={styles.winnerContext}>Event champion: <GolferName golferId={result.winnerGolferId} name={result.winnerName} nationality={result.standings.find((row) => row.golferId === result.winnerGolferId)?.nationality} /> · {formatScore(result.winnerScore)} final</p> : null}
          {milestoneLabel(result.milestone) ? <p className={styles.milestone}>{milestoneLabel(result.milestone)}</p> : null}
        </> : <p className={styles.context}>The finished result is temporarily unavailable.</p>}
      </section>
      {result ? <>
        <div className={styles.roundsDesktop}><RoundPerformance result={result} /></div>
        <div className={styles.boardDesktop}><FinalStandings result={result} /></div>
        <div className={styles.mobileDetails}>
          <details><summary>Round performance</summary><RoundPerformance result={result} /></details>
          <details><summary>Final standings</summary><FinalStandings result={result} /></details>
        </div>
      </> : null}
      <footer className={styles.footer}>
        {finishError ? <p role="alert" className={styles.finishError}>{finishError}</p> : null}
        {recovery.state ? <FinishEventRecoveryPanel recovery={recovery} onManualRetry={() => void onFinish()} /> : <Button size="lg" className={styles.finishButton} onClick={onFinish} disabled={finishing || completedUnsaved}>{finishing ? "Finishing…" : <>Finish event <ArrowRight className={styles.finishArrow} aria-hidden="true" /></>}</Button>}
      </footer>
    </div>
  </main>;
}
