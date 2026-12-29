// @vitest-environment happy-dom
import { readFileSync } from "node:fs";
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import type { PlayStateQuery } from "@/lib/graphql/generated/graphql";
import {
  RoundReviewScreen,
  compactReviewRows,
  reviewHeadline,
  reviewLeaderContext,
  reviewPosition,
} from "./round-review";

const layoutCss = readFileSync("src/components/play/round-review.module.css", "utf8").replace(/\r\n/g, "\n");

const state = vi.hoisted(() => ({
  push: vi.fn(),
  begin: vi.fn(),
  save: vi.fn(),
  cancelQueries: vi.fn(),
  setQueryData: vi.fn(),
  read: vi.fn(),
  getReview: vi.fn(),
}));
vi.mock("next/navigation", () => ({ useRouter: () => ({ push: state.push }) }));
vi.mock("next/image", () => ({
  default: ({ src }: { src: string }) => <span data-testid="scene-image" data-src={src} />,
}));
vi.mock("@tanstack/react-query", () => ({
  useQueryClient: () => ({ cancelQueries: state.cancelQueries, setQueryData: state.setQueryData }),
}));
vi.mock("@/lib/api/graphql-client", () => ({ gqlRequest: state.read }));
vi.mock("@/components/play/audio-controls", () => ({ AudioControls: () => <span>Audio</span> }));
vi.mock("@/lib/api/play", () => ({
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
} as unknown as NonNullable<PlayStateQuery["roundReview"]>;

let host: HTMLDivElement;
let root: Root;
function render() {
  act(() => root.render(<RoundReviewScreen id="session" season={4} review={state.getReview()} />));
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
  state.read.mockResolvedValue({ world: { pendingEventPhase: "REVIEW" }, roundReview: review });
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
  it("shows the assigned title sponsor primary artwork beside the retained emblem without a disclosure", () => {
    state.getReview.mockReturnValue({ ...review, catalogueId: "carolina-gateway",
      commercialIdentity: { displayTitle: "PaceHarbor Carolina Gateway Open", titleBrandId: "FB01",
        presentingBrandId: null, officialPartnerIds: ["GE01"] } });
    render();
    const identity = host.querySelector('[data-review-identity]')!;
    expect(identity.querySelector('img[alt="PaceHarbor Performance"]')?.getAttribute("src"))
      .toContain("fb01-paceharbor-performance-primary.png");
    expect(identity.querySelector('img[src*="/tournament-emblems/"]')).not.toBeNull();
    expect(identity.querySelector("details")).toBeNull();
    expect(identity.textContent).not.toContain("Title sponsor");
    const marks = identity.firstElementChild!;
    expect(marks.querySelectorAll("img")).toHaveLength(2);
    expect(marks.children[0]?.getAttribute("src")).toContain("/tournament-emblems/");
    expect(marks.children[1]?.querySelector("img")?.getAttribute("alt"))
      .toBe("PaceHarbor Performance");
    expect(identity.children[1]?.textContent).toContain("PaceHarbor Carolina Gateway Open");
    expect(identity.lastElementChild?.getAttribute("aria-label")).toBe("Official partners");
    expect(identity.textContent).not.toContain("PaceHarbor Performance"); // wordmark is not repeated below the image
    expect(identity.querySelector('ol[aria-label="Official partners"] img')?.getAttribute("src"))
      .toContain("ge01-rookspan-golf-horizontal.png");
    expect(button("Begin Round 2").disabled).toBe(false);
  });

  it("retains the exact presenting credit and only displays assigned partner roles", () => {
    state.getReview.mockReturnValue({ ...review, catalogueId: "sandhills-classic",
      commercialIdentity: { displayTitle: "Sandhills Classic", titleBrandId: null,
        presentingBrandId: "GE03", officialPartnerIds: ["FB02"] } });
    render();
    const identity = host.querySelector('[data-review-identity]')!;
    expect(identity.textContent?.match(/Presented by Ashcombe Golf/g)).toHaveLength(1);
    expect(identity.textContent).not.toContain("Title sponsor");
    expect(identity.querySelector('img[src*="ge03-ashcombe-golf-horizontal.png"]')?.getAttribute("alt"))
      .toBe(""); // canonical credit provides the accessible name once
    expect(identity.querySelector("details")).toBeNull();
  });

  it("keeps the maximum approved official-partner count in its exact order without inventing a lead", () => {
    state.getReview.mockReturnValue({ ...review, catalogueId: "fife-coast",
      commercialIdentity: { displayTitle: "Fife Coast Championship", titleBrandId: null,
        presentingBrandId: null, officialPartnerIds: ["GE03", "SA03", "LG03"] } });
    render();
    const identity = host.querySelector('[data-review-identity]')!;
    const names = [...identity.querySelectorAll('ol[aria-label="Official partners"] img')].map(e => e.getAttribute("alt"));
    expect(names).toEqual(["Ashcombe Golf", "Fjällsund Active", "Toseki"]);
    expect(identity.textContent).not.toContain("Title sponsor");
    expect(identity.textContent).not.toContain("Presented by");
    expect(identity.firstElementChild?.children).toHaveLength(1);
    expect(host.querySelector("h1")?.textContent).toBe("Round 2 awaits");
  });

  it("keeps canonical names available when primary or partner images fail", () => {
    state.getReview.mockReturnValue({ ...review, catalogueId: "carolina-gateway",
      commercialIdentity: { displayTitle: "PaceHarbor Carolina Gateway Open", titleBrandId: "FB01",
        presentingBrandId: null, officialPartnerIds: ["GE01"] } });
    render();
    const identity = host.querySelector('[data-review-identity]')!;
    for (const img of [...identity.querySelectorAll('img[src*="commercial-brands"]')]) {
      act(() => img.dispatchEvent(new Event("error")));
    }
    expect(identity.textContent).toContain("PaceHarbor Performance");
    expect(identity.textContent).toContain("Rookspan Golf");
    expect(identity.querySelectorAll('img[src*="commercial-brands"]')).toHaveLength(0);
    expect(button("Save & Return").disabled).toBe(false);
    expect(button("Begin Round 2").disabled).toBe(false);
  });

  it("retains the longest approved headline and leaves unassigned reviews without sponsor marks", () => {
    state.getReview.mockReturnValue({ ...review, commercialIdentity: {
      displayTitle: "Grafton & Weller Lone Star Invitational", titleBrandId: "FS01",
      presentingBrandId: null, officialPartnerIds: ["IE01", "SA01"] } });
    render();
    expect(host.textContent).toContain("Grafton & Weller Lone Star Invitational");
    state.getReview.mockReturnValue({ ...review, commercialIdentity: null });
    render();
    expect(host.querySelectorAll('img[src*="commercial-brands"]')).toHaveLength(0);
    expect(host.querySelector('[data-review-identity] ol')).toBeNull();
    expect(host.querySelector('[data-review-identity] p')).toBeNull();
    expect(button("Begin Round 2").disabled).toBe(false);
  });

  it("keeps captured commercial text and ordered credits at the review boundary", () => {
    state.getReview.mockReturnValue({ ...review,
      commercialIdentity: { displayTitle: "Captured Commercial Open", titleBrandId: null,
        presentingBrandId: "GE03", officialPartnerIds: ["FB02", "TH04"] } });
    render();
    expect(host.querySelector('[role="region"]')?.getAttribute("aria-label"))
      .toBe("Captured Commercial Open round 1 review");
    expect(host.textContent).toContain("Presented by Ashcombe Golf");
    expect(host.querySelectorAll('ol[aria-label="Official partners"] li')).toHaveLength(2);
    expect(button("Begin Round 2").disabled).toBe(false);
  });
  it("keeps the approved desktop sizing bands and the tablet layout boundary", () => {
    // Source contract only: happy-dom cannot verify rendered geometry or visual fidelity.
    const compact = layoutCss.indexOf("@media (max-height: 620px) and (min-width: 901px)");
    const ordinary = layoutCss.indexOf(
      "@media (min-width: 901px) and (min-height: 621px) and (max-height: 759px)",
    );
    const tall = layoutCss.indexOf("@media (min-width: 901px) and (min-height: 760px)");
    const tablet = layoutCss.indexOf("@media (max-width: 900px)");
    expect(compact).toBeGreaterThan(-1);
    expect(ordinary).toBeGreaterThan(compact);
    expect(tall).toBeGreaterThan(ordinary);
    expect(tablet).toBeGreaterThan(tall);
    const ordinaryRules = layoutCss.slice(ordinary, tall);
    const tallRules = layoutCss.slice(tall, tablet);
    expect(ordinaryRules).toContain("--review-top-space: clamp(1.5rem, 7vh, 3rem)");
    expect(ordinaryRules).toContain("padding-top: clamp(0.5rem, 4vh, 1.5rem)");
    expect(tallRules).toContain("minmax(10rem, 0.52fr) minmax(min-content, 1fr) auto");
    // The footer follows content-sized sporting rows; identity size must not grow the headline row.
    expect(layoutCss).toContain("grid-template-rows: auto minmax(min-content, 1fr) auto");
    expect(layoutCss).toContain("grid-row: 1 / 3");
    expect(layoutCss).toContain("contain: size");
    expect(layoutCss).toContain("grid-row: 4");
    expect(tallRules).toContain("font-size: clamp(7rem, 9.5vw, 10.5rem)");
    expect(ordinaryRules).toContain(".brandEmblem {\n    width: 5rem;\n    height: 5rem;");
    expect(layoutCss).toContain("grid-template-columns: minmax(0, 1fr)");
    expect(layoutCss).toContain(".brandEmblem,\n  .brand span,");
    expect(tallRules).toContain("min-height: clamp(5.25rem, 11vh, 6.75rem)");
    expect(tallRules).toContain("min-height: clamp(17rem, 39vh, 23rem)");
    expect(tallRules).toContain("min-width: clamp(13.5rem, 25vw, 27rem)");
  });

  it("uses the approved family photograph only for the review background", () => {
    render();
    expect(host.querySelector('[data-testid="scene-image"]')?.getAttribute("data-src")).toBe(
      "/scenes/round-review/parkland-woodland.webp",
    );
  });

  it("uses the permanent emblem in the existing identity area and retains the review hierarchy", () => {
    state.getReview.mockReturnValue({ ...review, catalogueId: "pro-grandmaster" });
    render();
    expect(
      host.querySelector('img[src*="/tournament-emblems/pro/the-grandmaster-invitational/"]'),
    ).not.toBeNull();
    expect(host.querySelector('img[src*="/tournament-emblems/"]')?.getAttribute("sizes")).toContain(
      "(max-height: 759px) 80px",
    );
    expect(host.textContent).toContain("Autumn Open");
    expect(host.textContent).toContain("Minnesota");
    expect(host.textContent).toContain("Round 2 awaits");
    expect(host.textContent).toContain("Begin Round 2");
  });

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

  it("shows every regulation round in the actual event format and uses over-par score colours", () => {
    state.getReview.mockReturnValue({
      ...review,
      completedRound: 2,
      nextRound: 3,
      remainingRounds: 2,
      roundToPar: 5,
      cumulativeToPar: 2,
      completedRounds: [
        ...review.completedRounds,
        { ...review.completedRounds[0], roundNumber: 2, strokes: 77, toPar: 5 },
      ],
    });
    render();
    const history = host.querySelector('[aria-label="Your completed rounds"]')!;
    expect(history.textContent).toContain("R1");
    expect(history.textContent).toContain("R2");
    expect(history.textContent).toContain("R3");
    expect(history.textContent).toContain("R4");
    expect(history.querySelectorAll('[aria-label$="awaiting play"]')).toHaveLength(2);
    expect(host.querySelectorAll("dl dd.text-destructive")).toHaveLength(2);
    expect(history.querySelector("em.text-destructive")?.textContent).toBe("+5");
  });

  it("does not invent extra rounds for a two-round event", () => {
    state.getReview.mockReturnValue({ ...review, formatRounds: 2, remainingRounds: 1 });
    render();
    const history = host.querySelector('[aria-label="Your completed rounds"]')!;
    expect(history.querySelectorAll('[aria-label$="awaiting play"]')).toHaveLength(1);
    expect(history.textContent).not.toContain("R3");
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
