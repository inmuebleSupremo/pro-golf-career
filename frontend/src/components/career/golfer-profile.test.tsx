// @vitest-environment happy-dom
import { HistoricalResults } from "../calendar/historical-results";
import { RankingList } from "./views/rankings-view";
import { Leaderboard } from "../play/play-shared";
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { gqlRequest } from "@/lib/api/graphql-client";
import { GolferProfileProvider, GolferName } from "./golfer-profile";
import { NationalityFlag } from "./nationality-flag";
vi.mock("@/lib/api/graphql-client", () => ({ gqlRequest: vi.fn() }));
let host: HTMLDivElement, root: Root, client: QueryClient;
const profile = {
  golferId: "ai",
  name: "José Luis de la Vega",
  compactName: "J. de la Vega",
  nationality: "ESP",
  age: 31,
  hometown: "Málaga",
  tour: "PRO",
  retired: false,
  handedness: "RIGHT",
  worldRanking: 19,
  tourStanding: 5,
  tourSeasonPoints: 120,
  tourStandingTied: false,
  wins: 3,
  majors: 1,
  careerEarnings: 200000,
  playingCharacteristics: ["Balanced approach", "Irons accuracy"],
  recentResults: [],
};
beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  vi.mocked(gqlRequest).mockReset();
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
  client = new QueryClient({ defaultOptions: { queries: { retry: false, gcTime: 0 } } });
});
afterEach(() => {
  act(() => root.unmount());
  client.clear();
  host.remove();
});
function render() {
  act(() =>
    root.render(
      <QueryClientProvider client={client}>
        <GolferProfileProvider id="career">
          <div data-testid="board">
            <input aria-label="Leaderboard filter" defaultValue="Pro" />
            <GolferName golferId="ai" name={profile.name} nationality="ESP" />
          </div>
        </GolferProfileProvider>
      </QueryClientProvider>,
    ),
  );
}
async function open() {
  const button = host.querySelector<HTMLButtonElement>(
    '[aria-label="View José Luis de la Vega profile"]',
  )!;
  await act(async () => {
    button.focus();
    button.click();
    await new Promise((resolve) => setTimeout(resolve, 20));
  });
  return button;
}
it("lazily opens one read-only profile and returns focus without losing sporting context", async () => {
  vi.mocked(gqlRequest).mockResolvedValue({ golferProfile: profile } as never);
  render();
  expect(gqlRequest).not.toHaveBeenCalled();
  const board = host.querySelector<HTMLElement>('[data-testid="board"]')!;
  board.scrollTop = 137;
  const trigger = await open();
  await act(async () => {
    await vi.waitFor(() => expect(host.querySelector("dialog")?.textContent).toContain("Málaga"));
  });
  expect(host.querySelector("dialog")?.open).toBe(true);
  expect(gqlRequest).toHaveBeenCalledTimes(1);
  const [operationDocument, variables] = vi.mocked(gqlRequest).mock.calls[0];
  expect(operationDocument.definitions[0]).toMatchObject({
    kind: "OperationDefinition",
    operation: "query",
  });
  expect(variables).toEqual({ id: "career", golferId: "ai" });
  expect(host.querySelector("dialog")?.textContent).toContain("No recorded tournament results");
  act(() => host.querySelector<HTMLButtonElement>('[aria-label="Close golfer profile"]')!.click());
  expect(host.querySelector("dialog")?.open).toBe(false);
  expect(document.activeElement).toBe(trigger);
  expect(board.scrollTop).toBe(137);
  expect(host.querySelector<HTMLInputElement>("input")?.value).toBe("Pro");
  expect(gqlRequest).toHaveBeenCalledTimes(1);
});
it("names general commercial partners once without duplicating decorative logo announcements", async () => {
  vi.mocked(gqlRequest).mockResolvedValue({
    golferProfile: {
      ...profile,
      partners: [{ brandId: "TH02", name: "Ribera de Albor Hotels & Resorts" }],
    },
  } as never);
  render();
  await open();
  await act(async () => {
    await vi.waitFor(() =>
      expect(host.querySelector("dialog")?.textContent).toContain("General commercial partners"),
    );
  });
  const image = host.querySelector('dialog img[src*="commercial-brands"]');
  expect(image?.getAttribute("alt")).toBe("");
  expect(image?.getAttribute("aria-hidden")).toBe("true");
  expect(host.querySelector("dialog")?.textContent).toContain("Ribera de Albor Hotels & Resorts");
});
it("handles unavailable retained identities and Escape without changing the underlying screen", async () => {
  vi.mocked(gqlRequest).mockResolvedValue({ golferProfile: null } as never);
  render();
  await open();
  await act(async () => {
    await vi.waitFor(() =>
      expect(host.querySelector("dialog")?.textContent).toContain("No retained golfer profile"),
    );
  });
  act(() =>
    host
      .querySelector("dialog")!
      .dispatchEvent(new Event("cancel", { bubbles: true, cancelable: true })),
  );
  expect(host.querySelector("dialog")?.open).toBe(false);
  expect(host.querySelector("input")).not.toBeNull();
});
it("renders retired golfers and keeps missing sporting facts honest", async () => {
  vi.mocked(gqlRequest).mockResolvedValue({
    golferProfile: {
      ...profile,
      retired: true,
      tour: null,
      tourStanding: null,
      worldRanking: null,
      hometown: null,
    },
  } as never);
  render();
  await open();
  await act(async () => {
    await vi.waitFor(() => expect(host.querySelector("dialog")?.textContent).toContain("Retired"));
  });
  expect(host.querySelector("dialog")?.textContent).toContain("Unranked");
  expect(host.querySelector("dialog")?.textContent).toContain("Unavailable");
});
it("describes known flags, aliases and neutral unknowns accessibly", () => {
  act(() =>
    root.render(
      <>
        <NationalityFlag nationality="DEU" />
        <NationalityFlag nationality="NIR" showLabel />
        <NationalityFlag nationality="unavailable" />
      </>,
    ),
  );
  expect(host.querySelector('img[alt="Germany"]')?.getAttribute("src")).toBe("/flags/de.svg");
  expect(host.textContent).toContain("Northern Ireland");
  expect(host.querySelector('[aria-label="Nationality unavailable"]')).not.toBeNull();
  const image = host.querySelector<HTMLImageElement>('img[alt="Germany"]')!;
  act(() => image.dispatchEvent(new Event("error")));
  expect(host.querySelector('span[role="img"][aria-label="Germany"]')).not.toBeNull();
});

