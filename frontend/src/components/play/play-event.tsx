"use client";

import { useEffect } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { Button } from "@/components/ui/button";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import { tournamentPresentationHole } from "@/lib/play/play-presentation";
import { PlayMode } from "@/components/play/play-mode";
import { RoundReviewScreen } from "@/components/play/round-review";
import { EventComplete } from "@/components/play/event-complete";
import {
  type CurrentEvent,
  type LeaderboardRow,
  type Scorecard,
  type Situation,
} from "@/components/play/play-shared";
import { usePlayerProfile } from "@/lib/api/queries";
import { isNotFound, isUnauthorized } from "@/lib/api/graphql-client";
import { usePlayingHole, usePlayState } from "@/lib/api/play";

export function PlayEvent({ id }: { id: string }) {
  const router = useRouter();
  const { data, isPending, isError, error, refetch } = usePlayState(id);
  const playerGolferId = usePlayerProfile(id).data?.playerProfile?.golferId ?? null;

  const hasPendingEvent = data?.world?.hasPendingEvent ?? false;
  const playingHole = tournamentPresentationHole(
    (usePlayingHole(id).data?.playingHole ?? null) as HoleGeom | null,
  );

  useEffect(() => {
    if (isError && isUnauthorized(error)) {
      router.push("/login");
      router.refresh();
    }
  }, [isError, error, router]);

  // No event to play (or it just finished) → back to the hub.
  useEffect(() => {
    if (data?.world && !data.world.hasPendingEvent) {
      router.replace(`/career/${id}`);
    }
  }, [data, id, router]);

  if (isPending) return <PlaySkeleton />;

  if (isError) {
    if (isUnauthorized(error)) return null;
    return (
      <PlayMessage
        id={id}
        title={isNotFound(error) ? "This session is no longer available" : "Couldn't load the event"}
        body={
          isNotFound(error)
            ? "Loaded careers don't survive a restart. Reopen it from your saves."
            : "Something went wrong. Head back to the career and try again."
        }
        onRetry={isNotFound(error) ? undefined : () => void refetch()}
      />
    );
  }

  if (!data.world || !hasPendingEvent) return null; // redirecting to the hub

  const situation = data.currentSituation as Situation | null;
  const event = (data.currentEvent as CurrentEvent | null) ?? null;
  const leaderboard = (data.eventLeaderboard as LeaderboardRow[]) ?? [];
  const scorecard = (data.playerScorecard as Scorecard | null) ?? null;
  const pressure = (data.playerPressure as number | null) ?? null;
  const { season, week } = data.world;

  if (data.world.pendingEventPhase === "REVIEW") {
    return <RoundReviewScreen id={id} season={season} review={data.roundReview ?? null} />;
  }

  if (!situation) {
    return (
      <EventComplete
        id={id}
        season={season}
        week={week}
        result={data.finishedEvent ?? null}
      />
    );
  }

  return (
    <PlayMode
      id={id}
      event={event}
      situation={situation}
      hole={playingHole}
      scorecard={scorecard}
      leaderboard={leaderboard}
      pressure={pressure}
      playerGolferId={playerGolferId}
      courseGeneratorVersion={data.world.courseGeneratorVersion}
    />
  );
}

function PlayMessage({ id, title, body, onRetry }: { id: string; title: string; body: string; onRetry?: () => void }) {
  return (
    <div className="flex flex-col items-center gap-4 py-16 text-center">
      <div className="flex flex-col gap-2">
        <p className="text-foreground font-serif text-xl">{title}</p>
        <p className="text-muted-foreground max-w-sm text-sm">{body}</p>
      </div>
      {onRetry ? <Button variant="secondary" onClick={onRetry}>Retry</Button> : null}
      <Button asChild>
        <Link href={`/career/${id}`}>Back to career</Link>
      </Button>
    </div>
  );
}

function PlaySkeleton() {
  return (
    <div aria-hidden="true" className="flex flex-col gap-8">
      <div className="bg-divider h-5 w-24 animate-pulse rounded" />
      <div className="grid gap-8 lg:grid-cols-[1fr_20rem]">
        <div className="border-border bg-surface h-64 animate-pulse rounded-lg border" />
        <div className="border-border bg-surface h-64 animate-pulse rounded-lg border" />
      </div>
    </div>
  );
}
