"use client";

import { useEffect, useRef, type ReactNode } from "react";
import { Info, RotateCcw, X, type LucideIcon } from "lucide-react";

import { Button } from "@/components/ui/button";

/** Uses the same native modal and surface treatment as the career account exit. */
export function ExitConfirmationDialog({ open, title, subtitle, icon: Icon, resumeFrom, children, keepLabel, leaveLabel, busy,
  onCancel, onConfirm }: {
  open: boolean;
  title: string;
  subtitle: string;
  icon: LucideIcon;
  resumeFrom: string;
  children: ReactNode;
  keepLabel: string;
  leaveLabel: string;
  busy: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const keepRef = useRef<HTMLButtonElement>(null);
  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (open && !dialog.open) {
      dialog.showModal();
      keepRef.current?.focus();
    } else if (!open && dialog.open) dialog.close();
  }, [open]);

  return <dialog ref={dialogRef} aria-labelledby="activity-exit-title"
    aria-describedby="activity-exit-resume activity-exit-save-note"
    aria-modal="true" onCancel={(event) => { event.preventDefault(); if (!busy) onCancel(); }}
    className="border-border bg-surface text-foreground backdrop:bg-background/80 m-auto max-h-dvh w-[calc(100vw-2rem)] max-w-md overflow-y-auto rounded-xl border p-5 shadow-[var(--shadow-lg)] sm:p-6">
    <div className="flex items-start gap-3">
      <span className="bg-primary/10 text-primary grid size-10 shrink-0 place-items-center rounded-lg" aria-hidden="true">
        <Icon className="size-5" />
      </span>
      <div className="min-w-0 flex-1">
        <h2 id="activity-exit-title" className="text-lg font-bold">{title}</h2>
        <p className="text-muted-foreground mt-0.5 break-words text-sm">{subtitle}</p>
      </div>
      <button type="button" aria-label="Close dialog" onClick={onCancel} disabled={busy}
        className="text-muted-foreground hover:bg-surface-3 hover:text-foreground focus-visible:outline-ring -mr-1 -mt-1 grid size-8 shrink-0 place-items-center rounded-md focus-visible:outline-2 disabled:opacity-50">
        <X className="size-4" aria-hidden="true" />
      </button>
    </div>
    <div className="border-border mt-4 border-y py-4">{children}</div>
    <div className="mt-4 flex items-start gap-3">
      <RotateCcw className="text-primary mt-0.5 size-4 shrink-0" aria-hidden="true" />
      <div id="activity-exit-resume" className="text-sm">
        <p className="text-foreground font-semibold">Resume during this career session</p>
        <p className="text-muted-foreground mt-0.5">Continue from {resumeFrom}.</p>
      </div>
    </div>
    <p id="activity-exit-save-note" className="text-muted-foreground mt-3 flex items-start gap-3 text-xs">
      <Info className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
      <span>Leaving does not create a new save.</span>
    </p>
    <div className="mt-5 flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
      <Button ref={keepRef} type="button" variant="secondary" className="w-full sm:w-auto" disabled={busy}
        onClick={onCancel}>{keepLabel}</Button>
      <Button type="button" className="w-full sm:w-auto" disabled={busy} onClick={onConfirm}>{leaveLabel}</Button>
    </div>
  </dialog>;
}
