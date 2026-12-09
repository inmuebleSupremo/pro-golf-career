// @vitest-environment happy-dom
import { act, type ReactNode } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import samples from "@/lib/play/course-family-preview-fixtures.json";
import puttingStates from "@/lib/play/premium-putting-states.json";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import type { Scorecard, Situation } from "./play-shared";
import { PlayMode } from "./play-mode";

const resolved = {
  finalSurface: "FAIRWAY",
  carry: 180,
  lateral: 0,
  distanceRemaining: 150,
  holed: false,
  hazardEntered: false,
  penaltyStrokes: 0,
  strokes: 1,
};
vi.mock("next/navigation", () => ({ useRouter: () => ({ push: vi.fn() }) }));
vi.mock("@/lib/play/golf-audio", () => ({
  golfAudio: {
    startScene: vi.fn(),
    stopScene: vi.fn(),
    setFamily: vi.fn(),
    stopEffects: vi.fn(),
    unlock: vi.fn(),
  },
}));
vi.mock("@/components/loading/foreground-loading-provider", () => ({
  useForegroundOperation: () => ({
    hasPendingForegroundOperation: false,
    isPending: false,
    run: async (_options: unknown, work: () => Promise<unknown>) => work(),
  }),
}));
vi.mock("@/components/play/audio-controls", () => ({ AudioControls: () => <span>Audio</span> }));
vi.mock("@/components/play/hole-transition", () => ({
  StageHole: ({
    showCourseLimits,
    showGreenReading,
  }: {
    showCourseLimits: boolean;
    showGreenReading: boolean;
  }) => (
    <div
      data-stage-course-limits={String(showCourseLimits)}
      data-stage-read-green={String(showGreenReading)}
    />
  ),
}));
vi.mock("@/components/play/ball-strike-dock", () => ({
  BallStrikeDock: ({
    auxiliary,
    onSubmit,
  }: {
    auxiliary: ReactNode;
    onSubmit: () => Promise<void>;
  }) => (
    <footer>
      {auxiliary}
      <button onClick={() => void onSubmit()}>Begin shot</button>
    </footer>
  ),
  Detail: () => null,
  DockField: () => null,
  ShotTechniqueControl: () => null,
}));
vi.mock("@/components/play/use-play-sequence", () => ({
  usePlaySequence: ({ situation, hole }: { situation: Situation; hole: HoleGeom | null }) => ({
    displaySituation: situation,
    displayHole: hole,
    playbackShot: null,
    postHole: null,
    lastOutcome: null,
    phase: "play",
    locked: false,
    onShotResolved: vi.fn(),
    onSimJump: vi.fn(),
    onPhysicalPlaybackComplete: vi.fn(),
    onTracePlaybackComplete: vi.fn(),
  }),
}));
vi.mock("@/lib/api/play", () => ({
  usePlayShot: () => ({
    isPending: false,
    mutateAsync: async () => ({ playShot: { stale: false, outcome: resolved } }),
  }),
  usePlayPutt: () => ({ isPending: false }),
  usePlayPhysicalPutt: () => ({ isPending: false }),
  useSimEvent: () => ({ isPending: false }),
  useSimHole: () => ({ isPending: false }),
  useSimRound: () => ({ isPending: false }),
  useSimShot: () => ({ isPending: false, mutateAsync: async () => ({ simShot: resolved }) }),
}));

const baseHole = (samples as { hole: HoleGeom }[])[0].hole;
const scorecard = { roundNumber: 1, toPar: 0, currentHole: 2 } as Scorecard;
const situation = (holeNumber = 2, lie = "TEE_BOX"): Situation => ({
  holeNumber,
  par: 4,
  shotNumber: 1,
  strokesThisHole: 0,
  distanceToPin: 353,
  lie,
  pinLateral: 0,
  minReach: 0,
  maxReach: 300,
  shotRevision: `hole-${holeNumber}`,
  guidance: null,
});

