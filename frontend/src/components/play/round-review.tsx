"use client";
import { eventPresentingCredit, eventDisplayName } from "@/components/app/event-commercial";

import { GolferName } from "@/components/career/golfer-profile";

import { useEffect, useRef, useState } from "react";
import Image from "next/image";
import { useRouter } from "next/navigation";
import { ArrowLeft, ArrowRight, ClipboardList, Flag, List, Save, X } from "lucide-react";
import { useQueryClient } from "@tanstack/react-query";

import { AudioControls } from "@/components/play/audio-controls";
import { TournamentEmblem } from "@/components/app/tournament-emblem";
import { BrandLogo } from "@/components/app/brand-logo";
import { ExitConfirmationDialog } from "@/components/play/exit-confirmation-dialog";
import { Button } from "@/components/ui/button";
import { formatScore, scoreToneClass } from "@/components/play/play-shared";
import { useSaveCareer } from "@/lib/api/mutations";
import { useBeginNextRound } from "@/lib/api/play";
import { gqlRequest } from "@/lib/api/graphql-client";
import type { PlayStateQuery } from "@/lib/graphql/generated/graphql";
import { PlayStateDocument } from "@/lib/graphql/operations";
import { applyRoundReviewFallback, roundReviewBackdrop } from "@/lib/play/scene";

import styles from "./round-review.module.css";

type Review = NonNullable<PlayStateQuery["roundReview"]>;
type ReviewRow = Review["leaderboard"][number];
type Panel = "scorecard" | "leaderboard" | null;

export function reviewHeadline(review: Pick<Review, "nextRound" | "remainingRounds">): string {
  return review.remainingRounds === 1
    ? "The final round awaits"
    : `Round ${review.nextRound} awaits`;
}

export function reviewPosition(review: Pick<Review, "position" | "tiedPosition">): string {
  return `${review.tiedPosition ? "T" : ""}${review.position}`;
}

export function reviewLeaderContext(
  review: Pick<Review, "position" | "tiedPosition" | "strokesBehind" | "leadMargin">,
): string {
  if (review.strokesBehind > 0)
    return `${review.strokesBehind} ${review.strokesBehind === 1 ? "shot" : "shots"} behind`;
  if (review.tiedPosition) return "Tied for the lead";
  if (review.leadMargin > 0) return `Leading by ${review.leadMargin}`;
  return review.position === 1 ? "In the lead" : "Level with the leader";
}

/** Top of the completed-round field plus the player's actual row, with a gap marker when rows are omitted. */
export function compactReviewRows(
  review: Pick<Review, "leaderboard" | "playerGolferId">,
  limit: number,
) {
  const top = review.leaderboard.slice(0, limit);
  const player = review.leaderboard.find((row) => row.golfer.id === review.playerGolferId);
  return {
    rows: player && !top.some((row) => row.golfer.id === player.golfer.id) ? [...top, player] : top,
    gapBeforePlayer: Boolean(player && !top.some((row) => row.golfer.id === player.golfer.id)),
  };
}

function RoundBoard({ review, limit }: { review: Review; limit: number }) {
  const { rows, gapBeforePlayer } = compactReviewRows(review, limit);
  return (
    <ol className={styles.boardRows} aria-label={`${review.standingsLabel} standings`}>
      {rows.map((row, index) => (
        <li key={row.golfer.id}>
          {gapBeforePlayer && index === rows.length - 1 ? (
            <span className={styles.boardGap} aria-label="Other positions omitted">
              Other positions omitted
            </span>
          ) : null}
          <BoardRow
            row={row}
            player={row.golfer.id === review.playerGolferId}
            tied={review.leaderboard.some(
              (other) => other.golfer.id !== row.golfer.id && other.position === row.position,
            )}
          />
        </li>
      ))}
    </ol>
  );
}