it.each(["rankings and rivals", "live leaderboard"])(
  "opens the shared profile from actual %s rows",
  async (surface) => {
    vi.mocked(gqlRequest).mockResolvedValue({ golferProfile: profile } as never);
    act(() =>
      root.render(
        <QueryClientProvider client={client}>
          <GolferProfileProvider id="career">
            {surface === "live leaderboard" ? (
              <Leaderboard
                rows={[
                  {
                    position: 1,
                    golfer: { id: "ai", name: profile.name, nationality: "ESP" },
                    score: -3,
                    roundsPlayed: 1,
                  },
                ]}
                playerGolferId={null}
              />
            ) : (
              <RankingList
                rows={[
                  {
                    position: 1,
                    golferId: "ai",
                    name: profile.name,
                    nationality: "ESP",
                    rankingValue: 25,
                  },
                ]}
                playerGolferId={null}
              />
            )}
          </GolferProfileProvider>
        </QueryClientProvider>,
      ),
    );
    await open();
    await act(async () => {
      await vi.waitFor(() => expect(host.querySelector("dialog")?.textContent).toContain("Málaga"));
    });
    expect(host.querySelector("dialog")?.open).toBe(true);
    expect(vi.mocked(gqlRequest).mock.calls[0][1]).toEqual({ id: "career", golferId: "ai" });
  },
);
it("offers a dismissible failure state when the read request fails", async () => {
  vi.mocked(gqlRequest).mockRejectedValue(new Error("Offline"));
  render();
  await open();
  await act(async () => {
    await vi.waitFor(() =>
      expect(host.querySelector('[role="alert"]')?.textContent).toContain("unavailable"),
    );
  });
  act(() => host.querySelector<HTMLButtonElement>('[aria-label="Close golfer profile"]')!.click());
  expect(host.querySelector("dialog")?.open).toBe(false);
});

