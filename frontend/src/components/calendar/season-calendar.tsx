"use client";
import { EventCommercialCredits, eventDisplayName, eventPresentingCredit, type EventCommercialIdentity } from "@/components/app/event-commercial";

import { GolferName } from "@/components/career/golfer-profile";

import { useEffect, useRef, useState } from "react";
import { AnimatePresence, motion, useReducedMotion } from "motion/react";
import {
  Check,
  CheckCircle2,
  ChevronLeft,
  ChevronRight,
  CircleSlash2,
  Diamond,
  Plus,
  Trophy,
} from "lucide-react";

import { Button } from "@/components/ui/button";
import { TournamentEmblem } from "@/components/app/tournament-emblem";
import { useEnterEvent, useSkipEvent } from "@/lib/api/manage";
import { eventPrestigeLabel, formatScore, ordinalPosition } from "@/lib/career/labels";
import { tournamentEmblem } from "@/lib/career/tournament-emblem";

export type Finisher = {
  golferId?: string | null;
  nationality?: string | null;
  position: number;
  name: string;
  score: number;
  madeCut: boolean;
  earnings: number;
};
export type EventResult = {
  winner: Finisher | null;
  topThree: Finisher[];
  playerFinish: Finisher | null;
};
export type CalendarEntry = {
  commercialIdentity?: EventCommercialIdentity | null;
  tournamentId: string;
  week: number;
  date?: string;
  catalogueId?: string | null;
  venueId?: string | null;
  tier: string;
  prestige: string;
  entered: boolean;
  name: string;
  location: string;
  hostName: string | null;
  hostRegion: string | null;
  puttingPolicy: string;
  played: boolean;
  result: EventResult | null;
};

/*
 * A real month-grid calendar for the season. Event dates come from the backend's pinned calendar
 * policy; each event spans Thursday–Sunday. A Monday-first week keeps that run in one row.
 */
const MONTH_FULL = [
  "January",
  "February",
  "March",
  "April",
  "May",
  "June",
  "July",
  "August",
  "September",
  "October",
  "November",
  "December",
];
const WEEKDAYS = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
const FIXTURE_YEAR = 2025; // fallback for isolated older UI fixtures without backend dates

export function monthGridRows(year: number, month: number): number {
  return Math.ceil(
    (mondayIndex(new Date(year, month, 1)) + new Date(year, month + 1, 0).getDate()) / 7,
  );
}

function eventDate(entry: Pick<CalendarEntry, "week" | "date">): Date {
  if (entry.date) {
    const [year, month, day] = entry.date.split("-").map(Number);
    return new Date(year, month - 1, day);
  }
  return new Date(FIXTURE_YEAR, 3, 3 + (entry.week - 1) * 7);
}

function monthKey(date: Date): number {
  return date.getFullYear() * 12 + date.getMonth();
}

function monthParts(key: number): { year: number; month: number } {
  return { year: Math.floor(key / 12), month: key % 12 };
}

/** Monday-first weekday index (Mon = 0 … Sun = 6). */
function mondayIndex(date: Date): number {
  return (date.getDay() + 6) % 7;
}

