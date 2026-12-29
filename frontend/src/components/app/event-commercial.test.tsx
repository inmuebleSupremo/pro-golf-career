// @vitest-environment happy-dom
import { renderToStaticMarkup } from "react-dom/server";
import { expect, it } from "vitest";
import {
  EventCommercialCredits,
  eventDisplayName,
  eventPresentingCredit,
  type EventCommercialIdentity,
} from "./event-commercial";
import { commercialBrand } from "@/lib/commercial/brands";
import { sceneBackdrop } from "@/lib/play/scene";

const identity: EventCommercialIdentity = {
  displayTitle: "Sandhills Classic",
  titleBrandId: null,
  presentingBrandId: "GE03",
  officialPartnerIds: ["FB02", "TH04"],
};
function render(value: EventCommercialIdentity | null, partners = true) {
  const node = document.createElement("div");
  node.innerHTML = renderToStaticMarkup(
    <EventCommercialCredits identity={value} partners={partners} />,
  );
  return node;
}
it("uses canonical presenting text and preserves ordered generic official partners", () => {
  const node = render(identity);
  expect(node.textContent).toContain("Presented by Ashcombe Golf");
  expect(
    [...node.querySelectorAll('ol[aria-label="Official partners"] li')].map((e) => e.textContent),
  ).toEqual(identity.officialPartnerIds.map((id) => commercialBrand(id)!.name));
  expect(node.textContent).not.toContain("timekeeper");
  expect(node.querySelector("details")?.open).toBe(false);
  expect(node.querySelector("summary")?.textContent).toBe("Commercial partners");
  expect(node.querySelector("img")).toBeNull(); // restrained text-first credits, no additional logo delivery
});
it("does not invent a presenting sponsor for title-led or official-only assignments", () => {
  expect(
    render({ ...identity, titleBrandId: "GE01", presentingBrandId: null }).textContent,
  ).not.toContain("Presented by");
  const official = render({ ...identity, titleBrandId: null, presentingBrandId: null });
  expect(official.textContent).not.toContain("Title sponsor");
  expect(official.textContent).not.toContain("Presented by");
  expect(official.querySelectorAll("li")).toHaveLength(2);
});
it("renders the captured historical headline rather than deriving one from current brand names", () => {
  const old = { ...identity, displayTitle: "Captured event-time headline" };
  expect(eventDisplayName("Permanent Sporting Open", old)).toBe("Captured event-time headline");
  expect(eventDisplayName("Permanent Sporting Open", null)).toBe("Permanent Sporting Open");
  expect(render(null).textContent).toBe("");
  expect(eventPresentingCredit(null)).toBeNull();
});
it("keeps protected sporting titles and their imagery inputs independent from commercial decoration", () => {
  const sporting = "The Grandmaster Invitational";
  const before = sceneBackdrop("PARKLAND", sporting, { season: 1 });
  expect(
    eventDisplayName(sporting, { ...identity, displayTitle: sporting, presentingBrandId: null }),
  ).toBe(sporting);
  expect(sceneBackdrop("PARKLAND", sporting, { season: 1 })).toEqual(before);
  expect(render(identity).textContent).not.toContain("Your sponsor");
});
it("keeps text and native disclosures usable without recolouring artwork or requiring logos", () => {
  const node = render({ ...identity, displayTitle: "A very long approved event headline" });
  expect(node.firstElementChild?.className).toContain("break-words");
  expect(node.querySelector("summary")).not.toBeNull();
  expect(node.querySelector("button")).toBeNull();
});
