// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { afterEach, beforeEach, expect, it, vi } from "vitest";

import { GraphQLRequestError } from "@/lib/api/graphql-client";
import { PlayEvent } from "./play-event";

const state = vi.hoisted(() => ({
  complete: vi.fn(),
  push: vi.fn(),
  replace: vi.fn(),
  refresh: vi.fn(),
  request: vi.fn(),
  completing: false,
  phase: "DONE",
  reviewRound: null as number | null,
  playError: false,
  refetch: vi.fn(),
}));

vi.mock("next/image", () => ({ default: () => <div aria-hidden="true" /> }));
vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: state.push, replace: state.replace, refresh: state.refresh }),
}));
vi.mock("@/lib/api/graphql-client", async (importOriginal) => ({
  ...(await importOriginal<typeof import("@/lib/api/graphql-client")>()),
  gqlRequest: state.request,
}));
vi.mock("@/lib/api/queries", () => ({ usePlayerProfile: () => ({ data: null }) }));
vi.mock("@/components/play/round-review", () => ({ RoundReviewScreen: ({ review }: {
  review: { completedRound: number } | null }) => <div data-testid="round-review">Review R{review?.completedRound ?? "?"}</div> }));
vi.mock("@/lib/api/play", () => ({
  usePlayState: () => ({ data: {
    world: { season: 1, week: 1, hasPendingEvent: true, pendingEventPhase: state.phase, courseGeneratorVersion: 5 },
    currentSituation: null, currentEvent: null, eventLeaderboard: [], playerScorecard: null,
    playerPressure: null, playerMadeCut: null,
    roundReview: state.reviewRound ? { completedRound: state.reviewRound } : null,
  }, isPending: false, isError: state.playError, error: state.playError ? new Error("Temporary read failure") : null,
    refetch: state.refetch }),
  usePlayingHole: () => ({ data: { playingHole: null } }),
  useCompleteEvent: () => ({ mutateAsync: state.complete, isPending: state.completing }),
}));
vi.mock("@/components/loading/foreground-loading-provider", () => ({
  useForegroundOperation: () => ({ isPending: false, run: async (_: unknown, work: () => Promise<unknown>) => work() }),
}));

let host: HTMLDivElement;
let root: Root;
let client: QueryClient;

function render() {
  act(() => root.render(<QueryClientProvider client={client}><PlayEvent id="career-session" /></QueryClientProvider>));
}

function button(label: string): HTMLButtonElement {
  const found = [...host.querySelectorAll("button")].find((item) => item.textContent?.trim() === label);
  if (!found) throw new Error(`Missing button: ${label}`);
  return found;
}

beforeEach(() => {
  (globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT = true;
  state.complete.mockReset().mockRejectedValue(
    new GraphQLRequestError("Player event completed, but checkpoint failed", 200, "COMPLETED_UNSAVED"));
  state.push.mockReset();
  state.replace.mockReset();
  state.refresh.mockReset();
  state.request.mockReset();
  state.completing = false;
  state.phase = "DONE";
  state.reviewRound = null;
  state.playError = false;
  state.refetch.mockReset();
  client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
});

afterEach(() => {
  act(() => root.unmount());
  host.remove();
  client.clear();
});

it("warns on the finish screen and disables replay after an unsaved event completion", async () => {
  render();
  const finish = button("Finish event");
  await act(async () => { finish.click(); await Promise.resolve(); });
  expect(state.complete).toHaveBeenCalledTimes(1);
  expect(host.querySelector('[role="alert"]')?.textContent).toContain("event completed");
  expect(finish!.disabled).toBe(true);
  expect(state.replace).not.toHaveBeenCalled();
});

it("keeps the normal successful Finish Event handoff", async () => {
  state.complete.mockResolvedValue({ completeEvent: { season: 1, week: 2 } });
  render();
  await act(async () => { button("Finish event").click(); await Promise.resolve(); });
  expect(state.complete).toHaveBeenCalledTimes(1);
  expect(state.push).toHaveBeenCalledExactlyOnceWith("/career/career-session");
  expect(state.request).not.toHaveBeenCalled();
});

it("keeps the normal season-boundary Finish Event handoff", async () => {
  state.complete.mockResolvedValue({ completeEvent: { season: 2, week: 1 } });
  render();
  await act(async () => { button("Finish event").click(); await Promise.resolve(); });
  expect(state.push).toHaveBeenCalledExactlyOnceWith("/career/career-session/offseason");
});

it("blocks another Finish Event submission while completion is pending", () => {
  state.completing = true;
  render();
  expect(button("Finishing…").disabled).toBe(true);
  expect(state.complete).not.toHaveBeenCalled();
});

it("checks a lost completion response without resubmitting and hands off with autosave uncertainty", async () => {
  state.complete.mockRejectedValue(new TypeError("response lost"));
  state.request.mockResolvedValue({ world: {
    id: "career-session", season: 1, week: 2, hasPendingEvent: false, pendingEventFinished: false,
  } });
  render();
  await act(async () => { button("Finish event").click(); await Promise.resolve(); });
  expect(host.textContent).toContain("Event status unconfirmed");
  expect(state.complete).toHaveBeenCalledTimes(1);
  await act(async () => { button("Check career status").click(); await Promise.resolve(); });
  expect(state.request).toHaveBeenCalledTimes(1);
  expect(host.textContent).toContain("Event completed");
  expect(host.textContent).toContain("Autosave unconfirmed");
  expect(state.complete).toHaveBeenCalledTimes(1);
  await act(async () => { button("Open Career Hub").click(); await Promise.resolve(); });
  expect(state.push).toHaveBeenCalledExactlyOnceWith("/career/career-session");
});

it("routes an authoritative review phase to the immersive review rather than Finish Event", () => {
  state.phase = "REVIEW";
  state.reviewRound = 2;
  render();
  expect(host.querySelector('[data-testid="round-review"]')?.textContent).toBe("Review R2");
  expect(host.textContent).not.toContain("Finish event");
});

it("keeps a manual Retry when the coherent play-state read fails", () => {
  state.playError = true;
  render();
  expect(state.refetch).not.toHaveBeenCalled();
  button("Retry").click();
  expect(state.refetch).toHaveBeenCalledTimes(1);
});