export function SeasonCalendar({
  id,
  entries,
  currentWeek,
  season,
  currentDate,
  playedCount,
}: {
  id: string;
  entries: CalendarEntry[];
  currentWeek: number;
  season: number | null;
  currentDate?: string | null;
  playedCount: number;
}) {
  const months = entries.map((entry) => monthKey(eventDate(entry)));
  const firstMonth = Math.min(...months);
  const lastMonth = Math.max(...months);
  const currentEntry =
    entries.find((entry) => entry.week === currentWeek) ??
    entries.find((entry) => entry.week > currentWeek) ??
    entries[entries.length - 1];
  const currentMonth = Math.min(
    lastMonth,
    Math.max(
      firstMonth,
      monthKey(
        currentDate ? eventDate({ week: currentWeek, date: currentDate }) : eventDate(currentEntry),
      ),
    ),
  );
  const [month, setMonth] = useState(currentMonth);
  const [direction, setDirection] = useState(0);
  const reduce = useReducedMotion();

  // Snap to the current month whenever the game clock crosses into a new one (e.g. advancing weeks
  // from the identity strip while this page is open, or `world` resolving after first paint).
  const trackedMonth = useRef(currentMonth);
  useEffect(() => {
    if (trackedMonth.current !== currentMonth) {
      setDirection(currentMonth >= trackedMonth.current ? 1 : -1);
      trackedMonth.current = currentMonth;
      setMonth(currentMonth);
    }
  }, [currentMonth]);

  function go(delta: number) {
    setDirection(delta);
    setMonth((m) => Math.min(lastMonth, Math.max(firstMonth, m + delta)));
  }

  const { year, month: calendarMonth } = monthParts(month);

  const nextUpId =
    (
      entries.filter((e) => !e.played && e.entered).sort((a, b) => a.week - b.week)[0] ??
      entries.filter((e) => !e.played).sort((a, b) => a.week - b.week)[0]
    )?.tournamentId ?? null;

  return (
    <section className="border-border bg-surface flex flex-1 flex-col gap-2 rounded-xl border p-3 shadow-[var(--shadow-md)] lg:min-h-fit lg:p-4">
      <div className="flex shrink-0 items-center justify-between gap-3">
        <div className="flex flex-wrap items-baseline gap-x-3 gap-y-0.5">
          <h2 className="text-2xl font-bold tracking-[-0.02em]">
            {MONTH_FULL[calendarMonth]} {year}
          </h2>
          <span className="text-muted-foreground text-sm tabular-nums">
            {season != null ? `Season ${season} · ` : ""}
            {playedCount}/{entries.length} played
          </span>
        </div>
        <div className="flex items-center gap-1">
          <Button
            variant="ghost"
            size="icon"
            onClick={() => go(-1)}
            disabled={month <= firstMonth}
            aria-label="Previous month"
          >
            <ChevronLeft className="size-4" aria-hidden="true" />
          </Button>
          <Button
            variant="ghost"
            size="icon"
            onClick={() => go(1)}
            disabled={month >= lastMonth}
            aria-label="Next month"
          >
            <ChevronRight className="size-4" aria-hidden="true" />
          </Button>
        </div>
      </div>

      <div className="hidden min-h-0 flex-1 flex-col lg:flex">
        <div className="grid shrink-0 grid-cols-7">
          {WEEKDAYS.map((d) => (
            <div
              key={d}
              className="text-subtle-foreground px-2 pb-1 text-center text-xs font-semibold tracking-[0.08em] uppercase"
            >
              {d}
            </div>
          ))}
        </div>

        <div className="border-border min-h-0 flex-1 rounded-lg border-t border-l">
          <AnimatePresence mode="wait" initial={false} custom={direction}>
            <motion.div
              key={month}
              className="h-full"
              initial={reduce ? { opacity: 0 } : { opacity: 0, x: direction * 28 }}
              animate={{ opacity: 1, x: 0 }}
              exit={reduce ? { opacity: 0 } : { opacity: 0, x: direction * -28 }}
              transition={{ duration: 0.22, ease: "easeOut" }}
            >
              <MonthGrid
                id={id}
                month={calendarMonth}
                year={year}
                entries={entries}
                currentWeek={currentWeek}
                currentDate={currentDate}
                nextUpId={nextUpId}
              />
            </motion.div>
          </AnimatePresence>
        </div>
      </div>

      <div className="lg:hidden">
        <AnimatePresence mode="wait" initial={false} custom={direction}>
          <motion.div
            key={month}
            initial={reduce ? { opacity: 0 } : { opacity: 0, x: direction * 28 }}
            animate={{ opacity: 1, x: 0 }}
            exit={reduce ? { opacity: 0 } : { opacity: 0, x: direction * -28 }}
            transition={{ duration: 0.22, ease: "easeOut" }}
          >
            <MonthAgenda
              id={id}
              month={calendarMonth}
              year={year}
              entries={entries}
              currentWeek={currentWeek}
              nextUpId={nextUpId}
            />
          </motion.div>
        </AnimatePresence>
      </div>

      {entries.some(e => e.commercialIdentity) ? <details className="text-muted-foreground max-h-40 shrink-0 overflow-auto text-xs">
        <summary className="cursor-pointer">Tournament partner credits</summary>
        <ul className="flex flex-col gap-3 py-2">{entries.filter(e => { const date = eventDate(e); return date.getMonth() === calendarMonth && date.getFullYear() === year; }).map(e => <li key={e.tournamentId}>
          <p className="font-medium break-words">{eventDisplayName(e.name, e.commercialIdentity)}</p>
          <EventCommercialCredits identity={e.commercialIdentity} partners />
        </li>)}</ul>
      </details> : null}
      <Legend />
    </section>
  );
}

