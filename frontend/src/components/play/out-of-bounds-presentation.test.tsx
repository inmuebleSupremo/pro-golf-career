import { renderToStaticMarkup } from "react-dom/server";
import { describe, expect, it } from "vitest";

import samples from "@/lib/play/course-family-preview-fixtures.json";
import coastal from "@/lib/play/coastal-links-course-fixture.json";
import heathland from "@/lib/play/premium-heathland-course-fixture.json";
import desert from "@/lib/play/premium-desert-course-fixture.json";
import puttingStates from "@/lib/play/premium-putting-states.json";
import { canonicalRenderModel } from "@/lib/play/canonical-geometry";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import {
  nextSportingStroke,
  oobDockSummary,
  previousOobContact,
} from "@/lib/play/out-of-bounds-presentation";
import { Hole2d } from "./hole-2d";
import { PhysicalPuttingGreen } from "./physical-putting-green";
import { OobDockStatus, OutcomeNote, type Outcome, type Situation } from "./play-shared";
import { ShotInformationHud } from "./shot-information-hud";
import { CourseLimitsOverlay, PreviousOobMarker } from "./sporting-boundary";

const baseHole = (samples as { hole: HoleGeom }[])[0].hole;
const geometry = baseHole.geometry!;
const wind = baseHole.effectiveWind;
const situation = (strokesThisHole: number, lie = "TEE_BOX", distanceToPin = 353): Situation => ({
  holeNumber: 1,
  par: 4,
  shotNumber: Math.floor(strokesThisHole / 2) + 1,
  strokesThisHole,
  distanceToPin,
  lie,
  pinLateral: 0,
  minReach: 0,
  maxReach: 300,
  shotRevision: "test",
});
const outcome = (lie = "TEE_BOX", contactSurface = "OUT_OF_BOUNDS"): Outcome => ({
  finalSurface: lie,
  carry: 247,
  lateral: 38,
  distanceRemaining: 353,
  holed: false,
  hazardEntered: true,
  penaltyStrokes: contactSurface === "OUT_OF_BOUNDS" ? 1 : 0,
  strokes: contactSurface === "OUT_OF_BOUNDS" ? 2 : 1,
  settlement: {
    contact: { position: { x: 45, y: 247 }, surface: contactSurface },
    recoveryKind: contactSurface === "OUT_OF_BOUNDS" ? "OUT_OF_BOUNDS_REPLAY" : "NONE",
    ball: { position: geometry.tee, lie },
  },
});

describe("optional authoritative course limits", () => {
  it("masks only the exterior of the exact effective polygon with neutral tint and hatching", () => {
    const model = canonicalRenderModel(geometry);
    const view = { x: 0, y: 0, width: 220, height: 440 };
    const markup = renderToStaticMarkup(
      <svg>
        <CourseLimitsOverlay
          boundary={geometry.playableBoundary}
          project={model.project}
          view={view}
        />
      </svg>,
    );
    const first = model.project(geometry.playableBoundary[0]);
    expect(markup).toContain(`M${first.x} ${first.y}`);
    expect(markup).toContain(`M0 0h220v440h-220Z M${first.x} ${first.y}`);
    expect(markup).toContain('data-course-limits-overlay="canonical"');
    expect(markup).toContain('pointer-events="none"');
    expect(markup).toContain('patternUnits="userSpaceOnUse"');
    expect(markup).toContain('fill="var(--background)"');
    expect(markup).toContain('fill-rule="evenodd"');
    expect(markup).not.toContain("data-boundary-stake");
    expect(markup).not.toContain('stroke-width="2.5"');
    const shifted = geometry.playableBoundary.map((point) => ({ ...point, x: point.x + 7 }));
    const shiftedMarkup = renderToStaticMarkup(
      <svg>
        <CourseLimitsOverlay boundary={shifted} project={model.project} view={view} />
      </svg>,
    );
    expect(shiftedMarkup).toContain(
      `M${model.project(shifted[0]).x} ${model.project(shifted[0]).y}`,
    );
    expect(shiftedMarkup).not.toContain(`M${first.x} ${first.y}L`);
  });

  it("leaves ordinary scenes untouched, then shades only on request across premium families and fallback", () => {
    const holes = [
      baseHole,
      coastal.holes[0].hole,
      heathland.holes[0].hole,
      desert.holes[0].hole,
    ] as HoleGeom[];
    for (const hole of holes) {
      for (const presentation of ["premium", "polished"] as const) {
        const ordinary = renderToStaticMarkup(
          <Hole2d hole={hole} presentation={presentation} previewAspect={1.3} />,
        );
        expect(ordinary).not.toContain("data-course-limits-overlay");
        expect(ordinary).not.toContain("data-boundary-stake");
        const inspected = renderToStaticMarkup(
          <Hole2d hole={hole} presentation={presentation} previewAspect={1.3} showCourseLimits />,
        );
        expect(inspected).toContain('data-course-limits-overlay="canonical"');
        expect(inspected).not.toContain("data-boundary-stake");
        expect(inspected.match(/viewBox="([^"]+)"/)?.[1]).toBe(
          ordinary.match(/viewBox="([^"]+)"/)?.[1],
        );
      }
    }
  });

  it("shows actual prior contact only inside the camera and clears it when a shot starts", () => {
    const result = outcome();
    const contact = previousOobContact(result, false);
    expect(contact).toEqual(result.settlement!.contact.position);
    expect(previousOobContact(result, true)).toBeNull();
    expect(previousOobContact(outcome("TEE_BOX", "FAIRWAY"), false)).toBeNull();
    expect(previousOobContact(null, false)).toBeNull();
    const view = { x: 0, y: 0, width: 100, height: 100 };
    const project = (point: { x: number; y: number }) => point;
    const visible = renderToStaticMarkup(
      <svg>
        <PreviousOobMarker contact={{ x: 35, y: 40 }} project={project} view={view} />
      </svg>,
    );
    expect(visible).toContain('data-previous-oob-contact="true"');
    expect(visible).toContain("OOB");
    expect(
      renderToStaticMarkup(
        <svg>
          <PreviousOobMarker contact={{ x: 135, y: 40 }} project={project} view={view} />
        </svg>,
      ),
    ).not.toContain("data-previous-oob-contact");
  });

  it("projects a prior contact in full-hole and close cameras without moving an off-screen point", () => {
    const point = geometry.playableBoundary[0];
    const full = renderToStaticMarkup(
      <Hole2d
        hole={baseHole}
        presentation="premium"
        previewAspect={1.3}
        previousOobContact={point}
        showCourseLimits
      />,
    );
    expect(full).toContain('data-previous-oob-contact="true"');
    expect(full.indexOf("data-previous-oob-contact")).toBeGreaterThan(
      full.indexOf("data-course-limits-overlay"),
    );
    const putting = Object.values(puttingStates)[0]["60"] as unknown as HoleGeom;
    const props = {
      hole: putting,
      ball: null,
      aimDirection: { x: 0, y: 1 },
      onAimDirection: () => {},
      showReading: false,
      presentation: "premium",
      aroundGreen: true,
    };
    const close = renderToStaticMarkup(
      <PhysicalPuttingGreen {...props} previousOobContact={putting.geometry!.cup} />,
    );
    expect(close).not.toContain("data-course-limits-overlay");
    expect(close).toContain('data-previous-oob-contact="true"');
    for (const family of Object.values(puttingStates)) {
      const familyHole = family["60"] as unknown as HoleGeom;
      const familyView = renderToStaticMarkup(
        <PhysicalPuttingGreen {...props} hole={familyHole} />,
      );
      expect(familyView).not.toContain("data-course-limits-overlay");
    }
    const absent = renderToStaticMarkup(
      <PhysicalPuttingGreen {...props} previousOobContact={{ x: 1_000_000, y: 1_000_000 }} />,
    );
    expect(absent).not.toContain('data-previous-oob-contact="true"');
    expect(absent).not.toContain("data-course-limits-overlay");
    const puttingView = renderToStaticMarkup(
      <PhysicalPuttingGreen {...props} aroundGreen={false} />,
    );
    expect(puttingView).not.toContain("data-course-limits-overlay");
  });
});

