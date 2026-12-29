import type { EventCommercialIdentity } from "@/components/app/event-commercial";
import { GolferName } from "@/components/career/golfer-profile";
import { humanize } from "../../lib/play/options";
import { formatShotDistance } from "../../lib/play/distance";
import { isOutOfBoundsOutcome, nextSportingStroke, oobDockSummary } from "@/lib/play/out-of-bounds-presentation";

/** Shared types, helpers, and presentational pieces used by both the play console and the end-of-event screen. */

export const ROUNDS_PER_EVENT = 4;

export type Situation = {
  holeNumber: number;
  par: number;
  shotNumber: number;
  strokesThisHole: number;
  distanceToPin: number;
  lie: string;
  pinLateral: number;
  minReach: number;
  maxReach: number;
  shotRevision: string;
  aimEnvelope?: { minX: number; maxX: number; minY: number; maxY: number } | null;
  guidance?: {
    safe: { x: number; y: number };
    primary: { x: number; y: number };
    aggressive: { x: number; y: number };
    clubs: { club: string; label: string; nominalCarry: number; normalReach: number;
      families: { family: string; available: boolean; reason?: string | null;
        shapes: { shape: string; available: boolean; reason?: string | null }[] }[] }[];
    strategicOptions: { role: string; aimPoint: { x: number; y: number }; suggestedClub: string;
      suggestedFamily: string; routeSummary: string; exposureSummary: string }[];
  } | null;
};

/** A browser selection derived only from the server's current availability projection. */
export type ShotSelection = { club: string; technique: string; shape: string };

type GuidedClub = NonNullable<Situation["guidance"]>["clubs"][number];
type GuidedFamily = GuidedClub["families"][number];

/**
 * Returns a legal non-putting choice from the current server-authored availability map.
 * A still-legal player choice wins; otherwise this selects the nearest legal club and its
 * first legal family/shape. The server remains authoritative when the shot is submitted.
 */
export function validShotSelection(situation: Situation, current?: ShotSelection,
                                   allowFringePutt = true): ShotSelection {
  const lie = situation.lie.toUpperCase();
  if (lie === "GREEN") return { club: "PUTTER", technique: "PUTT", shape: "STRAIGHT" };
  if (allowFringePutt && lie === "FRINGE" && current?.technique === "PUTT") {
    return { club: current.club, technique: "PUTT", shape: "STRAIGHT" };
  }

  const clubs = situation.guidance?.clubs ?? [];
  const legalClubs = clubs.filter((club) => legalFamilies(club).length > 0);
  if (legalClubs.length === 0) {
    return {
      club: current?.club ?? defaultClub(situation),
      technique: current?.technique && current.technique !== "PUTT" ? current.technique : "FULL",
      shape: current?.shape ?? "STRAIGHT",
    };
  }

  const club = legalClubs.find((candidate) => candidate.club === current?.club)
    ?? legalClubs.reduce((best, candidate) =>
      Math.abs(candidate.nominalCarry - situation.distanceToPin) < Math.abs(best.nominalCarry - situation.distanceToPin)
        ? candidate
        : best,
    );
  const families = legalFamilies(club);
  const family = families.find((candidate) => candidate.family === current?.technique) ?? families[0];
  const shapes = family.shapes.filter((candidate) => candidate.available);
  const shape = shapes.find((candidate) => candidate.shape === current?.shape) ?? shapes[0];
  return { club: club.club, technique: family.family, shape: shape.shape };
}

function legalFamilies(club: GuidedClub): GuidedFamily[] {
  return club.families.filter((family) => family.available && family.shapes.some((shape) => shape.available));
}

export type Outcome = {
  finalSurface: string;
  carry: number;
  lateral: number;
  distanceRemaining: number;
  /** Server-authoritative result; do not infer this from the display distance. */
  holed: boolean;
  hazardEntered: boolean;
  penaltyStrokes: number;
  strokes: number;
  settlement?: {
    contact: { position: { x: number; y: number }; surface: string };
    recoveryPosition?: { x: number; y: number } | null;
    recoveryKind: string;
    ball: { position: { x: number; y: number }; lie: string };
  } | null;
  trace?: {
    club: string;
    origin: { x: number; y: number };
    aimPoint: { x: number; y: number };
    contact: { position: { x: number; y: number }; surface: string };
    airbornePath?: { progress: number; position: { x: number; y: number }; height: number }[];
    backspinRpm?: number;
    groundPath?: { kind: string; position: { x: number; y: number }; heightYards: number }[];
    roll?: { from: { x: number; y: number }; to: { x: number; y: number } } | null;
    transition?: { kind: string; from: { x: number; y: number }; to: { x: number; y: number } } | null;
    finalPoint: { x: number; y: number };
  } | null;
  physicalPutt?: {
    trajectory: { timeSeconds: number; position: { x: number; y: number }; speedYardsPerSecond: number }[];
    finalPosition: { x: number; y: number };
    holed: boolean;
    terminalCondition: string;
  } | null;
};

