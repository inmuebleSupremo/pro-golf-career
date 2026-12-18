// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import {
  SponsorshipsView,
  CommercialCheckpointNotice,
  CommercialSummary,
  commercialDate,
} from "./sponsorships-view";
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
  sector: "06-travel-hospitality",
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
  expect(host.textContent).toContain("Optional performance bonus");
  expect(host.textContent).toContain("Sponsor expectation");
  expect(host.textContent).toContain("Attendance does not affect accrual");
  expect(host.querySelector("img")?.alt).toBe("");
  expect(host.querySelector("img")?.getAttribute("aria-hidden")).toBe("true");
  expect(host.querySelector('a[href="/career/career/finances"]')).not.toBeNull();
});
it("uses stable IDs and exact displayed revision for acceptance, decline and one counter choice", () => {
  render();
  click("Accept offer");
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
  expect(host.textContent).toContain("reloading may discard changes that were not saved");
  click("Retry saving");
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
  expect(host.textContent).toContain("signing-payment recovery");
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
  const accept = host.querySelector<HTMLButtonElement>(
    `button[aria-label="Accept offer from ${terms.name}"]`,
  )!;
  expect(accept.textContent).toBe("Accept offer");
  expect(accept.className).toContain("whitespace-normal");
  expect(accept.className).toContain("max-w-full");
});

/** Exclude collapsed details: textContent alone would falsely count hidden contractual terms. */
function visibleCopy(element: Element) {
  const copy = element.cloneNode(true) as Element;
  copy.querySelectorAll("details:not([open])").forEach((detail) => {
    const summary = detail.querySelector("summary");
    detail.replaceChildren(...(summary ? [summary.cloneNode(true)] : []));
  });
  return copy.textContent;
}
function agreement(overrides: Record<string, unknown> = {}) {
  return {
    terms,
    revision: 4,
    status: "ACTIVE",
    satisfaction: "Concerned",
    warningTurn: 2,
    events: 3,
    cuts: 1,
    wins: 0,
    releaseEarned: 12000.01,
    releaseBonus: 0,
    releaseRecovery: 27000.02,
    renewals: 0,
    reason: "",
    ...overrides,
  };
}
it("keeps essential decision terms visible before acceptance and in the final negotiation response", () => {
  const d = data();
  d.commercialOverview.turn = 1;
  d.commercialOverview.offers[0].negotiated = true;
  d.commercialOverview.offers[0].terms = { ...terms, annual: 140000.01, signing: 31000.02 };
  state.data = d;
  render();
  const offer = host.querySelector('article[aria-label$=" offer"]')!;
  const text = visibleCopy(offer)!;
  for (const value of [
    "$140,000.01",
    "$31,000.02",
    "2 seasonal equivalents",
    "Season 1, Week 2",
    "Season 3, Week 1",
    "Respond before Season 1, Week 4",
    "50%",
    "Win 1 event",
    "Voluntary early release",
    "Final sponsor response",
    "Travel and hospitality",
  ]) {
    expect(text).toContain(value);
  }
  expect(text).not.toContain("06-travel-hospitality");
  expect(text).not.toContain("Improved finances");
  expect(host.querySelector('a[href="#commercial-opportunities"]')).not.toBeNull();
  click("Accept offer");
  expect(state.mutate).toHaveBeenLastCalledWith({
    targetId: terms.id,
    revision: 2,
    action: "ACCEPT",
  });
});
it("separates signed future commitments from active income and does not invent an assessment", () => {
  const d = data();
  state.data = {
    commercialOverview: {
      ...d.commercialOverview,
      offers: [],
      agreements: [
        agreement(),
        agreement({
          terms: { ...terms, id: "future", start: 60, end: 90, annual: 900000 },
          status: "PENDING",
        }),
      ],
    },
  };
  render();
  const rate = [...host.querySelectorAll("p")].find(
    (p) => p.textContent === "Annual general retainer (active)",
  )!.parentElement!;
  expect(rate.textContent).toContain("$120,000.00");
  expect(rate.textContent).not.toContain("$1,020,000.00");
  const future = host.querySelector('[id="commercial-agreement-future"]')!;
  expect(visibleCopy(future)).toContain("Signed future agreement — not yet active");
  expect(visibleCopy(future)).toContain("Season 3, Week 1");
  expect(visibleCopy(future)).toContain("No payments or objective assessment before commencement");
  expect(future.textContent).not.toContain("Sponsor satisfaction");
  expect(future.textContent).not.toContain("Commencement shifts");
});
it("shows targets beside current progress and retains the actual warning window after acknowledgement", () => {
  const d = data();
  const warning =
    "Concern: Ribera — cut expectation below target. Improve results before end of Season 1, Week 18. Missing opportunities defer consequences.";
  state.data = {
    commercialOverview: {
      ...d.commercialOverview,
      offers: [],
      agreements: [agreement()],
      notices: [{ id: `concern/${terms.id}/3`, text: warning, turn: 3, read: true }],
    },
  };
  render();
  const text = visibleCopy(host)!;
  expect(text).toContain("Sponsor satisfaction: Concerned");
  expect(text).toContain("50%");
  expect(text).toContain("1 cut made from 3 completed results (33%)");
  expect(text).toContain("0 of 1 win");
  expect(text).toContain(warning);
  expect(text).toContain("current progress does not change it immediately");
  expect(text).not.toContain("Developments requiring attention");
});
it("links unread warnings to their relationship without duplicating IDs for the accepted offer", () => {
  const d = data();
  state.data = {
    commercialOverview: {
      ...d.commercialOverview,
      offers: [{ ...d.commercialOverview.offers[0], status: "ACCEPTED" }],
      agreements: [agreement()],
      notices: [
        {
          id: `warning/${terms.id}/4`,
          text: "Warning: cut results below target",
          turn: 4,
          read: false,
        },
      ],
    },
  };
  render();
  expect(host.querySelector(`a[href="#commercial-agreement-${terms.id}"]`)).not.toBeNull();
  const ids = [...host.querySelectorAll("[id]")].map((e) => e.id);
  expect(new Set(ids).size).toBe(ids.length);
});
it("keeps insufficient results unassessed and uses player-facing history labels", () => {
  const d = data();
  state.data = {
    commercialOverview: {
      ...d.commercialOverview,
      offers: [{ ...d.commercialOverview.offers[0], status: "WITHDRAWN" }],
      agreements: [
        agreement({ events: 1 }),
        agreement({ terms: { ...terms, id: "closed" }, status: "CLOSED", reason: "PERFORMANCE" }),
      ],
    },
  };
  render();
  expect(visibleCopy(host)).toContain("Expectations remain unassessed until at least two results");
  expect(host.textContent).toContain("Ended after performance reviews");
  expect(host.textContent).toContain("Withdrawn by sponsor");
  expect(host.textContent).not.toContain("PERFORMANCE");
});
it("labels Hub and player-profile counts as general partnerships rather than including equipment", () => {
  const d = data();
  state.data = {
    commercialOverview: {
      ...d.commercialOverview,
      equipmentBrandId: "GE01",
      agreements: [agreement(), agreement({ status: "PENDING" })],
    },
  };
  act(() => root.render(<CommercialSummary id="career" />));
  expect(host.textContent).toContain("1 active general partnership");
});
