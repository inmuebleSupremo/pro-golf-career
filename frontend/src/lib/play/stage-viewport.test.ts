import { describe, expect, it } from "vitest";

import { PHYSICAL_PUTTING_PRESENTATION } from "./physical-putting";
import { scenicFrame, shotHudOverlapsCourseCentre, shotHudReservedTop, stackedShotHudPadding } from "./stage-viewport";

describe("full-bleed scenic framing", () => {
  it("retains pre-HUD desktop framing for full-hole, around-green and putting cameras", () => {
    // The owner screenshots are 1362×624. The HUD ends near x=264, clear of the course centre at x=681.
    const width = 1362;
    const height = 624;
    const headerBottom = 42;
    const hudHeight = 124;
    const safeBottom = height - 489 + 16;
    const overlapsCourseCentre = shotHudOverlapsCourseCentre(264, width);
    expect(overlapsCourseCentre).toBe(false);
    const safeTop = shotHudReservedTop(headerBottom, hudHeight, overlapsCourseCentre);
    expect(safeTop).toBe(headerBottom + 16); // established develop camera clearance
    expect(stackedShotHudPadding(hudHeight, overlapsCourseCentre)).toBe(16);
    const available = height - safeTop - safeBottom;
    expect(available).toBe(415);
    expect(height - (headerBottom + 8 + hudHeight + 16) - safeBottom).toBe(283); // regressed clearance
    for (const [view, cameraHeight] of [["full hole", 440],
      ["around green", PHYSICAL_PUTTING_PRESENTATION.height],
      ["putting", PHYSICAL_PUTTING_PRESENTATION.height]] as const) {
      const frame = scenicFrame({ width, height, safeTop, safeBottom }, cameraHeight);
      expect(height / frame.height, view).toBeCloseTo(available / cameraHeight);
      expect(frame.safeTop * height / frame.height).toBeCloseTo(headerBottom + 16);
    }
  });

  it.each([
    ["narrow phone", 320, 720, 86, 58, 306, true],
    ["landscape phone", 667, 375, 52, 58, 376, true],
    ["wide landscape", 800, 375, 52, 58, 376, false],
  ] as const)("reserves only the space needed by the %s HUD", (_name, width, height, headerBottom, hudHeight, hudRight, expectedOverlap) => {
    const overlapsCourseCentre = shotHudOverlapsCourseCentre(hudRight, width);
    expect(overlapsCourseCentre).toBe(expectedOverlap);
    const safeTop = shotHudReservedTop(headerBottom, hudHeight, overlapsCourseCentre);
    expect(safeTop).toBe(headerBottom + 16 + (expectedOverlap ? 8 + hudHeight : 0));
    expect(stackedShotHudPadding(hudHeight, overlapsCourseCentre)).toBe(expectedOverlap ? hudHeight + 32 : 16);
    expect(scenicFrame({ width, height, safeTop, safeBottom: 130 }, 300).safeTop).toBeGreaterThan(0);
  });

  it("keeps the playable corridor at its previous pixel scale while extending scenery under chrome", () => {
    const viewport = { width: 1600, height: 900, safeTop: 72, safeBottom: 180 };
    const frame = scenicFrame(viewport, 440);
    const scale = (viewport.height - viewport.safeTop - viewport.safeBottom) / 440;
    expect(frame.safeTop * scale).toBeCloseTo(viewport.safeTop);
    expect((frame.height - frame.safeTop - frame.safeHeight) * scale).toBeCloseTo(viewport.safeBottom);
    expect(frame.height * frame.aspect).toBeCloseTo(viewport.width / scale);
  });

  it("adapts to a narrow safe area without changing its internal height", () => {
    const frame = scenicFrame({ width: 390, height: 844, safeTop: 80, safeBottom: 265 }, 300);
    expect(frame.safeHeight).toBe(300);
    expect(frame.aspect).toBeCloseTo(390 / 844);
    expect(frame.height).toBeGreaterThan(300);
  });
});
