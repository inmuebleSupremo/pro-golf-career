"use client";

import { useEffect, useLayoutEffect, useRef, useState } from "react";

import { HistoricalResults } from "./historical-results";
import { Select } from "@/components/ui/select";
import { Button } from "@/components/ui/button";
import { SpokeEmpty, useSpokeGate } from "@/components/career/spoke";
import { SeasonCalendar, type CalendarEntry } from "@/components/calendar/season-calendar";
import { SimSeasonControl } from "@/components/command/identity-strip";
import {
  useCareerOverview,
  usePinPlacementStatus,
  usePlayerCalendar,
  usePlayerFitness,
} from "@/lib/api/queries";
import {
  useAcknowledgeScheduleReview,
  useAdoptV5PinPlacement,
  useSetResting,
} from "@/lib/api/manage";

export function CalendarView({ id }: { id: string }) {
  const [historicalSeason, setHistoricalSeason] = useState<number | null>(null);
  const query = usePlayerCalendar(id);
  const world = useCareerOverview(id).data?.world ?? null;
  const { mutate: acknowledgeScheduleReview } = useAcknowledgeScheduleReview(id);
  const leaveTimer = useRef<number | null>(null);
  const pageRef = useRef<HTMLDivElement>(null);

  // A short delay cancels React Strict Mode's development-only setup/cleanup probe. The real route unmount
  // then records that the player had the chance to review the authoritative Schedule screen.
  useEffect(() => {
    if (leaveTimer.current != null) {
      window.clearTimeout(leaveTimer.current);
      leaveTimer.current = null;
    }
    if (!query.isSuccess) return;
    return () => {
      leaveTimer.current = window.setTimeout(() => acknowledgeScheduleReview(), 0);
    };
  }, [acknowledgeScheduleReview, query.isSuccess]);

  const gate = useSpokeGate(query);
  const entries = [...((query.data?.playerCalendar as CalendarEntry[]) ?? [])].sort(
    (a, b) => a.week - b.week,
  );
  const playedCount = entries.filter((e) => e.played).length;
  const hasCalendar = !gate && entries.length > 0 && historicalSeason === null;

  // Measure the real space below the persistent identity strip and the shell's bottom padding.
  // On narrow screens the page keeps its natural height and may scroll vertically.
  useLayoutEffect(() => {
    const page = pageRef.current;
    if (!page) return;
    const update = () => {
      if (!hasCalendar || !window.matchMedia("(min-width: 64rem)").matches) {
        page.style.removeProperty("height");
        return;
      }
      const bottomPadding =
        Number.parseFloat(window.getComputedStyle(page.parentElement!).paddingBottom) || 0;
      page.style.height = `${Math.max(0, window.innerHeight - page.getBoundingClientRect().top - bottomPadding)}px`;
    };
    update();
    window.addEventListener("resize", update);
    window.visualViewport?.addEventListener("resize", update);
    return () => {
      window.removeEventListener("resize", update);
      window.visualViewport?.removeEventListener("resize", update);
      page.style.removeProperty("height");
    };
  }, [hasCalendar]);

  return (
    <div ref={pageRef} className="flex flex-col gap-3">
      {world && world.season > 1 ? (
        <label className="text-muted-foreground flex shrink-0 items-center gap-3 text-sm">
          Season
          <Select
            aria-label="Calendar season"
            value={historicalSeason ?? "current"}
            onChange={(event) =>
              setHistoricalSeason(
                event.target.value === "current" ? null : Number(event.target.value),
              )
            }
          >
            <option value="current">Season {world.season} — current schedule</option>
            {Array.from({ length: world.season - 1 }, (_, index) => world.season - 1 - index).map(
              (season) => (
                <option key={season} value={season}>
                  Season {season} results
                </option>
              ),
            )}
          </Select>
        </label>
      ) : null}
      {historicalSeason === null ? (
        <SeasonControlBar id={id} resting={query.data?.playerResting ?? null} />
      ) : null}
      {historicalSeason !== null ? (
        <HistoricalResults id={id} season={historicalSeason} />
      ) : (
        (gate ??
        (entries.length === 0 ? (
          <SpokeEmpty>No events on the calendar yet.</SpokeEmpty>
        ) : (
          <SeasonCalendar
            id={id}
            entries={entries}
            currentWeek={world?.week ?? 1}
            currentDate={world?.currentDate ?? null}
            season={world?.season ?? null}
            playedCount={playedCount}
          />
        )))
      )}
    </div>
  );
}

