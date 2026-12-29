// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { afterEach, beforeEach, expect, it, vi } from "vitest";

import { GraphQLRequestError } from "@/lib/api/graphql-client";
import { commercialBrand } from "@/lib/commercial/brands";
import type { FinishedResult } from "./event-complete";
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
  result: null as FinishedResult | null,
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
    finishedEvent: state.result,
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
  state.result = null;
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

function finishedResult(): FinishedResult {
  return {
    commercialIdentity: null, tournamentId: "22", catalogueId: null, tournamentName: "Autumn Open", location: "Minnesota",
    tourTier: "PRO", prestige: "REGULAR", courseType: "PARKLAND", hostName: "Oak Course", hostRegion: "Minnesota",
    season: 1, week: 1, scheduledRounds: 4, rounds: [
      { number: 1, strokes: 72, toPar: 0 }, { number: 2, strokes: 74, toPar: 2 },
    ], playerGolferId: "player", playerName: "Sam Okoye", playerPosition: 12, tiedPosition: false,
    won: false, madeCut: false, playerScore: 2, prize: 0,
    winnerGolferId: "ai-0", winnerName: "Alex Winner", winnerScore: -14,
    winningMargin: null, shotsBehindWinner: null, cutApplied: true, cutLineScore: 0,
    playoffOutcome: "NONE", milestone: null,
    standings: [
      ...Array.from({ length: 10 }, (_, index) => ({ position: index + 1, golferId: `ai-${index}`, nationality: "USA",
        name: index === 0 ? "Alex Winner" : `Golfer ${index}`, score: -14 + index,
        roundsPlayed: 4, tied: false, madeCut: true })),
      { position: 12, golferId: "player", nationality: "USA", name: "Sam Okoye", score: 2,
        roundsPlayed: 2, tied: false, madeCut: false },
    ],
  };
}

it("renders a missed-cut score against the cut line, not the four-round winner score", () => {
  state.result = finishedResult();
  render();
  expect(host.querySelector("h1")?.textContent).toBe("Missed the cut");
  expect(host.textContent).toContain("2 shots outside");
  expect(host.textContent).toContain("Event champion: Alex Winner · -14 final");
  expect(host.textContent).toContain("Not played");
  expect(host.textContent).toContain("Other positions omitted");
  expect(host.querySelector('section[aria-label="Final standings"] ol li:first-child')?.textContent).toContain("Alex Winner");
  expect(host.querySelector('[aria-label="Your final position"]')?.textContent).toContain("Sam Okoye");
  expect(host.textContent).toContain("Credited after Finish Event");
  expect([...host.querySelectorAll("details summary")].map((item) => item.textContent?.trim())).toEqual(["Round performance", "Final standings"]);
  expect(button("Finish event").disabled).toBe(false);
});

it("keeps the champion at the top when a different finished event is shown", () => {
  state.result = finishedResult();
  render();
  const leaders = host.querySelector('section[aria-label="Final standings"] ol') as HTMLOListElement;
  leaders.scrollTop = 90;
  state.result = { ...finishedResult(), tournamentId: "23" };
  render();
  expect(leaders.scrollTop).toBe(0);
  expect(leaders.firstElementChild?.textContent).toContain("Alex Winner");
});

it("keeps a lower top-ten player visible beside the leading rows", () => {
  const base = finishedResult();
  state.result = { ...base, madeCut: true, playerPosition: 10, playerScore: -5,
    rounds: [...base.rounds, { number: 3, strokes: 66, toPar: -6 }, { number: 4, strokes: 71, toPar: -1 }],
    standings: [...base.standings.slice(0, 9),
      { position: 10, golferId: "player", nationality: "USA", name: "Sam Okoye", score: -5, roundsPlayed: 4, tied: false, madeCut: true }],
  };
  render();
  expect(host.querySelector('section[aria-label="Final standings"] ol li:first-child')?.textContent).toContain("Alex Winner");
  expect(host.querySelector('[aria-label="Your final position"]')?.textContent).toContain("Sam Okoye");
  expect(host.querySelector('[aria-label="Your final position"]')?.textContent).toContain("Your result");
});

it("renders a tied strong finish with conventional notation", () => {
  state.result = { ...finishedResult(), madeCut: true, playerPosition: 6, tiedPosition: true,
    playerScore: -10, shotsBehindWinner: 4, cutApplied: false, cutLineScore: null,
    rounds: [...finishedResult().rounds, { number: 3, strokes: 66, toPar: -6 }, { number: 4, strokes: 66, toPar: -6 }],
    standings: [{ position: 1, golferId: "ai-0", nationality: "USA", name: "Alex Winner", score: -14, roundsPlayed: 4, tied: false, madeCut: true },
      { position: 6, golferId: "player", nationality: "USA", name: "Sam Okoye", score: -10, roundsPlayed: 4, tied: true, madeCut: true }],
  };
  render();
  expect(host.querySelector("h1")?.textContent).toBe("Tied 6th");
  expect(host.textContent).toContain("T6");
  expect(host.textContent).toContain("4 shots behind Alex Winner");
});

