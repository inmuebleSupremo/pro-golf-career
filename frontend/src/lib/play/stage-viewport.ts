/** Pixel bounds of the full scenic viewport and the unobstructed decision area. */
export type StageViewport = Readonly<{
  width: number;
  height: number;
  safeTop: number;
  safeBottom: number;
}>;

/** A peripheral HUD leaves the established camera bounds intact; a central HUD needs vertical clearance. */
export function shotHudOverlapsCourseCentre(hudRight: number, viewportWidth: number): boolean {
  return hudRight > viewportWidth / 2;
}

export function shotHudReservedTop(headerBottom: number, hudHeight: number, overlapsCourseCentre: boolean): number {
  return headerBottom + 16 + (overlapsCourseCentre ? 8 + Math.max(0, hudHeight) : 0);
}

/** Stacked play likewise preserves its prior padding unless the HUD crosses the course centre. */
export function stackedShotHudPadding(hudHeight: number, overlapsCourseCentre: boolean): number {
  return overlapsCourseCentre ? Math.max(0, hudHeight) + 32 : 16;
}

export function scenicFrame(viewport: StageViewport | undefined, safeHeight: number) {
  if (!viewport || viewport.width <= 0 || viewport.height <= 0) {
    return { height: safeHeight, safeTop: 0, safeHeight, aspect: 1.8 };
  }
  const available = Math.max(1, viewport.height - viewport.safeTop - viewport.safeBottom);
  const scale = safeHeight / available;
  return {
    height: viewport.height * scale,
    safeTop: viewport.safeTop * scale,
    safeHeight,
    aspect: viewport.width / viewport.height,
  };
}
