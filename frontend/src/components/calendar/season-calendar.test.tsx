// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, expect, it, vi } from "vitest";

import { SeasonCalendar, monthGridRows, type CalendarEntry } from "./season-calendar";

const enter = vi.hoisted(() => vi.fn());
const skip = vi.hoisted(() => vi.fn());
vi.mock("@/lib/api/manage", () => ({
  useEnterEvent: () => ({ mutate: enter, isPending: false }),
  useSkipEvent: () => ({ mutate: skip, isPending: false }),
}));

const entry = (week: number, overrides: Partial<CalendarEntry> = {}): CalendarEntry => ({
  tournamentId: `event-${week}`,
  week,
  tier: "TOUR",
  prestige: "STANDARD",
  entered: false,
  name: `Event ${week}`,
  location: "Texas",
  hostName: null,
  hostRegion: null,
  puttingPolicy: "STANDARD",
  played: false,
  result: null,
  ...overrides,
});

it("shows the captured headline and credits while sending the unchanged occurrence ID", () => {
  (globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT=true;
  const host=document.createElement("div");document.body.append(host);const root=createRoot(host);
  const assigned=entry(1,{name:"Sporting Open",commercialIdentity:{displayTitle:"Captured Commercial Open",titleBrandId:null,presentingBrandId:"GE03",officialPartnerIds:["TH03","TH04"]}});
  act(()=>root.render(<SeasonCalendar id="career" entries={[assigned]} currentWeek={1} season={1} playedCount={0} />));
  const button=host.querySelector<HTMLButtonElement>('button[aria-label="Enter Captured Commercial Open"]')!;
  expect(button).not.toBeNull();expect(host.textContent).toContain("Presented by Ashcombe Golf");
  expect(host.textContent).toContain("Tournament partner credits");
  act(()=>button.click());expect(enter).toHaveBeenCalledWith("event-1");
  expect(assigned.name).toBe("Sporting Open");expect(button.querySelector("details")).toBeNull();
  act(()=>root.unmount());
});

afterEach(() => {
  enter.mockClear();
  skip.mockClear();
  document.body.replaceChildren();
});

it("calculates four, five and six week rows from each month rather than forcing six", () => {
  expect(monthGridRows(2021, 1)).toBe(4);
  expect(monthGridRows(2025, 3)).toBe(5);
  expect(monthGridRows(2025, 5)).toBe(6);
});

it("uses a free Wednesday for desktop identity while keeping the Thursday card and mobile inline mark", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  act(() =>
    root.render(
      <SeasonCalendar
        id="career"
        entries={[
          entry(1, {
            date: "2026-01-15",
            name: "Baja Peninsula Open",
            catalogueId: "pro-baja-peninsula",
            entered: true,
          }),
        ]}
        currentWeek={1}
        currentDate="2026-01-15"
        season={1}
        playedCount={0}
      />,
    ),
  );
  const cards = host.querySelectorAll('button[aria-label="Skip Baja Peninsula Open"]');
  expect(cards.length).toBeGreaterThan(0);
  for (const card of cards) {
    expect(card.textContent).toContain("Entered");
  }
  const [desktop, agenda] = host.querySelectorAll("[data-calendar-rows]");
  const wednesday = desktop.querySelector('[data-calendar-emblem-for="event-1"]');
  expect(wednesday?.parentElement?.textContent).toContain("14");
  expect(wednesday?.className).toContain("place-items-center");
  expect(wednesday?.querySelector("img")?.getAttribute("sizes")).toContain("96px");
  expect(desktop.querySelector('button[aria-label="Skip Baja Peninsula Open"] img')).toBeNull();
  expect(
    agenda
      .querySelector('button[aria-label="Skip Baja Peninsula Open"] img')
      ?.getAttribute("sizes"),
  ).toBe("60px");
  expect(
    desktop
      .querySelector('button[aria-label="Skip Baja Peninsula Open"]')
      ?.parentElement?.getAttribute("style"),
  ).toContain("left: 42.857");
  act(() => wednesday?.querySelector("img")?.dispatchEvent(new Event("error")));
  expect(desktop.querySelector('[data-calendar-emblem-for="event-1"]')).toBeNull();
  expect(
    desktop
      .querySelector('button[aria-label="Skip Baja Peninsula Open"] img')
      ?.getAttribute("sizes"),
  ).toBe("48px");
  expect(host.querySelector("[data-calendar-rows]")?.getAttribute("style")).toContain(
    "minmax(3.5rem, 1fr)",
  );
  act(() => root.unmount());
});

it.each([
  [
    "month boundary",
    [
      {
        week: 1,
        date: "2026-10-01",
        name: "Baja Peninsula Open",
        catalogueId: "pro-baja-peninsula",
      },
    ],
  ],
  [
    "occupied Wednesday",
    [
      { week: 1, date: "2026-01-14", name: "Wednesday Event", catalogueId: "pro-lone-star" },
      {
        week: 2,
        date: "2026-01-15",
        name: "Baja Peninsula Open",
        catalogueId: "pro-baja-peninsula",
      },
    ],
  ],
  [
    "non-Thursday legacy start",
    [
      {
        week: 1,
        date: "2026-01-16",
        name: "Baja Peninsula Open",
        catalogueId: "pro-baja-peninsula",
      },
    ],
  ],
])("keeps the inline desktop emblem for %s", (_reason, cases) => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  const entries = cases.map((item) => entry(item.week, item));
  act(() =>
    root.render(
      <SeasonCalendar
        id="career"
        entries={entries}
        currentWeek={1}
        currentDate={cases[0].date}
        season={1}
        playedCount={0}
      />,
    ),
  );
  const desktop = host.querySelector("[data-calendar-rows]");
  expect(desktop?.querySelector("[data-calendar-emblem-for]")).toBeNull();
  const card = desktop?.querySelector('button[aria-label="Enter Baja Peninsula Open"]');
  expect(card?.querySelector("img")?.getAttribute("sizes")).toBe("48px");
  expect(card?.textContent).toContain("Baja Peninsula Open");
  act(() => root.unmount());
});