export type LeaderboardRow = {
  position: number;
  golfer: { id: string; name: string; nationality?: string | null; compactName?: string | null };
  score: number;
  roundsPlayed: number;
};

export type HoleScore = { holeNumber: number; par: number; strokes: number };

export type Scorecard = {
  roundNumber: number;
  currentHole: number;
  toPar: number;
  totalStrokes: number;
  holes: HoleScore[];
};

export type CurrentEvent = { commercialIdentity?: EventCommercialIdentity | null; name: string; location: string; courseType: string; hostName?: string | null; hostRegion?: string | null };

export function formatScore(score: number): string {
  if (score === 0) return "E";
  return score > 0 ? `+${score}` : `${score}`;
}

/** Colour for a score relative to par: under reads as success, over as destructive, level as neutral. */
export function scoreToneClass(relToPar: number): string {
  if (relToPar < 0) return "text-success";
  if (relToPar > 0) return "text-destructive";
  return "text-foreground";
}

/** A leaderboard position as an ordinal, e.g. 1 → "1st", 12 → "12th". */
export function ordinal(position: number): string {
  const suffix =
    position % 100 >= 11 && position % 100 <= 13
      ? "th"
      : (["th", "st", "nd", "rd"][position % 10] ?? "th");
  return `${position}${suffix}`;
}

export function defaultClub(s: Situation): string {
  if (s.guidance?.clubs.length) {
    return s.guidance.clubs.reduce((best, candidate) =>
      Math.abs(candidate.nominalCarry - s.distanceToPin) < Math.abs(best.nominalCarry - s.distanceToPin) ? candidate : best,
    ).club;
  }
  if (s.lie.toUpperCase().includes("GREEN")) return "PUTTER";
  if (s.distanceToPin >= 220) return "DRIVER";
  if (s.distanceToPin >= 60) return "IRON";
  return "WEDGE";
}

export function clampTarget(s: Situation): number {
  return Math.round(Math.min(Math.max(s.distanceToPin, s.minReach), s.maxReach));
}

/** Formats server distances in yards for player-facing, close-range feedback. */
export function formatRemainingDistance(distanceYards: number): string {
  return formatShotDistance(distanceYards);
}

/** The player-facing outcome state, preserving the server's hole-out result verbatim. */
export function outcomeFeedback(outcome: Outcome): { holed: boolean; remainingDistance: string | null } {
  return outcome.holed
    ? { holed: true, remainingDistance: null }
    : { holed: false, remainingDistance: formatShotDistance(outcome.distanceRemaining, outcome.physicalPutt != null) };
}

export function Stat({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex flex-col gap-1">
      <span className="text-subtle-foreground text-xs tracking-[0.08em] uppercase">{label}</span>
      <span className="text-foreground font-mono text-lg tabular-nums">{value}</span>
    </div>
  );
}

export function OutcomeNote({ outcome, situation }: { outcome: Outcome; situation?: Situation }) {
  const feedback = outcomeFeedback(outcome);
  const physicalPutt = outcome.physicalPutt != null;
  if (isOutOfBoundsOutcome(outcome)) {
    return <div className="grid min-w-0 grid-cols-1 gap-x-4 gap-y-2 text-sm min-[400px]:grid-cols-2">
      <ResultValue label="Previous carry" value={formatShotDistance(outcome.carry)} />
      <ResultValue label="Contact surface" value="Out of bounds" />
      <ResultValue label="Penalty" value={`+${outcome.penaltyStrokes} ${outcome.penaltyStrokes === 1 ? "stroke" : "strokes"}`} />
      <ResultValue label="Current lie" value={humanize(situation?.lie ?? outcome.settlement!.ball.lie)} />
      <ResultValue label="Remaining to pin" value={formatShotDistance(situation?.distanceToPin ?? outcome.distanceRemaining)} />
      {situation ? <ResultValue label="Next stroke" value={String(nextSportingStroke(situation))} /> : null}
      <p className="text-subtle-foreground min-[400px]:col-span-2">Stroke and distance: replay from the previous ball position with one penalty stroke.</p>
    </div>;
  }
  return (
    <div className="grid min-w-0 grid-cols-1 gap-x-4 gap-y-2 text-sm min-[400px]:grid-cols-2">
      <ResultValue label={physicalPutt ? "Ball moved" : "Previous carry"} value={formatShotDistance(outcome.carry, physicalPutt)} />
      <ResultValue label="Final lie" value={humanize(outcome.finalSurface)} />
      <ResultValue label="Remaining to pin" value={feedback.holed ? "Holed" : feedback.remainingDistance ?? "—"} />
      {(outcome.hazardEntered || outcome.penaltyStrokes > 0) ? (
        <div className="flex flex-wrap gap-x-2 text-destructive min-[400px]:col-span-2">
          {outcome.hazardEntered ? <span>Hazard</span> : null}
          {outcome.penaltyStrokes > 0 ? <span>+{outcome.penaltyStrokes} penalty</span> : null}
        </div>
      ) : null}
    </div>
  );
}

