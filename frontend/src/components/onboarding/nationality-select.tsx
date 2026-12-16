"use client";

import { forwardRef, useEffect, useId, useImperativeHandle, useRef, useState } from "react";
import * as RadioGroup from "@radix-ui/react-radio-group";
import { Check, ChevronDown } from "lucide-react";
import { NationalityFlag } from "@/components/career/nationality-flag";
import { NATIONALITIES } from "@/lib/onboarding/options";

type Props = {
  id?: string;
  value?: string;
  onValueChange: (value: string) => void;
  onBlur?: () => void;
  "aria-invalid"?: boolean;
  "aria-describedby"?: string;
};

/** A compact disclosure with the same accessible radio foundation as the other creation choices. */
export const NationalitySelect = forwardRef<HTMLButtonElement, Props>(function NationalitySelect(
  { id, value, onValueChange, onBlur, "aria-invalid": invalid, "aria-describedby": describedBy },
  forwardedRef,
) {
  const [open, setOpen] = useState(false);
  const root = useRef<HTMLDivElement>(null);
  const trigger = useRef<HTMLButtonElement>(null);
  const list = useRef<HTMLDivElement>(null);
  const listId = useId();
  const selection = NATIONALITIES.find((n) => n.value === value);
  useImperativeHandle(forwardedRef, () => trigger.current!);

  useEffect(() => {
    if (!open) return;
    const selected = list.current?.querySelector<HTMLButtonElement>(
      '[role="radio"][data-state="checked"]',
    );
    const first = list.current?.querySelector<HTMLButtonElement>('[role="radio"]');
    (selected ?? first)?.focus();
    const outside = (event: PointerEvent) => {
      if (event.target instanceof Node && !root.current?.contains(event.target)) setOpen(false);
    };
    document.addEventListener("pointerdown", outside);
    return () => document.removeEventListener("pointerdown", outside);
  }, [open]);

  function closeAndReturn() {
    setOpen(false);
    trigger.current?.focus();
  }

  return (
    <div
      ref={root}
      className="relative min-w-0"
      onBlur={(event) => {
        if (!event.currentTarget.contains(event.relatedTarget)) {
          setOpen(false);
          onBlur?.();
        }
      }}
      onKeyDown={(event) => {
        if (event.key === "Escape" && open) {
          event.preventDefault();
          event.stopPropagation();
          closeAndReturn();
        }
      }}
    >
      <button
        ref={trigger}
        id={id}
        type="button"
        data-value={value ?? ""}
        aria-label={`Nationality: ${selection?.label ?? "Select a country"}`}
        aria-expanded={open}
        aria-controls={listId}
        data-invalid={invalid || undefined}
        aria-describedby={describedBy}
        onClick={() => setOpen((current) => !current)}
        onKeyDown={(event) => {
          if (event.key === "ArrowDown" || event.key === "ArrowUp") {
            event.preventDefault();
            setOpen(true);
          }
        }}
        className="border-border bg-surface text-foreground focus-visible:outline-ring data-[invalid=true]:border-destructive flex h-[var(--control-md)] w-full items-center justify-between gap-2 rounded-md border px-3 text-left text-sm focus-visible:outline-2"
      >
        <span className="min-w-0">
          {selection ? (
            <NationalityFlag nationality={selection.value} showLabel />
          ) : (
            "Select a country"
          )}
        </span>
        <ChevronDown className="text-subtle-foreground size-4 shrink-0" aria-hidden="true" />
      </button>
      {open ? (
        <RadioGroup.Root
          ref={list}
          id={listId}
          value={value}
          onValueChange={onValueChange}
          aria-label="Nationality choices"
          aria-invalid={invalid || undefined}
          aria-describedby={describedBy}
          orientation="vertical"
          loop
          className="border-border bg-surface absolute top-full left-0 z-30 mt-1 flex max-h-72 w-full flex-col overflow-y-auto rounded-md border p-1 shadow-[var(--shadow-md)]"
        >
          {NATIONALITIES.map((nationality) => (
            <RadioGroup.Item
              key={nationality.value}
              value={nationality.value}
              data-value={nationality.value}
              aria-label={nationality.label}
              onClick={(event) => {
                // Radix also clicks radios while arrow-key focus moves. Keep those moves inside the list.
                if (event.detail > 0) closeAndReturn();
              }}
              onKeyDown={(event) => {
                if (event.key === "Enter" || event.key === " ") {
                  event.preventDefault();
                  onValueChange(nationality.value);
                  closeAndReturn();
                }
              }}
              className="hover:bg-surface-3 data-[state=checked]:bg-surface-3 focus-visible:outline-ring flex shrink-0 items-center justify-between gap-2 rounded-md px-3 py-2 text-left text-sm focus-visible:outline-2"
            >
              <NationalityFlag nationality={nationality.value} showLabel />
              <RadioGroup.Indicator>
                <Check className="text-primary size-4" aria-hidden="true" />
              </RadioGroup.Indicator>
            </RadioGroup.Item>
          ))}
        </RadioGroup.Root>
      ) : null}
    </div>
  );
});
