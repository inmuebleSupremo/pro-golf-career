// @vitest-environment happy-dom
import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, expect, it } from "vitest";

import { TournamentEmblem } from "./tournament-emblem";

afterEach(() => document.body.replaceChildren());

it("keeps generic treatment for absent and failed artwork", () => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  const host = document.createElement("div");
  document.body.append(host);
  const root = createRoot(host);
  const render = (catalogueId: string | null) =>
    act(() =>
      root.render(
        <TournamentEmblem
          catalogueId={catalogueId}
          sizes="40px"
          className="size-10"
          fallback={<span>generic icon</span>}
        />,
      ),
    );

  render(null);
  expect(host.textContent).toBe("generic icon");
  render("pro-grandmaster");
  const image = host.querySelector("img");
  expect(image?.getAttribute("sizes")).toBe("40px");
  expect(image?.getAttribute("srcset")).toContain("512.webp 512w");
  act(() => image?.dispatchEvent(new Event("error")));
  expect(host.textContent).toBe("generic icon");
  render("unknown");
  expect(host.textContent).toBe("generic icon");
  act(() => root.unmount());
});
