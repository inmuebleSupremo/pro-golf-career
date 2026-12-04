"use client";

import { useState, type ReactNode } from "react";

import { tournamentEmblem } from "@/lib/career/tournament-emblem";

export function TournamentEmblem({
  catalogueId,
  className,
  sizes,
  fallback,
  loading = "lazy",
  onFailure,
}: {
  catalogueId?: string | null;
  className: string;
  sizes: string;
  fallback: ReactNode;
  loading?: "lazy" | "eager";
  onFailure?: () => void;
}) {
  const [failedId, setFailedId] = useState<string | null>(null);
  const image = tournamentEmblem(catalogueId);
  if (!image || failedId === catalogueId) return <>{fallback}</>;

  return (
    // The supplied WebP variants are approved encodings; native srcSet preserves their bytes.
    // eslint-disable-next-line @next/next/no-img-element
    <img
      src={image.src}
      srcSet={image.srcSet}
      sizes={sizes}
      alt=""
      aria-hidden="true"
      loading={loading}
      decoding="async"
      width={1024}
      height={1024}
      className={className}
      onError={() => {
        setFailedId(catalogueId ?? null);
        onFailure?.();
      }}
    />
  );
}
