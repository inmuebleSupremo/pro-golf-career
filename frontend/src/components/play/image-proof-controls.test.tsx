// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, it, expect, vi } from "vitest";
import { PlayMode } from "./play-mode";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import type { ImageProofActions } from "@/lib/play/image-proof-actions";
import type { Situation, Outcome } from "./play-shared";
const state = vi.hoisted(() => ({
  career: vi.fn(),
  resolved: vi.fn(),
  phase: "play",
  locked: false,
  done: vi.fn(),
}));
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
    run: async (_o: unknown, work: () => Promise<unknown>) => work(),
  }),
}));
vi.mock("@/components/play/audio-controls", () => ({ AudioControls: () => null }));
vi.mock("@/components/play/hole-transition", () => ({ StageHole: () => <div /> }));
vi.mock("@/components/play/use-play-sequence", () => ({
  usePlaySequence: ({ situation, hole }: { situation: Situation; hole: HoleGeom }) => ({
    displaySituation: situation,
    displayHole: hole,
    playbackShot: null,
    lastOutcome: null,
    postHole: null,
    phase: state.phase,
    locked: state.locked,
    onShotResolved: state.resolved,
    onSimJump: vi.fn(),
    onPhysicalPlaybackComplete: vi.fn(),
    onTracePlaybackComplete: vi.fn(),
  }),
}));
vi.mock("@/lib/api/play", () => ({
  usePlayShot: () => ({ isPending: false, mutateAsync: state.career }),
  usePlayPutt: () => ({ isPending: false, mutateAsync: state.career }),
  usePlayPhysicalPutt: () => ({ isPending: false, mutateAsync: state.career }),
  useSimShot: () => ({ isPending: false, mutateAsync: state.career }),
  useSimHole: () => ({ isPending: false }),
  useSimRound: () => ({ isPending: false }),
  useSimEvent: () => ({ isPending: false }),
}));
let host: HTMLDivElement, root: Root;
const outcome = { outcome: null, stale: true };
const actions: ImageProofActions = {
  strike: vi.fn(async () => outcome),
  putt: vi.fn(async () => outcome),
  simShot: vi.fn(async () => outcome),
  commit: vi.fn(),
  exit: vi.fn(async () => {}),
  onComplete: state.done,
  complete: false,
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
  shotRevision: "session:7:1",
  aimEnvelope: { minX: -400, maxX: 500, minY: -100, maxY: 800 },
  guidance: {
    safe: { x: 0, y: 200 },
    primary: { x: 0, y: 240 },
    aggressive: { x: 0, y: 280 },
    strategicOptions: [],
    clubs: [
      {
        club: "DRIVER",
        label: "Driver",
        nominalCarry: 240,
        normalReach: 280,
        families: [
          { family: "FULL", available: true, shapes: [{ shape: "STRAIGHT", available: true }] },
        ],
      },
    ],
  },
};
function render(lie = "TEE_BOX", complete = false) {
  const hole = {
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
    layoutSeed: "1",
    effectiveWind: { x: 0, y: 0, magnitude: 0, unit: "yd" },
    puttingPolicy: "PHYSICAL_V1",
    physicalGreen: { slopeSamples: [], contours: [] },
    geometry: { tee: { x: 0, y: 0 }, cup: { x: 0, y: 572 }, playableBoundary: [], regions: [] },
    ball: { position: lie === "GREEN" ? { x: 0, y: 570 } : { x: 0, y: 0 }, lie },
  } as HoleGeom;
  act(() =>
    root.render(
      <PlayMode
        id="proof"
        event={{ name: "Unsaved proof", location: "Development", courseType: "LINKS" }}
        situation={{ ...situation, lie }}
        hole={hole}
        scorecard={null}
        leaderboard={[]}
        pressure={null}
        playerGolferId={null}
        courseGeneratorVersion={0}
        proofActions={{ ...actions, complete }}
      />,
    ),
  );
}
beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  vi.clearAllMocks();
  state.phase = "play";
  state.locked = false;
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
});
afterEach(() => {
  act(() => root.unmount());
  host.remove();
});
it("submits the real BallStrikeDock intent through fixture transport, not career mutations", async () => {
  render();
  const button = [...host.querySelectorAll("button")].find((b) =>
    b.textContent?.includes("Play shot"),
  )!;
  expect(button).toBeDefined();
  await act(async () => button.click());
  expect(actions.strike).toHaveBeenCalledWith(
    expect.objectContaining({
      club: "DRIVER",
      shotFamily: "FULL",
      shotShape: "STRAIGHT",
      expectedShotRevision: "session:7:1",
    }),
  );
  expect(state.career).not.toHaveBeenCalled();
  const menu = host.querySelector<HTMLSelectElement>('select[aria-label="Simulation actions"]')!;
  expect([...menu.options].map((o) => o.textContent)).toEqual(["Sim", "Sim this shot"]);
});
it("routes existing physical putting controls through the same fixture boundary", async () => {
  render("GREEN");
  const button = [...host.querySelectorAll("button")].find(
    (b) => b.textContent?.trim() === "Roll putt",
  )!;
  expect(button).toBeDefined();
  await act(async () => button.click());
  expect(actions.putt).toHaveBeenCalledWith(
    expect.objectContaining({ expectedShotRevision: "session:7:1", direction: { x: 0, y: 1 } }),
  );
  expect(state.career).not.toHaveBeenCalled();
});
it("waits through genuine playback/score phases before handing completion to the fixture", () => {
  state.phase = "holeout";
  state.locked = true;
  render("GREEN", true);
  expect(state.done).not.toHaveBeenCalled();
  state.phase = "score";
  render("GREEN", true);
  expect(state.done).not.toHaveBeenCalled();
  state.phase = "wipe";
  render("GREEN", true);
  expect(state.done).toHaveBeenCalledTimes(1);
});
it("snapshots the originating shot before committing returned live state", async () => {
  const resolved: Outcome = {
    finalSurface: "FAIRWAY",
    carry: 231,
    lateral: 0,
    distanceRemaining: 300,
    holed: false,
    hazardEntered: false,
    penaltyStrokes: 0,
    strokes: 1,
  };
  vi.mocked(actions.strike).mockResolvedValueOnce({ outcome: resolved, stale: false });
  render();
  const button = [...host.querySelectorAll("button")].find((b) =>
    b.textContent?.includes("Play shot"),
  )!;
  await act(async () => button.click());
  expect(state.resolved).toHaveBeenCalled();
  expect(actions.commit).toHaveBeenCalled();
  expect(state.resolved.mock.invocationCallOrder[0]).toBeLessThan(
    vi.mocked(actions.commit).mock.invocationCallOrder[0],
  );
});