it("opens a retained historical finisher without replacing the selected results context", async () => {
  vi.mocked(gqlRequest)
    .mockResolvedValueOnce({
      historicalResults: [
        {
          tournamentId: "12",
          name: "Retained Open",
          season: 1,
          week: 4,
          result: {
            topThree: [
              { golferId: "ai", name: profile.name, nationality: "ESP", position: 1, score: -5 },
            ],
          },
        },
      ],
    } as never)
    .mockResolvedValueOnce({ golferProfile: { ...profile, retired: true } } as never);
  act(() =>
    root.render(
      <QueryClientProvider client={client}>
        <GolferProfileProvider id="career">
          <HistoricalResults id="career" season={1} />
        </GolferProfileProvider>
      </QueryClientProvider>,
    ),
  );
  await act(async () => {
    await vi.waitFor(() => expect(host.textContent).toContain("Retained Open"));
  });
  const results = host.querySelector('section[aria-label="Season 1 historical results"]');
  const trigger = await open();
  await act(async () => {
    await vi.waitFor(() => expect(host.querySelector("dialog")?.textContent).toContain("Retired"));
  });
  act(() => host.querySelector<HTMLButtonElement>('[aria-label="Close golfer profile"]')!.click());
  expect(host.querySelector('section[aria-label="Season 1 historical results"]')).toBe(results);
  expect(document.activeElement).toBe(trigger);
  expect(gqlRequest).toHaveBeenCalledTimes(2);
  expect(vi.mocked(gqlRequest).mock.calls[0][1]).toEqual({ id: "career", season: 1 });
  for (const [operation] of vi.mocked(gqlRequest).mock.calls)
    expect(operation.definitions[0]).toMatchObject({
      kind: "OperationDefinition",
      operation: "query",
    });
});

it.each([
  {
    tour: "PRO",
    retired: false,
    worldRanking: 1,
    tourStanding: null,
    tourSeasonPoints: 0,
    tourStandingTied: false,
    label: "Pro Tour season standing",
    value: "—",
    hint: "No season points yet",
  },
  {
    tour: "DEVELOPMENT",
    retired: false,
    worldRanking: null,
    tourStanding: null,
    tourSeasonPoints: 0,
    tourStandingTied: false,
    label: "Development Tour season standing",
    value: "—",
    hint: "No season points yet",
  },
  {
    tour: "PRO",
    retired: false,
    worldRanking: 1,
    tourStanding: 5,
    tourSeasonPoints: 120,
    tourStandingTied: false,
    label: "Pro Tour season standing",
    value: "#5",
    hint: "120 season points",
  },
  {
    tour: "DEVELOPMENT",
    retired: false,
    worldRanking: null,
    tourStanding: 3,
    tourSeasonPoints: 80,
    tourStandingTied: true,
    label: "Development Tour season standing",
    value: "T3",
    hint: "80 season points · Tied on points",
  },
  {
    tour: null,
    retired: true,
    worldRanking: null,
    tourStanding: null,
    tourSeasonPoints: null,
    tourStandingTied: false,
    label: "Tour season standing",
    value: "—",
    hint: "No current tour standing",
  },
])("distinguishes world ranking from season standing: $label / $hint", async (state) => {
  vi.mocked(gqlRequest).mockResolvedValue({ golferProfile: { ...profile, ...state } } as never);
  render();
  await open();
  await act(async () => {
    await vi.waitFor(() => expect(host.querySelector("dialog")?.textContent).toContain(state.hint));
  });
  const fact = [...host.querySelectorAll("dialog dt")].find(
    (node) => node.textContent === state.label,
  )!.parentElement!;
  expect(fact.querySelector("dd")?.textContent).toBe(state.value);
  const world = [...host.querySelectorAll("dialog dt")].find(
    (node) => node.textContent === "World ranking",
  )!.parentElement!;
  expect(world.querySelector("dd")?.textContent).toBe(
    state.worldRanking ? `#${state.worldRanking}` : "Unranked",
  );
  expect(world.textContent).toContain("Rolling 2-year ranking points");
});
