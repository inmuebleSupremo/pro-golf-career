// @vitest-environment happy-dom
import { act, useState } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { NationalitySelect } from "./nationality-select";
import { NATIONALITIES } from "@/lib/onboarding/options";
import { nationalityFlagPath } from "@/lib/golfer-nationality";

let host: HTMLDivElement, root: Root;
const changed = vi.fn();
function Harness() {
  const [value, setValue] = useState("GBR");
  return (
    <>
      <NationalitySelect
        id="nationality"
        value={value}
        onValueChange={(next) => {
          changed(next);
          setValue(next);
        }}
      />
      <input aria-label="Next field" />
    </>
  );
}
beforeEach(() => {
  (
    globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }
  ).IS_REACT_ACT_ENVIRONMENT = true;
  changed.mockClear();
  host = document.createElement("div");
  document.body.append(host);
  root = createRoot(host);
  act(() => root.render(<Harness />));
});
afterEach(() => {
  act(() => root.unmount());
  host.remove();
});
function trigger() {
  return host.querySelector<HTMLButtonElement>("#nationality")!;
}
function open() {
  act(() => trigger().click());
}
function pointerChoose(value: string) {
  act(() =>
    host
      .querySelector(`[role="radio"][data-value="${value}"]`)!
      .dispatchEvent(new MouseEvent("click", { bubbles: true, detail: 1 })),
  );
}

it("renders all 26 existing nationality choices with local flags and distinct UK home nations", () => {
  expect(trigger().querySelector("img")?.getAttribute("src")).toBe("/flags/gb.svg");
  open();
  const options = [...host.querySelectorAll<HTMLElement>('[role="radio"]')];
  expect(options).toHaveLength(26);
  expect(options.map((o) => o.dataset.value)).toEqual(NATIONALITIES.map((n) => n.value));
  for (const option of options) {
    expect(option.querySelector("img")?.getAttribute("src")).toBe(
      nationalityFlagPath(option.dataset.value),
    );
    expect(option.getAttribute("aria-label")).toBeTruthy();
  }
  for (const [id, flag] of Object.entries({
    ENG: "gb-eng",
    SCO: "gb-sct",
    WAL: "gb-wls",
    NIR: "gb-nir",
    GBR: "gb",
  }))
    expect(host.querySelector(`[role="radio"][data-value="${id}"] img`)?.getAttribute("src")).toBe(
      `/flags/${flag}.svg`,
    );
});

it("selects a flagged choice with a pointer and returns focus to the selected-value button", () => {
  open();
  pointerChoose("NIR");
  expect(changed).toHaveBeenLastCalledWith("NIR");
  expect(trigger().textContent).toContain("Northern Ireland");
  expect(trigger().querySelector("img")?.getAttribute("src")).toBe("/flags/gb-nir.svg");
  expect(trigger().getAttribute("aria-expanded")).toBe("false");
  expect(document.activeElement).toBe(trigger());
  open();
  expect(
    host.querySelector('[role="radio"][aria-checked="true"]')?.getAttribute("data-value"),
  ).toBe("NIR");
});

it("supports arrow navigation without premature dismissal and Enter confirmation", async () => {
  act(() =>
    trigger().dispatchEvent(new KeyboardEvent("keydown", { key: "ArrowDown", bubbles: true })),
  );
  expect(document.activeElement?.getAttribute("data-value")).toBe("GBR");
  await act(async () => {
    document.activeElement!.dispatchEvent(
      new KeyboardEvent("keydown", { key: "ArrowDown", bubbles: true }),
    );
    await new Promise((resolve) => setTimeout(resolve, 20));
  });
  act(() =>
    document.dispatchEvent(new KeyboardEvent("keyup", { key: "ArrowDown", bubbles: true })),
  );
  expect(host.querySelector('[role="radiogroup"]')).not.toBeNull();
  expect(document.activeElement?.getAttribute("role")).toBe("radio");
  expect(document.activeElement?.getAttribute("data-value")).not.toBe("GBR");
  const value = document.activeElement!.getAttribute("data-value");
  act(() =>
    document.activeElement!.dispatchEvent(
      new KeyboardEvent("keydown", { key: "Enter", bubbles: true }),
    ),
  );
  expect(trigger().getAttribute("data-value")).toBe(value);
  expect(trigger().getAttribute("aria-expanded")).toBe("false");
  expect(document.activeElement).toBe(trigger());
});

it("dismisses with Escape or focus leaving the widget without losing the selection", () => {
  open();
  act(() =>
    document.activeElement!.dispatchEvent(
      new KeyboardEvent("keydown", { key: "Escape", bubbles: true }),
    ),
  );
  expect(trigger().getAttribute("aria-expanded")).toBe("false");
  expect(document.activeElement).toBe(trigger());
  expect(changed).not.toHaveBeenCalled();
  open();
  act(() => host.querySelector<HTMLInputElement>("input")!.focus());
  expect(trigger().getAttribute("aria-expanded")).toBe("false");
  expect(document.activeElement).toBe(host.querySelector("input"));
  expect(trigger().getAttribute("data-value")).toBe("GBR");
});
