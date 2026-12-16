// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { expect, it, vi } from "vitest";

import { CalendarView } from "./calendar-view";

const acknowledge = vi.hoisted(() => vi.fn());
const state = vi.hoisted(() => ({
  calendarUnavailable: false,
  resting: false,
  legacyPins: false,
  season: 1,
  hasEntries: false,
}));
const setResting = vi.hoisted(() => vi.fn());
const adoptPins = vi.hoisted(() => vi.fn());

vi.mock("@/components/career/spoke", () => ({
  useSpokeGate: () => (state.calendarUnavailable ? <p>Calendar unavailable</p> : null),
  SpokeEmpty: ({ children }: { children: React.ReactNode }) => <p>{children}</p>,
}));
vi.mock("@/components/calendar/season-calendar", () => ({
  SeasonCalendar: () => <div>Season calendar</div>,
}));
vi.mock("./historical-results", () => ({
  HistoricalResults: ({ season }: { season: number }) => (
    <section>Retained season {season}</section>
  ),
}));
vi.mock("@/components/command/identity-strip", () => ({
  SimSeasonControl: ({ id }: { id: string }) => <button data-session={id}>Sim season</button>,
}));
vi.mock("@/lib/api/queries", () => ({
  usePlayerCalendar: () => ({
    isSuccess: true,
    data: {
      playerCalendar: state.hasEntries ? [{ week: 1, played: false }] : [],
      playerResting: state.resting,
    },
  }),
  useCareerOverview: () => ({ data: { world: { season: state.season, week: 4 } } }),
  usePinPlacementStatus: () => ({
    data: {
      pinPlacementStatus: {
        defaultVersion: state.legacyPins ? "LEGACY_V1" : "V5",
        legacyScheduledEvents: 2,
        canAdoptV5: true,
      },
    },
  }),
  usePlayerFitness: () => ({ data: null }),
}));
vi.mock("@/lib/api/manage", () => ({
  useAcknowledgeScheduleReview: () => ({ mutate: acknowledge }),
  useAdoptV5PinPlacement: () => ({ mutate: adoptPins, isPending: false }),
  useSetResting: () => ({ mutate: setResting, isPending: false }),
}));

it("places the existing Sim Season action on Schedule", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  state.calendarUnavailable = false;
  act(() => root.render(<CalendarView id="career-session" />));
  expect(host.querySelector('button[data-session="career-session"]')?.textContent).toBe(
    "Sim season",
  );
  expect(host.textContent).toContain("Playing your schedule.");
  expect(host.textContent).toContain("Rest this season");
  expect(host.textContent).not.toContain("Corrected flag placement");
  state.calendarUnavailable = true;
  act(() => root.render(<CalendarView id="career-session" />));
  expect(host.textContent).toContain("Calendar unavailable");
  expect(host.querySelector('button[data-session="career-session"]')).not.toBeNull();
  act(() => root.unmount());
  host.remove();
});

it("shows the authoritative rest decision after Schedule remounts", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  state.calendarUnavailable = false;
  state.resting = false;
  setResting.mockClear();
  const host = document.createElement("div");
  document.body.append(host);
  const first = createRoot(host);
  act(() => first.render(<CalendarView id="rested-career" />));
  const restButton = Array.from(host.querySelectorAll("button")).find(
    (node) => node.textContent === "Rest this season",
  );
  act(() => restButton?.click());
  expect(setResting).toHaveBeenCalledWith(true);
  expect(host.textContent).toContain("Playing your schedule.");
  act(() => first.unmount());

  state.resting = true;
  const reopened = createRoot(host);
  act(() => reopened.render(<CalendarView id="rested-career" />));
  expect(host.textContent).toContain("Resting — sitting out every event this season.");
  expect(host.textContent).toContain("Resume playing");
  const button = Array.from(host.querySelectorAll("button")).find(
    (node) => node.textContent === "Resume playing",
  );
  act(() => button?.click());
  expect(setResting).toHaveBeenCalledWith(false);
  act(() => reopened.unmount());
  host.remove();
  state.resting = false;
});

it("keeps the historical-pin adoption action only for relevant legacy careers", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  state.legacyPins = false;
  act(() => root.render(<CalendarView id="career-session" />));
  expect(host.textContent).not.toContain("Corrected flag placement");
  expect(host.textContent).not.toContain("Adopt corrected pins");
  state.legacyPins = true;
  act(() => root.render(<CalendarView id="career-session" />));
  expect(host.textContent).toContain("Historical pins · 2 future events");
  const adopt = Array.from(host.querySelectorAll("button")).find(
    (button) => button.textContent === "Adopt corrected pins",
  );
  act(() => adopt?.click());
  expect(adoptPins).toHaveBeenCalled();
  act(() => root.unmount());
  host.remove();
  state.legacyPins = false;
});

it("switches past seasons read-only and restores the current schedule controls and desktop sizing", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  vi.stubGlobal(
    "matchMedia",
    vi.fn(() => ({ matches: true })),
  );
  state.season = 3;
  state.hasEntries = true;
  state.calendarUnavailable = false;
  acknowledge.mockClear();
  setResting.mockClear();
  adoptPins.mockClear();
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  act(() => root.render(<CalendarView id="career-session" />));
  const page = host.firstElementChild as HTMLElement;
  expect(host.textContent).toContain("Season calendar");
  expect(page.style.height).not.toBe("");
  const select = host.querySelector<HTMLSelectElement>('[aria-label="Calendar season"]')!;
  act(() => {
    select.value = "1";
    select.dispatchEvent(new Event("change", { bubbles: true }));
  });
  expect(host.textContent).toContain("Retained season 1");
  expect(host.textContent).not.toContain("Sim season");
  expect(page.style.height).toBe("");
  expect(acknowledge).not.toHaveBeenCalled();
  expect(setResting).not.toHaveBeenCalled();
  expect(adoptPins).not.toHaveBeenCalled();
  act(() => {
    select.value = "current";
    select.dispatchEvent(new Event("change", { bubbles: true }));
  });
  expect(host.textContent).toContain("Season calendar");
  expect(host.textContent).toContain("Sim season");
  expect(page.style.height).not.toBe("");
  act(() => root.unmount());
  host.remove();
  state.season = 1;
  state.hasEntries = false;
  vi.unstubAllGlobals();
});
