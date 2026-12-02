"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";

import { Button } from "@/components/ui/button";
import { gqlRequest } from "@/lib/api/graphql-client";
import { CareerOverviewDocument } from "@/lib/graphql/operations";

type WorldStatus = {
  id: string;
  season: number;
  week: number;
  hasPendingEvent: boolean;
  pendingEventFinished: boolean;
};
type Origin = { id: string; season: number; week: number };
type RecoveryState =
  | { kind: "unconfirmed"; checkFailed?: boolean }
  | { kind: "checking" }
  | { kind: "pending" }
  | { kind: "confirmed"; destination: "hub" | "review" };

const NOTICE_EVENT = "progolf:finish-event-recovery-notice";
const noticeKey = (id: string) => `progolf:finish-event-recovery:${id}`;

/** A read can establish live progress, but cannot establish whether the lost response's autosave succeeded. */
export function assessFinishEventStatus(world: WorldStatus | null, origin: Origin):
  "completed" | "pending" | "inconclusive" {
  if (!world || world.id !== origin.id) return "inconclusive";
  if (world.hasPendingEvent && world.pendingEventFinished &&
      world.season === origin.season && world.week === origin.week) return "pending";
  if (!world.hasPendingEvent &&
      (world.season > origin.season ||
        (world.season === origin.season && world.week > origin.week))) return "completed";
  return "inconclusive";
}

export function useFinishEventRecovery(id: string, season: number | null, week: number | null) {
  const router = useRouter();
  const queryClient = useQueryClient();
  const checking = useRef(false);
  const origin = useRef<Origin | null>(null);
  const [state, setState] = useState<RecoveryState | null>(null);

  const capture = useCallback(() => {
    origin.current = season == null || week == null ? null : { id, season, week };
  }, [id, season, week]);
  const begin = useCallback(() => setState({ kind: "unconfirmed" }), []);
  const check = useCallback(async () => {
    if (checking.current || state?.kind === "confirmed") return;
    checking.current = true;
    setState({ kind: "checking" });
    try {
      // Bypass the 30-second query-cache freshness window. The session id and pre-submit calendar
      // position are part of the proof; an intermediate or unrelated response stays inconclusive.
      const fresh = await gqlRequest(CareerOverviewDocument, { id });
      const submitted = origin.current;
      const outcome = submitted ? assessFinishEventStatus(fresh.world, submitted) : "inconclusive";
      if (outcome === "completed") {
        const destination = fresh.world!.season > submitted!.season ? "review" : "hub";
        setState({ kind: "confirmed", destination });
        queryClient.setQueryData(["career", id], fresh);
        // The play page must remain on its confirmation panel until the player chooses the handoff.
        // Its next mount will fetch fresh state; other live career reads refresh now.
        void queryClient.invalidateQueries({ queryKey: ["play", id], refetchType: "none" });
        void queryClient.invalidateQueries({ queryKey: ["playingHole", id], refetchType: "none" });
        for (const key of ["inbox", "profile", "careerRecords", "seasonReview"]) {
          void queryClient.invalidateQueries({ queryKey: [key, id] });
        }
      } else {
        setState({ kind: outcome === "pending" ? "pending" : "unconfirmed" });
      }
    } catch {
      setState({ kind: "unconfirmed", checkFailed: true });
    } finally {
      checking.current = false;
    }
  }, [id, queryClient, state?.kind]);

  const manualRetry = useCallback((retry: () => void) => {
    if (checking.current || state?.kind !== "pending") return;
    setState(null);
    retry();
  }, [state?.kind]);

  const continueCareer = useCallback(() => {
    if (checking.current || state?.kind !== "confirmed") return;
    window.sessionStorage.setItem(noticeKey(id), "1");
    window.dispatchEvent(new Event(NOTICE_EVENT));
    router.push(state.destination === "review" ? `/career/${id}/offseason` : `/career/${id}`);
    router.refresh();
  }, [id, router, state]);

  return { state, capture, begin, check, manualRetry, continueCareer };
}

/** Shared compact recovery controls for the play screen and Career Hub. */
export function FinishEventRecoveryPanel({
  recovery,
  onManualRetry,
}: {
  recovery: ReturnType<typeof useFinishEventRecovery>;
  onManualRetry: () => void;
}) {
  const { state } = recovery;
  if (!state) return null;
  const confirmed = state.kind === "confirmed";
  const checking = state.kind === "checking";
  return (
    <div role="status" aria-live="polite" className="border-border bg-surface-elevated flex max-w-md flex-col gap-2 rounded-lg border p-4 text-sm">
      <p className="text-foreground font-semibold">{confirmed ? "Event completed" : "Event status unconfirmed"}</p>
      <p className="text-muted-foreground">
        {confirmed ? "Your career has progressed." : "The event may have completed. Check your career status before continuing."}
      </p>
      {confirmed ? (
        <p className="text-warning">
          <strong>Autosave unconfirmed.</strong> Keep this career open and use Save &amp; Return when available.
        </p>
      ) : state.kind === "pending" ? (
        <p className="text-muted-foreground">The original event is still pending. You can check again or retry Finish event manually.</p>
      ) : state.kind === "unconfirmed" && state.checkFailed ? (
        <p className="text-warning">Career status could not be checked. Try again.</p>
      ) : null}
      <div className="flex flex-wrap gap-2">
        {confirmed ? (
          <Button size="sm" onClick={recovery.continueCareer}>
            {state.destination === "review" ? "Open Season Review" : "Open Career Hub"}
          </Button>
        ) : (
          <>
            <Button size="sm" onClick={() => void recovery.check()} disabled={checking}>
              {checking ? "Checking…" : "Check career status"}
            </Button>
            {state.kind === "pending" ? (
              <Button size="sm" variant="secondary" onClick={() => recovery.manualRetry(onManualRetry)}>
                Retry Finish event
              </Button>
            ) : null}
          </>
        )}
      </div>
    </div>
  );
}

/** The warning follows a recovered completion to either destination until the player dismisses it. */
export function FinishEventRecoveryNotice({ id }: { id: string }) {
  const [visible, setVisible] = useState(false);
  useEffect(() => {
    const sync = () => setVisible(window.sessionStorage.getItem(noticeKey(id)) === "1");
    sync();
    window.addEventListener(NOTICE_EVENT, sync);
    return () => window.removeEventListener(NOTICE_EVENT, sync);
  }, [id]);
  if (!visible) return null;
  return (
    <div role="status" className="border-warning/40 bg-surface-elevated flex flex-wrap items-center justify-between gap-3 rounded-lg border px-4 py-3 text-sm">
      <p><strong className="text-foreground">Event completed.</strong> Your career has progressed. <strong className="text-warning">Autosave unconfirmed.</strong> Keep this career open and use Save &amp; Return when available.</p>
      <Button size="sm" variant="ghost" onClick={() => {
        window.sessionStorage.removeItem(noticeKey(id));
        setVisible(false);
      }}>Dismiss</Button>
    </div>
  );
}