describe("sporting OOB communication", () => {
  it.each([
    [0, 1],
    [1, 2],
    [2, 3],
    [4, 5],
  ] as const)("shows stroke %i + 1 from accumulated strokes", (strokes, expected) => {
    const current = situation(strokes);
    expect(nextSportingStroke(current)).toBe(expected);
    const markup = renderToStaticMarkup(
      <ShotInformationHud situation={current} wind={wind} geometry={geometry} />,
    );
    expect(markup).toContain(`Stroke ${expected}`);
    expect(markup).not.toContain(`Shot ${current.shotNumber}`);
  });

  it("explains tee replay with contact, penalty, restored lie and next stroke", () => {
    const result = outcome();
    expect(oobDockSummary(result)).toEqual({
      title: "Out of bounds · +1 penalty",
      detail: "247 yd carry · Replay from tee box",
    });
    const dock = renderToStaticMarkup(<OobDockStatus outcome={result} />);
    expect(dock).toContain("Out of bounds · +1 penalty");
    const details = renderToStaticMarkup(<OutcomeNote outcome={result} situation={situation(2)} />);
    for (const text of [
      "Previous carry",
      "247 yd",
      "Contact surface",
      "Out of bounds",
      "Penalty",
      "+1 stroke",
      "Current lie",
      "Tee box",
      "Remaining to pin",
      "353 yd",
      "Next stroke",
      ">3<",
      "Stroke and distance",
    ])
      expect(details).toContain(text);
    expect(details).not.toContain("Hazard");
    expect(details).not.toContain("Final lie");
  });

  it("uses the restored non-tee lie and cumulative penalties after consecutive OOB shots", () => {
    const rough = outcome("PRIMARY_ROUGH");
    expect(oobDockSummary(rough)?.detail).toContain("Replay from primary rough");
    const details = renderToStaticMarkup(
      <OutcomeNote outcome={rough} situation={situation(4, "PRIMARY_ROUGH", 121)} />,
    );
    expect(details).toContain("Primary rough");
    expect(details).toContain("121 yd");
    expect(details).toContain(">5<");
  });

  it("preserves ordinary shot result wording", () => {
    const ordinary = { ...outcome("FAIRWAY", "FAIRWAY"), hazardEntered: false };
    expect(oobDockSummary(ordinary)).toBeNull();
    const details = renderToStaticMarkup(
      <OutcomeNote outcome={ordinary} situation={situation(1, "FAIRWAY")} />,
    );
    expect(details).toContain("Final lie");
    expect(details).toContain("Fairway");
    expect(details).not.toContain("Stroke and distance");
  });
});
