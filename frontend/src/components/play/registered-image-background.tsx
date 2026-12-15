"use client";
import { useState } from "react";
import type { HoleGeom } from "@/lib/play/hole-geometry";
import { exactPolygonPath, type ImageProjector } from "@/lib/play/registered-image";
import { BIOME_KITS } from "@/lib/play/biomes";

const priority: Record<string, number> = {
  WATER: 0,
  OUT_OF_BOUNDS: 0,
  BUNKER: 1,
  WASTE_AREA: 1,
  GREEN: 2,
  FRINGE: 3,
  TREES: 4,
  RECOVERY_AREA: 4,
  FAIRWAY: 5,
  FIRST_CUT: 6,
  PRIMARY_ROUGH: 7,
  DEEP_ROUGH: 8,
  TEE_BOX: 9,
};
/** Static image plus truthful canonical fallback in the SAME world projector. */
export function RegisteredImageBackground({
  hole,
  projector,
}: {
  hole: HoleGeom;
  projector: ImageProjector;
}) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null);
  const failed = failedUrl === projector.image.url,
    kit = BIOME_KITS.links,
    r = projector.imageRect;
  const fill = (surface: string) =>
    surface === "GREEN"
      ? kit.green
      : surface === "BUNKER"
        ? kit.sand
        : surface === "WATER"
          ? (kit.water ?? "var(--info)")
          : surface === "FAIRWAY" || surface === "TEE_BOX"
            ? kit.fairway
            : surface === "FRINGE"
              ? kit.fringe
              : kit.rough;
  const notice = failed ? "Artwork unavailable � canonical surface fallback" : projector.notice;
  const noticeLines = notice?.match(/.{1,46}(?:\s|$)|\S{47,}/g)?.map((line) => line.trim()) ?? [];
  return (
    <g aria-label="Registered course artwork">
      <rect x={r.x} y={r.y} width={r.width} height={r.height} fill="var(--surface-3)" />
      {failed
        ? hole.geometry?.regions
            .slice()
            .sort((a, b) => priority[b.surface] - priority[a.surface])
            .map((region, i) => (
              <path
                key={i}
                d={exactPolygonPath(region.boundary, projector.project)}
                fill={fill(region.surface)}
              />
            ))
        : null}
      {!failed ? (
        <image
          href={projector.image.url}
          x={r.x}
          y={r.y}
          width={r.width}
          height={r.height}
          preserveAspectRatio="xMidYMid meet"
          onError={() => setFailedUrl(projector.image.url)}
          aria-label="Approved common-master course image"
        />
      ) : null}
      {failed || projector.notice ? (
        <text
          x={r.x + 8}
          y={r.y + 14}
          fill="var(--foreground)"
          stroke="var(--background)"
          paintOrder="stroke"
          strokeWidth="3"
          fontSize="11"
          role="status"
        >
          {noticeLines.map((line, i) => (
            <tspan key={i} x={r.x + 8} dy={i ? 14 : 0}>
              {line}
            </tspan>
          ))}
        </text>
      ) : null}
    </g>
  );
}
