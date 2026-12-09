import { useId } from "react";
import type { Point } from "@/lib/play/hole-geometry";

type View = { x: number; y: number; width: number; height: number };

export function withinView(point: Point, view: View): boolean {
  return (
    point.x >= view.x &&
    point.x <= view.x + view.width &&
    point.y >= view.y &&
    point.y <= view.y + view.height
  );
}

/** An optional analytical layer over the exact projected playable polygon. */
export function CourseLimitsOverlay({
  boundary,
  project,
  view,
}: {
  boundary: readonly Point[];
  project: (point: Point) => Point;
  view: View;
}) {
  const patternId = useId().replace(/:/g, "");
  if (boundary.length < 3) return null;
  const points = boundary.map(project);
  const contour =
    points.map((point, index) => `${index ? "L" : "M"}${point.x} ${point.y}`).join(" ") + " Z";
  const outer = `M${view.x} ${view.y}h${view.width}v${view.height}h${-view.width}Z `;
  const exterior = outer + contour;
  const labelCandidates = [0.52, 0.7, 0.3].flatMap((height) => [
    { x: view.x + 12, y: view.y + view.height * height, anchor: "start" as const },
    { x: view.x + view.width - 12, y: view.y + view.height * height, anchor: "end" as const },
  ]);
  const fits = (candidate: (typeof labelCandidates)[number], width: number) =>
    [0, width / 2, width].every(
      (offset) =>
        !insidePolygon(
          {
            x: candidate.x + (candidate.anchor === "start" ? offset : -offset),
            y: candidate.y,
          },
          points,
        ),
    );
  const fullLabel = labelCandidates.find((candidate) => fits(candidate, 52));
  const label = fullLabel ?? labelCandidates.find((candidate) => fits(candidate, 18));
  return (
    <g
      data-course-limits-overlay="canonical"
      pointerEvents="none"
      aria-label="Out-of-bounds territory"
    >
      <defs>
        <pattern id={patternId} patternUnits="userSpaceOnUse" width="12" height="12">
          <path
            d="M-3 3L3 -3 M0 12L12 0 M9 15L15 9"
            fill="none"
            stroke="var(--foreground)"
            strokeWidth=".7"
            strokeOpacity=".2"
          />
        </pattern>
      </defs>
      <path d={exterior} fill="var(--background)" fillOpacity=".38" fillRule="evenodd" />
      <path d={exterior} fill={`url(#${patternId})`} fillRule="evenodd" />
      {label ? (
        <text
          x={label.x}
          y={label.y}
          textAnchor={label.anchor}
          fill="var(--foreground)"
          opacity=".68"
          stroke="var(--background)"
          strokeWidth="1.6"
          paintOrder="stroke"
          fontSize="6"
          fontWeight="600"
          letterSpacing=".6"
        >
          {fullLabel ? "OUT OF BOUNDS" : "OOB"}
        </text>
      ) : null}
    </g>
  );
}

function insidePolygon(point: Point, polygon: readonly Point[]): boolean {
  let inside = false;
  for (let i = 0, j = polygon.length - 1; i < polygon.length; j = i++) {
    const a = polygon[i];
    const b = polygon[j];
    if (
      a.y > point.y !== b.y > point.y &&
      point.x < ((b.x - a.x) * (point.y - a.y)) / (b.y - a.y) + a.x
    )
      inside = !inside;
  }
  return inside;
}

export function PreviousOobMarker({
  contact,
  project,
  view,
}: {
  contact?: Point | null;
  project: (point: Point) => Point;
  view: View;
}) {
  if (!contact) return null;
  const point = project(contact);
  if (!withinView(point, view)) return null;
  return (
    <g
      data-previous-oob-contact="true"
      aria-label="Previous shot out-of-bounds contact"
      pointerEvents="none"
    >
      <path
        d={`M${point.x - 4} ${point.y - 4}l8 8m0-8l-8 8`}
        stroke="var(--background)"
        strokeWidth="3.5"
        strokeLinecap="round"
      />
      <path
        d={`M${point.x - 4} ${point.y - 4}l8 8m0-8l-8 8`}
        stroke="var(--destructive)"
        strokeWidth="1.8"
        strokeLinecap="round"
      />
      <text
        x={point.x + 6}
        y={point.y - 5}
        fill="var(--destructive)"
        stroke="var(--background)"
        strokeWidth="1.6"
        paintOrder="stroke"
        fontSize="6"
        fontWeight="700"
      >
        OOB
      </text>
    </g>
  );
}