function MonthGrid({
  id,
  month,
  year,
  entries,
  currentWeek,
  currentDate,
  nextUpId,
}: {
  id: string;
  month: number;
  year: number;
  entries: CalendarEntry[];
  currentWeek: number;
  currentDate?: string | null;
  nextUpId: string | null;
}) {
  const [failedWednesdayMarks, setFailedWednesdayMarks] = useState<Set<string>>(() => new Set());
  const firstDow = mondayIndex(new Date(year, month, 1));
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const rows = monthGridRows(year, month);
  const days: (number | null)[] = Array.from({ length: rows * 7 }, (_, i) => {
    const day = i - firstDow + 1;
    return day >= 1 && day <= daysInMonth ? day : null;
  });

  // Place each event by its authoritative start date. Standard events span Thu–Sun;
  // historical and non-standard dates retain their existing placement.
  const placed = entries
    .map((entry) => {
      const start = eventDate(entry);
      if (start.getFullYear() !== year || start.getMonth() !== month) return null;
      const startIndex = firstDow + start.getDate() - 1;
      const startCol = startIndex % 7;
      return {
        entry,
        startIndex,
        weekRow: Math.floor(startIndex / 7),
        startCol,
        span: Math.min(4, 7 - startCol),
      };
    })
    .filter(
      (
        p,
      ): p is {
        entry: CalendarEntry;
        startIndex: number;
        weekRow: number;
        startCol: number;
        span: number;
      } => p !== null,
    );

  // Cells an event covers get no day number — the event owns that space.
  const covered = new Set<number>();
  for (const p of placed) for (let i = 0; i < p.span; i++) covered.add(p.startIndex + i);

  // A standard Thursday may use the immediately preceding Wednesday for visual identity.
  // Leave the event card on its actual start date and retain its inline mark in every other case.
  const wednesdayMarks = new Map<number, CalendarEntry>();
  const markedEvents = new Set<string>();
  for (const p of placed) {
    const start = eventDate(p.entry);
    const previous = p.startIndex - 1;
    if (
      start.getDay() !== 4 ||
      p.startCol !== 3 ||
      days[previous] !== start.getDate() - 1 ||
      covered.has(previous) ||
      wednesdayMarks.has(previous) ||
      failedWednesdayMarks.has(p.entry.tournamentId) ||
      !tournamentEmblem(p.entry.catalogueId)
    )
      continue;
    wednesdayMarks.set(previous, p.entry);
    markedEvents.add(p.entry.tournamentId);
  }

  // The Thu–Sun cells of the week the world is currently in — a faint "you are here".
  const currentThu = eventDate({ week: currentWeek, date: currentDate ?? undefined });
  const currentStart =
    currentThu.getFullYear() === year && currentThu.getMonth() === month
      ? firstDow + currentThu.getDate() - 1
      : -1;

  return (
    <div
      className="grid h-full"
      style={{ gridTemplateRows: `repeat(${rows}, minmax(3.5rem, 1fr))` }}
      data-calendar-rows={rows}
    >
      {Array.from({ length: rows }, (_, row) => (
        <div key={row} className="relative grid min-h-0 grid-cols-7">
          {days.slice(row * 7, row * 7 + 7).map((day, col) => {
            const index = row * 7 + col;
            const mark = wednesdayMarks.get(index);
            const inCurrentWeek =
              currentStart >= 0 && index >= currentStart && index < currentStart + 4;
            return (
              <div
                key={col}
                className={`border-border relative min-h-0 border-r border-b p-1 ${
                  day === null
                    ? "bg-surface/40"
                    : inCurrentWeek && !covered.has(index)
                      ? "bg-primary/[0.05]"
                      : ""
                }`}
              >
                {day !== null && !covered.has(index) ? (
                  <span className="text-subtle-foreground relative z-10 text-xs font-medium tabular-nums">
                    {day}
                  </span>
                ) : null}
                {mark ? (
                  <div
                    className="pointer-events-none absolute inset-0 grid place-items-center"
                    data-calendar-emblem-for={mark.tournamentId}
                    aria-hidden="true"
                  >
                    <TournamentEmblem
                      catalogueId={mark.catalogueId}
                      sizes="(min-width: 1536px) 96px, 80px"
                      className="size-24 max-h-[calc(100%-0.5rem)] max-w-[calc(100%-0.5rem)] object-contain"
                      fallback={null}
                      onFailure={() =>
                        setFailedWednesdayMarks((previous) =>
                          new Set(previous).add(mark.tournamentId),
                        )
                      }
                    />
                  </div>
                ) : null}
              </div>
            );
          })}

          {placed
            .filter((p) => p.weekRow === row)
            .map((p) => (
              <div
                key={p.entry.tournamentId}
                className="pointer-events-none absolute inset-y-0 p-1"
                style={{ left: `${(p.startCol / 7) * 100}%`, width: `${(p.span / 7) * 100}%` }}
              >
                <EventChip
                  id={id}
                  entry={p.entry}
                  currentWeek={currentWeek}
                  isNext={p.entry.tournamentId === nextUpId}
                  showInlineEmblem={!markedEvents.has(p.entry.tournamentId)}
                />
              </div>
            ))}
        </div>
      ))}
    </div>
  );
}

