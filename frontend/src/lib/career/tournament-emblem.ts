import { TOURNAMENT_EMBLEM_PATHS } from "./tournament-emblem-map";

/** Only recorded permanent catalogue IDs can select artwork. */
export function tournamentEmblem(catalogueId: string | null | undefined) {
  if (!catalogueId || !Object.hasOwn(TOURNAMENT_EMBLEM_PATHS, catalogueId)) return null;
  const path = TOURNAMENT_EMBLEM_PATHS[catalogueId as keyof typeof TOURNAMENT_EMBLEM_PATHS];
  const base = `/tournament-emblems/${path}`;
  return {
    src: `${base}/256.webp`,
    srcSet: `${base}/256.webp 256w, ${base}/512.webp 512w, ${base}/1024.webp 1024w`,
  };
}