export function OobDockStatus({ outcome }: { outcome: Outcome | null | undefined }) {
  const summary = outcome && oobDockSummary(outcome);
  if (!summary) return null;
  return <div aria-live="polite" className="min-w-0 text-xs">
    <p className="text-destructive font-medium">{summary.title}</p>
    <p className="text-subtle-foreground">{summary.detail}</p>
  </div>;
}

function ResultValue({ label, value }: { label: string; value: string }) {
  return <div className="min-w-0">
    <span className="text-subtle-foreground block text-xs">{label}</span>
    <span className="text-foreground block break-words font-medium tabular-nums">{value}</span>
  </div>;
}

export function ScorecardStrip({ scorecard }: { scorecard: Scorecard }) {
  return (
    <div className="border-border bg-surface overflow-x-auto rounded-lg border px-4 py-3">
      <div className="flex items-stretch gap-1">
        {scorecard.holes.map((hole) => (
          <HoleCell key={hole.holeNumber} hole={hole} />
        ))}
      </div>
    </div>
  );
}

function HoleCell({ hole }: { hole: HoleScore }) {
  const relToPar = hole.strokes - hole.par;
  return (
    <div className="flex min-w-8 flex-col items-center gap-1">
      <span className="text-subtle-foreground font-mono text-xs tabular-nums">{hole.holeNumber}</span>
      <span
        className={`flex size-7 items-center justify-center rounded font-mono text-sm tabular-nums ${
          relToPar < 0
            ? "bg-success/[0.12] text-success font-medium"
            : relToPar > 0
              ? "bg-destructive/[0.10] text-destructive"
              : "text-foreground"
        }`}
      >
        {hole.strokes}
      </span>
    </div>
  );
}

export function Leaderboard({
  rows,
  playerGolferId,
  embedded = false,
}: {
  rows: LeaderboardRow[];
  playerGolferId: string | null;
  /** When embedded in the translucent end-of-event scorecard, drop the solid card chrome so the scene shows through. */
  embedded?: boolean;
}) {
  const top = rows.slice(0, 10);
  const playerRow = playerGolferId ? rows.find((r) => r.golfer.id === playerGolferId) : null;
  const showPlayerBelow = playerRow && !top.some((r) => r.golfer.id === playerGolferId);
  const cutHasPassed = rows.some((row) => row.roundsPlayed > 2);
  const listClass = embedded
    ? "divide-border/50 flex flex-col divide-y"
    : "divide-divider border-border bg-surface flex flex-col divide-y overflow-hidden rounded-lg border";

  return (
    <div className="flex flex-col gap-4">
      {embedded ? (
        <h2 className="text-subtle-foreground text-xs font-medium tracking-[0.12em] uppercase">Final standings</h2>
      ) : null}
      {rows.length === 0 ? (
        <p className="border-border text-muted-foreground rounded-lg border border-dashed px-5 py-8 text-center text-sm">
          No standings yet.
        </p>
      ) : (
        <ul className={listClass}>
          {top.map((row) => (
            <LeaderboardRowItem key={row.golfer.id} row={row} isPlayer={row.golfer.id === playerGolferId}
              missedCut={cutHasPassed && row.roundsPlayed === 2} />
          ))}
          {showPlayerBelow ? (
            <>
              <li className="text-subtle-foreground px-4 py-1 text-center text-xs">···</li>
              <LeaderboardRowItem row={playerRow} isPlayer missedCut={cutHasPassed && playerRow.roundsPlayed === 2} />
            </>
          ) : null}
        </ul>
      )}
    </div>
  );
}

function LeaderboardRowItem({ row, isPlayer, missedCut }: { row: LeaderboardRow; isPlayer: boolean; missedCut: boolean }) {
  return (
    <li className={`flex items-center justify-between gap-3 px-4 py-2.5 ${isPlayer ? "bg-primary/[0.08]" : ""}`}>
      <span className="flex min-w-0 items-center gap-3">
        <span className="text-subtle-foreground w-5 text-right font-mono text-sm tabular-nums">{row.position}</span>
        <span className={`truncate text-sm ${isPlayer ? "text-foreground font-medium" : ""}`}>
          <GolferName golferId={row.golfer.id} name={row.golfer.name} nationality={row.golfer.nationality} />
          {isPlayer ? " (you)" : ""}
        </span>
        {missedCut ? <span className="text-destructive text-xs" title="Missed cut after two rounds" aria-label="Missed cut after two rounds">MC</span> : null}
      </span>
      <span className="font-mono text-sm tabular-nums">{formatScore(row.score)}</span>
    </li>
  );
}