function MonthAgenda({
  id,
  month,
  year,
  entries,
  currentWeek,
  nextUpId,
}: {
  id: string;
  month: number;
  year: number;
  entries: CalendarEntry[];
  currentWeek: number;
  nextUpId: string | null;
}) {
  const firstDow = mondayIndex(new Date(year, month, 1));
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const rows = monthGridRows(year, month);
  return (
    <div
      className="border-border divide-border divide-y rounded-lg border"
      data-calendar-rows={rows}
    >
      {Array.from({ length: rows }, (_, row) => {
        const first = Math.max(1, row * 7 - firstDow + 1);
        const last = Math.min(daysInMonth, (row + 1) * 7 - firstDow);
        const weekEntries = entries.filter((entry) => {
          const date = eventDate(entry);
          return (
            date.getFullYear() === year &&
            date.getMonth() === month &&
            Math.floor((firstDow + date.getDate() - 1) / 7) === row
          );
        });
        return (
          <div key={row} className="flex min-w-0 flex-col gap-2 p-2.5">
            <span className="text-subtle-foreground text-xs font-medium tabular-nums">
              {MONTH_FULL[month]} {first}–{last}
            </span>
            {weekEntries.map((entry) => (
              <div key={entry.tournamentId} className="min-w-0">
                <EventChip
                  id={id}
                  entry={entry}
                  currentWeek={currentWeek}
                  isNext={entry.tournamentId === nextUpId}
                  mobileAgenda
                />
              </div>
            ))}
          </div>
        );
      })}
    </div>
  );
}

