// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, expect, it, vi } from "vitest";

import { HomeMenu } from "./home-menu";
import {
  customSaveName,
  featuredAndOtherSaves,
  golferName,
  pageCapacity,
  thumbnailFor,
  tourName,
  type Save,
} from "./my-careers-model";

const state = vi.hoisted(() => ({
  saves: [] as Save[],
  width: 1200,
  height: 172,
  cardHeight: 160,
  load: vi.fn(async () => "session-one"),
  remove: vi.fn(async () => true),
  push: vi.fn(),
  refresh: vi.fn(),
}));

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: state.push, refresh: state.refresh }),
}));
vi.mock("next/image", () => ({
  default: (props: { src: string; alt: string }) => (
    <span data-image={props.src} aria-label={props.alt || undefined} />
  ),
}));
vi.mock("@/lib/api/queries", () => ({
  useSaves: () => ({
    data: { listSaves: state.saves },
    isPending: false,
    isError: false,
    error: null,
  }),
}));
vi.mock("@/lib/api/mutations", () => ({
  useLoadCareer: () => ({ mutateAsync: state.load, isPending: false }),
  useDeleteSave: () => ({ mutateAsync: state.remove, isPending: false, isError: false }),
}));

const savedAt = "2026-11-09T10:00:00Z";
function save(saveId: string, extra: Partial<Save> = {}): Save {
  return {
    saveId,
    savedAt,
    season: 2,
    week: 1,
    playerGolferId: "golfer-one",
    playerName: "Jamie Walker",
    currentTour: "PRO",
    careerLineageId: "lineage-one",
    ...extra,
  };
}

let host: HTMLDivElement;
let root: Root;
let priorRect: typeof HTMLElement.prototype.getBoundingClientRect;

function render() {
  act(() => root.render(<HomeMenu />));
}
function click(container: Element, label: string) {
  const button = [...container.querySelectorAll("button")].find(
    (item) => item.textContent?.trim() === label || item.getAttribute("aria-label") === label,
  );
  if (!button) throw new Error(`Missing button: ${label}`);
  act(() => button.click());
}

beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  state.saves = [];
  state.width = 1200;
  state.height = 172;
  state.cardHeight = 160;
  state.load.mockClear();
  state.remove.mockClear();
  state.push.mockClear();
  state.refresh.mockClear();
  Object.defineProperty(HTMLElement.prototype, "clientWidth", {
    configurable: true,
    get() {
      return (this as HTMLElement).classList.contains("career-list-space") ? state.width : 0;
    },
  });
  Object.defineProperty(HTMLElement.prototype, "clientHeight", {
    configurable: true,
    get() {
      return (this as HTMLElement).classList.contains("career-list-space") ? state.height : 0;
    },
  });
  priorRect = HTMLElement.prototype.getBoundingClientRect;
  HTMLElement.prototype.getBoundingClientRect = function () {
    return {
      ...priorRect.call(this),
      height: this.tagName === "ARTICLE" ? state.cardHeight : 0,
    } as DOMRect;
  };
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
});

afterEach(() => {
  act(() => root.unmount());
  host.remove();
  HTMLElement.prototype.getBoundingClientRect = priorRect;
});

it("features recovery independently of recency, retaining all named save slots", () => {
  const selection = featuredAndOtherSaves([
    save("career-new", { savedAt: "2026-12-01T10:00:00Z" }),
    save("autosave"),
    save("career-old"),
  ]);
  expect(selection.featured?.saveId).toBe("autosave");
  expect(selection.others.map((entry) => entry.saveId)).toEqual(["career-new", "career-old"]);
});

it("keeps a single named save in the collection and available through Continue", () => {
  state.saves = [save("only-named")];
  render();
  expect(host.querySelectorAll("article")).toHaveLength(1);
  expect(host.textContent).toContain("Latest save");
  expect(host.textContent).toContain("1 save");
});
it("keeps incompatible saves visible while preventing resume or automatic deletion",()=>{
  state.saves=[save("autosave",{compatible:false,formatVersion:8})];render();
  const buttons=[...host.querySelectorAll<HTMLButtonElement>("button")].filter(b=>b.textContent?.includes("Incompatible save"));
  expect(buttons.length).toBeGreaterThan(0);expect(buttons.every(b=>b.disabled)).toBe(true);
  expect(state.load).not.toHaveBeenCalled();expect(state.remove).not.toHaveBeenCalled();
});

it("uses truthful legacy metadata fallbacks and stable lineage thumbnails", () => {
  const legacy = save("old-slot", { playerName: null, currentTour: null, careerLineageId: null });
  expect(golferName(legacy)).toBe("Season 2 · Week 1");
  expect(tourName(legacy)).toBeNull();
  expect(thumbnailFor(legacy)).toBe(thumbnailFor({ ...legacy }));
  expect(thumbnailFor(save("named-point"))).toBe(thumbnailFor(save("autosave")));
  expect(customSaveName(save("My Sunday save"))).toBe("My Sunday save");
  expect(customSaveName(save("career-123e4567-e89b-12d3-a456-426614174000"))).toBeNull();
});

