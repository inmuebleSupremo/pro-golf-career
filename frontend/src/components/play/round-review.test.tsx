// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import type { RoundReviewQuery } from "@/lib/graphql/generated/graphql";
import {
  RoundReviewScreen,
  compactReviewRows,
  reviewHeadline,
  reviewLeaderContext,
  reviewPosition,
} from "./round-review";

const state = vi.hoisted(() => ({
  push: vi.fn(),
  begin: vi.fn(),
  save: vi.fn(),
  cancelQueries: vi.fn(),
  setQueryData: vi.fn(),
  read: vi.fn(),
  refetch: vi.fn(),
  getReview: vi.fn(),
}));
vi.mock("next/navigation", () => ({ useRouter: () => ({ push: state.push }) }));
vi.mock("next/image", () => ({ default: () => <span data-testid="scene-image" /> }));
vi.mock("@tanstack/react-query", () => ({
  useQueryClient: () => ({ cancelQueries: state.cancelQueries, setQueryData: state.setQueryData }),
}));
vi.mock("@/lib/api/graphql-client", () => ({ gqlRequest: state.read }));
vi.mock("@/components/play/audio-controls", () => ({ AudioControls: () => <span>Audio</span> }));
vi.mock("@/lib/api/play", () => ({
  useRoundReview: () => ({
    data: { roundReview: state.getReview() },
    isPending: false,
    isError: false,
    refetch: state.refetch,
  }),
  useBeginNextRound: () => ({ mutateAsync: state.begin, isPending: false }),
}));
vi.mock("@/lib/api/mutations", () => ({ useSaveCareer: () => ({ mutateAsync: state.save }) }));

const review = {
  tournamentId: "4031",
  catalogueId: "autumn-open",
  tournamentName: "Autumn Open",
  location: "Minnesota",
  tourTier: "PRO",
  prestige: "STANDARD",
  courseType: "PARKLAND",
  hostName: null,
  hostRegion: null,
  formatRounds: 4,
  formatHasCut: true,
  completedRound: 1,
  nextRound: 2,
  remainingRounds: 3,
  holesInNextRound: 18,
  totalRemainingHoles: 54,
  standingsLabel: "After R1",
  playerGolferId: "player",
  roundStrokes: 69,
  roundToPar: -3,
  cumulativeToPar: -3,
  position: 6,
  tiedPosition: false,
  strokesBehind: 3,
  leadMargin: 0,
  cutStatus: "PENDING",
  checkpointState: "LIVE_UNSAVED",
  completedRounds: [
    {
      roundNumber: 1,
      strokes: 69,
      toPar: -3,
      holes: Array.from({ length: 18 }, (_, index) => ({
        holeNumber: index + 1,
        par: 4,
        strokes: index < 3 ? 3 : 4,
      })),
    },
  ],
  leaderboard: [
    { position: 1, golfer: { id: "one", name: "Leader" }, score: -6, roundsPlayed: 1 },
    { position: 2, golfer: { id: "two", name: "Second" }, score: -5, roundsPlayed: 1 },
    { position: 2, golfer: { id: "three", name: "Third" }, score: -5, roundsPlayed: 1 },
    { position: 4, golfer: { id: "four", name: "Fourth" }, score: -4, roundsPlayed: 1 },
    { position: 4, golfer: { id: "five", name: "Fifth" }, score: -4, roundsPlayed: 1 },
    { position: 6, golfer: { id: "player", name: "Player" }, score: -3, roundsPlayed: 1 },
  ],
} as unknown as NonNullable<RoundReviewQuery["roundReview"]>;

let host: HTMLDivElement;
let root: Root;
function render() {
  act(() => root.render(<RoundReviewScreen id="session" season={4} />));
}
function button(name: string): HTMLButtonElement {
  const found = [...host.querySelectorAll("button")].find(
    (item) => item.getAttribute("aria-label") === name || item.textContent?.trim() === name,
  );
  if (!found) throw new Error(`Missing ${name}`);
  return found;
}
async function click(name: string) {
  await act(async () => {
    button(name).click();
    await Promise.resolve();
  });
}

beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  for (const mock of Object.values(state)) mock.mockReset();
  state.getReview.mockReturnValue(review);
  state.refetch.mockResolvedValue({ data: { roundReview: review }, isSuccess: true });
  state.read.mockResolvedValue({ world: { pendingEventPhase: "REVIEW" } });
  state.cancelQueries.mockResolvedValue(undefined);
  state.begin.mockResolvedValue({
    beginNextRound: { outcome: "BEGUN", status: { pendingEventPhase: "ROUND" } },
  });
  state.save.mockResolvedValue({ saveId: "career" });
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
});
afterEach(() => {
  act(() => root.unmount());
  host.remove();
  document.body.style.overflow = "";
});

describe("completed-round review", () => {
  it("uses factual phase, scoring, tie and leader context and includes a separated player row", () => {
    expect(reviewHeadline({ nextRound: 4, remainingRounds: 1 })).toBe("The final round awaits");
    expect(reviewHeadline({ nextRound: 2, remainingRounds: 2 })).toBe("Round 2 awaits");
    expect(reviewLeaderContext(review)).toBe("3 shots behind");
    expect(
      reviewLeaderContext({ position: 1, tiedPosition: true, strokesBehind: 0, leadMargin: 0 }),
    ).toBe("Tied for the lead");
    expect(reviewPosition({ position: 6, tiedPosition: true })).toBe("T6");
    expect(compactReviewRows(review, 2).rows.map((row) => row.golfer.id)).toEqual([
      "one",
      "two",
      "player",
    ]);
    render();
    expect(host.textContent).toContain("Round 2 awaits");
    expect(host.textContent).toContain("54 regulation holes remaining");
    expect(host.textContent).toContain("After R1");
    expect(host.textContent).toContain("Other positions omitted");
    expect(host.textContent).toContain("Player (you)");
    expect(host.textContent).not.toContain("Cut made");
  });

  it("opens completed scorecards and full after-round standings without progressing", async () => {
    render();
    await click("Scorecard");
    expect(host.querySelector("dialog")?.open).toBe(true);
    expect(host.querySelector("dialog")?.textContent).toContain("Round 1");
    expect(host.querySelector("dialog")?.textContent).toContain("H18");
    await click("Close panel");
    await click("Full leaderboard");
    expect(host.querySelector("dialog")?.textContent).toContain("Leaderboard · After R1");
    expect(host.querySelector("dialog")?.textContent).toContain("T2");
    expect(host.querySelector("dialog")?.querySelectorAll("li")).toHaveLength(6);
    expect(state.begin).not.toHaveBeenCalled();
  });

  it("sends the exact review identity and reconciles an uncertain Begin response", async () => {
    state.begin.mockRejectedValueOnce(new Error("Response lost"));
    render();
    await click("Begin Round 2");
    expect(state.begin).toHaveBeenCalledWith({ tournamentId: "4031", completedRound: 1 });
    expect(state.read).toHaveBeenCalled();
    expect(state.setQueryData).toHaveBeenCalled();
    expect(host.textContent).toContain("still awaiting review");
  });

  it("keeps the live review after a failed save and leaves only after confirmed persistence", async () => {
    state.save.mockRejectedValueOnce(new Error("Conflict"));
    render();
    await click("Save & Return");
    expect(state.push).not.toHaveBeenCalled();
    expect(host.textContent).toContain("not confirmed");
    await click("Save & Return");
    expect(state.push).toHaveBeenCalledWith("/saves");
  });

  it("renders a restored checkpoint on remount and leaves the confirmed review available", async () => {
    state.getReview.mockReturnValue({ ...review, checkpointState: "RESTORED" });
    render();
    expect(host.textContent).toContain("Round 2 awaits");
    await click("Leave tournament");
    expect(host.querySelectorAll("dialog")[1]?.textContent).toContain("confirmed saved checkpoint");
    expect(state.begin).not.toHaveBeenCalled();
  });

  it("keeps retry and a confirmed safe exit available when the review projection cannot load", async () => {
    state.getReview.mockReturnValue(null);
    render();
    expect(host.textContent).toContain("Completed-round details are unavailable");
    await click("Leave tournament");
    expect(host.querySelector("dialog")?.open).toBe(true);
    expect(state.push).not.toHaveBeenCalled();
    await click("Keep reviewing");
    expect(state.push).not.toHaveBeenCalled();
  });
});