function BoardRow({ row, player, tied }: { row: ReviewRow; player: boolean; tied: boolean }) {
  return (
    <div className={`${styles.boardRow} ${player ? styles.playerRow : ""}`}>
      <span className={styles.boardPosition}>{tied ? `T${row.position}` : row.position}</span>
      <span className={styles.boardName}>
        <GolferName golferId={row.golfer.id} name={row.golfer.name} nationality={row.golfer.nationality} />
        {player ? " (you)" : ""}
      </span>
      <span className={styles.boardScore}>{formatScore(row.score)}</span>
    </div>
  );
}

/** The phase owner remains mounted across refresh and restored checkpoints. */
export function RoundReviewScreen({
  id,
  season,
  review,
}: {
  id: string;
  season: number;
  review: Review | null;
}) {
  const router = useRouter();
  const queryClient = useQueryClient();
  const begin = useBeginNextRound(id);
  const save = useSaveCareer(id);
  const [panel, setPanel] = useState<Panel>(null);
  const [confirmLeave, setConfirmLeave] = useState(false);
  const [beginMessage, setBeginMessage] = useState<string | null>(null);
  const [saveMessage, setSaveMessage] = useState<string | null>(null);
  const [uncertainBegin, setUncertainBegin] = useState(false);
  const [busy, setBusy] = useState(false);
  const busyRef = useRef(false);

  useEffect(() => {
    const previous = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.body.style.overflow = previous;
    };
  }, []);

  async function refreshState() {
    await queryClient.cancelQueries({ queryKey: ["play", id] });
    const state = await gqlRequest(PlayStateDocument, { id });
    queryClient.setQueryData(["play", id], state);
    return state;
  }

  async function retryReview() {
    try {
      const state = await refreshState();
      if (state.roundReview || state.world?.pendingEventPhase !== "REVIEW")
        setUncertainBegin(false);
    } catch {
      // The visible review error remains; another read requires an explicit player action.
    }
  }

  async function checkStatus() {
    try {
      // Force a same-session read; a mutation response may have been lost after the server committed it.
      const state = await refreshState();
      if (state.world?.pendingEventPhase === "REVIEW") {
        if (!state.roundReview) throw new Error("Review data is unavailable");
        setBeginMessage(
          "The completed round is still awaiting review. You can try Begin Next Round again.",
        );
      } else if (
        state.world?.pendingEventPhase === "ROUND" ||
        state.world?.pendingEventPhase === "PLAYOFF" ||
        state.world?.pendingEventPhase === "DONE"
      ) {
        setBeginMessage(null);
      } else throw new Error("Tournament status is unavailable");
      setUncertainBegin(false);
    } catch {
      setUncertainBegin(true);
      setBeginMessage(
        "The next-round response is uncertain. Check tournament status before trying again.",
      );
    }
  }

  async function onBegin() {
    if (!review || busyRef.current || uncertainBegin) return;
    busyRef.current = true;
    setBusy(true);
    setBeginMessage(null);
    try {
      const result = await begin.mutateAsync({
        tournamentId: review.tournamentId,
        completedRound: review.completedRound,
      });
      if (result.beginNextRound.outcome === "STALE") {
        setUncertainBegin(true);
        await checkStatus();
      } else {
        await checkStatus();
      }
    } catch {
      setUncertainBegin(true);
      await checkStatus();
    } finally {
      busyRef.current = false;
      setBusy(false);
    }
  }

  async function onSaveReturn() {
    if (busyRef.current) return;
    busyRef.current = true;
    setBusy(true);
    setSaveMessage(null);
    try {
      await save.mutateAsync();
      router.push("/saves");
    } catch {
      // An absent response does not prove a disk write. A manual retry uses the server's revision guard.
      setSaveMessage(
        "Save & Return was not confirmed. Your live review is still here. Retry the save or keep playing; do not assume this checkpoint is on disk.",
      );
    } finally {
      busyRef.current = false;
      setBusy(false);
    }
  }

  if (!review)
    return (
      <div className={styles.loading} role="alert">
        Completed-round details are unavailable. Keep this session open and retry.
        <Button variant="secondary" onClick={() => void retryReview()}>
          Retry
        </Button>
        <Button variant="secondary" onClick={() => setConfirmLeave(true)}>
          Leave tournament
        </Button>
        <ExitConfirmationDialog
          open={confirmLeave}
          title="Leave tournament?"
          subtitle="Completed-round details are unavailable"
          icon={Flag}
          resumeFrom="the Career Hub"
          keepLabel="Keep reviewing"
          leaveLabel="Leave tournament"
          busy={false}
          onCancel={() => setConfirmLeave(false)}
          onConfirm={() => {
            queryClient.invalidateQueries({ queryKey: ["career", id] });
            router.push(`/career/${id}`);
          }}
        >
          <p className="text-muted-foreground text-sm">
            Leaving does not save this review. You can reopen the live event from Career while the
            session is available.
          </p>
        </ExitConfirmationDialog>
      </div>
    );

  const backdrop = roundReviewBackdrop(review.courseType, review.tournamentName, {
    season,
    round: review.completedRound,
  });
  const cutLabel = review.cutStatus === "MADE" ? " · Cut made" : "";
  const primaryLabel =
    review.remainingRounds === 1 ? "Begin final round" : `Begin Round ${review.nextRound}`;

  return (
    <div
      className={styles.root}
      role="region"
      aria-label={`${eventDisplayName(review.tournamentName, review.commercialIdentity)} round ${review.completedRound} review`}
    >
      <Image
        key={`${review.tournamentId}-${review.completedRound}`}
        src={backdrop.src}
        alt=""
        fill
        priority
        sizes="100vw"
        className={styles.photo}
        onError={
          backdrop.fallbackSrc
            ? (event) => applyRoundReviewFallback(event.currentTarget, backdrop)
            : undefined
        }
      />
      <div className={styles.scrim} aria-hidden="true" />
      <header className={styles.header}>
        <button
          type="button"
          className={styles.leave}
          disabled={busy}
          onClick={() => setConfirmLeave(true)}
          aria-label="Leave tournament"
        >
          <ArrowLeft size={18} aria-hidden="true" />
          <span>Leave tournament</span>
        </button>
        <span className={styles.headerTitle}>{eventDisplayName(review.tournamentName, review.commercialIdentity)}</span>
        <div className={styles.headerStats}>
          <AudioControls />
          <span>R{review.completedRound}</span>
          <span>{formatScore(review.cumulativeToPar)}</span>
          <span>{reviewPosition(review)}</span>
        </div>
      </header>

      <main className={styles.main}>
        <div className={styles.masthead}>
          <ReviewIdentity review={review} />
          <div className={styles.headlineBlock}>
            <p className={styles.eyebrow}>
              Round {review.completedRound} complete{cutLabel}
            </p>
            <h1>{reviewHeadline(review)}</h1>
            <p className={styles.context}>
              {review.totalRemainingHoles} regulation holes remaining{" "}
              <span aria-hidden="true">·</span> {reviewLeaderContext(review)}
            </p>
          </div>
        </div>

        <div className={styles.mid}>
          <div className={styles.resultArea}>
            <dl className={styles.scores}>
              <div className={styles.strokes}>
                <dt>Completed round strokes</dt>
                <dd>{review.roundStrokes}</dd>
              </div>
              <div>
                <dt>Round {review.completedRound}</dt>
                <dd className={scoreToneClass(review.roundToPar)}>
                  {formatScore(review.roundToPar)}
                </dd>
              </div>
              <div>
                <dt>Tournament</dt>
                <dd className={scoreToneClass(review.cumulativeToPar)}>
                  {formatScore(review.cumulativeToPar)}
                </dd>
              </div>
              <div>
                <dt>Position</dt>
                <dd>{reviewPosition(review)}</dd>
              </div>
            </dl>
            <section className={styles.history} aria-label="Your completed rounds">
              <h2>Your tournament</h2>
              <div className={styles.roundCards}>
                {review.completedRounds.map((round) => (
                  <div
                    key={round.roundNumber}
                    className={`${styles.roundCard} ${round.roundNumber === review.completedRound ? styles.latestCard : ""} ${round.roundNumber === review.completedRound && round.toPar < 0 ? styles.latestUnderPar : ""} ${round.roundNumber === review.completedRound && round.toPar > 0 ? styles.latestOverPar : ""}`}
                  >
                    <span>R{round.roundNumber}</span>
                    <strong>{round.strokes}</strong>
                    <em className={scoreToneClass(round.toPar)}>{formatScore(round.toPar)}</em>
                  </div>
                ))}
                {Array.from(
                  { length: review.remainingRounds },
                  (_, offset) => review.nextRound + offset,
                ).map((roundNumber) => (
                  <div
                    key={roundNumber}
                    className={styles.roundCard}
                    aria-label={`Round ${roundNumber} awaiting play`}
                  >
                    <span>R{roundNumber}</span>
                    <strong>—</strong>
                  </div>
                ))}
              </div>
            </section>
          </div>
          <section className={styles.board} aria-label="Completed-round leaderboard">
            <div className={styles.boardHead}>
              <h2>Leaderboard</h2>
              <span>{review.standingsLabel}</span>
            </div>
            <div className={styles.desktopBoard}>
              <RoundBoard review={review} limit={5} />
            </div>
            <div className={styles.mobileBoard}>
              <RoundBoard review={review} limit={2} />
            </div>
          </section>
        </div>

        <div className={styles.footer}>
          <div className={styles.secondaryActions}>
            <Button variant="secondary" onClick={() => setPanel("scorecard")}>
              <ClipboardList size={18} />
              Scorecard
            </Button>
            <Button variant="secondary" onClick={() => setPanel("leaderboard")}>
              <List size={18} />
              Full leaderboard
            </Button>
            <Button variant="secondary" onClick={() => void onSaveReturn()} disabled={busy}>
              <Save size={18} />
              Save &amp; Return
            </Button>
          </div>
          <Button
            size="lg"
            className={styles.begin}
            disabled={busy || uncertainBegin}
            onClick={() => void onBegin()}
          >
            {busy && begin.isPending ? "Beginning…" : primaryLabel}
            <ArrowRight size={22} />
          </Button>
        </div>
        {saveMessage ? (
          <p role="alert" className={styles.message}>
            {saveMessage}
          </p>
        ) : null}
        {beginMessage ? (
          <div role="status" className={styles.message}>
            {beginMessage}
            {uncertainBegin ? (
              <Button variant="secondary" size="sm" onClick={() => void checkStatus()}>
                Check status
              </Button>
            ) : null}
          </div>
        ) : null}
      </main>

      <ReviewPanel panel={panel} review={review} onClose={() => setPanel(null)} />
      <ExitConfirmationDialog
        open={confirmLeave}
        title="Leave tournament?"
        subtitle={eventDisplayName(review.tournamentName, review.commercialIdentity)}
        icon={Flag}
        resumeFrom="the Career Hub"
        keepLabel="Keep reviewing"
        leaveLabel="Leave tournament"
        busy={busy}
        onCancel={() => setConfirmLeave(false)}
        onConfirm={() => {
          if (!busy) {
            queryClient.invalidateQueries({ queryKey: ["career", id] });
            router.push(`/career/${id}`);
          }
        }}
      >
        <p className="text-muted-foreground text-sm">
          Round {review.completedRound} is complete.{" "}
          {review.checkpointState === "LIVE_UNSAVED"
            ? "This review has not been saved. Use Save & Return to create a durable checkpoint."
            : "This review has a confirmed saved checkpoint. Later unsaved progress is not included."}
        </p>
      </ExitConfirmationDialog>
    </div>
  );
}

