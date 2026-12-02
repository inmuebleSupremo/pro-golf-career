// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import type { Scorecard, Situation } from "./play-shared";
import { PlayMode } from "./play-mode";

const state = vi.hoisted(() => ({ push: vi.fn(), stopScene: vi.fn(), locked: false, foreground: false }));
vi.mock("next/navigation", () => ({ useRouter: () => ({ push: state.push }) }));
vi.mock("@/lib/play/golf-audio", () => ({ golfAudio: { startScene: vi.fn(), stopScene: state.stopScene,
  setFamily: vi.fn(), stopEffects: vi.fn(), unlock: vi.fn() } }));
vi.mock("@/components/loading/foreground-loading-provider", () => ({ useForegroundOperation: () =>
  ({ hasPendingForegroundOperation: state.foreground, isPending: state.foreground }) }));
vi.mock("@/components/play/audio-controls", () => ({ AudioControls: () => <span>Audio</span> }));
vi.mock("@/components/play/hole-transition", () => ({ StageHole: () => <div data-testid="stage" /> }));
vi.mock("@/components/play/ball-strike-dock", () => ({ BallStrikeDock: () => <footer data-testid="dock" />,
  Detail: () => null, DockField: () => null, ShotTechniqueControl: () => null }));
vi.mock("@/components/play/use-play-sequence", () => ({ usePlaySequence: ({ situation, hole }: {
  situation: Situation; hole: null }) => ({ displaySituation: situation, displayHole: hole,
  playbackShot: null, postHole: null, lastOutcome: null, phase: "play", locked: state.locked,
  onShotResolved: vi.fn(), onSimJump: vi.fn(), onPhysicalPlaybackComplete: vi.fn(),
  onTracePlaybackComplete: vi.fn() }) }));
vi.mock("@/lib/api/play", () => ({
  usePlayShot: () => ({ isPending: false }), usePlayPutt: () => ({ isPending: false }),
  usePlayPhysicalPutt: () => ({ isPending: false }), useSimEvent: () => ({ isPending: false }),
  useSimHole: () => ({ isPending: false }), useSimRound: () => ({ isPending: false }),
  useSimShot: () => ({ isPending: false }),
}));

const situation: Situation = { holeNumber: 7, par: 4, shotNumber: 2, strokesThisHole: 1,
  distanceToPin: 120, lie: "FAIRWAY", pinLateral: 0, minReach: 0, maxReach: 200,
  shotRevision: "shot-7", guidance: null };
const scorecard = { roundNumber: 2, toPar: -3, currentHole: 7 } as Scorecard;
let host: HTMLDivElement;
let root: Root;
function render() { act(() => root.render(<PlayMode id="career-one" event={{ name: "Autumn Open", location: "Spain", courseType: "PARKLAND" }}
  situation={situation} hole={null} scorecard={scorecard} leaderboard={[]} pressure={null}
  playerGolferId={null} courseGeneratorVersion={9} />)); }
function click(label: string) {
  const found = [...host.querySelectorAll("button")].find((button) => button.getAttribute("aria-label") === label
    || button.textContent?.trim() === label);
  if (!found) throw new Error(`Missing ${label}`);
  act(() => found.click());
}
beforeEach(() => {
  (globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT = true;
  state.push.mockClear(); state.stopScene.mockClear(); state.locked = false; state.foreground = false;
  host = document.createElement("div"); document.body.append(host); root = createRoot(host);
});
afterEach(() => { act(() => root.unmount()); host.remove(); document.body.style.overflow = ""; });

describe("tournament exit", () => {
  it("confirms current context and only follows the existing Career Hub path after confirmation", () => {
    render();
    const header = host.querySelector("header")!;
    expect(header.className).toContain("px-4 py-2.5");
    expect(header.querySelector('[aria-label="Leave tournament"]')?.textContent).toContain("Leave");
    click("Leave tournament");
    const dialog = host.querySelector("dialog")!;
    expect(dialog.open).toBe(true);
    expect(dialog.textContent).toContain("Autumn Open");
    expect(dialog.querySelector("h2")?.textContent).toBe("Leave tournament?");
    const stats = [...dialog.querySelectorAll("dl dd")].map((item) => item.textContent?.trim());
    expect(stats).toEqual(["2", "7 / 18", "-3"]);
    expect(dialog.textContent).toContain("Continue from the Career Hub.");
    expect(dialog.textContent).toContain("Leaving does not create a new save.");
    expect(state.push).not.toHaveBeenCalled();
    click("Keep playing");
    expect(dialog.open).toBe(false);
    expect(state.push).not.toHaveBeenCalled();
    click("Leave tournament");
    act(() => [...dialog.querySelectorAll("button")].find((button) => button.textContent === "Leave tournament")!.click());
    expect(state.stopScene).toHaveBeenCalled();
    expect(state.push).toHaveBeenCalledWith("/career/career-one");
  });

  it("disables exit while playback or foreground simulation is active", () => {
    state.locked = true; render();
    expect(host.querySelector<HTMLButtonElement>('[aria-label="Leave tournament"]')?.disabled).toBe(true);
    state.locked = false; state.foreground = true; render();
    expect(host.querySelector<HTMLButtonElement>('[aria-label="Leave tournament"]')?.disabled).toBe(true);
    expect(state.push).not.toHaveBeenCalled();
  });
});
