"use client";
import { useRef, type PointerEvent } from "react";
import type { Hole2dProps } from "./hole-2d";
import { RegisteredImageBackground } from "./registered-image-background";
import { registeredImageProjector } from "@/lib/play/registered-image";
import { scenicFrame } from "@/lib/play/stage-viewport";
import { pointerWorldTarget } from "@/lib/play/canonical-geometry";
import { ShotMotionOverlay } from "./shot-motion-overlay";
import { CourseLimitsOverlay, PreviousOobMarker } from "./sporting-boundary";

/** Full Hole adapter: authoritative points and existing production trace playback. */
export function RegisteredImageHole({
  hole,
  ball,
  aimPoint,
  onAimPoint,
  stageViewport,
  onPlaybackComplete,
  showAimMarker = true,
  showCourseLimits = false,
  previousOobContact,
}: Hole2dProps) {
  const svg = useRef<SVGSVGElement>(null),
    art = hole.artwork!;
  const frame = scenicFrame(stageViewport, 440),
    width = frame.height * frame.aspect;
  const scene = { x: 0, y: 0, width, height: frame.height };
  const safe = { x: 0, y: frame.safeTop, width, height: frame.safeHeight };
  const trace = ball?.trace,
    origin = trace?.origin ?? hole.ball?.position ?? hole.geometry!.tee,
    cup = hole.geometry!.cup;
  const required = [
    origin,
    cup,
    ...(aimPoint ? [aimPoint] : []),
    ...(trace
      ? [
          trace.contact.position,
          trace.finalPoint,
          ...(trace.airbornePath ?? []).map((p) => p.position),
          ...(trace.groundPath ?? []).map((p) => p.position),
        ]
      : []),
  ];
  const projector = registeredImageProjector(art, "full-hole", safe, required),
    p = projector.project(origin),
    pin = projector.project(cup);
  const target = aimPoint ? projector.project(trace?.aimPoint ?? aimPoint) : null;
  function choose(e: PointerEvent<SVGSVGElement>) {
    if (trace || !onAimPoint || !svg.current) return;
    const inverse = svg.current.getScreenCTM()?.inverse();
    if (!inverse) return;
    onAimPoint(pointerWorldTarget({ x: e.clientX, y: e.clientY }, inverse, projector.unproject));
  }
  return (
    <svg
      ref={svg}
      viewBox={`0 0 ${scene.width} ${scene.height}`}
      className="absolute inset-0 block h-full w-full touch-manipulation"
      role="img"
      aria-label="Full Hole: registered Champion's Bay image; click or tap to aim"
      onPointerDown={choose}
    >
      <RegisteredImageBackground hole={hole} projector={projector} />
      {showCourseLimits ? (
        <CourseLimitsOverlay
          boundary={hole.geometry!.playableBoundary}
          project={projector.project}
          view={scene}
        />
      ) : null}
      {previousOobContact ? (
        <PreviousOobMarker contact={previousOobContact} project={projector.project} view={scene} />
      ) : null}
      <g pointerEvents="none" aria-label="Authoritative cup reference">
        <circle
          cx={pin.x}
          cy={pin.y}
          r="4"
          fill="var(--foreground)"
          stroke="var(--background)"
          strokeWidth="1.5"
        />
      </g>
      {target && !trace && showAimMarker ? (
        <g pointerEvents="none" aria-label="Selected landing target">
          <line
            x1={p.x}
            y1={p.y}
            x2={target.x}
            y2={target.y}
            stroke="var(--primary)"
            strokeWidth="1.5"
            strokeDasharray="5 4"
          />
          <circle
            cx={target.x}
            cy={target.y}
            r="5"
            fill="none"
            stroke="var(--primary)"
            strokeWidth="2"
          />
        </g>
      ) : null}
      {!trace ? (
        <circle
          cx={p.x}
          cy={p.y}
          r="3.5"
          fill="var(--foreground)"
          stroke="var(--background)"
          strokeWidth="1.5"
          aria-label="Ball"
        />
      ) : null}
      {trace ? (
        <ShotMotionOverlay
          trace={trace}
          project={projector.project}
          contact={projector.project(trace.contact.position)}
          finalPoint={projector.project(trace.finalPoint)}
          contactEffect={trace.contact.surface === "WATER" ? "var(--info)" : "var(--accent)"}
          ballStroke="var(--background)"
          shadowFill="var(--background)"
          tracerShadow
          statusY={safe.y + safe.height - 12}
          statusX={safe.x + 12}
          holed={ball?.holed}
          onPlaybackComplete={onPlaybackComplete}
        />
      ) : null}
    </svg>
  );
}
