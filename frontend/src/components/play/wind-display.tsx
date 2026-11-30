import { projectCanonicalFlow, type CanonicalRenderModel } from "../../lib/play/canonical-geometry";
import type { Point } from "../../lib/play/hole-geometry";

export interface EffectiveWindDisplay {
  readonly x: number;
  readonly y: number;
  readonly magnitude: number;
  readonly unit: string;
}

export interface WindDisplayGeometry {
  readonly start: Point;
  readonly tip: Point;
  readonly firstWing: Point;
  readonly secondWing: Point;
}

const ARROW_LENGTH = 16;
const ARROW_HEAD_LENGTH = 5;
const ARROW_HEAD_HALF_WIDTH = 3;

/** Presentation geometry only: the server-authored flow is projected, never interpreted as flight authority. */
export function windDisplayGeometry(wind: EffectiveWindDisplay, model: CanonicalRenderModel, tee: Point): WindDisplayGeometry | null {
  if (wind.magnitude === 0) return null;
  const { x: dx, y: dy } = projectCanonicalFlow(tee, wind, model.project);
  const start = { x: 25, y: 19 };
  const tip = { x: start.x + dx * ARROW_LENGTH, y: start.y + dy * ARROW_LENGTH };
  const back = { x: -dx * ARROW_HEAD_LENGTH, y: -dy * ARROW_HEAD_LENGTH };
  const normal = { x: -dy * ARROW_HEAD_HALF_WIDTH, y: dx * ARROW_HEAD_HALF_WIDTH };
  return {
    start,
    tip,
    firstWing: { x: tip.x + back.x + normal.x, y: tip.y + back.y + normal.y },
    secondWing: { x: tip.x + back.x - normal.x, y: tip.y + back.y - normal.y },
  };
}

export function WindDisplay({ wind, model, tee, variant = "inline" }: {
  readonly wind: EffectiveWindDisplay;
  readonly model: CanonicalRenderModel;
  readonly tee: Point;
  readonly variant?: "inline" | "compass";
}) {
  const label = wind.unit === "EFFECTIVE_YARDS" ? "effective yd" : wind.unit;
  const geometry = windDisplayGeometry(wind, model, tee);
  if (variant === "compass") {
    const direction = geometry ? {
      x: (geometry.tip.x - geometry.start.x) / ARROW_LENGTH,
      y: (geometry.tip.y - geometry.start.y) / ARROW_LENGTH,
    } : null;
    const tip = direction && { x: 32 + direction.x * 17, y: 32 + direction.y * 17 };
    const wingA = direction && tip && { x: tip.x - direction.x * 10 - direction.y * 6,
      y: tip.y - direction.y * 10 + direction.x * 6 };
    const wingB = direction && tip && { x: tip.x - direction.x * 10 + direction.y * 6,
      y: tip.y - direction.y * 10 - direction.x * 6 };
    return <g data-wind-compass="true" aria-label={direction ? `Wind toward ${wind.magnitude.toFixed(1)} ${label}` : "Calm"}>
      <circle cx="32" cy="32" r="30" fill="var(--background)" fillOpacity="0.9" stroke="var(--primary)" strokeOpacity="0.48" strokeWidth="1.2" />
      <circle cx="32" cy="32" r="24" fill="none" stroke="var(--primary)" strokeOpacity="0.14" strokeWidth="1" />
      {Array.from({ length: 12 }, (_, index) => {
        const angle = index * Math.PI / 6;
        const inner = index % 3 === 0 ? 25 : 27;
        return <line key={index} x1={32 + Math.sin(angle) * inner} y1={32 - Math.cos(angle) * inner}
          x2={32 + Math.sin(angle) * 30} y2={32 - Math.cos(angle) * 30}
          stroke="var(--primary)" strokeOpacity={index % 3 === 0 ? "0.8" : "0.42"} strokeWidth={index % 3 === 0 ? "1.6" : "1"} />;
      })}
      {direction && tip && wingA && wingB ? <>
        <line data-wind-stem="true" x1={32 - direction.x * 10} y1={32 - direction.y * 10}
          x2={tip.x - direction.x * 6} y2={tip.y - direction.y * 6}
          stroke="var(--primary)" strokeWidth="3.2" strokeLinecap="round" />
        <path data-wind-arrowhead="true" d={`M${tip.x} ${tip.y} L${wingA.x} ${wingA.y} L${wingB.x} ${wingB.y} Z`}
          fill="var(--primary)" />
      </> : <circle cx="32" cy="32" r="2.5" fill="var(--muted-foreground)" />}
    </g>;
  }
  if (!geometry) {
    return <text x={54} y={23} fill="var(--muted-foreground)" fontSize="12">Calm</text>;
  }
  const { start, tip, firstWing, secondWing } = geometry;
  return <g aria-label={`Wind toward ${wind.magnitude.toFixed(1)} ${label}`}>
    <line data-wind-stem="true" x1={start.x} y1={start.y} x2={tip.x} y2={tip.y} stroke="var(--primary)" strokeWidth="1.6" />
    <path data-wind-arrowhead="true" d={`M${tip.x} ${tip.y} L${firstWing.x} ${firstWing.y} L${secondWing.x} ${secondWing.y} Z`} fill="var(--primary)" />
    <text x={54} y={15} fill="var(--primary)" fontSize="12">Wind toward</text>
    <text x={54} y={29} fill="var(--primary)" fontSize="12">{wind.magnitude.toFixed(1)} {label}</text>
  </g>;
}