/** Review-only identity composition; sponsor data and other event consumers are unchanged. */
function ReviewIdentity({ review }: { review: Review }) {
  const commercial = review.commercialIdentity;
  const lead = commercial?.titleBrandId ?? commercial?.presentingBrandId;
  const partners = commercial?.officialPartnerIds ?? [];
  const contrastNeeded = (id: string) =>
    ["FB01", "GE01", "GE03", "FB02", "TH03", "TH04", "SA03", "LG03", "SA01"].includes(id);

  return (
    <div className={styles.brand} data-review-identity>
      <div className={styles.identityMarks}>
        <TournamentEmblem
          catalogueId={review.catalogueId}
          sizes="(max-height: 440px) 0px, (max-width: 600px) 48px, (max-width: 900px) 72px, (max-height: 759px) 80px, 100px"
          className={styles.brandEmblem}
          loading="eager"
          fallback={<Flag aria-hidden="true" className={styles.brandFlag} />}
        />
        {lead ? (
          <BrandLogo
            brandId={lead}
            format={commercial?.titleBrandId ? "primary" : "horizontal"}
            decorative={!commercial?.titleBrandId}
            className={`${styles.brandEmblem} ${!commercial?.titleBrandId ? styles.presentingLogo : ""} ${contrastNeeded(lead) ? styles.logoContrast : ""}`}
            loading="eager"
          />
        ) : null}
      </div>
      <div className={styles.brandText}>
        <strong>{eventDisplayName(review.tournamentName, commercial)}</strong>
        {commercial?.presentingBrandId ? (
          <p className={styles.presentingCredit}>{eventPresentingCredit(commercial)}</p>
        ) : null}
        <span>
          {review.tourTier === "DEVELOPMENT" ? "Development Tour" : "Pro Tour"} · {review.location}
        </span>
      </div>
      {partners.length ? (
        <ol aria-label="Official partners" className={styles.officialPartners}>
          {partners.map((id) => (
            <li key={id} title="Official partner">
              <BrandLogo
                brandId={id}
                format="horizontal"
                className={`${styles.partnerLogo} ${contrastNeeded(id) ? styles.logoContrast : ""}`}
                loading="eager"
              />
            </li>
          ))}
        </ol>
      ) : null}
    </div>
  );
}


