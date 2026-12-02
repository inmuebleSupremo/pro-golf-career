// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { CareerTraining } from "./career-training";

const state = vi.hoisted(() => ({ push: vi.fn(), abandon: vi.fn(), session: null as null | Record<string, unknown>,
  fetching: false, pending: false }));
vi.mock("next/navigation", () => ({ useRouter: () => ({ push: state.push }) }));
vi.mock("@/lib/api/career-training", () => ({
  useCareerTraining: () => ({ data: {
    world: { season: 2, week: 7, hasPendingEvent: false },
    careerPreparation: { standingFocus: "IRONS", available: false, consumedSeason: 2, consumedWeek: 7,
      committedFocus: "IRONS", ready: false, progress: [], rules: {} },
    playerFitness: { fatigue: 0, availability: "AVAILABLE", injury: null },
    playerDevelopment: { options: [] }, playerProfile: { retired: false, attributes: [] },
    playerTrainingSession: state.session, playerTrainingChallengePlayable: true,
  }, isLoading: false, isFetching: state.fetching, isError: false, refetch: vi.fn() }),
  useSetStandingPreparationFocus: () => ({ isPending: state.pending, mutateAsync: vi.fn() }),
  useCommitCareerPreparation: () => ({ isPending: false, mutateAsync: vi.fn() }),
  useStartPlayerTraining: () => ({ isPending: false, mutateAsync: vi.fn() }),
  useAbandonPlayerTraining: () => ({ isPending: false, mutateAsync: state.abandon }),
}));
vi.mock("./driving-range", () => ({ DrivingRange: ({ training }: { training: { onLeave: () => void } }) =>
  <button onClick={training.onLeave}>Leave playable scene</button> }));
vi.mock("./greenside-training", () => ({ GreensideTraining: () => null }));
vi.mock("./practice-putting-green", () => ({ PracticePuttingGreen: () => null }));

let host: HTMLDivElement;
let root: Root;
function render() { act(() => root.render(<CareerTraining id="career-one" />)); }
function click(label: string) {
  const button = [...host.querySelectorAll("button")].find((item) => item.getAttribute("aria-label") === label
    || item.textContent?.trim() === label);
  if (!button) throw new Error(`Missing ${label}`);
  act(() => button.click());
}
function activeSession() { return { id: "training-one", season: 2, week: 7, focus: "IRONS", status: "ACTIVE",
  attempts: Array.from({ length: 3 }, (_, number) => ({ number: number + 1 })), nextChallenge: 4,
  challenges: Array.from({ length: 8 }, (_, number) => ({ number: number + 1 })) }; }

beforeEach(() => {
  (globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT = true;
  state.push.mockClear(); state.abandon.mockClear(); state.session = null; state.fetching = false; state.pending = false;
  host = document.createElement("div"); document.body.append(host); root = createRoot(host);
});
afterEach(() => { act(() => root.unmount()); host.remove(); });

describe("Career Training explicit exit", () => {
  it("leaves immediately when no current active session exists", () => {
    render(); click("Leave career training");
    expect(state.push).toHaveBeenCalledWith("/career/career-one");
    expect(host.querySelector("dialog")?.open).toBe(false);
  });

  it("confirms an active session with authoritative attempts and preserves it on leave", () => {
    state.session = activeSession(); render(); click("Leave career training");
    const dialog = host.querySelector("dialog")!;
    expect(dialog.open).toBe(true);
    expect(dialog.textContent).toContain("Irons");
    expect(dialog.textContent).toContain("3 / 8 attempts");
    expect(dialog.textContent).toContain("38%");
    expect(dialog.textContent).toContain("Continue from Career Training.");
    expect(dialog.textContent).toContain("Leaving does not create a new save.");
    const segments = [...dialog.querySelectorAll('[role="progressbar"] > span')];
    expect(segments).toHaveLength(8);
    expect(segments.filter((segment) => segment.classList.contains("bg-primary"))).toHaveLength(3);
    expect(dialog.querySelector('[role="progressbar"]')?.getAttribute("aria-valuetext"))
      .toBe("3 of 8 attempts recorded");
    expect(state.push).not.toHaveBeenCalled();
    click("Keep training");
    expect(dialog.open).toBe(false);
    expect(state.push).not.toHaveBeenCalled();
    click("Leave career training"); click("Leave training");
    expect(state.push).toHaveBeenCalledWith("/career/career-one");
    expect(state.session?.status).toBe("ACTIVE");
    expect(state.abandon).not.toHaveBeenCalled();
  });

  it("derives progress from a session with a different challenge count", () => {
    state.session = { ...activeSession(), attempts: [{ number: 1 }, { number: 2 }],
      challenges: Array.from({ length: 5 }, (_, number) => ({ number: number + 1 })) };
    render(); click("Leave career training");
    const dialog = host.querySelector("dialog")!;
    expect(dialog.textContent).toContain("2 / 5 attempts");
    expect(dialog.textContent).toContain("40%");
    expect(dialog.querySelectorAll('[role="progressbar"] > span')).toHaveLength(5);
  });

  it("uses the same confirmation from a playable scene and keeps Abandon Session distinct", () => {
    state.session = activeSession(); render(); click("Resume Session"); click("Leave playable scene");
    expect(host.querySelector("dialog")?.open).toBe(true);
    click("Keep training");
    expect(state.abandon).not.toHaveBeenCalled();
  });

  it("retains the separate destructive abandonment safeguard", () => {
    state.session = activeSession(); render(); click("Abandon Session");
    const abandon = host.querySelector('[role="alertdialog"]')!;
    expect(abandon.textContent).toContain("Abandon this session?");
    expect(abandon.textContent).toContain("performance bonus is forfeited");
    expect(state.abandon).not.toHaveBeenCalled();
    expect(host.querySelector("dialog")?.open).toBe(false);
  });

  it("blocks leave during a training persistence operation", () => {
    state.session = activeSession(); state.pending = true; render();
    const leave = host.querySelector<HTMLButtonElement>('[aria-label="Leave career training"]')!;
    expect(leave.disabled).toBe(true);
    click("Leave career training");
    expect(host.querySelector("dialog")?.open).toBe(false);
    expect(state.push).not.toHaveBeenCalled();
  });
});
