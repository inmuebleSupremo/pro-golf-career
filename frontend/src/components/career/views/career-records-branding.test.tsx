// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, expect, it, vi } from "vitest";

import { CareerRecordsView } from "./career-records-view";

const state = vi.hoisted(() => ({ events: [] as unknown[] }));
vi.mock("@/lib/api/queries", () => ({
  useCareerRecords: () => ({
    isPending: false,
    isError: false,
    error: null,
    data: {
      careerRecords: {
        summary: {
          events: 2,
          wins: 0,
          majors: 0,
          runnerUps: 0,
          topTens: 0,
          cutsMade: 0,
          bestFinish: 24,
          lowestRound: null,
          lowestTournament: null,
          careerEarnings: 0,
        },
        events: state.events,
      },
    },
  }),
}));
vi.mock("@/components/career/spoke", () => ({
  useSpokeGate: () => null,
  SpokeShell: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
  SpokeEmpty: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
}));

afterEach(() => document.body.replaceChildren());

it("uses recorded permanent identity and retains generic legacy record treatment", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  state.events = [
    {
      eventName: "Baja Peninsula Open",
      catalogueId: "pro-baja-peninsula",
      location: "Mexico",
      prestige: "REGULAR",
      tier: "PRO",
      tourTier: "PRO",
      appearances: 1,
      wins: 0,
      bestPosition: 24,
      results: [],
    },
    {
      eventName: "Historical Open",
      catalogueId: null,
      location: "Old course",
      prestige: "REGULAR",
      tier: "PRO",
      tourTier: "PRO",
      appearances: 1,
      wins: 0,
      bestPosition: 30,
      results: [],
    },
  ];
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  act(() => root.render(<CareerRecordsView id="career" />));
  expect(host.querySelectorAll('img[src*="/tournament-emblems/"]')).toHaveLength(1);
  expect(host.querySelector('img[src*="/tournament-emblems/"]')?.getAttribute("sizes")).toBe(
    "56px",
  );
  expect(host.textContent).toContain("Baja Peninsula Open");
  expect(host.textContent).toContain("Historical Open");
  const legacy = [...host.querySelectorAll("li")].find((item) =>
    item.textContent?.includes("Historical Open"),
  );
  expect(legacy?.querySelector("svg")).not.toBeNull();
  act(() => root.unmount());
});
