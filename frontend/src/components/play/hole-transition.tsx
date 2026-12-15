"use client";

import type { Ref } from "react";
import { AnimatePresence } from "motion/react";
import { Flame } from "lucide-react";

import { cn } from "@/lib/utils";
import { RegisteredImageHole } from "./registered-image-hole";
import { Hole2d } from "@/components/play/hole-2d";
import { PhysicalPuttingGreen } from "@/components/play/physical-putting-green";
import { PostHoleOverlay, PreHoleOverlay } from "@/components/play/hole-overlays";
import { ShotInformationHud } from "@/components/play/shot-information-hud";
import type { HoleGeom, ResolvedShot } from "@/lib/play/hole-geometry";
import type { PostHoleSummary, SeqPhase } from "@/components/play/use-play-sequence";
import type { Situation } from "@/components/play/play-shared";
import type { StageViewport } from "@/lib/play/stage-viewport";
import { selectPlayableView } from "@/lib/play/around-green";
import { validPoint } from "@/lib/play/premium-putting";

// Between-hole transition timing (spec: web-hole-visualization). The wipe hides the hole swap; its CSS sweep
// duration is kept in step with the sequence's `wipe` phase length.
const WIPE_MS = 800;

/**
 * The stage's hole — a presentational surface driven entirely by the play sequence (see `usePlaySequence`). It
 * paints the currently displayed hole and its last shot, layers the pre-/post-hole overlays for the `intro` and
 * `score` phases, and covers the between-hole swap with the diagonal wipe. It owns no timing of its own; the
 * sequence decides what phase is live and which hole is shown.
 */
export function StageHole({
  displayHole,
  situation,
  pressure,
  playbackShot,
  previousOobContact,
  phase,
  postHole,
  aimPoint,
  onAimPoint,
  showAimMarker,
  physicalAimDirection,
  onPhysicalAimDirection,
  showGreenReading,
  showCourseLimits = false,
  fringePutting = false,
  onPhysicalPlaybackComplete,
  onTracePlaybackComplete,
  presentation = "polished",
  stageViewport,
  hudTop,
  hudRef,
}: {
  displayHole: HoleGeom | null;
  situation: Situation;
  pressure: number | null;
  playbackShot: ResolvedShot | null;
  previousOobContact?: { x: number; y: number } | null;
  phase: SeqPhase;
  postHole: PostHoleSummary | null;
  aimPoint: { x: number; y: number };
  onAimPoint?: (point: { x: number; y: number }) => void;
  showAimMarker?: boolean;
  physicalAimDirection: { x: number; y: number };
  onPhysicalAimDirection: (direction: { x: number; y: number }) => void;
  showGreenReading: boolean;
  showCourseLimits?: boolean;
  fringePutting?: boolean;
  onPhysicalPlaybackComplete: () => void;
  onTracePlaybackComplete?: () => void;
  presentation?: "polished" | "premium-v1" | "premium";
  stageViewport?: StageViewport;
  hudTop?: number;
  hudRef?: Ref<HTMLDivElement>;
}) {
  // Chrome (shot information, pressure) rides with live play and the score beat, but yields to the intro overlay and
  // hides through the wipe so nothing shows over the swap.
  const showChrome = phase === "play" || phase === "holeout" || phase === "score";
  const displayLie = displayHole?.ball?.lie ?? situation.lie;
  const viewSelection = selectPlayableView(displayHole, displayLie);
  const view = viewSelection.view;
  const physicalPutting = view === "putting";
  const aroundGreen = view === "around-green";
  const displayBall = displayHole?.ball?.position;
  const displayCup = displayHole?.geometry?.cup;
  const displayedSituation = validPoint(displayBall) && validPoint(displayCup)
    ? { ...situation, lie: displayLie, distanceToPin: Math.hypot(
      displayBall.x - displayCup.x, displayBall.y - displayCup.y) }
    : { ...situation, lie: displayLie };

  return (
    <>
      {displayHole ? (
        <div data-playable-view={view} data-camera-fallback={viewSelection.reason ?? undefined}
          className={cn("relative flex h-full w-full items-center justify-center", presentation === "premium" && "max-sm:overflow-hidden")}>
          {physicalPutting || aroundGreen ? (
            <PhysicalPuttingGreen hole={displayHole} ball={playbackShot} aimDirection={physicalAimDirection}
              previousOobContact={previousOobContact}
              onAimDirection={onPhysicalAimDirection} showReading={showGreenReading}
              onPlaybackComplete={onPhysicalPlaybackComplete} presentation={aroundGreen ? "premium" : presentation} stageViewport={stageViewport}
              aroundGreen={aroundGreen} aimPoint={aimPoint} onAimPoint={onAimPoint} showAimMarker={showAimMarker}
              fringePutting={fringePutting}
              onTracePlaybackComplete={onTracePlaybackComplete} />
          ) : displayHole.artwork ? <RegisteredImageHole hole={displayHole} ball={playbackShot} aimPoint={aimPoint}
            onAimPoint={onAimPoint} stageViewport={stageViewport} showAimMarker={showAimMarker} showCourseLimits={showCourseLimits}
            previousOobContact={previousOobContact} onPlaybackComplete={onTracePlaybackComplete}/> : <Hole2d hole={displayHole} ball={playbackShot} className={cn("block max-h-full touch-manipulation", stageViewport ? "h-full w-full" : presentation === "premium" ? "h-full w-full max-sm:w-auto max-sm:max-w-none max-sm:shrink-0" : "w-auto", onAimPoint && "cursor-crosshair")}
            previousOobContact={previousOobContact}
            showCourseLimits={showCourseLimits}
            aimPoint={aimPoint} onAimPoint={onAimPoint} showAimMarker={showAimMarker}
            presentation={presentation} stageViewport={stageViewport} showWind={false}
            onPlaybackComplete={onTracePlaybackComplete} />}
        </div>
      ) : (
        <div className="bg-surface-3 aspect-[1/2] h-[70%] animate-pulse rounded-lg" />
      )}

      {phase === "wipe" ? <WipePanel /> : null}

      <AnimatePresence>
        {phase === "intro" && displayHole ? (
          <PreHoleOverlay key="intro" holeNumber={situation.holeNumber} par={situation.par} length={displayHole.length} />
        ) : null}
        {phase === "score" && postHole ? <PostHoleOverlay key="score" summary={postHole} /> : null}
      </AnimatePresence>

      <div
        aria-hidden={!showChrome}
        className={cn("transition-opacity duration-500", showChrome ? "opacity-100" : "opacity-0")}
      >
        <div ref={hudRef} style={hudTop === undefined ? undefined : { top: hudTop }}
          className="pointer-events-none absolute top-4 right-4 left-4 z-10 flex flex-wrap items-start justify-between gap-2">
          {displayHole?.geometry ? <ShotInformationHud situation={displayedSituation} wind={displayHole.effectiveWind}
            geometry={displayHole.geometry} /> : null}
          {pressure && pressure > 0 ? <StagePressure pressure={pressure} /> : null}
        </div>
      </div>
    </>
  );
}

