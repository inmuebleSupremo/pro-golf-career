"use client";
import { useState } from "react";
import { nationalityFlagPath, nationalityInfo } from "@/lib/golfer-nationality";

export function NationalityFlag({
  nationality,
  showLabel = false,
}: {
  nationality?: string | null;
  showLabel?: boolean;
}) {
  const [failed, setFailed] = useState<string | null>(null);
  const info = nationalityInfo(nationality);
  const path = nationalityFlagPath(nationality);
  const label = info?.label ?? "Nationality unavailable";
  return (
    <span className="inline-flex shrink-0 items-center gap-2 align-middle" title={label}>
      {path && failed !== path ? (
        // Local reviewed SVGs retain their original bytes and viewBox proportions.
        // eslint-disable-next-line @next/next/no-img-element
        <img
          src={path}
          alt={showLabel ? "" : label}
          aria-hidden={showLabel || undefined}
          width={24}
          height={18}
          className="h-4 w-6 object-contain"
          onError={() => setFailed(path)}
        />
      ) : (
        <span
          className="border-border text-muted-foreground inline-flex h-4 w-6 items-center justify-center border text-xs"
          role="img"
          aria-label={showLabel ? undefined : label}
          aria-hidden={showLabel || undefined}
        >
          —
        </span>
      )}
      {showLabel ? <span>{label}</span> : null}
    </span>
  );
}
