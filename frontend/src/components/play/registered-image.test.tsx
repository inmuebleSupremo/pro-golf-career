// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { renderToStaticMarkup } from "react-dom/server";
import { describe, it, expect } from "vitest";
import { readFileSync } from "node:fs";
import artwork from "@/lib/play/image-course-artwork.json";
import type { RegisteredArtwork } from "@/lib/play/registered-image";
import { registeredImageProjector } from "@/lib/play/registered-image";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import { StageHole } from "./hole-transition";
import { RegisteredImageBackground } from "./registered-image-background";
import type { Situation } from "./play-shared";

const art = artwork as RegisteredArtwork;
const data = JSON.parse(
  readFileSync(
    "../backend/src/main/resources/fixtures/image-course-proof/hole-package.json",
    "utf8",
  ),
) as { geometry: NonNullable<HoleGeom["geometry"]> };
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
  geometry: data.geometry,
  ball: { position: data.geometry.tee, lie: "TEE_BOX" },
  artwork: art,
};
const situation: Situation = {
  holeNumber: 7,
  par: 5,
  shotNumber: 1,
  strokesThisHole: 0,
  distanceToPin: 572,
  lie: "TEE_BOX",
  pinLateral: 0,
  minReach: 0,
  maxReach: 300,
  shotRevision: "fixture:7:1",
  guidance: null,
};
function render(h: HoleGeom, reading = false) {
  return renderToStaticMarkup(
    <StageHole
      displayHole={h}
      situation={{ ...situation, lie: h.ball!.lie }}
      pressure={null}
      playbackShot={null}
      phase="play"
      postHole={null}
      aimPoint={h.ball!.position}
      physicalAimDirection={{ x: 0, y: 1 }}
      onPhysicalAimDirection={() => {}}
      showGreenReading={reading}
      onPhysicalPlaybackComplete={() => {}}
      presentation="premium"
      stageViewport={{ width: 1360, height: 625, safeTop: 110, safeBottom: 180 }}
    />,
  );
}

describe("image adapter rendering contracts (not browser appearance)", () => {
  it("uses the three real contexts and registered assets, without a second green/flag renderer", () => {
    expect(render(hole)).toContain(art.views["full-hole"].url);
    const short = {
      ...hole,
      ball: { position: { x: 15.774445405634797, y: 540.7053363509968 }, lie: "FAIRWAY" },
    };
    expect(render(short)).toContain('data-playable-view="around-green"');
    expect(render(short)).toContain(art.views["short-game"].url);
    const green = { ...hole, ball: { position: data.geometry.cup, lie: "GREEN" } };
    const putting = render(green);
    expect(putting).toContain('data-playable-view="putting"');
    expect(putting).toContain(art.views.putting.url);
    expect(putting).not.toContain('aria-label="Flag anchored at cup"');
    expect(putting).not.toContain("-ball)");
    expect(putting).toContain('aria-label="Physical cup opening, 4.25 inches"');
    expect(render({ ...green, artwork: undefined })).not.toContain("/fixtures/image-course-proof/");
  });
  it("retains genuine Read green overlay controls over the artwork", () => {
    const green = {
      ...hole,
      ball: { position: data.geometry.cup, lie: "GREEN" },
      physicalGreen: {
        slopeSamples: [
          { position: data.geometry.cup, elevation: 0, downhillX: 1, downhillY: 0, slope: 0.02 },
        ],
        contours: [],
      },
    };
    expect(render(green, false)).not.toContain('aria-label="Green reading overlay"');
    expect(render(green, true)).toContain('aria-label="Green reading overlay"');
  });
  it("shows a genuine image failure diagnostic and same-projector canonical fallback", async () => {
    (
      globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
    ).IS_REACT_ACT_ENVIRONMENT = true;
    const host = document.createElement("div");
    document.body.append(host);
    const root = createRoot(host);
    const projector = registeredImageProjector(
      art,
      "full-hole",
      { x: 0, y: 0, width: 900, height: 500 },
      [data.geometry.tee, data.geometry.cup],
    );
    const before = projector.project(data.geometry.cup);
    await act(async () =>
      root.render(
        <svg>
          <RegisteredImageBackground hole={hole} projector={projector} />
        </svg>,
      ),
    );
    await act(async () => host.querySelector("image")!.dispatchEvent(new Event("error")));
    expect(host.textContent).toContain("Artwork unavailable");
    expect(host.querySelectorAll("path").length).toBe(data.geometry.regions.length);
    expect(projector.project(data.geometry.cup)).toEqual(before);
    await act(async () => root.unmount());
    host.remove();
  });
});
