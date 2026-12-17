import { COMMERCIAL_BRANDS } from "./brands.generated";
export type BrandFormat = "primary" | "horizontal" | "symbol";
export type CommercialBrand = (typeof COMMERCIAL_BRANDS)[number];
const byId = new Map<string, CommercialBrand>(COMMERCIAL_BRANDS.map((brand) => [brand.id, brand]));
export function commercialBrand(id: string | null | undefined) {
  return id ? byId.get(id) ?? null : null;
}