it("uses explicit playoff defeat rather than a zero-shot deficit", () => {
  state.result = { ...finishedResult(), madeCut: true, playerPosition: 2, playerScore: -14,
    playoffOutcome: "LOST", cutApplied: false, cutLineScore: null,
    standings: [{ position: 1, golferId: "ai-0", nationality: "USA", name: "Alex Winner", score: -14, roundsPlayed: 4, tied: false, madeCut: true },
      { position: 2, golferId: "player", nationality: "USA", name: "Sam Okoye", score: -14, roundsPlayed: 4, tied: false, madeCut: true }],
  };
  render();
  expect(host.textContent).toContain("Lost in a playoff");
  expect(host.textContent).not.toContain("0 shots behind");
});

it("renders a major champion with the authoritative prize and one milestone", () => {
  state.result = { ...finishedResult(), prestige: "MAJOR", won: true, madeCut: true,
    playerPosition: 1, playerScore: -14, prize: 2200000, winnerGolferId: "player", winnerName: "Sam Okoye",
    winnerScore: -14, winningMargin: 2, playoffOutcome: "NONE", milestone: "FIRST_MAJOR",
    rounds: [...finishedResult().rounds, { number: 3, strokes: 64, toPar: -8 }, { number: 4, strokes: 64, toPar: -8 }],
    standings: [{ position: 1, golferId: "player", nationality: "USA", name: "Sam Okoye", score: -14, roundsPlayed: 4, tied: false, madeCut: true },
      { position: 2, golferId: "ai-0", nationality: "USA", name: "Alex Runner-up", score: -12, roundsPlayed: 4, tied: false, madeCut: true }],
  };
  render();
  expect(host.querySelector("h1")?.textContent).toBe("Champion");
  expect(host.textContent).toContain("Major championship");
  expect(host.textContent).toContain("Won by 2 shots");
  expect(host.textContent).toContain("$2,200,000");
  expect(host.textContent).toContain("First major championship victory");
  expect(host.querySelector('[aria-label="Tournament result metrics"]')?.children).toHaveLength(3);
});

it("keeps a Development championship label and large sporting figures intact", () => {
  state.result = { ...finishedResult(), tournamentName: "Development Tour Championship",
    tourTier: "DEVELOPMENT", prestige: "TOUR_CHAMPIONSHIP", madeCut: true, won: true,
    playerPosition: 1, playerScore: 121, prize: 1200000, winningMargin: 30,
    winnerGolferId: "player", winnerName: "Sam Okoye", winnerScore: 121 };
  render();
  expect(host.querySelector('[aria-label="Tournament identity"]')?.textContent).toContain("Development Tour Championship");
  expect(host.querySelector('[aria-label="Tournament identity"]')?.textContent).not.toContain("Pro Tour Championship");
  const values = [...host.querySelectorAll('[aria-label="Tournament result metrics"] strong')];
  expect(values.map((value) => value.textContent)).toEqual(["+121", "30", "$1,200,000"]);
  expect(values.every((value) => value.className.includes("numericValue"))).toBe(true);
});

it("does not repeat a fixed venue's embedded region in the conclusion identity", () => {
  state.result = { ...finishedResult(), tournamentName: "The Grandmaster Invitational",
    hostName: "Stone Moor Country Club (Augusta area, Georgia)",
    hostRegion: "Augusta area, Georgia", location: "Georgia, USA" };
  render();
  const identity = host.querySelector('[aria-label="Tournament identity"]')?.textContent ?? "";
  expect(identity).toContain("Stone Moor Country Club (Augusta area, Georgia)");
  expect(identity).not.toContain("· Augusta area, Georgia");
});

it("keeps an event with missing optional identity details readable and finishable", () => {
  state.result = { ...finishedResult(), catalogueId: null, hostName: null, hostRegion: null,
    tournamentName: "The Long Running Winter Invitational Championship at North Coast" };
  render();
  expect(host.textContent).toContain(state.result.tournamentName);
  expect(host.querySelector('[aria-label="Tournament sponsors"]')).toBeNull();
  expect(host.textContent).toContain("Minnesota");
  expect(button("Finish event").disabled).toBe(false);
});

