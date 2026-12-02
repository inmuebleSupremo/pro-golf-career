// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { afterEach, beforeEach, expect, it, vi } from "vitest";

import { CareerOverviewDocument } from "@/lib/graphql/operations";
import {
  assessFinishEventStatus,
  FinishEventRecoveryNotice,
  FinishEventRecoveryPanel,
  useFinishEventRecovery,
} from "./finish-event-recovery";

const state = vi.hoisted(() => ({ request: vi.fn(), push: vi.fn(), refresh: vi.fn(), retry: vi.fn() }));
vi.mock("@/lib/api/graphql-client", () => ({ gqlRequest: state.request }));
vi.mock("next/navigation", () => ({ useRouter: () => ({ push: state.push, refresh: state.refresh }) }));

let host: HTMLDivElement;
let root: Root;
let client: QueryClient;

function Probe({ id = "session-1", season = 1, week = 4 }: {
  id?: string; season?: number; week?: number;
}) {
  const recovery = useFinishEventRecovery(id, season, week);
  return (
    <>
      <button onClick={() => { recovery.capture(); recovery.begin(); }}>Start recovery</button>
      <FinishEventRecoveryPanel recovery={recovery} onManualRetry={state.retry} />
      <FinishEventRecoveryNotice id={id} />
    </>
  );
}

function render(props?: React.ComponentProps<typeof Probe>) {
  act(() => root.render(<QueryClientProvider client={client}><Probe {...props} /></QueryClientProvider>));
}

function button(label: string): HTMLButtonElement {
  const found = [...host.querySelectorAll("button")].find((item) => item.textContent?.trim() === label);
  if (!found) throw new Error(`Missing button: ${label}`);
  return found;
}

async function click(label: string) {
  await act(async () => { button(label).click(); await Promise.resolve(); });
}

const overview = (season: number, week: number, hasPendingEvent = false, pendingEventFinished = false,
  id = "session-1") => ({ world: { id, season, week, hasPendingEvent, pendingEventFinished } });

beforeEach(() => {
  (globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT = true;
  state.request.mockReset();
  state.push.mockReset();
  state.refresh.mockReset();
  state.retry.mockReset();
  window.sessionStorage.clear();
  client = new QueryClient({ defaultOptions: { queries: { staleTime: 30_000, retry: false } } });
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
});

afterEach(() => {
  act(() => root.unmount());
  host.remove();
  client.clear();
});

it("requires the same session, an advanced calendar and no pending event to confirm live completion", () => {
  const origin = { id: "session-1", season: 1, week: 4 };
  expect(assessFinishEventStatus(overview(1, 5).world, origin)).toBe("completed");
  expect(assessFinishEventStatus(overview(2, 1).world, origin)).toBe("completed");
  expect(assessFinishEventStatus(overview(1, 4, true, true).world, origin)).toBe("pending");
  expect(assessFinishEventStatus(overview(1, 4).world, origin)).toBe("inconclusive");
  expect(assessFinishEventStatus(overview(1, 5, true, false).world, origin)).toBe("inconclusive");
  expect(assessFinishEventStatus(overview(1, 5, false, false, "other-session").world, origin))
    .toBe("inconclusive");
});

it("bypasses cached status and refreshes only the recovered session's dependent reads", async () => {
  client.setQueryData(["career", "session-1"], overview(1, 4, true, true));
  for (const key of ["play", "playingHole", "inbox", "profile", "careerRecords", "seasonReview"]) {
    client.setQueryData([key, "session-1"], { old: true });
  }
  client.setQueryData(["profile", "other-session"], { old: true });
  state.request.mockResolvedValue(overview(1, 5));
  render();
  await click("Start recovery");
  expect(host.textContent).toContain("Event status unconfirmed");
  await click("Check career status");

  expect(state.request).toHaveBeenCalledExactlyOnceWith(CareerOverviewDocument, { id: "session-1" });
  expect(client.getQueryData(["career", "session-1"])).toEqual(overview(1, 5));
  for (const key of ["play", "playingHole", "inbox", "profile", "careerRecords", "seasonReview"]) {
    expect(client.getQueryState([key, "session-1"])?.isInvalidated).toBe(true);
  }
  expect(client.getQueryState(["profile", "other-session"])?.isInvalidated).toBe(false);
  expect(host.textContent).toContain("Autosave unconfirmed");
  expect(host.textContent).toContain("Keep this career open and use Save & Return");
  await click("Open Career Hub");
  expect(state.push).toHaveBeenCalledExactlyOnceWith("/career/session-1");
});

it("restores the Season Review destination after an ambiguous boundary completion", async () => {
  state.request.mockResolvedValue(overview(2, 1));
  render();
  await click("Start recovery");
  await click("Check career status");
  await click("Open Season Review");
  expect(state.push).toHaveBeenCalledExactlyOnceWith("/career/session-1/offseason");
  expect(window.sessionStorage.getItem("progolf:finish-event-recovery:session-1")).toBe("1");
  expect(host.textContent).toContain("Autosave unconfirmed");
  await click("Dismiss");
  expect(window.sessionStorage.getItem("progolf:finish-event-recovery:session-1")).toBeNull();
});

it("keeps failed and inconclusive reads retryable without claiming success", async () => {
  state.request.mockResolvedValueOnce(overview(1, 5, false, false, "other-session"))
    .mockResolvedValueOnce(overview(1, 4))
    .mockRejectedValueOnce(new Error("offline"));
  render();
  await click("Start recovery");
  for (let attempt = 0; attempt < 3; attempt++) {
    await click("Check career status");
    expect(host.textContent).toContain("Event status unconfirmed");
    expect(state.push).not.toHaveBeenCalled();
    expect(state.retry).not.toHaveBeenCalled();
  }
  expect(host.textContent).toContain("Career status could not be checked");
  expect(button("Check career status").disabled).toBe(false);
});

it("blocks another check while in flight and offers only a manual retry for the still-pending event", async () => {
  let release!: (value: ReturnType<typeof overview>) => void;
  state.request.mockImplementation(() => new Promise((resolve) => { release = resolve; }));
  render();
  await click("Start recovery");
  act(() => { button("Check career status").click(); });
  expect(button("Checking…").disabled).toBe(true);
  expect(state.request).toHaveBeenCalledTimes(1);
  expect(state.retry).not.toHaveBeenCalled();
  await act(async () => { release(overview(1, 4, true, true)); await Promise.resolve(); });
  expect(host.textContent).toContain("original event is still pending");
  expect(state.retry).not.toHaveBeenCalled();
  await click("Retry Finish event");
  expect(state.retry).toHaveBeenCalledTimes(1);
});
