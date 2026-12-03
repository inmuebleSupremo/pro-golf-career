// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { expect, it, vi } from "vitest";

import {
  BeginNextRoundDocument,
  PlayStateDocument,
  RoundReviewDocument,
  SimRoundDocument,
} from "@/lib/graphql/operations";
import { useBeginNextRound, usePlayState, useSimRound } from "./play";

const state = vi.hoisted(() => ({ request: vi.fn(), phase: "REVIEW", round: 1 }));
vi.mock("@/lib/api/graphql-client", () => ({ gqlRequest: state.request }));

it("reads each review with its phase after Begin and the following Sim Round", async () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  state.phase = "REVIEW";
  state.round = 1;
  state.request.mockReset().mockImplementation((document: unknown) => {
    if (document === PlayStateDocument)
      return Promise.resolve({
        world: { hasPendingEvent: true, pendingEventPhase: state.phase },
        roundReview:
          state.phase === "REVIEW" ? { tournamentId: "4031", completedRound: state.round } : null,
      });
    if (document === BeginNextRoundDocument) {
      state.phase = "ROUND";
      return Promise.resolve({
        beginNextRound: { outcome: "BEGUN", status: { pendingEventPhase: "ROUND" } },
      });
    }
    if (document === SimRoundDocument) {
      state.round = 2;
      state.phase = "REVIEW";
      return Promise.resolve({ simRound: true });
    }
    throw new Error("Unexpected request");
  });

  const id = "review-session";
  const client = new QueryClient({
    defaultOptions: { queries: { staleTime: 30_000, retry: false } },
  });
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  let begin!: ReturnType<typeof useBeginNextRound>;
  let simRound!: ReturnType<typeof useSimRound>;
  function Probe() {
    const play = usePlayState(id);
    begin = useBeginNextRound(id);
    simRound = useSimRound(id);
    return (
      <span>
        {play.data?.world?.pendingEventPhase}:{play.data?.roundReview?.completedRound ?? "—"}
      </span>
    );
  }
  try {
    await act(async () => {
      root.render(
        <QueryClientProvider client={client}>
          <Probe />
        </QueryClientProvider>,
      );
    });
    await vi.waitFor(() => expect(host.textContent).toBe("REVIEW:1"));
    await act(async () => {
      await begin.mutateAsync({ tournamentId: "4031", completedRound: 1 });
      await client.refetchQueries({ queryKey: ["play", id] });
    });
    await vi.waitFor(() => expect(host.textContent).toBe("ROUND:—"));
    await act(async () => {
      await simRound.mutateAsync();
      await client.refetchQueries({ queryKey: ["play", id] });
    });
    await vi.waitFor(() => expect(host.textContent).toBe("REVIEW:2"));
    expect(state.request.mock.calls.some(([document]) => document === RoundReviewDocument)).toBe(
      false,
    );
  } finally {
    act(() => root.unmount());
    host.remove();
    client.clear();
  }
});