it("uses progress once as the title when historical identity is unavailable", () => {
  state.saves = [
    save("autosave", { playerName: null, currentTour: null }),
    save("historic", { playerName: null, currentTour: null }),
  ];
  render();
  for (const card of [
    host.querySelector('[aria-label="Continue playing"]'),
    host.querySelector("article"),
  ]) {
    expect(card?.textContent).toContain("Season 2 · Week 1");
    expect(card?.textContent?.match(/Season 2/g)).toHaveLength(1);
    expect(card?.textContent?.match(/Week 1/g)).toHaveLength(1);
    expect(card?.textContent).not.toContain("Tour unavailable");
  }
});

it("shows the supplied images, actual metadata, and the empty and single-save states", () => {
  render();
  expect(host.textContent).toContain("Start your first career");
  expect(host.querySelector('a[href="/new"]')).not.toBeNull();
  state.saves = [save("autosave")];
  render();
  expect(host.querySelectorAll("article")).toHaveLength(0);
  expect(host.textContent).toContain("Jamie Walker");
  expect(host.textContent).toContain("Recovery autosave");
  expect(host.textContent).toContain("Pro Tour");
  expect(
    host.querySelector('[data-image="/scenes/my-careers/continue-golf-locker.webp"]'),
  ).not.toBeNull();
  expect(host.querySelector('[data-image="/scenes/parkland-2.jpg"]')).not.toBeNull();
});

it("keeps Continue, Resume, New career and confirmed Delete tied to correct saves", async () => {
  state.saves = [save("career-one"), save("autosave"), save("career-two")];
  render();
  expect(host.querySelector('a[href="/new"]')?.textContent).toContain("New career");
  await act(async () => {
    click(host, "Continue");
    await Promise.resolve();
  });
  expect(state.load).toHaveBeenCalledWith("autosave");
  const card = host.querySelector("article")!;
  await act(async () => {
    click(card, "Resume");
    await Promise.resolve();
  });
  expect(state.load).toHaveBeenCalledWith("career-one");
  expect(state.push).toHaveBeenCalledWith("/career/session-one");
  const menu = card.querySelector('[aria-haspopup="menu"]') as HTMLButtonElement;
  act(() => menu.click());
  click(card, "Delete save");
  expect(state.remove).not.toHaveBeenCalled();
  expect(host.querySelector('[role="alertdialog"]')?.textContent).toContain("cannot be undone");
  click(card, "Cancel");
  expect(host.querySelector('[role="alertdialog"]')).toBeNull();
  act(() => menu.click());
  click(card, "Delete save");
  await act(async () => {
    click(card, "Delete");
    await Promise.resolve();
  });
  expect(state.remove).toHaveBeenCalledExactlyOnceWith("career-one");
});

it("paginates large collections from measured width and height and reclamps on resize", () => {
  state.saves = [
    save("autosave"),
    ...Array.from({ length: 11 }, (_, i) => save(`point-${i}`, { playerName: `Golfer ${i}` })),
  ];
  render();
  expect(host.querySelectorAll("article")).toHaveLength(2);
  expect(host.textContent).toContain("Page 1 of 6");
  click(host, "Next page");
  expect(host.textContent).toContain("Page 2 of 6");
  state.width = 390;
  state.height = 320;
  state.cardHeight = 144;
  act(() => window.dispatchEvent(new Event("resize")));
  expect(host.textContent).toContain("Page 2 of 6");
  expect(host.querySelectorAll("article")).toHaveLength(2);
  state.height = 150;
  act(() => window.dispatchEvent(new Event("resize")));
  expect(host.textContent).toContain("Page 2 of 11");
  expect(host.querySelectorAll("article")).toHaveLength(1);
  expect(pageCapacity(1200, 172, 160, 12)).toBe(2);
  expect(pageCapacity(390, 320, 144, 8)).toBe(2);
  expect(pageCapacity(796, 160, 160, 12)).toBe(2);
});

it("keeps long identity and save names available to inspect", () => {
  const longName = "Alexandria-Celeste International Golfer Name";
  const longSlot = "A very long custom save name that should remain inspectable";
  state.saves = [save("autosave"), save(longSlot, { playerName: longName })];
  render();
  const card = host.querySelector("article")!;
  expect(card.querySelector("h3")?.getAttribute("title")).toBe(longName);
  expect(card.querySelector("p[title]")?.getAttribute("title")).toContain(longSlot);
  act(() => (card.querySelector('[aria-haspopup="menu"]') as HTMLButtonElement).click());
  expect(card.querySelector('[role="menu"]')?.textContent).toContain(longSlot);
  expect(card.querySelector('[role="menu"]')?.textContent).toContain(longName);
});