it("uses backend annual dates across the actual season months", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  act(() =>
    root.render(
      <SeasonCalendar
        id="annual"
        entries={[entry(1, { date: "2026-01-15", name: "Baja Peninsula Open" })]}
        currentWeek={1}
        currentDate="2026-01-15"
        season={1}
        playedCount={0}
      />,
    ),
  );
  expect(host.textContent).toContain("January 2026");
  expect(host.textContent).toContain("Baja Peninsula Open");
  act(() => root.unmount());
  const nextRoot = createRoot(host);
  act(() =>
    nextRoot.render(
      <SeasonCalendar
        id="annual"
        entries={[entry(2, { date: "2026-02-12", name: "Lone Star Invitational" })]}
        currentWeek={2}
        currentDate="2026-02-12"
        season={1}
        playedCount={0}
      />,
    ),
  );
  expect(host.textContent).toContain("February 2026");
  expect(host.textContent).toContain("Lone Star Invitational");
  act(() => nextRoot.unmount());
});

it("keeps event placement, entry actions, results and classifications in the compact calendar", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  const entries = [
    entry(1, {
      entered: true,
      played: true,
      prestige: "MAJOR",
      result: {
        winner: null,
        topThree: [],
        playerFinish: { position: 1, name: "Player", score: -12, madeCut: true, earnings: 100 },
      },
    }),
    entry(2, { played: true }),
    entry(3, { entered: true }),
    entry(4),
  ];
  act(() =>
    root.render(
      <SeasonCalendar id="career" entries={entries} currentWeek={3} season={4} playedCount={2} />,
    ),
  );
  expect(host.querySelector('[data-calendar-rows="5"]')).not.toBeNull();
  expect(host.textContent).toContain("Season 4 · 2/4 played");
  expect(host.textContent).toContain("Major");
  expect(host.textContent).toContain("1st");
  expect(host.textContent).toContain("Skipped");
  const enterButton = host.querySelector<HTMLButtonElement>('button[aria-label="Enter Event 4"]');
  const skipButton = host.querySelector<HTMLButtonElement>('button[aria-label="Skip Event 3"]');
  expect(enterButton).not.toBeNull();
  expect(skipButton).not.toBeNull();
  act(() => enterButton?.click());
  act(() => skipButton?.click());
  expect(enter).toHaveBeenCalledWith("event-4");
  expect(skip).toHaveBeenCalledWith("event-3");
  act(() => root.unmount());
});

it("renders a six-row month in both desktop grid and mobile agenda", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  act(() =>
    root.render(
      <SeasonCalendar
        id="career"
        entries={[entry(10)]}
        currentWeek={10}
        season={1}
        playedCount={0}
      />,
    ),
  );
  expect(host.querySelectorAll('[data-calendar-rows="6"]')).toHaveLength(2);
  expect(host.textContent).toContain("June");
  act(() => root.unmount());
});

it("lets mobile cards grow for long names while retaining the compact desktop cards", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  const longName = "The International Championship of the Southern Coastal Region";
  const entries = [
    entry(10, {
      name: longName,
      catalogueId: "pro-baja-peninsula",
      entered: true,
      played: true,
      result: {
        winner: null,
        topThree: [],
        playerFinish: { position: 2, name: "Player", score: -8, madeCut: true, earnings: 50 },
      },
    }),
    entry(11, { name: `${longName} Invitational`, catalogueId: "pro-lone-star", entered: true }),
  ];
  act(() =>
    root.render(
      <SeasonCalendar id="career" entries={entries} currentWeek={11} season={1} playedCount={1} />,
    ),
  );
  const [desktop, agenda] = host.querySelectorAll('[data-calendar-rows="6"]');
  const desktopAction = desktop.querySelector<HTMLButtonElement>('button[aria-label^="Skip"]');
  const mobileAction = agenda.querySelector<HTMLButtonElement>('button[aria-label^="Skip"]');
  expect(desktopAction?.className).toContain("h-full");
  expect(desktopAction?.className).toContain("py-0");
  expect(mobileAction?.className).not.toContain("h-full");
  expect(mobileAction?.className).toContain("py-2");
  expect(mobileAction?.parentElement?.className).not.toContain("h-14");
  expect(mobileAction?.className).toContain("flex-col");
  expect(mobileAction?.querySelector("img")?.getAttribute("sizes")).toBe("60px");

  const name = Array.from(agenda.querySelectorAll("span")).find(
    (node) => node.textContent === longName && node.className.includes("font-semibold"),
  );
  const desktopName = Array.from(desktop.querySelectorAll("span")).find(
    (node) => node.textContent === longName && node.className.includes("font-semibold"),
  );
  expect(name?.className).toContain("whitespace-normal");
  expect(name?.className).toContain("break-words");
  expect(name?.className).not.toContain("truncate");
  expect(desktopName?.className).toContain("truncate");
  const mobileDetail = Array.from(agenda.querySelectorAll("span")).find(
    (node) =>
      node.textContent?.includes("Texas · STANDARD") && node.className.includes("leading-snug"),
  );
  expect(mobileDetail?.className).toContain("text-muted-foreground");
  expect(mobileDetail?.className).toContain("text-sm");
  expect(mobileDetail?.parentElement?.className).toContain("w-full");
  expect(agenda.textContent).toContain("2nd");
  act(() => mobileAction?.click());
  expect(skip).toHaveBeenCalledWith("event-11");
  act(() => root.unmount());
});
