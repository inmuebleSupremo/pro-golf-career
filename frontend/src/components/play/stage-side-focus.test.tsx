import { mkdirSync, writeFileSync } from "node:fs";
import { join } from "node:path";

import { renderToStaticMarkup } from "react-dom/server";
import { describe, expect, it } from "vitest";

import { Hole2d } from "./hole-2d";
import { PhysicalPuttingGreen } from "./physical-putting-green";
import { cupDirectedLine } from "@/lib/play/physical-putting";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import familyCourse from "@/lib/play/course-family-preview-fixtures.json";
import coastalCourse from "@/lib/play/coastal-links-course-fixture.json";
import heathlandCourse from "@/lib/play/premium-heathland-course-fixture.json";
import desertCourse from "@/lib/play/premium-desert-course-fixture.json";
import puttingStates from "@/lib/play/premium-putting-states.json";

const viewport = { width: 1600, height: 900, safeTop: 63, safeBottom: 157 };
const mobileViewport = { width: 390, height: 844, safeTop: 63, safeBottom: 157 };
const samples = [
  ["parkland", familyCourse.find((item) => item.identity === "PARKLAND")!.hole],
  ["woodland", familyCourse.find((item) => item.identity === "WOODLAND")!.hole],
  ["inland-links", coastalCourse.holes[0].hole],
  ["coastal-links", coastalCourse.holes[6].hole],
  ["coastal-links-bay", coastalCourse.holes[8].hole],
  ["heathland", heathlandCourse.holes[3].hole],
  ["desert", desertCourse.holes[3].hole],
] as const;
const fadeSuffix: Record<string, string> = {
  parkland: "premium-fullstage-atmosphere",
  woodland: "premium-fullstage-atmosphere",
  "inland-links": "links-light-band",
  "coastal-links": "links-light-band",
  "coastal-links-bay": "links-light-band",
  heathland: "heath-light",
  desert: "desert-light",
};

function sideStops(svg: string, suffix: string) {
  const gradient = svg.match(
    new RegExp(`<linearGradient id="[^"]+-${suffix}"[^>]*>(.*?)<\\/linearGradient>`),
  )?.[1];
  expect(gradient).toBeDefined();
  return [
    ...gradient!.matchAll(/<stop offset="([^"]+)" stop-color="[^"]+" stop-opacity="([^"]+)"/g),
  ].map(([, offset, opacity]) => `${offset}:${opacity}`);
}

describe("full-stage side focus", () => {
  it("uses one horizontal stop curve across premium hole families", () => {
    const outputDir = process.env.SIDE_FOCUS_CAPTURE_DIR;
    if (outputDir) mkdirSync(outputDir, { recursive: true });
    let fullHoleStops: string[] | undefined;
    for (const [name, raw] of samples) {
      for (const stageViewport of [viewport, mobileViewport]) {
        const svg = renderToStaticMarkup(
          <Hole2d hole={raw as HoleGeom} presentation="premium" stageViewport={stageViewport} />,
        );
        expect(svg).toContain("<svg");
        expect(svg).toContain("viewBox=");
        const stops = sideStops(svg, fadeSuffix[name]);
        expect(stops).toHaveLength(170);
        expect(stops).toContain("0.000:0.9300");
        expect(stops).toContain("0.070:0.9054");
        expect(stops).toContain("0.135:0.8751");
        expect(stops).toContain("0.140:0.8734");
        expect(stops).toContain("0.145:0.8717");
        expect(stops).toContain("0.240:0.8120");
        expect(stops).toContain("0.300:0.7062");
        expect(stops).toContain("0.350:0.4855");
        expect(stops).toContain("0.400:0.0767");
        expect(stops).toContain("0.410:0.0205");
        expect(stops).toContain("0.420:0.0000");
        expect(stops).toContain("0.580:0.0000");
        expect(stops).toContain("0.590:0.0205");
        expect(stops).toContain("0.600:0.0767");
        expect(stops).toContain("0.700:0.7062");
        expect(stops).toContain("1.000:0.9300");
        const left = stops.slice(0, 85).map((stop) => Number(stop.split(":")[1]));
        expect(left.every((opacity, index) => index === 0 || opacity < left[index - 1])).toBe(true);
        expect(stops.slice(85).map((stop) => Number(stop.split(":")[1]))).toEqual(
          [...left].reverse(),
        );
        expect(
          Math.max(...left.slice(1).map((opacity, index) => left[index] - opacity)),
        ).toBeLessThan(0.05);
        for (let index = 0; index <= 84; index++) {
          const distance = 1 - index / 200 / 0.42;
          const eased = distance * distance;
          const previousOpacity = Number(((0.9 * 1.025 * eased) / (eased + 0.025)).toFixed(4));
          if (index < 28) expect(left[index]).toBeGreaterThan(previousOpacity);
          else expect(left[index]).toBe(previousOpacity);
        }
        if (name.startsWith("coastal")) expect(svg).toContain('data-links-open-ocean="true"');
        if (name === "inland-links") expect(svg).not.toContain('data-links-open-ocean="true"');
        if (fullHoleStops) expect(stops).toEqual(fullHoleStops);
        else fullHoleStops = stops;
        if (outputDir)
          writeFileSync(
            join(outputDir, `${name}${stageViewport === mobileViewport ? "-mobile" : ""}.svg`),
            svg.replace("<svg ", '<svg xmlns="http://www.w3.org/2000/svg" '),
          );
      }
    }
    const putt = (puttingStates.links as Record<string, unknown>)["60"] as HoleGeom;
    const putting = renderToStaticMarkup(
      <PhysicalPuttingGreen
        hole={putt}
        ball={null}
        aimDirection={cupDirectedLine(putt.ball!.position, putt.geometry!.cup)}
        onAimDirection={() => {}}
        showReading={false}
        presentation="premium"
        stageViewport={viewport}
      />,
    );
    expect(putting).toContain("Premium links putting terrain");
    expect(sideStops(putting, "side")).toEqual([
      "0.000:0.828",
      "0.095:0.720",
      "0.203:0.522",
      "0.287:0.162",
      "0.350:0.000",
      "0.650:0.000",
      "0.713:0.162",
      "0.797:0.522",
      "0.905:0.720",
      "1.000:0.828",
    ]);
    if (outputDir)
      writeFileSync(
        join(outputDir, "links-putting.svg"),
        putting.replace("<svg ", '<svg xmlns="http://www.w3.org/2000/svg" '),
      );
  }, 90_000);
});