it("shows the captured commercial identity at completion while retaining sporting results", () => {
  state.result = { ...finishedResult(), commercialIdentity: { catalogueId: "autumn-open", revision: 1,
    fingerprint: "a".repeat(64), displayTitle: "Captured Commercial Open", titleBrandId: null,
    presentingBrandId: "GE03", officialPartnerIds: ["FB02", "TH04"] } };
  render();
  expect(host.querySelector('[aria-label="Tournament identity"]')?.textContent)
    .toContain("Captured Commercial Open");
  expect(host.textContent).toContain("Presented by Ashcombe Golf");
  expect(host.querySelectorAll('ol[aria-label="Official partners"] li')).toHaveLength(2);
  expect(button("Finish event").disabled).toBe(false);
});

it.each([
  ["missed", "carolina-gateway", "PaceHarbor Carolina Gateway Open", "FB01", null, ["GE01"]],
  ["ordinary", "sandhills-classic", "Sandhills Classic", null, "GE03", ["FB02"]],
  ["strong", "lowcountry-coastal", "Lowcountry Coastal Open", null, null, ["TH03", "TH04"]],
  ["development", "fife-coast", "Fife Coast Championship", null, null, ["GE03", "SA03", "LG03"]],
  ["pro", "pro-baja-peninsula", "Ribera de Albor Baja Peninsula Open", "TH02", null, ["TH04", "FB04"]],
  ["signature", "pro-sunshine-state", "Sunshine State Showdown", null, "TH03", ["TH01", "GE01"]],
  ["major", "pro-grandmaster", "The Grandmaster Invitational", null, null, ["AU01", "LG01", "FS02"]],
  ["championship", "pro-tour-championship", "Pro Tour Championship", null, "FS02", ["AU02", "TH01"]],
] as const)("shows ordered horizontal marks beside the %s tournament identity (%s)", (
  outcome, catalogueId, displayTitle, titleBrandId, presentingBrandId, partners,
) => {
  const won = !["missed", "ordinary", "strong"].includes(outcome);
  const prestige = outcome === "championship" ? "TOUR_CHAMPIONSHIP" : outcome === "major" ? "MAJOR"
    : outcome === "signature" ? "SIGNATURE" : "REGULAR";
  state.result = { ...finishedResult(), catalogueId, prestige, won, madeCut: outcome !== "missed",
    playerPosition: won ? 1 : outcome === "strong" ? 6 : 12, tourTier: catalogueId.startsWith("pro-") ? "PRO" : "DEVELOPMENT",
    commercialIdentity: { catalogueId, revision: 1, fingerprint: "a".repeat(64), displayTitle,
      titleBrandId, presentingBrandId, officialPartnerIds: [...partners] } };
  render();

  const identity = host.querySelector('[aria-label="Tournament identity"]')!;
  const sponsors = host.querySelector('[aria-label="Tournament sponsors"]')!;
  expect(identity.textContent).toContain(displayTitle);
  expect(identity.textContent).not.toContain("Presented by");
  expect(identity.nextElementSibling).toBe(sponsors);
  expect(host.textContent).not.toContain("Commercial partners");
  expect(sponsors.textContent).not.toContain("Title sponsor");
  const lead = titleBrandId ?? presentingBrandId;
  const ids = lead ? [lead, ...partners] : partners;
  const marks = [...sponsors.querySelectorAll("img")];
  expect(marks.map((img) => img.getAttribute("src"))).toEqual(ids.map((id) => commercialBrand(id)?.assets.horizontal.src));
  expect([...sponsors.querySelectorAll('ol[aria-label="Official partners"] img')].map((img) => img.getAttribute("alt")))
    .toEqual(partners.map((id) => commercialBrand(id)?.name));
  if (presentingBrandId) {
    expect(sponsors.textContent).toContain("Presented by " + commercialBrand(presentingBrandId)?.name);
    expect(marks[0].alt).toBe("");
  } else {
    expect(sponsors.textContent).not.toContain("Presented by");
    if (titleBrandId) expect(marks[0].alt).toBe(commercialBrand(titleBrandId)?.name);
    else expect(sponsors.children).toHaveLength(1);
  }
  expect(identity.querySelector('img[src^="/tournament-emblems/"]')).toBeTruthy();
  expect(host.querySelectorAll('[aria-label="Your result"] img[src^="/tournament-emblems/"]'))
    .toHaveLength(won && outcome !== "major" ? 1 : 0);
  expect(host.querySelector('[aria-label="Final standings"]')).toBeTruthy();
  expect(button("Finish event").disabled).toBe(false);

  act(() => marks.at(-1)!.dispatchEvent(new Event("error")));
  expect(sponsors.querySelector("ol")?.textContent).toContain(commercialBrand(partners.at(-1))?.name);
});
