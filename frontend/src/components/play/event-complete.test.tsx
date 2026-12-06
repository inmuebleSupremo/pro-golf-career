// @vitest-environment happy-dom
import { readFileSync } from "node:fs";
import { describe, expect, it } from "vitest";

import type { FinishedResult } from "./event-complete";
import { compactFinalRows, conclusionVariant, resultHeadline } from "./event-complete";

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
  it("centres the desktop broadcast story and caps the leaderboard at its content height", () => {
    expect(css).toContain("position: fixed;");
    expect(css).toContain("height: calc(100dvh - 3.2rem)");
    expect(css).toContain("width: min(100%, 83rem)");
    expect(css).toContain("margin-inline: auto");
    expect(css).toContain("max-height: 43rem");
    expect(css).toContain(".boardDesktop { grid-column: 2; grid-row: 2 / 4; min-height: 0; max-height: 100%; align-self: center; }");
    expect(css).toContain("max-height: min(62vh, 25rem)");
    expect(css).toContain(".pinnedPlayer { flex: none;");
    expect(css).toContain(".major .standings { max-height: min(52vh, 22rem); }");
    expect(css).toContain(".metricsDesktop { display: flex;");
    expect(css).toContain(".footer { grid-column: 1 / -1;");
    expect(css).toContain("@media (max-height: 680px) and (min-width: 1051px)");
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
    expect(css).toContain(".footer { position: fixed");
    expect(css).toContain("prefers-reduced-motion: reduce");
    expect(baseline).toContain(".root {");
  });
});
