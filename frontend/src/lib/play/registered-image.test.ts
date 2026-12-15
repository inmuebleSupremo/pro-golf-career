import { describe, it, expect } from "vitest";
import { readFileSync } from "node:fs";
import artwork from "./image-course-artwork.json";
import {
  worldToImage,
  imageToWorld,
  registeredImageProjector,
  imageContains,
  type RegisteredArtwork,
  type ImageContext,
} from "./registered-image";
import { scenicFrame } from "./stage-viewport";
import { selectPlayableView } from "./around-green";
import type { HoleGeom, Point } from "./hole-geometry";
const art = artwork as RegisteredArtwork;
const pkg = JSON.parse(
  readFileSync(
    "../backend/src/main/resources/fixtures/image-course-proof/hole-package.json",
    "utf8",
  ),
) as { geometry: NonNullable<HoleGeom["geometry"]> };
const g = pkg.geometry,
  green = g.regions.find((r) => r.surface === "GREEN")!.boundary;
const hole: HoleGeom = {
  holeNumber: 7,
  par: 5,
  length: 572,
  fairwayHalfWidth: 50,
  greenHalfWidth: 32,
  greenDepth: 57,
  elevationDelta: 0,
  hasGreensideBunker: true,
  hasWater: true,
  hasTrees: false,
  pinLateral: 0,
  pinDepth: 0,
  courseType: "LINKS",
  courseFamily: "LINKS",
  layoutSeed: "99613",
  effectiveWind: { x: 0, y: 0, magnitude: 0, unit: "effective yd" },
  puttingPolicy: "PHYSICAL_V1",
  physicalGreen: { slopeSamples: [], contours: [] },
  geometry: g,
  ball: { position: g.tee, lie: "TEE_BOX" },
  artwork: art,
};
describe("registered authored artwork", () => {
  it("keeps exact shared tee/cup anchors and crop offsets", () => {
    expect(worldToImage(art, art.views["full-hole"], g.tee)).toEqual({ x: 703, y: 1090 });
    expect(worldToImage(art, art.views["full-hole"], g.cup)).toEqual({ x: 711, y: 152 });
    for (const context of ["full-hole", "short-game", "putting"] as ImageContext[]) {
      const view = art.views[context];
      for (let i = 0; i < 100; i++) {
        const p = { x: ((i * 17.53) % 200) - 70, y: (i * 31.7) % 650 };
        const back = imageToWorld(art, view, worldToImage(art, view, p));
        expect(Math.hypot(back.x - p.x, back.y - p.y)).toBeLessThan(1e-10);
      }
    }
  });
  it("contains the entire green and the unchanged 40-yard short-game neighbourhood", () => {
    expect(green.every((p) => imageContains(art, art.views.putting, p))).toBe(true);
    for (const p of green)
      for (let angle = 0; angle < Math.PI * 2; angle += Math.PI / 24) {
        expect(
          imageContains(art, art.views["short-game"], {
            x: p.x + 40 * Math.cos(angle),
            y: p.y + 40 * Math.sin(angle),
          }),
        ).toBe(true);
      }
    expect(g.playableBoundary.every((p) => imageContains(art, art.views["full-hole"], p))).toBe(
      true,
    );
  });
  it.each([
    [1360, 625],
    [1440, 900],
    [390, 844],
    [844, 390],
    [768, 1024],
    [1024, 768],
  ])(
    "fits the exact artwork and inverse aim at %sx%s without changing sporting state",
    (width, height) => {
      const before = JSON.stringify(g),
        frame = scenicFrame({ width, height, safeTop: 110, safeBottom: 180 }, 300);
      const scene = {
        x: 0,
        y: frame.safeTop,
        width: frame.height * frame.aspect,
        height: frame.safeHeight,
      };
      for (const context of ["full-hole", "short-game", "putting"] as ImageContext[]) {
        const p = registeredImageProjector(
          art,
          context,
          scene,
          context === "full-hole" ? [g.tee, g.cup] : green,
        );
        expect(p.imageRect.width / p.imageRect.height).toBeCloseTo(
          p.image.width / p.image.height,
          12,
        );
        for (const q of context === "full-hole" ? [g.tee, g.cup] : green) {
          const pixel = p.project(q),
            back = p.unproject(pixel);
          expect(Math.hypot(back.x - q.x, back.y - q.y)).toBeLessThan(1e-9);
          expect(pixel.y).toBeGreaterThanOrEqual(scene.y);
          expect(pixel.y).toBeLessThanOrEqual(scene.y + scene.height);
        }
      }
      expect(JSON.stringify(g)).toBe(before);
    },
  );
  it("exposes out-of-crop targets and out-of-art traces without moving them", () => {
    const scene = { x: 0, y: 0, width: 900, height: 500 },
      target = { x: 0, y: 300 };
    const p = registeredImageProjector(art, "short-game", scene, [g.cup, target]);
    expect(p.image.url).toBe(art.views["full-hole"].url);
    expect(p.notice).toContain("context is unchanged");
    const outside = { x: -1000, y: 1300 },
      expanded = registeredImageProjector(art, "full-hole", scene, [g.cup, outside]);
    expect(expanded.notice).toContain("unpainted");
    const screen = expanded.project(outside),
      back = expanded.unproject(screen);
    expect(screen.x).toBeGreaterThanOrEqual(0);
    expect(screen.y).toBeGreaterThanOrEqual(0);
    expect(back.x).toBeCloseTo(outside.x, 10);
  });
  it("uses the actual ordinary view selector and holds world positions across all contexts", () => {
    const greenPoint = g.cup,
      short: Point = { x: 15.774445405634797, y: 540.7053363509968 };
    expect(selectPlayableView(hole, "TEE_BOX").view).toBe("full-hole");
    expect(
      selectPlayableView({ ...hole, ball: { position: short, lie: "FAIRWAY" } }, "FAIRWAY").view,
    ).toBe("around-green");
    expect(
      selectPlayableView({ ...hole, ball: { position: greenPoint, lie: "GREEN" } }, "GREEN").view,
    ).toBe("putting");
    for (const view of Object.values(art.views))
      expect(imageToWorld(art, view, worldToImage(art, view, short))).toEqual(
        expect.objectContaining({ x: expect.any(Number), y: expect.any(Number) }),
      );
    expect(
      selectPlayableView(
        { ...hole, physicalGreen: null, ball: { position: greenPoint, lie: "GREEN" } },
        "GREEN",
      ).view,
    ).toBe("full-hole");
  });
});
