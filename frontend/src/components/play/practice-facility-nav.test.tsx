import { renderToStaticMarkup } from "react-dom/server";
import { describe, expect, it } from "vitest";

import { PracticeFacilityHeader } from "./practice-facility-nav";

describe("Practice Facility exit placement", () => {
  it.each([
    ["range", "Leave driving range"], ["putting", "Leave putting green"],
  ] as const)("keeps %s exit immediate and first in the existing height header", (active, name) => {
    const html = renderToStaticMarkup(<PracticeFacilityHeader id="world" active={active}
      title="Practice" subtitle="Unlimited balls" />);
    expect(html).toContain(`aria-label="${name}"`);
    expect(html).toContain('href="/career/world"');
    expect(html).not.toContain("<dialog");
    expect(html.indexOf(`aria-label="${name}"`)).toBeLessThan(html.indexOf("Practice Facility ·"));
    expect(html).toContain("sm:hidden\">Leave</span>");
    expect(html).toContain("hidden sm:inline\">Leave practice</span>");
    expect(html).toContain("gap-y-1 border-b px-3 py-1.5 sm:px-4");
    expect(html).toContain("Practice Facility modes");
  });

  it("keeps training on a button for contextual confirmation and a mobile activity name", () => {
    const html = renderToStaticMarkup(<PracticeFacilityHeader id="world" active="training"
      title="Career Training" subtitle="Weekly preparation" onLeave={() => {}} />);
    expect(html).toContain('aria-label="Leave career training"');
    expect(html).toContain("hidden sm:inline\">Leave training</span>");
    expect(html).toContain("Practice Facility modes");
  });
});
