// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { afterEach, beforeEach, expect, it, vi } from "vitest";

import { NextAction } from "./identity-strip";
import { GraphQLRequestError } from "@/lib/api/graphql-client";

const state = vi.hoisted(() => ({
  push: vi.fn(),
  refresh: vi.fn(),
  advance: vi.fn(),
  complete: vi.fn(),
  operation: null as { state: string } | null,
  foregroundPending: false,
  request: vi.fn(),
}));

vi.mock("@/lib/api/graphql-client", async (importOriginal) => ({
  ...(await importOriginal<typeof import("@/lib/api/graphql-client")>()),
  gqlRequest: state.request,
}));

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: state.push, refresh: state.refresh }),
}));
vi.mock("@/lib/api/queries", () => ({
  useCareerOverview: () => ({ data: { world: { season: 1, week: 4 } } }),
  usePlayerProfile: () => ({ data: null }),
}));
vi.mock("@/lib/api/play", () => ({
  useAdvanceWeek: () => ({ mutateAsync: state.advance, isPending: false }),
  useCompleteEvent: () => ({ mutateAsync: state.complete, isPending: false }),
  useSeasonAdvanceOperation: () => ({
    data: { seasonAdvanceOperation: state.operation },
    isPending: false,
    isError: false,
  }),
}));
vi.mock("@/components/loading/foreground-loading-provider", () => ({
  useForegroundOperation: () => ({
    isPending: state.foregroundPending,
    hasPendingForegroundOperation: state.foregroundPending,
    run: async (_options: unknown, work: () => Promise<unknown>) => work(),
  }),
  useSeasonReviewTransition: () => ({ transition: null }),
}));

let host: HTMLDivElement;
let root: Root;
let client: QueryClient;
function render(hasPendingEvent = false, pendingEventFinished = false, eventInProgress = false) {
  act(() =>
    root.render(
      <QueryClientProvider client={client}>
        <NextAction
          id="career-1"
          hub
          hasPendingEvent={hasPendingEvent}
          pendingEventFinished={pendingEventFinished}
          eventInProgress={eventInProgress}
        />
      </QueryClientProvider>,
    ),
  );
}

beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  state.push.mockReset();
  state.refresh.mockReset();
  state.advance.mockReset();
  state.complete.mockReset();
  state.request.mockReset();
  state.operation = null;
  state.foregroundPending = false;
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

it("advances without an upcoming event and preserves the off-season transition", async () => {
  state.advance.mockResolvedValue({ advanceWeek: { season: 2, hasPendingEvent: true } });
  render();
  expect(host.querySelector("button")?.className).toContain("bg-primary");
  await act(async () => {
    host.querySelector("button")?.click();
    await Promise.resolve();
  });
  expect(state.advance).toHaveBeenCalledTimes(1);
  expect(state.push).toHaveBeenCalledWith("/career/career-1/offseason");
  expect(state.push).not.toHaveBeenCalledWith("/career/career-1/play");
});

it.each([1, 4])("keeps the player on the hub when week %i opens an event", async (week) => {
  state.advance.mockResolvedValue({ advanceWeek: { season: 1, week, hasPendingEvent: true } });
  render();
  await act(async () => {
    host.querySelector("button")?.click();
    await Promise.resolve();
  });
  expect(state.advance).toHaveBeenCalledTimes(1);
  expect(state.push).not.toHaveBeenCalled();

  // The invalidated career overview reports the pending event on the same hub.
  render(true);
  expect(host.textContent).toContain("Play event");
  expect(host.querySelector('a[href="/career/career-1/play"]')).not.toBeNull();
});

it("shows the appropriate pending action and blocks advancement during season simulation", () => {
  render(true, false, true);
  expect(host.textContent).toContain("Continue event");
  expect(host.querySelector('a[href="/career/career-1/play"]')).not.toBeNull();
  render(true, true);
  expect(host.textContent).toContain("Finish event");
  state.operation = { state: "RUNNING" };
  render();
  expect(host.textContent).toContain("Check Schedule for season progression status");
  expect(host.querySelector("button")).toBeNull();
  expect(state.advance).not.toHaveBeenCalled();
});

it("reports a completed event with an unsaved autosave without offering Finish again", async () => {
  state.complete.mockRejectedValue(new GraphQLRequestError("checkpoint rejected", 200, "COMPLETED_UNSAVED"));
  render(true, true);
  await act(async () => {
    host.querySelector("button")?.click();
    await Promise.resolve();
  });
  expect(state.complete).toHaveBeenCalledTimes(1);
  expect(host.textContent).toContain("event completed, but its recovery autosave was not updated");
  expect(host.querySelector("button")?.disabled).toBe(true);
  expect(state.push).not.toHaveBeenCalled();
});

it("keeps the normal Hub Finish Event handoff", async () => {
  state.complete.mockResolvedValue({ completeEvent: { season: 1, week: 5 } });
  render(true, true);
  await act(async () => { host.querySelector("button")?.click(); await Promise.resolve(); });
  expect(state.complete).toHaveBeenCalledTimes(1);
  expect(state.push).toHaveBeenCalledExactlyOnceWith("/career/career-1");
  expect(state.request).not.toHaveBeenCalled();
});

it("blocks a second Hub submission while Finish Event is pending", () => {
  state.foregroundPending = true;
  render(true, true);
  const finish = [...host.querySelectorAll("button")].find((item) => item.textContent?.includes("Finishing"));
  expect(finish?.disabled).toBe(true);
  expect(state.complete).not.toHaveBeenCalled();
});

it("uses the same recovery check from the Hub's Finish Event control", async () => {
  state.complete.mockRejectedValue(new TypeError("response lost"));
  state.request.mockResolvedValue({ world: {
    id: "career-1", season: 1, week: 5, hasPendingEvent: false, pendingEventFinished: false,
  } });
  render(true, true);
  await act(async () => { host.querySelector("button")?.click(); await Promise.resolve(); });
  expect(host.textContent).toContain("Event status unconfirmed");
  expect(state.complete).toHaveBeenCalledTimes(1);
  const check = [...host.querySelectorAll("button")].find((item) => item.textContent?.includes("Check career status"));
  await act(async () => { check?.click(); await Promise.resolve(); });
  expect(state.request).toHaveBeenCalledTimes(1);
  expect(host.textContent).toContain("Autosave unconfirmed");
  expect(state.complete).toHaveBeenCalledTimes(1);
});

it("lets the player manually retry from the Hub only after a fresh read still shows the event pending", async () => {
  state.complete.mockRejectedValueOnce(new TypeError("response lost"))
    .mockResolvedValueOnce({ completeEvent: { season: 1, week: 5 } });
  state.request.mockResolvedValue({ world: {
    id: "career-1", season: 1, week: 4, hasPendingEvent: true, pendingEventFinished: true,
  } });
  render(true, true);
  await act(async () => { host.querySelector("button")?.click(); await Promise.resolve(); });
  expect(state.complete).toHaveBeenCalledTimes(1);
  const check = [...host.querySelectorAll("button")].find((item) => item.textContent?.includes("Check career status"));
  await act(async () => { check?.click(); await Promise.resolve(); });
  expect(state.complete).toHaveBeenCalledTimes(1);
  const retry = [...host.querySelectorAll("button")].find((item) => item.textContent?.includes("Retry Finish event"));
  await act(async () => { retry?.click(); await Promise.resolve(); });
  expect(state.complete).toHaveBeenCalledTimes(2);
  expect(state.push).toHaveBeenCalledExactlyOnceWith("/career/career-1");
});
