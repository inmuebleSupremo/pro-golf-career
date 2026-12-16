import catalogue from "./golfer-nationalities.json";

/** Generated from the backend identity catalogue; SVG coverage is independent of AI eligibility. */
const nations = new Map(catalogue.nationalities.map((n) => [n.id, n]));
const aliases: Record<string, string> = catalogue.aliases;
const flags = new Set(catalogue.availableFlags);
export const HUMAN_NATIONALITIES = catalogue.nationalities
  .filter((n) => n.humanAvailable)
  .map((n) => ({ value: n.id, label: n.label }));
export function nationalityInfo(id: string | null | undefined) {
  if (!id) return null;
  return nations.get(aliases[id] ?? id) ?? null;
}
export function nationalityFlagPath(id: string | null | undefined) {
  const flag = nationalityInfo(id)?.flag;
  return localFlagAsset(flag);
}

/** The broader flag library is reusable without granting any new AI/human nationality eligibility. */
export function localFlagAsset(key: string | null | undefined) {
  return key && flags.has(key) ? `/flags/${key}.svg` : null;
}