function ReviewPanel({
  panel,
  review,
  onClose,
}: {
  panel: Panel;
  review: Review;
  onClose: () => void;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    if (panel && !dialog.current?.open) dialog.current?.showModal();
    if (!panel && dialog.current?.open) dialog.current.close();
  }, [panel]);
  return (
    <dialog
      ref={dialog}
      className={styles.panel}
      aria-label={
        panel === "scorecard" ? "Completed-round scorecards" : "Full after-round leaderboard"
      }
      onCancel={(event) => {
        event.preventDefault();
        onClose();
      }}
    >
      <div className={styles.panelHeader}>
        <h2>
          {panel === "scorecard" ? "Completed rounds" : `Leaderboard · ${review.standingsLabel}`}
        </h2>
        <button type="button" onClick={onClose} aria-label="Close panel">
          <X size={20} />
        </button>
      </div>
      <div className={styles.panelContent}>
        {panel === "scorecard"
          ? review.completedRounds.map((round) => (
              <section key={round.roundNumber} className={styles.cardDetail}>
                <h3>
                  Round {round.roundNumber}{" "}
                  <span>
                    {round.strokes} strokes · {formatScore(round.toPar)}
                  </span>
                </h3>
                <div className={styles.holeGrid}>
                  {round.holes.map((hole) => (
                    <div key={hole.holeNumber}>
                      <span>
                        H{hole.holeNumber} · Par {hole.par}
                      </span>
                      <strong>{hole.strokes}</strong>
                    </div>
                  ))}
                </div>
              </section>
            ))
          : null}
        {panel === "leaderboard" ? (
          <ol className={styles.fullBoard}>
            {review.leaderboard.map((row) => (
              <li key={row.golfer.id}>
                <BoardRow
                  row={row}
                  player={row.golfer.id === review.playerGolferId}
                  tied={review.leaderboard.some(
                    (other) => other.golfer.id !== row.golfer.id && other.position === row.position,
                  )}
                />
              </li>
            ))}
          </ol>
        ) : null}
      </div>
    </dialog>
  );
}
