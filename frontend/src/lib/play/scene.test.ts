// @vitest-environment happy-dom
import { describe, expect, it } from "vitest";

import { applyRoundReviewFallback, roundReviewBackdrop, sceneBackdrop } from "./scene";

describe("completed-round photography", () => {
  it.each([
    ["PARKLAND", "parkland-woodland"],
    ["WOODLAND", "parkland-woodland"],
    ["LINKS", "links"],
    ["HEATHLAND", "heathland"],
    ["DESERT", "desert"],
  ])("selects the approved %s family", (courseType, filename) => {
    const review = roundReviewBackdrop(courseType, "Autumn Open");
    const existing = sceneBackdrop(courseType, "Autumn Open");

    expect(review.src).toBe(`/scenes/round-review/${filename}.webp`);
    expect(review.fallbackSrc).toBe(existing.src);
    expect(review.finalFallbackSrc).toBeUndefined();
    expect(sceneBackdrop(courseType, "Autumn Open")).toEqual(existing);
  });

  it("keeps the existing major photograph followed by its scene fallback", () => {
    const rotation = { season: 3, round: 2 };
    const existing = sceneBackdrop("LINKS", "The Seaside Open", rotation);
    const review = roundReviewBackdrop("LINKS", "The Seaside Open", rotation);
    const image = document.createElement("img");

    expect(review.src).toBe("/scenes/round-review/links.webp");
    expect(review.fallbackSrc).toBe(existing.src);
    expect(review.finalFallbackSrc).toBe(existing.fallbackSrc);

    image.setAttribute("srcset", "/scenes/round-review/links.webp 1x");
    applyRoundReviewFallback(image, review);
    expect(image.src).toContain(existing.src);
    expect(image.hasAttribute("srcset")).toBe(false);
    applyRoundReviewFallback(image, review);
    expect(image.src).toContain(existing.fallbackSrc);
    applyRoundReviewFallback(image, review);
    expect(image.src).toContain(existing.fallbackSrc);
  });

  it.each(["COASTAL", "MOUNTAIN", "TROPICAL", "UNRECOGNISED", null])(
    "retains the original %s selection and fallback",
    (courseType) => {
      const rotation = { season: 4, round: 3 };
      expect(roundReviewBackdrop(courseType, "The National Open", rotation)).toEqual(
        sceneBackdrop(courseType, "The National Open", rotation),
      );
    },
  );
});
