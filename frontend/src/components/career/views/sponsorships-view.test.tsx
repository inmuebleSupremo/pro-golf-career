// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { SponsorshipsView, CommercialCheckpointNotice, commercialDate } from "./sponsorships-view";
import { formatCommercialMoney } from "@/lib/commercial/money";
const state = vi.hoisted(() => ({ data: null as unknown, mutate: vi.fn(), retry: vi.fn() }));
it("discloses cents in commercial settlement quotes", () => {
  expect(formatCommercialMoney(12000.01)).toBe("$12,000.01");
});
vi.mock("@/lib/api/commercial", () => ({
  useCommercialCheckpoint: () => ({
    data: {
      commercialCheckpoint: {
        checkpointPending: (state.data as { commercialOverview: { checkpointPending: boolean } })
          .commercialOverview.checkpointPending,
      },
    },
  }),
  useCommercial: () => ({ data: state.data, isError: false, isPending: false }),
  useCommercialDecision: () => ({ mutate: state.mutate, isPending: false, isError: false }),
  useRetryCommercial: () => ({ mutate: state.retry, isPending: false }),
}));
vi.mock("@/components/career/spoke", () => ({
  useSpokeGate: () => null,
  SpokeShell: ({
    children,
    title,
    description,
  }: {
    children: React.ReactNode;
    title: string;
    description: string;
  }) => (
    <main>
      <h1>{title}</h1>
      <p>{description}</p>
      {children}
    </main>
  ),
  SpokeEmpty: ({ children }: { children: React.ReactNode }) => <p>{children}</p>,
}));
vi.mock("next/link", () => ({
  default: ({ children, href, ...p }: { children: React.ReactNode; href: string }) => (
    <a href={href} {...p}>
      {children}
    </a>
  ),
}));
let root: ReturnType<typeof createRoot>, host: HTMLDivElement;
const terms = {
  id: "offer/a",
  brandId: "TH02",
  name: "Ribera de Albor Hotels & Resorts",
  sector: "travel",
  start: 0,
  end: 60,
  weeks: 30,
  annual: 120000,
  signing: 30000,
  recoverable: true,
  goals: [
    { kind: "CUT_RATIO", role: "EXPECTATION", target: 0.5, bonus: 0 },
    { kind: "WINS", role: "INCENTIVE", target: 1, bonus: 10000 },
  ],
};
function data() {
  return {
    commercialOverview: {
      turn: 0,
      weeks: 30,
      standing: 0.4,
      checkpointPending: false,
      decisionsAvailable: true,
      equipmentBrandId: null,
      agreements: [],
      notices: [],
      offers: [
        { terms, revision: 2, status: "OPEN", deadline: 3, negotiated: false, predecessor: null },
      ],
      finance: {},
    },
  };
}
function render() {
  act(() =>
    root.render(
      <>
        <CommercialCheckpointNotice id="career" />
        <SponsorshipsView id="career" />
      </>,
    ),
  );
}
function click(label: string) {
  const button = [...host.querySelectorAll("button")].find((b) => b.textContent === label);
  expect(button).toBeDefined();
  act(() => button!.click());
}
beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
  state.data = data();
  vi.clearAllMocks();
});
afterEach(() => {
  act(() => root.unmount());
  document.body.replaceChildren();
});
it("discloses interval, objective roles and exact financial rules without an attendance obligation", () => {
  render();
  expect(commercialDate(30, 30)).toBe("Season 2, Week 1");
  expect(host.textContent).toContain("Season 2, Week 30");
  expect(host.textContent).toContain("Performance incentive");
  expect(host.textContent).toContain("Commercial expectation");
  expect(host.textContent).toContain("Attendance does not affect accrual");
  expect(host.querySelector("img")?.alt).toBe(terms.name);
  expect(host.querySelector('a[href="/career/career/finances"]')).not.toBeNull();
});
it("uses stable IDs and exact displayed revision for acceptance, decline and one counter choice", () => {
  render();
  click(`Accept ${terms.name}`);
  expect(state.mutate).toHaveBeenLastCalledWith({
    targetId: "offer/a",
    revision: 2,
    action: "ACCEPT",
  });
  click("Decline");
  expect(state.mutate).toHaveBeenLastCalledWith({
    targetId: "offer/a",
    revision: 2,
    action: "DECLINE",
  });
  click("Improved finances");
  expect(state.mutate).toHaveBeenLastCalledWith({
    targetId: "offer/a",
    revision: 2,
    action: "COUNTER_MONEY",
  });
});
it("removes negotiation controls after the final response and permits passive play", () => {
  const d = data();
  d.commercialOverview.offers[0].negotiated = true;
  state.data = d;
  render();
  expect(host.textContent).toContain("Final sponsor response");
  expect(host.textContent).not.toContain("Improved finances");
  expect(host.textContent).toContain("Opportunities are optional");
});
it("blocks decisions while a checkpoint is pending and exposes an explicit save-only retry", () => {
  const d = data();
  d.commercialOverview.checkpointPending = true;
  d.commercialOverview.decisionsAvailable = false;
  state.data = d;
  render();
  expect(
    [...host.querySelectorAll("button")].find((b) => b.textContent?.startsWith("Accept"))?.disabled,
  ).toBe(true);
  click("Retry checkpoint");
  expect(state.retry).toHaveBeenCalledOnce();
});
it("quotes earned amounts and recovery before a separate release confirmation", () => {
  const d = data();
  state.data = {
    commercialOverview: {
      ...d.commercialOverview,
      offers: [],
      agreements: [
        {
          terms,
          revision: 4,
          status: "ACTIVE",
          satisfaction: "Concerned",
          events: 3,
          cuts: 1,
          wins: 0,
          releaseEarned: 12000,
          releaseBonus: 0,
          releaseRecovery: 27000,
          renewals: 0,
          reason: "",
        },
      ],
    },
  };
  render();
  expect(host.textContent).toContain("unearned signing recovery");
  expect(state.mutate).not.toHaveBeenCalled();
  click("Review release");
  expect(state.mutate).not.toHaveBeenCalled();
  click("Confirm release and settlement");
  expect(state.mutate).toHaveBeenCalledWith({
    targetId: "offer/a",
    revision: 4,
    action: "RELEASE",
  });
});
it("keeps layouts wrapping and terms progressively disclosed on narrow screens", () => {
  render();
  expect(host.querySelectorAll("details").length).toBeGreaterThan(1);
  expect(host.innerHTML).toContain("flex-wrap");
  expect(host.innerHTML).toContain("min-w-0");
  expect(host.querySelector("img")?.className).toContain("object-contain");
});
