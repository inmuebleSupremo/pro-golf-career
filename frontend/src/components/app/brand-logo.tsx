"use client";
import { useState } from "react";
import { commercialBrand, type BrandFormat } from "@/lib/commercial/brands";
import { cn } from "@/lib/utils";

/** Identity presentation only; never infers an equipment manufacturer or contract. */
export function BrandLogo({ brandId, format = "primary", decorative = false,
  fallback = "Commercial brand unavailable", className, loading = "lazy" }: {
  brandId?: string | null; format?: BrandFormat; decorative?: boolean;
  fallback?: string; className?: string; loading?: "lazy" | "eager";
}) {
  const brand = commercialBrand(brandId);
  const asset = brand?.assets[format];
  return <LogoImage key={asset?.src ?? "unresolved"} asset={asset} name={brand?.name ?? fallback}
    decorative={decorative} className={className} loading={loading}
    aspectRatio={asset ? `${asset.width} / ${asset.height}` : format === "horizontal" ? "3 / 1" : "1 / 1"} />;
}
function LogoImage({ asset, name, decorative, className, loading, aspectRatio }: {
  asset?: { src: string; width: number; height: number }; name: string;
  decorative: boolean; className?: string; loading: "lazy" | "eager"; aspectRatio: string;
}) {
  const [failed, setFailed] = useState(false);
  return <span className={cn("inline-flex w-full items-center justify-center", className)}
    style={{ aspectRatio }}>
    {!asset || failed ? <span className="text-center text-sm break-words" aria-hidden={decorative || undefined}>{name}</span> : (
      // Approved originals served directly; no image service or derivatives in Package A.
      // eslint-disable-next-line @next/next/no-img-element
      <img src={asset.src} width={asset.width} height={asset.height} alt={decorative ? "" : name}
        aria-hidden={decorative || undefined} loading={loading} decoding="async"
        className="h-full w-full object-contain" onError={() => setFailed(true)} />
    )}
  </span>;
}
