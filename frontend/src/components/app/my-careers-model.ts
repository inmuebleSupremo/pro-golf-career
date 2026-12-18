export type Save = {
  formatVersion?: number;
  compatible?: boolean;
  saveId: string;
  savedAt: string;
  season: number;
  week: number;
  playerGolferId: string | null;
  playerName?: string | null;
  currentTour?: string | null;
  careerLineageId?: string | null;
};

export const thumbnails = [
  "clubhouse",
  "coastal-links",
  "fairway-stroll",
  "golf-equipment",
  "golfer-follow-through",
  "parkland-course",
  "tournament-flagstick",
] as const;

export function thumbnailFor(save: Save): string {
  const identity = save.careerLineageId || `legacy-slot:${save.saveId}`;
  let hash = 2166136261;
  for (const char of identity) hash = Math.imul(hash ^ char.charCodeAt(0), 16777619);
  return `/scenes/my-careers/thumbnails/${thumbnails[(hash >>> 0) % thumbnails.length]}.webp`;
}

export function featuredAndOtherSaves(saves: Save[]): { featured: Save | null; others: Save[] } {
  const sorted = [...saves].sort((a, b) => Date.parse(b.savedAt) - Date.parse(a.savedAt));
  const autosave = sorted.find((save) => save.saveId === "autosave") ?? null;
  return {
    featured: autosave ?? sorted[0] ?? null,
    others: autosave ? sorted.filter((save) => save.saveId !== "autosave") : sorted,
  };
}

export function golferName(save: Save): string {
  return save.playerName?.trim() || `Season ${save.season} · Week ${save.week}`;
}

export function tourName(save: Save): string | null {
  return save.currentTour === "PRO"
    ? "Pro Tour"
    : save.currentTour === "DEVELOPMENT"
      ? "Development Tour"
      : null;
}

export function customSaveName(save: Save): string | null {
  if (save.saveId === "autosave" || /^career-[0-9a-f]{8}-[0-9a-f-]{27,}$/i.test(save.saveId))
    return null;
  return save.saveId;
}

export function pageCapacity(
  width: number,
  height: number,
  cardHeight: number,
  gap: number,
): number {
  // The grid switches at an 800px viewport; its content box is narrower after page padding.
  const columns = width >= 752 ? 2 : 1;
  return columns * Math.max(1, Math.floor((height + gap) / (cardHeight + gap)));
}
