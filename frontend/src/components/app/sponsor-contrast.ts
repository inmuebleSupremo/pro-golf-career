import { commercialBrand, type CommercialBrand } from "@/lib/commercial/brands";
import styles from "./sponsor-contrast.module.css";

const treatments = {
  AU01: "light", AU02: "light", AU03: "light", AU04: "light",
  FB01: "light", FB02: "light", FB03: "neutral", FB04: "neutral",
  FS01: "dark", FS02: "light", FS03: "light", FS04: "light",
  GE01: "light", GE02: "light", GE03: "light", GE04: "light", GE05: "light",
  IE01: "neutral", IE02: "light", IE03: "light",
  LG01: "light", LG02: "light", LG03: "light",
  SA01: "light", SA02: "light", SA03: "light", SA04: "light",
  TH01: "light", TH02: "light", TH03: "light", TH04: "light",
  TT01: "light", TT02: "light", TT03: "light",
} satisfies Record<CommercialBrand["id"], "light" | "dark" | "neutral">;

/** Opt in on photographic surfaces using the horizontal BrandLogo format. */
export function horizontalSponsorContrast(brandId: string): string | undefined {
  const brand = commercialBrand(brandId);
  const treatment = brand ? treatments[brand.id] : "neutral";
  return treatment === "neutral" ? undefined : styles[treatment];
}
