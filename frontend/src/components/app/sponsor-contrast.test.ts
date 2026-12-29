import { expect, it } from "vitest";
import { COMMERCIAL_BRANDS } from "@/lib/commercial/brands.generated";
import { horizontalSponsorContrast } from "./sponsor-contrast";
import styles from "./sponsor-contrast.module.css";

it("resolves the approved horizontal contrast for all 34 brands", () => {
  expect(COMMERCIAL_BRANDS).toHaveLength(34);
  for (const { id } of COMMERCIAL_BRANDS) {
    const neutral = ["FB03", "FB04", "IE01"].includes(id);
    const expected = neutral ? undefined : id === "FS01" ? styles.dark : styles.light;
    expect(horizontalSponsorContrast(id), id).toBe(expected);
  }
  expect(horizontalSponsorContrast("unknown")).toBeUndefined();
});
