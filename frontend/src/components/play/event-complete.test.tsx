// @vitest-environment happy-dom
import { readFileSync } from "node:fs";
import { describe, expect, it } from "vitest";

import type { FinishedResult } from "./event-complete";
import { compactFinalRows, conclusionVariant, conclusionVenue, eventClassification, resultHeadline } from "./event-complete";

const css = readFileSync("src/components/play/event-complete.module.css", "utf8");
const baseline = readFileSync("src/components/play/round-review.module.css", "utf8");

const base = { madeCut: true, won: false, playerPosition: 24, tiedPosition: false,
  tourTier: "PRO", prestige: "REGULAR" };

describe("finished result presentation facts", () => {
  it("separates routine, strong and cut outcomes", () => {
    expect(conclusionVariant(base)).toBe("ordinary");
    expect(conclusionVariant({ ...base, playerPosition: 6 })).toBe("strong");
    expect(conclusionVariant({ ...base, madeCut: false })).toBe("missed");
    expect(resultHeadline({ ...base, playerPosition: 6, tiedPosition: true })).toBe("Tied 6th");
    expect(resultHeadline({ ...base, madeCut: false })).toBe("Missed the cut");
  });

  it("distinguishes each authoritative victory prestige", () => {
    expect(conclusionVariant({ ...base, won: true, playerPosition: 1, tourTier: "DEVELOPMENT" })).toBe("development");
    expect(conclusionVariant({ ...base, won: true, playerPosition: 1 })).toBe("pro");
    expect(conclusionVariant({ ...base, won: true, playerPosition: 1, prestige: "SIGNATURE" })).toBe("signature");
    expect(conclusionVariant({ ...base, won: true, playerPosition: 1, prestige: "MAJOR" })).toBe("major");
    expect(conclusionVariant({ ...base, won: true, playerPosition: 1, prestige: "TOUR_CHAMPIONSHIP" })).toBe("championship");
    expect(resultHeadline({ ...base, won: true, playerPosition: 1 })).toBe("Champion");
  });

  it("labels each tour championship from its authoritative tier and prestige", () => {
    expect(eventClassification({ tourTier: "DEVELOPMENT", prestige: "TOUR_CHAMPIONSHIP" })).toBe("Development Tour Championship");
    expect(eventClassification({ tourTier: "PRO", prestige: "TOUR_CHAMPIONSHIP" })).toBe("Pro Tour Championship");
  });

  it("omits only a region already embedded as the exact fixed-venue suffix", () => {
    expect(conclusionVenue({ hostName: "Stone Moor Country Club (Augusta area, Georgia)", hostRegion: "Augusta area, Georgia", location: "Georgia, USA" }))
      .toBe("Stone Moor Country Club (Augusta area, Georgia)");
    expect(conclusionVenue({ hostName: "Oak Course", hostRegion: "Minnesota", location: "USA" })).toBe("Oak Course · Minnesota");
    expect(conclusionVenue({ hostName: null, hostRegion: null, location: "Minnesota" })).toBe("Minnesota");
  });

  it("retains the player below the leaders as a separate final row", () => {
    const standings = Array.from({ length: 14 }, (_, index) => ({
      position: index + 1, golferId: index === 13 ? "player" : `ai-${index}`,
    })) as FinishedResult["standings"];
    const result = compactFinalRows({ standings, playerGolferId: "player" });
    expect(result.rows).toHaveLength(11);
    expect(result.rows.at(-1)?.golferId).toBe("player");
    expect(result.gap).toBe(true);
  });
});

describe("responsive and preservation contracts", () => {
  it("gives desktop broadcast elements substantial scale while retaining a contained leaderboard", () => {
    expect(css).toContain("position: fixed;");
    expect(css).toContain("height: calc(100dvh - 3.2rem)");
    expect(css).toContain("width: min(100%, 92rem)");
    expect(css).toContain("grid-template-columns: minmax(0, 1fr) clamp(23.5rem, 25.6vw, 31rem)");
    expect(css).toContain("grid-template-rows: auto minmax(min-content, 1fr) auto auto");
    expect(css).toContain("margin-inline: auto");
    expect(css).toContain("max-height: 50rem");
    expect(css).toContain(".development .victoryEmblem .emblem, .signature .victoryEmblem .emblem { width: clamp(15rem, min(16.7vw, 48vh), 20rem)");
    expect(css).toContain(".identity .identityTitle { margin: .2rem 0; max-width: 52rem");
    expect(css).toContain(".metricsDesktop { display: flex; flex-wrap: wrap; width: 100%; max-width: 52rem");
    expect(css).toContain(".metric { display: flex; flex: 1 1 7rem;");
    expect(css).toContain(".prizeMetric { flex: 1.6 1 12rem; min-width: 12rem; }");
    expect(css).toContain(".metric strong.numericValue { white-space: nowrap; overflow-wrap: normal; }");
    expect(css).toContain(".hero { grid-column: 1; position: relative; min-height: 0; display: flex; flex-direction: column; justify-content: safe center; align-items: flex-start; overflow: visible;");
    expect(css).toContain(".roundsDesktop { grid-column: 1; width: 100%; max-width: 53rem");
    expect(css).toContain(".root .finishButton { display: inline-flex; align-items: center; justify-content: center; gap: .7rem; min-width: clamp(15rem, 16.2vw, 20rem)");
    expect(css).toContain(".boardDesktop { grid-column: 2; grid-row: 2 / 4; display: flex; flex-direction: column; justify-content: center; min-height: 0; max-height: 100%; padding-bottom: .35rem; }");
    expect(css).toContain("max-height: min(62vh, 31.25rem)");
    expect(css).toContain(".pinnedPlayer { flex: none;");
    expect(css).toContain(".major .standings { max-height: min(54vh, 29rem); }");
    expect(css).toContain(".metricsDesktop { display: flex;");
    expect(css).toContain(".footer { grid-column: 1 / -1;");
    expect(css).toContain("@media (max-height: 680px) and (min-width: 1051px)");
    expect(css).toContain("@media (min-width: 951px) and (max-width: 1180px)");
    expect(css).toContain("overflow-y: auto");
    expect(css).toContain(".development .victoryEmblem .emblem");
    expect(css).toContain(".pro .hero h1 { font-size:");
    expect(css).toContain(".major .hero h1 { font-size:");
    expect(css).toContain(".development .finishButton, .pro .finishButton");
  });

  it("preserves mobile portrait, short landscape and reduced-motion access", () => {
    expect(css).toContain("@media (min-width: 701px) and (max-width: 950px) and (orientation: portrait)");
    expect(css).toContain("@media (max-width: 700px), (max-height: 500px) and (max-width: 1050px)");
    expect(css).toContain("@media (orientation: landscape) and (max-height: 500px) and (max-width: 1050px)");
    expect(css).toContain(".metricsDesktop { display: none; }");
    expect(css).toContain(".metricsMobile { display: block; }");
    expect(css).toContain(".mobileDetails details");
    expect(css).toContain(".mobileDetails .roundCell strong { font-size: 1.4rem; }");
    expect(css).toContain(".mobileDetails .boardRow { min-height: 2.15rem; font-size: .76rem; }");
    expect(css).toContain(".footer { position: fixed");
    expect(css).toContain(".footer .finishButton { width: 100%; min-width: 0; min-height: 2.8rem; font-size: 1.12rem; }");
    expect(css).toContain("prefers-reduced-motion: reduce");
    expect(baseline).toContain(".root {");
  });
});