/** The diagonal wipe: a skewed panel sweeps across, covering at its midpoint (where the swap happens). */
function WipePanel() {
  return (
    <div className="pointer-events-none absolute inset-0 z-20 overflow-hidden" aria-hidden="true">
      <div className="pgw-band" />
      <style>{`
        @keyframes pgw-sweep {
          0%   { transform: translateX(-175%) skewX(-14deg); }
          50%  { transform: translateX(0%) skewX(-14deg); }
          100% { transform: translateX(175%) skewX(-14deg); }
        }
        .pgw-band {
          position: absolute; top: -12%; bottom: -12%; left: 0; width: 175%;
          background: linear-gradient(135deg,
            color-mix(in oklch, var(--surface), transparent 3%) 0%,
            var(--background) 52%,
            color-mix(in oklch, var(--background), black 22%) 100%);
          box-shadow: -24px 0 70px -10px rgba(0,0,0,.55);
          animation: pgw-sweep ${WIPE_MS}ms cubic-bezier(0.76, 0, 0.24, 1) both;
        }
        .pgw-band::before {
          content: ""; position: absolute; left: -3.5%; top: 0; bottom: 0; width: 3px;
          background: color-mix(in oklch, var(--primary), transparent 25%);
          box-shadow: 0 0 22px -2px color-mix(in oklch, var(--primary), transparent 40%);
        }
      `}</style>
    </div>
  );
}

function StagePressure({ pressure }: { pressure: number }) {
  const intense = pressure >= 0.6;
  const label = intense ? "Intense pressure" : pressure >= 0.3 ? "High pressure" : "Pressure building";
  return (
    <div
      className={cn(
        "border-border bg-background/75 pointer-events-none inline-flex shrink-0 items-center gap-1.5 rounded-full border px-3 py-1.5 text-xs backdrop-blur",
        intense ? "text-destructive" : "text-warning",
      )}
    >
      <Flame className="size-3.5" aria-hidden="true" />
      {label}
    </div>
  );
}