function SeasonControlBar({ id, resting }: { id: string; resting: boolean | null }) {
  return (
    <div className="border-border bg-surface flex shrink-0 flex-col gap-2 rounded-lg border px-4 py-2.5 sm:flex-row sm:flex-wrap sm:items-center sm:justify-between lg:gap-x-4">
      <AvailabilityBar id={id} resting={resting} />
      <PinPlacementBar id={id} />
      <div className="flex flex-wrap items-center gap-2">
        <RestSeasonButton id={id} resting={resting} />
        <SimSeasonControl id={id} buttonVariant="primary" />
      </div>
    </div>
  );
}

/** A narrow career-management affordance; it never changes an active or completed event. */
function PinPlacementBar({ id }: { id: string }) {
  const status = usePinPlacementStatus(id);
  const adopt = useAdoptV5PinPlacement(id);
  if (!status.data) return null;
  const policy = status.data.pinPlacementStatus;
  const legacy = policy.defaultVersion === "LEGACY_V1";
  if (!legacy) return null;
  return (
    <div className="text-muted-foreground flex min-w-0 flex-wrap items-center gap-2 text-xs">
      <span className="text-foreground font-medium">
        Historical pins · {policy.legacyScheduledEvents} future event
        {policy.legacyScheduledEvents === 1 ? "" : "s"}
      </span>
      <Button
        variant="secondary"
        size="sm"
        onClick={() => adopt.mutate()}
        disabled={!policy.canAdoptV5 || adopt.isPending}
      >
        {policy.canAdoptV5 ? "Adopt corrected pins" : "Finish current event first"}
      </Button>
    </div>
  );
}

const AVAILABILITY_TONE: Record<string, { label: string; dot: string }> = {
  AVAILABLE: { label: "Available", dot: "bg-success" },
  RESTING: { label: "Resting", dot: "bg-info" },
  RECOVERING: { label: "Recovering", dot: "bg-gold" },
  INJURED: { label: "Injured", dot: "bg-destructive" },
};

/**
 * Season availability: physical status and the authoritative standing rest decision.
 */
function AvailabilityBar({ id, resting }: { id: string; resting: boolean | null }) {
  const availability = usePlayerFitness(id).data?.playerFitness?.availability ?? null;
  const tone = availability ? AVAILABILITY_TONE[availability] : null;
  return (
    <div className="flex min-w-0 flex-wrap items-center gap-x-3 gap-y-0.5">
      <span className="flex items-center gap-2 font-medium">
        {tone ? <span className={`size-2 rounded-full ${tone.dot}`} aria-hidden="true" /> : null}
        {tone ? tone.label : "Availability"}
      </span>
      <span className="text-muted-foreground text-sm">
        {resting === null
          ? "Season decision unavailable."
          : resting
            ? "Resting — sitting out every event this season."
            : "Playing your schedule."}
      </span>
    </div>
  );
}

function RestSeasonButton({ id, resting }: { id: string; resting: boolean | null }) {
  const setRestingMutation = useSetResting(id);
  return (
    <Button
      variant="secondary"
      size="sm"
      disabled={resting === null || setRestingMutation.isPending}
      onClick={() => {
        if (resting !== null && !setRestingMutation.isPending) setRestingMutation.mutate(!resting);
      }}
    >
      {resting ? "Resume playing" : "Rest this season"}
    </Button>
  );
}
