import type { Outcome, Situation } from "@/components/play/play-shared";
import type { Point } from "@/lib/play/hole-geometry";
import { formatShotDistance } from "@/lib/play/distance";
import { humanize } from "@/lib/play/options";

export function nextSportingStroke(situation: Pick<Situation, "strokesThisHole">): number {
  return situation.strokesThisHole + 1;
}

export function isOutOfBoundsOutcome(outcome: Outcome | null | undefined): boolean {
  return outcome?.settlement?.contact.surface === "OUT_OF_BOUNDS";
}

export function previousOobContact(
  outcome: Outcome | null | undefined,
  shotStarting: boolean,
): Point | null {
  return !shotStarting && isOutOfBoundsOutcome(outcome)
    ? outcome!.settlement!.contact.position
    : null;
}

export function oobDockSummary(outcome: Outcome): { title: string; detail: string } | null {
  if (!isOutOfBoundsOutcome(outcome)) return null;
  const lie = outcome.settlement?.ball.lie;
  return {
    title: `Out of bounds · +${outcome.penaltyStrokes} penalty`,
    detail: `${formatShotDistance(outcome.carry)} carry · Replay from ${lie ? humanize(lie).toLowerCase() : "previous position"}`,
  };
}
