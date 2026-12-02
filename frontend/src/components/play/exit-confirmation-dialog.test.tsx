// @vitest-environment happy-dom
import { act } from "react";
import { createRoot, type Root } from "react-dom/client";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { Flag } from "lucide-react";

import { ExitConfirmationDialog } from "./exit-confirmation-dialog";

let host: HTMLDivElement;
let root: Root;
const cancel = vi.fn();
const confirm = vi.fn();

function render(open = true, busy = false) {
  act(() => root.render(<ExitConfirmationDialog open={open} title="Leave tournament?"
    subtitle="Autumn Open" icon={Flag} resumeFrom="the Career Hub"
    keepLabel="Keep playing" leaveLabel="Leave tournament" busy={busy}
    onCancel={cancel} onConfirm={confirm}><p>Round 2 · Hole 7 · Score −3</p></ExitConfirmationDialog>));
}

beforeEach(() => {
  (globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT = true;
  cancel.mockClear(); confirm.mockClear();
  host = document.createElement("div"); document.body.append(host); root = createRoot(host);
});
afterEach(() => { act(() => root.unmount()); host.remove(); });

describe("activity exit modal", () => {
  it("opens as a modal, names its context, focuses Keep playing and handles Escape", () => {
    render();
    const dialog = host.querySelector("dialog")!;
    expect(dialog.open).toBe(true);
    expect(dialog.getAttribute("aria-labelledby")).toBe("activity-exit-title");
    expect(dialog.getAttribute("aria-describedby")).toBe("activity-exit-resume activity-exit-save-note");
    expect(dialog.textContent).toContain("Round 2 · Hole 7 · Score −3");
    expect(dialog.textContent).toContain("Resume during this career session");
    expect(dialog.textContent).toContain("Continue from the Career Hub.");
    expect(dialog.textContent).toContain("Leaving does not create a new save.");
    expect(dialog.querySelector('[aria-label="Close dialog"]')).not.toBeNull();
    expect(dialog.className).toContain("w-[calc(100vw-2rem)]");
    expect(dialog.className).toContain("max-h-dvh");
    expect(dialog.querySelector("div.flex-col-reverse")?.className).toContain("sm:flex-row");
    expect(document.activeElement?.textContent).toBe("Keep playing");
    act(() => dialog.dispatchEvent(new Event("cancel", { bubbles: true, cancelable: true })));
    expect(cancel).toHaveBeenCalledOnce();
    expect(confirm).not.toHaveBeenCalled();
    render(false);
    expect(dialog.open).toBe(false);
  });

  it("blocks both actions and Escape while a gameplay operation is busy", () => {
    render(true, true);
    const dialog = host.querySelector("dialog")!;
    expect([...dialog.querySelectorAll("button")].every((button) => button.disabled)).toBe(true);
    act(() => dialog.dispatchEvent(new Event("cancel", { bubbles: true, cancelable: true })));
    expect(cancel).not.toHaveBeenCalled();
    expect(confirm).not.toHaveBeenCalled();
  });

  it("closes through the labelled close control without confirming", () => {
    render();
    act(() => host.querySelector<HTMLButtonElement>('[aria-label="Close dialog"]')!.click());
    expect(cancel).toHaveBeenCalledOnce();
    expect(confirm).not.toHaveBeenCalled();
  });
});