function EventChip({
  id,
  entry,
  currentWeek,
  isNext,
  mobileAgenda = false,
  showInlineEmblem = true,
}: {
  id: string;
  entry: CalendarEntry;
  currentWeek: number;
  isNext: boolean;
  mobileAgenda?: boolean;
  showInlineEmblem?: boolean;
}) {
  const skip = useSkipEvent(id);
  const enter = useEnterEvent(id);
  const marquee = entry.prestige === "MAJOR" || entry.prestige === "TOUR_CHAMPIONSHIP";
  const actionable = !entry.played && entry.week >= currentWeek;
  const pending = skip.isPending || enter.isPending;

  const ring = isNext ? "ring-1 ring-primary/50" : "";
  const nameClass = `${mobileAgenda ? "whitespace-normal break-words text-sm font-semibold leading-snug" : "truncate text-sm font-semibold leading-tight"} ${marquee ? "text-accent" : ""}`;
  const detailClass = mobileAgenda
    ? "text-muted-foreground break-words text-sm leading-snug"
    : "text-subtle-foreground truncate text-xs leading-tight";
  const cardHeight = mobileAgenda ? "" : "h-full";
  const cardPadding = mobileAgenda ? "py-2" : "py-0";
  const emblemSize = mobileAgenda ? "size-15" : "size-12";
  const emblemSizes = mobileAgenda ? "60px" : "48px";
  const emblem =
    showInlineEmblem && tournamentEmblem(entry.catalogueId) ? (
      <TournamentEmblem
        catalogueId={entry.catalogueId}
        sizes={emblemSizes}
        className={`${emblemSize} shrink-0 object-contain`}
        fallback={null}
      />
    ) : null;
  const locationTitle = entry.hostName
    ? `${entry.location} · ${entry.hostName}, ${entry.hostRegion}`
    : entry.location;
  const subtitle = `${eventPresentingCredit(entry.commercialIdentity) ? eventPresentingCredit(entry.commercialIdentity) + " · " : ""}${entry.location}${entry.hostName ? ` · ${entry.hostName}` : ""} · ${eventPrestigeLabel(entry.prestige)}`;

  if (actionable) {
    const tone = entry.entered
      ? "border-primary/40 bg-primary/[0.12] text-foreground"
      : "border-border border-dashed bg-surface text-muted-foreground";
    return (
      <button
        type="button"
        onClick={() =>
          entry.entered ? skip.mutate(entry.tournamentId) : enter.mutate(entry.tournamentId)
        }
        disabled={pending}
        aria-label={entry.entered ? `Skip ${eventDisplayName(entry.name, entry.commercialIdentity)}` : `Enter ${eventDisplayName(entry.name, entry.commercialIdentity)}`}
        className={`hover:border-primary/60 pointer-events-auto flex ${cardHeight} w-full ${mobileAgenda ? "flex-col items-stretch gap-1" : "items-center gap-2"} rounded-md border px-2.5 ${cardPadding} text-left transition-colors disabled:opacity-60 ${tone} ${ring}`}
      >
        {mobileAgenda ? (
          <>
            <span className="flex w-full min-w-0 items-center gap-2">
              {entry.entered ? (
                <Check className="text-primary size-4 shrink-0" aria-hidden="true" />
              ) : (
                <Plus className="size-4 shrink-0" aria-hidden="true" />
              )}
              {emblem}
              <span className={`min-w-0 flex-1 ${nameClass}`}>{eventDisplayName(entry.name, entry.commercialIdentity)}</span>
            </span>
            <span className="flex w-full min-w-0 items-start justify-between gap-2">
              <span className={`min-w-0 flex-1 ${detailClass}`} title={locationTitle}>
                {subtitle}
              </span>
              <span className="shrink-0 text-xs font-medium whitespace-nowrap">
                {entry.entered ? "Entered" : "Enter"}
              </span>
            </span>
          </>
        ) : (
          <>
            <span className="flex min-w-0 flex-1 items-center gap-2">
              {entry.entered ? (
                <Check className="text-primary size-4 shrink-0" aria-hidden="true" />
              ) : (
                <Plus className="size-4 shrink-0" aria-hidden="true" />
              )}
              {emblem}
              <span className="flex min-w-0 flex-1 flex-col gap-0.5">
                <span className={nameClass}>{eventDisplayName(entry.name, entry.commercialIdentity)}</span>
                <span className={detailClass} title={locationTitle}>
                  {subtitle}
                </span>
              </span>
            </span>
            <span className="shrink-0 text-xs font-medium">
              {entry.entered ? "Entered" : "Enter"}
            </span>
          </>
        )}
      </button>
    );
  }

  // Past / resolved event — read-only, with the outcome written across the span.
  const won = entry.played && entry.result?.playerFinish?.position === 1;
  return (
    <div
      className={`pointer-events-auto flex ${cardHeight} w-full ${mobileAgenda ? "flex-col items-stretch gap-1" : "items-center gap-2"} rounded-md border px-2.5 ${cardPadding} ${
        entry.played
          ? "border-primary/40 bg-primary/[0.08]"
          : "border-border bg-surface/60 border-dashed"
      } ${ring}`}
    >
      {mobileAgenda ? (
        <>
          <span className="flex w-full min-w-0 items-center gap-2">
            {won ? (
              <Trophy className="text-gold size-4 shrink-0" aria-label="You won" />
            ) : entry.played ? (
              <CheckCircle2 className="text-primary size-4 shrink-0" aria-label="Completed" />
            ) : (
              <CircleSlash2
                className="text-subtle-foreground size-4 shrink-0"
                aria-label="Skipped"
              />
            )}
            {emblem}
            <span className={`min-w-0 flex-1 ${nameClass}`}>{eventDisplayName(entry.name, entry.commercialIdentity)}</span>
          </span>
          <div className="flex w-full min-w-0 items-start justify-between gap-2">
            <span className={`min-w-0 flex-1 ${detailClass}`} title={locationTitle}>
              {subtitle}
            </span>
            <div className="shrink-0 whitespace-nowrap">
              <ResultDisplay entry={entry} />
            </div>
          </div>
        </>
      ) : (
        <>
          {won ? (
            <Trophy className="text-gold size-4 shrink-0" aria-label="You won" />
          ) : entry.played ? (
            <CheckCircle2 className="text-primary size-4 shrink-0" aria-label="Completed" />
          ) : (
            <CircleSlash2 className="text-subtle-foreground size-4 shrink-0" aria-label="Skipped" />
          )}
          {emblem}
          <span className="flex min-w-0 flex-1 flex-col gap-0.5">
            <span className={nameClass}>{eventDisplayName(entry.name, entry.commercialIdentity)}</span>
            <span className={detailClass} title={locationTitle}>
              {subtitle}
            </span>
          </span>
          <div className="border-border flex shrink-0 items-center justify-end border-l pl-2">
            <ResultDisplay entry={entry} />
          </div>
        </>
      )}
    </div>
  );
}