let host: HTMLDivElement;
let root: Root;
function render(hole: HoleGeom, current = situation()) {
  act(() =>
    root.render(
      <PlayMode
        id="career-one"
        event={{ name: "Autumn Open", location: "Spain", courseType: "PARKLAND" }}
        situation={current}
        hole={hole}
        scorecard={scorecard}
        leaderboard={[]}
        pressure={null}
        playerGolferId={null}
        courseGeneratorVersion={8}
      />,
    ),
  );
}
function button(text: string): HTMLButtonElement {
  const found = [...host.querySelectorAll("button")].find(
    (item) => item.textContent?.trim() === text,
  );
  if (!found) throw new Error(`Missing ${text}`);
  return found;
}
function stageState(name: string) {
  return host.querySelector(`[data-stage-${name}]`)?.getAttribute(`data-stage-${name}`);
}
beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
});
afterEach(() => {
  act(() => root.unmount());
  host.remove();
  document.body.style.overflow = "";
});

describe("Course limits gameplay control", () => {
  it("is off by default, toggles manually, and dismisses when a shot begins or hole changes", async () => {
    render(baseHole);
    expect(stageState("course-limits")).toBe("false");
    expect(button("Course limits").getAttribute("aria-pressed")).toBe("false");
    act(() => button("Course limits").click());
    expect(stageState("course-limits")).toBe("true");
    expect(button("Course limits").getAttribute("aria-pressed")).toBe("true");
    act(() => button("Course limits").click());
    expect(stageState("course-limits")).toBe("false");
    act(() => button("Course limits").click());
    await act(async () => {
      button("Begin shot").click();
      await Promise.resolve();
    });
    expect(stageState("course-limits")).toBe("false");
    act(() => button("Course limits").click());
    render({ ...baseHole, holeNumber: 3 }, situation(3));
    expect(stageState("course-limits")).toBe("false");
  });

  it("hides and dismisses Course limits on the same-hole transition to Around the Green", () => {
    const putting = Object.values(puttingStates)[0]["60"] as unknown as HoleGeom;
    const green = putting.geometry!.regions.find((region) => region.surface === "GREEN")!.boundary;
    const fullHole = { ...putting, ball: { position: putting.geometry!.tee, lie: "TEE_BOX" } };
    const nearGreen = {
      ...putting,
      ball: {
        position: { x: Math.min(...green.map((point) => point.x)) - 5, y: putting.geometry!.cup.y },
        lie: "FIRST_CUT",
      },
    };
    render(fullHole, situation(putting.holeNumber));
    act(() => button("Course limits").click());
    expect(stageState("course-limits")).toBe("true");
    render(nearGreen, situation(putting.holeNumber, "FIRST_CUT"));
    expect(host.querySelector("footer")?.textContent).not.toContain("Course limits");
    expect(host.querySelector("footer > div")?.className).toBe("flex items-center gap-2");
    expect(stageState("course-limits")).toBe("false");
    expect(button("Read green")).toBeTruthy();
    act(() => button("Read green").click());
    expect(stageState("read-green")).toBe("true");
    render(fullHole, situation(putting.holeNumber));
    expect(stageState("course-limits")).toBe("false");
    expect(button("Course limits").getAttribute("aria-pressed")).toBe("false");
  });

  it("dismisses when a simulated shot begins", async () => {
    render(baseHole);
    act(() => button("Course limits").click());
    const sim = host.querySelector<HTMLSelectElement>('[aria-label="Simulation actions"]')!;
    await act(async () => {
      sim.value = "0";
      sim.dispatchEvent(new Event("change", { bubbles: true }));
      await Promise.resolve();
    });
    expect(stageState("course-limits")).toBe("false");
  });

  it("does not offer Course limits in the dedicated physical putting view", () => {
    const putting = Object.values(puttingStates)[0]["60"] as unknown as HoleGeom;
    render(putting, situation(putting.holeNumber, "GREEN"));
    expect(host.textContent).not.toContain("Course limits");
    expect(stageState("course-limits")).toBe("false");
  });
});
