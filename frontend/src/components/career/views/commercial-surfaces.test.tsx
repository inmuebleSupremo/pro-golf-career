// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { FinancesView } from "./finances-view";
import { InboxView } from "./inbox-view";
import { EquipmentSection } from "@/components/manage/equipment-section";
import { commercialSectorLabel, commercialOutcomeLabel } from "@/lib/commercial/presentation";

const state = vi.hoisted(() => ({
  accept: vi.fn(),
  financeError: false,
  finance: {
    balance: 50000.01,
    sporting: 10000.02,
    commercial: 40000.03,
    commercialNet: 37000.02,
    recoveries: 3000.01,
    income: 50000.05,
    expenditure: 50000.04,
    ledger: [
      {
        sequence: 1,
        date: "2026-01-01",
        type: "COMMERCIAL_RECOVERY",
        amount: -3000.01,
        balance: 50000.01,
        description: "Unearned signing recovery: test sponsor",
      },
    ],
  },
}));
vi.mock("@/lib/api/commercial", () => ({
  useCommercial: () => ({
    data: state.financeError ? undefined : { commercialOverview: { finance: state.finance } },
    isError: state.financeError,
  }),
}));
vi.mock("@/lib/api/queries", () => ({
  usePlayerProfile: () => ({
    data: { playerProfile: { availableFunds: 50000.01, careerEarnings: 10000.02 } },
  }),
  useCareerOverview: () => ({ data: { playerSeasonStats: [] } }),
  useCareerInbox: () => ({ data: { careerInbox: { items: [{ kind: "SPONSORSHIP", count: 2 }] } } }),
}));
vi.mock("@/lib/api/manage", () => ({
  useEquipment: () => ({
    data: {
      playerLoadout: [],
      playerEquipment: [],
      pendingEquipment: [],
      activeEquipmentDeal: null,
      pendingEquipmentDeals: [
        {
          offerId: "gear/stable-offer",
          sponsorId: "GE01",
          brand: "Mechanical profile A",
          durationSeasons: 2,
          perSeasonRetainer: 90000.015,
          signingBonus: 10000.01,
          gearFit: 0.8,
          gearTier: 0.8,
        },
      ],
    },
    isPending: false,
    isError: false,
  }),
  useAcceptEquipmentDeal: () => ({ mutate: state.accept, isPending: false, isError: false }),
  useBuyEquipment: () => ({ mutate: vi.fn(), isPending: false }),
  useSelectLoadoutItem: () => ({ mutate: vi.fn(), isPending: false }),
}));
vi.mock("@/components/career/spoke", () => ({
  useSpokeGate: () => null,
  SpokeShell: ({ children, title }: { children: React.ReactNode; title: string }) => (
    <main>
      <h1>{title}</h1>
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
let host: HTMLDivElement, root: ReturnType<typeof createRoot>;
beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
  state.financeError = false;
  vi.clearAllMocks();
});
afterEach(() => {
  act(() => root.unmount());
  host.remove();
});
it("keeps receipts, annual terms and recoveries distinct and exposes cents for reconciliation", () => {
  act(() => root.render(<FinancesView id="career" />));
  expect(host.textContent).toContain("Sponsorship income received (gross, career)$40,000.03");
  expect(host.textContent).toContain("Sponsorship income less recoveries (career)$37,000.02");
  expect(host.textContent).toContain(
    "Total income received (career, excludes opening funds)$50,000.05",
  );
  expect(host.textContent).toContain("general and equipment deals");
  expect(host.textContent).toContain("not annual contract rates or future payments");
  expect(host.textContent).toContain("Opening funds are not income");
  expect(host.textContent).toContain("Payment / charge -$3,000.01");
  expect(host.textContent).toContain("funds after transaction $50,000.01");
  expect(host.textContent).not.toContain("COMMERCIAL_RECOVERY");
  expect(host.querySelector('a[href="/career/career/sponsorships"]')).not.toBeNull();
  expect(host.querySelector('a[href="/career/career/equipment"]')).not.toBeNull();
});
it("reports unavailable commercial receipts without fabricating a zero income figure", () => {
  state.financeError = true;
  act(() => root.render(<FinancesView id="career" />));
  expect(host.querySelector('[role="alert"]')?.textContent).toContain("could not be loaded");
  expect(host.textContent).not.toContain("Sponsorship income received");
});
it("keeps Inbox an aggregated link to the authoritative sponsorship decisions", () => {
  act(() => root.render(<InboxView id="career" />));
  expect(host.textContent).toContain("2 sponsorship updates to review");
  expect(host.querySelector('a[href="/career/career/sponsorships"]')).not.toBeNull();
  expect(host.querySelector("button")).toBeNull();
});
it("keeps the approved sponsor separate from the mechanical profile and retains the equipment command", () => {
  act(() => root.render(<EquipmentSection id="career" onUnauthorized={vi.fn()} />));
  expect(host.querySelector("img")?.alt).toBe("Rookspan Golf");
  expect(host.textContent).toContain("Equipment profile: Mechanical profile A");
  expect(host.textContent).toContain("Gear manufacturer identities remain unchanged");
  expect(host.textContent).toContain("$90,000.02");
  expect(host.textContent).toContain("Signing payment$10,000.01");
  const sign = [...host.querySelectorAll("button")].find((b) => b.textContent === "Sign")!;
  act(() => sign.click());
  expect(state.accept).toHaveBeenCalledExactlyOnceWith({
    targetId: "gear/stable-offer",
    revision: 1,
    action: "ACCEPT_EQUIPMENT",
  });
});
it("uses readable sector and lifecycle labels while retaining a safe text fallback", () => {
  expect(commercialSectorLabel("04-financial-services")).toBe("Banking and financial services");
  expect(commercialOutcomeLabel("PERFORMANCE")).toBe("Ended after performance reviews");
  expect(commercialOutcomeLabel("UNKNOWN_STATUS")).toBe("Unknown status");
});
