"use client";
import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import Link from "next/link";
import { PlayMode } from "./play-mode";
import { Button } from "@/components/ui/button";
import { Select } from "@/components/ui/select";
import type { Situation, Scorecard } from "./play-shared";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import type { ImageProofActions, ProofSubmission } from "@/lib/play/image-proof-actions";
import type { RegisteredArtwork } from "@/lib/play/registered-image";
import artwork from "@/lib/play/image-course-artwork.json";

type Snapshot = {
  sessionId: string;
  complete: boolean;
  situation: Situation;
  hole: Omit<HoleGeom, "courseGeneratorVersion"> & { courseGeneratorVersion: null };
  scorecard: Scorecard;
  scenario: string;
  unsaved: true;
};
type Reply = { state: Snapshot; submission: ProofSubmission };
async function command<T>(body: object, keepalive = false): Promise<T> {
  const response = await fetch("/api/dev/image-course-proof", {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify(body),
    cache: "no-store",
    keepalive,
  });
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(
      error.message ?? `Proof request failed (${response.status}); check activation and sign-in.`,
    );
  }
  return response.status === 204 ? (undefined as T) : ((await response.json()) as T);
}

/** Existing Play Mode, controls and sequence; only its transport and background metadata differ. */
export function ImageCourseProof() {
  const [snapshot, setSnapshot] = useState<Snapshot | null>(null),
    [playing, setPlaying] = useState(false),
    [busy, setBusy] = useState(false),
    [error, setError] = useState<string | null>(null);
  const [scenario, setScenario] = useState("TEE"),
    session = useRef<string | null>(null);
  const pending = useRef<Snapshot | null>(null);
  useEffect(
    () => () => {
      if (session.current)
        void command({ action: "exit", sessionId: session.current }, true).catch(() => {});
    },
    [],
  );
  const exit = useCallback(async () => {
    const id = session.current;
    session.current = null;
    pending.current = null;
    setPlaying(false);
    setSnapshot(null);
    if (id) await command({ action: "exit", sessionId: id }).catch(() => {});
  }, []);
  const onComplete = useCallback(() => setPlaying(false), []);
  async function start() {
    setBusy(true);
    setError(null);
    try {
      if (session.current)
        await command({ action: "exit", sessionId: session.current }).catch(() => {});
      const next = await command<Snapshot>({ action: "start", scenario });
      session.current = next.sessionId;
      setSnapshot(next);
      setPlaying(true);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not start proof");
    } finally {
      setBusy(false);
    }
  }
  const submit = async (action: string, intent?: unknown): Promise<ProofSubmission> => {
    if (!snapshot) throw new Error("Proof session unavailable");
    const reply = await command<Reply>({
      action,
      sessionId: snapshot.sessionId,
      intent,
      expectedShotRevision: snapshot.situation.shotRevision,
    });
    pending.current = reply.state;
    return reply.submission;
  };
  const commit = () => {
    const next = pending.current;
    pending.current = null;
    if (next && next.sessionId === session.current) setSnapshot(next);
  };
  const hole = useMemo(
    () =>
      snapshot
        ? {
            ...snapshot.hole,
            courseGeneratorVersion: undefined,
            artwork: artwork as RegisteredArtwork,
          }
        : null,
    [snapshot],
  );
  const actions: ImageProofActions = {
    strike: (intent) => submit("shot", intent),
    putt: (intent) => submit("putt", intent),
    simShot: () => submit("sim-shot"),
    commit,
    exit,
    onComplete,
    complete: snapshot?.complete ?? false,
  };
  if (playing && snapshot && hole)
    return (
      <PlayMode
        key={snapshot.sessionId}
        id="image-course-proof"
        proofActions={actions}
        event={{
          name: "IBP-04 · Champion’s Bay — unsaved proof",
          location: "Development only · Hole 7",
          courseType: "LINKS",
        }}
        situation={snapshot.situation}
        hole={hole}
        scorecard={snapshot.scorecard}
        leaderboard={[]}
        pressure={null}
        playerGolferId={null}
        courseGeneratorVersion={0}
      />
    );
  return (
    <main className="mx-auto flex w-full max-w-3xl flex-col gap-6 p-6 md:p-10">
      <header className="space-y-2">
        <p className="text-primary text-sm font-medium">Development-only · unsaved</p>
        <h1 className="font-display text-3xl">Champion’s Bay Links — Hole 7</h1>
        <p className="text-muted-foreground">
          One authored par 5, 572 yards, using the genuine Pro Golf Career sporting engine and
          existing controls. No career is created or changed.
        </p>
      </header>
      {snapshot?.complete ? (
        <section aria-live="polite" className="border-border space-y-2 rounded-lg border p-4">
          <h2 className="text-xl font-semibold">
            Hole complete — {snapshot.scorecard.totalStrokes} strokes
          </h2>
          <p className="text-muted-foreground">
            Authoritative Hole 7 score:{" "}
            {snapshot.scorecard.toPar === 0
              ? "E"
              : snapshot.scorecard.toPar > 0
                ? `+${snapshot.scorecard.toPar}`
                : snapshot.scorecard.toPar}
            . The proof stops here; support holes are not offered for play.
          </p>
        </section>
      ) : null}
      <label className="flex flex-col gap-2 text-sm">
        Repeatable starting context
        <Select value={scenario} onChange={(e) => setScenario(e.target.value)} disabled={busy}>
          <option value="TEE">Tee — full manual hole</option>
          <option value="APPROACH">After a genuine opening shot</option>
          <option value="SHORT_GAME">After two genuine preparation shots</option>
          <option value="PUTTING">First green lie reached by genuine simulation</option>
        </Select>
      </label>
      <p className="text-muted-foreground text-sm">
        Prepared contexts use real engine shots and retain their strokes. They do not teleport the
        ball or supply fake outcomes. Seventeen generated slots satisfy round initialization and are
        bypassed automatically.
      </p>
      {error ? (
        <p role="alert" className="text-destructive">
          {error}
        </p>
      ) : null}
      <div className="flex flex-wrap gap-3">
        <Button onClick={start} disabled={busy}>
          {busy
            ? "Preparing genuine round…"
            : snapshot
              ? "Reset and play again"
              : "Enter authored hole"}
        </Button>
        {snapshot ? (
          <Button variant="secondary" onClick={exit} disabled={busy}>
            Close proof session
          </Button>
        ) : null}
        <Link href="/saves" className="text-muted-foreground self-center text-sm underline">
          Return to saved careers
        </Link>
      </div>
      <p className="text-subtle-foreground text-xs">
        Accepted Gate A checkpoint 3511e8a. Technical common-master crops and fixed baked markers
        are temporary. Image appearance is not the sporting authority. Owner browser acceptance
        pending.
      </p>
    </main>
  );
}