function ResultDisplay({ entry }: { entry: CalendarEntry }) {
  return (
    <div className="flex min-w-0 items-center gap-2">
      <PlayerResultDisplay entry={entry} />
      {entry.result?.topThree.length ? (
        <details className="relative text-xs">
          <summary className="text-muted-foreground cursor-pointer">Results</summary>
          <ol className="bg-surface border-border absolute top-full right-0 z-20 mt-1 flex max-w-72 min-w-56 flex-col gap-2 rounded-md border p-2 shadow-[var(--shadow-md)]">
            {entry.result.topThree.map((finish) => (
              <li key={finish.golferId ?? finish.position}>
                <span className="text-muted-foreground mr-2">{finish.position}.</span>
                <GolferName
                  golferId={finish.golferId}
                  name={finish.name}
                  nationality={finish.nationality}
                />
              </li>
            ))}
          </ol>
        </details>
      ) : null}
    </div>
  );
}
function PlayerResultDisplay({ entry }: { entry: CalendarEntry }) {
  if (!entry.played) {
    return <span className="text-subtle-foreground text-sm">Skipped</span>;
  }
  const finish = entry.result?.playerFinish ?? null;
  if (!finish) {
    return (
      <span className="text-subtle-foreground text-sm">
        {entry.entered ? "Did not play" : "Skipped"}
      </span>
    );
  }
  if (!finish.madeCut) {
    return <span className="text-muted-foreground text-sm">Missed cut</span>;
  }
  return (
    <div className="flex items-baseline gap-2">
      <span className="text-lg font-bold tabular-nums">{ordinalPosition(finish.position)}</span>
      <span className="text-muted-foreground font-mono text-sm tabular-nums">
        {formatScore(finish.score)}
      </span>
    </div>
  );
}

function Legend() {
  return (
    <div className="text-subtle-foreground flex shrink-0 flex-wrap items-center gap-x-4 gap-y-1 px-1 text-xs">
      <span className="flex items-center gap-1.5">
        <CheckCircle2 className="text-primary size-3.5" aria-hidden="true" /> Completed
      </span>
      <LegendDot className="border-primary/40 bg-primary/[0.12]" label="Entered" />
      <span className="flex items-center gap-1.5">
        <CircleSlash2 className="size-3.5" aria-hidden="true" /> Skipped
      </span>
      <span className="flex items-center gap-1.5">
        <Diamond className="text-accent size-3" aria-hidden="true" /> Major / Championship
      </span>
      <span className="flex items-center gap-1.5">
        <Trophy className="text-gold size-3" aria-hidden="true" /> You won
      </span>
    </div>
  );
}

function LegendDot({ className, label }: { className: string; label: string }) {
  return (
    <span className="flex items-center gap-1.5">
      <span className={`size-3 rounded-[3px] border ${className}`} aria-hidden="true" />
      {label}
    </span>
  );
}
