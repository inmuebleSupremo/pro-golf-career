// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, expect, it, vi } from "vitest";
import { BrandLogo } from "./brand-logo";
import { CommercialBrandPreview } from "@/components/dev/commercial-brand-preview";
import CommercialBrandsPage from "@/app/dev/commercial-brands/page";
import { COMMERCIAL_BRANDS } from "@/lib/commercial/brands.generated";
import { commercialBrand } from "@/lib/commercial/brands";

vi.mock("next/navigation", () => ({ notFound: () => { throw new Error("404"); } }));
afterEach(() => { document.body.replaceChildren(); vi.unstubAllEnvs(); });
function mount() {
  (globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div"); document.body.append(host);
  return { host, root: createRoot(host) };
}
it("resolves all approved IDs and three real formats without guessed identities", () => {
  expect(COMMERCIAL_BRANDS).toHaveLength(34);
  expect(new Set(COMMERCIAL_BRANDS.map((b) => b.id)).size).toBe(34);
  for (const brand of COMMERCIAL_BRANDS) {
    expect(commercialBrand(brand.id)).toBe(brand);
    expect(Object.keys(brand.assets).sort()).toEqual(["horizontal", "primary", "symbol"]);
  }
  expect(commercialBrand("unknown")).toBeNull();
  expect(commercialBrand(null)).toBeNull();
});
it("reserves the original ratio, names once, falls back and recovers across formats and IDs", () => {
  const { host, root } = mount();
  act(() => root.render(<BrandLogo brandId="TH02" format="horizontal" />));
  let img = host.querySelector("img")!;
  expect(img.alt).toBe("Ribera de Albor Hotels & Resorts");
  expect(img.width).toBe(1800); expect(img.height).toBe(600);
  expect(img.className).toContain("object-contain");
  expect(img.getAttribute("loading")).toBe("lazy");
  expect(img.getAttribute("decoding")).toBe("async");
  expect(host.firstElementChild?.getAttribute("style")).toContain("1800 / 600");
  act(() => img.dispatchEvent(new Event("error")));
  expect(host.querySelector("img")).toBeNull();
  expect(host.textContent).toBe("Ribera de Albor Hotels & Resorts");
  act(() => root.render(<BrandLogo brandId="TH02" format="symbol" decorative />));
  img = host.querySelector("img")!;
  expect(img.alt).toBe(""); expect(img.getAttribute("aria-hidden")).toBe("true");
  act(() => root.render(<BrandLogo brandId="GE01" />));
  act(() => root.render(<BrandLogo brandId="TH02" format="horizontal" />));
  expect(host.querySelector("img")).not.toBeNull();
  act(() => root.render(<BrandLogo brandId="unknown" format="horizontal" fallback="Unavailable partner" />));
  expect(host.textContent).toBe("Unavailable partner");
  expect(host.firstElementChild?.getAttribute("style")).toContain("3 / 1");
  act(() => root.unmount());
});
it("offers all 34 brands but mounts one selected image; controls exercise real fallback and narrow layout", () => {
  const { host, root } = mount();
  act(() => root.render(<CommercialBrandPreview />));
  expect(host.querySelectorAll("select")[0].querySelectorAll("option")).toHaveLength(35);
  expect(host.querySelectorAll("img")).toHaveLength(1);
  const button = (text: string) => [...host.querySelectorAll("button")].find((b) => b.textContent === text)!;
  act(() => button("Simulate missing image").click());
  expect(host.querySelectorAll("img")).toHaveLength(0);
  expect(host.textContent).toContain("Rookspan Golf");
  act(() => button("Retry image").click());
  expect(host.querySelectorAll("img")).toHaveLength(1);
  const boxes = host.querySelectorAll<HTMLInputElement>('input[type="checkbox"]');
  act(() => { boxes[0].click(); boxes[1].click(); });
  expect(host.querySelector("section")?.className).toContain("command-centre");
  expect(host.querySelector("section")?.className).toContain("max-w-xs");
  act(() => root.unmount());
});
it("excludes the fixture outside development", () => {
  vi.stubEnv("NODE_ENV", "production"); expect(() => CommercialBrandsPage()).toThrow("404");
  vi.stubEnv("NODE_ENV", "test"); expect(() => CommercialBrandsPage()).toThrow("404");
  vi.stubEnv("NODE_ENV", "development"); expect(CommercialBrandsPage()).toBeTruthy();
});
