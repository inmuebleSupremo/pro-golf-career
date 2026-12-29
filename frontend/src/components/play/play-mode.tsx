"use client";
import { EventCommercialCredits, eventDisplayName } from "@/components/app/event-commercial";


import { useEffect, useLayoutEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { ArrowLeft, Eye, EyeOff, Flag, X } from "lucide-react";

import { Button } from "@/components/ui/button";
import { useForegroundOperation } from "@/components/loading/foreground-loading-provider";
import { Select } from "@/components/ui/select";
import { Input } from "@/components/ui/input";
import { cn } from "@/lib/utils";
import { humanize } from "@/lib/play/options";
import { StageHole } from "@/components/play/hole-transition";
import { BallStrikeDock, Detail, DockField, ShotTechniqueControl } from "@/components/play/ball-strike-dock";
import { AudioControls } from "@/components/play/audio-controls";
import { ExitConfirmationDialog } from "@/components/play/exit-confirmation-dialog";
import { usePlaySequence } from "@/components/play/use-play-sequence";
import type { HoleGeom, Point } from "@/lib/play/hole-geometry";
import { isParklandFamily, playPresentation, type PlayPresentation } from "@/lib/play/play-presentation";
import { acceptCourseAim, aimWithinEnvelope, currentAimPoint } from "@/lib/play/intent";
import { currentPhysicalPuttControls, cupDirectedLine, physicalPuttControlSource, validPaceFeet } from "@/lib/play/physical-putting";
import { shotSubmissionFeedback } from "@/lib/play/shot-feedback";
import { formatShotDistance } from "@/lib/play/distance";
import { shotHudOverlapsCourseCentre, shotHudReservedTop, stackedShotHudPadding, type StageViewport } from "@/lib/play/stage-viewport";
import { shotAimMarkerVisible, stagePlaybackState } from "@/lib/play/stage-playback-state";
import { aroundGreenEligible, selectPlayableView } from "@/lib/play/around-green";
import { golfAudio } from "@/lib/play/golf-audio";
import { isOutOfBoundsOutcome, previousOobContact } from "@/lib/play/out-of-bounds-presentation";
import { ambienceFamily } from "@/lib/play/golf-audio-policy";
import {
  formatScore,
  Leaderboard,
  OutcomeNote,
  OobDockStatus,
  ROUNDS_PER_EVENT,
  Stat,
  scoreToneClass,
  ScorecardStrip,
  type CurrentEvent,
  type LeaderboardRow,
  type Outcome,
  type Scorecard,
  validShotSelection,
  type Situation,
} from "@/components/play/play-shared";
import {
  usePlayShot,
  usePlayPutt,
  usePlayPhysicalPutt,
  useSimEvent,
  useSimHole,
  useSimRound,
  useSimShot,
} from "@/lib/api/play";

import type { ImageProofActions } from "@/lib/play/image-proof-actions";

type DrawerTab = "leaderboard" | "scorecard" | "details";
const TABS: readonly DrawerTab[] = ["leaderboard", "scorecard", "details"];

/**
 * Immersive Play Mode (spec: web-hole-visualization): a full-viewport surface that covers the management shell
 * for the duration of a round. The hole owns the stage; the HUD carries identity + score; the dock carries the
 * shot controls; and the leaderboard / scorecard / details live in a right drawer you summon. Body scroll is
 * locked while it's mounted; leaving returns to the career hub with the event still pending.
 */
export function PlayMode({
  id,
  event,
  situation,
  hole,
  scorecard,
  leaderboard,
  pressure,
  playerGolferId,
  courseGeneratorVersion,
  layoutOverride,
  proofActions,
}: {
  id: string;
  event: CurrentEvent | null;
  situation: Situation;
  hole: HoleGeom | null;
  scorecard: Scorecard | null;
  leaderboard: LeaderboardRow[];
  pressure: number | null;
  playerGolferId: string | null;
  courseGeneratorVersion: number;
  /** Development evidence only: the same production stage with its previous stacked composition. */
  layoutOverride?: "stacked";
  /** Explicit unsaved development fixture transport; omitted in ordinary careers. */
  proofActions?: ImageProofActions;
}) {
  const router = useRouter();
  const [tab, setTab] = useState<DrawerTab | null>(null);
  const [aimState, setAimState] = useState(() => ({
    selection: { revision: situation.shotRevision, point: situation.guidance?.primary ?? { x: 0, y: 0 } },
    usedCourseAim: false,
  }));
  const aimPoint = currentAimPoint(aimState.selection, situation.shotRevision, situation.guidance?.primary ?? { x: 0, y: 0 });
  const setAimPoint = (point: { x: number; y: number }) => {
    if (aimWithinEnvelope(point, situation.aimEnvelope)) {
      setAimState((current) => ({ ...current, selection: { revision: situation.shotRevision, point } }));
    }
  };
  const setCourseAimPoint = (point: { x: number; y: number }) =>
    setAimState((current) => acceptCourseAim(current, situation.shotRevision, aimPoint, point, situation.aimEnvelope));
  const physicalAimBall = hole?.ball?.position ?? hole?.geometry?.tee ?? { x: 0, y: 0 };
  const physicalAimCup = hole?.geometry?.cup ?? physicalAimBall;
  const physicalAimSource = physicalPuttControlSource(situation.shotRevision, physicalAimBall, physicalAimCup);
  const [physicalAimState, setPhysicalAimState] = useState(() => ({ revision: situation.shotRevision, source: physicalAimSource, direction: cupDirection(hole) }));
  const physicalAimDirection = physicalAimState.revision === situation.shotRevision && physicalAimState.source === physicalAimSource
    ? physicalAimState.direction : cupDirection(hole);
  const setPhysicalAimDirection = (direction: { x: number; y: number }) =>
    setPhysicalAimState({ revision: situation.shotRevision, source: physicalAimSource, direction });
  const [showGreenReading, setShowGreenReading] = useState(false);
  const [courseLimitsState, setCourseLimitsState] = useState({ holeNumber: situation.holeNumber, active: false });
  const [previousCourseLimitsAvailability, setPreviousCourseLimitsAvailability] = useState(() =>
    !!hole?.geometry && selectPlayableView(hole, hole.ball?.lie ?? situation.lie).view === "full-hole");
  const showCourseLimits = courseLimitsState.holeNumber === situation.holeNumber && courseLimitsState.active;
  const dismissCourseLimits = () => setCourseLimitsState((current) => ({ ...current, active: false }));
  const toggleCourseLimits = () => {
    setShowGreenReading(false);
    setCourseLimitsState((current) => ({ holeNumber: situation.holeNumber,
      active: current.holeNumber === situation.holeNumber ? !current.active : true }));
  };
  const toggleGreenReading = () => {
    dismissCourseLimits();
    setShowGreenReading((current) => !current);
  };
  const [fringePuttSelection, setFringePuttSelection] = useState<{ revision: string; selected: boolean } | null>(null);
  const [parklandPresentation, setParklandPresentation] = useState<PlayPresentation | null>(null);
  const rootRef = useRef<HTMLDivElement>(null);
  const headerRef = useRef<HTMLDivElement>(null);
  const dockRef = useRef<HTMLDivElement>(null);
  const hudRef = useRef<HTMLDivElement>(null);
  const [hudLayout, setHudLayout] = useState({ top: 16, height: 0, overlapsCourseCentre: false });
  const [stageViewport, setStageViewport] = useState<StageViewport>();
  // null records a shot begun before measurement; undefined means no shot has captured a viewport yet.
  const [shotViewport, setShotViewport] = useState<StageViewport | null>();
  const [shotAimPoint, setShotAimPoint] = useState<Point>();
  const [nonPuttSubmitting, setNonPuttSubmitting] = useState(false);
  const [puttSubmitting, setPuttSubmitting] = useState(false);
  const [confirmLeave, setConfirmLeave] = useState(false);
  const foreground = useForegroundOperation();
  const initialAudioFamily = useRef(ambienceFamily(hole));

  useEffect(() => {
    golfAudio.startScene(initialAudioFamily.current);
    return () => golfAudio.stopScene();
  }, []);

  useLayoutEffect(() => {
    const root = rootRef.current;
    const header = headerRef.current;
    const dock = dockRef.current;
    const hud = hudRef.current;
    if (!root || !header || !dock || !hud) return;
    const update = () => {
      const bounds = root.getBoundingClientRect();
      const headerBounds = header.getBoundingClientRect();
      const dockBounds = dock.getBoundingClientRect();
      const hudTop = headerBounds.bottom - bounds.top + 8;
      const hudHeight = hud.getBoundingClientRect().height;
      const card = hud.querySelector<HTMLElement>('[data-shot-information-hud="true"]');
      const cardRight = card ? card.getBoundingClientRect().right - bounds.left : 0;
      const overlapsCourseCentre = shotHudOverlapsCourseCentre(cardRight, bounds.width);
      setHudLayout((current) => current.top === hudTop && current.height === hudHeight
        && current.overlapsCourseCentre === overlapsCourseCentre
        ? current : { top: hudTop, height: hudHeight, overlapsCourseCentre });
      const next = { width: bounds.width, height: bounds.height,
        safeTop: shotHudReservedTop(headerBounds.bottom - bounds.top, hudHeight, overlapsCourseCentre),
        safeBottom: bounds.bottom - dockBounds.top + 16 };
      setStageViewport((current) => current?.width === next.width && current.height === next.height
        && current.safeTop === next.safeTop && current.safeBottom === next.safeBottom ? current : next);
    };
    update();
    const observer = new ResizeObserver(update);
    observer.observe(root);
    observer.observe(header);
    observer.observe(dock);
    observer.observe(hud);
    return () => observer.disconnect();
  }, []);

  // The client-side sequence: it owns what the stage shows and when the shot controls are locked, so the
  // between-hole ceremony (hole-out → score → wipe → intro) can play out over the server's instant advance.
  const seq = usePlaySequence({ situation, hole, scorecard, leaderboard, playerGolferId });
  useEffect(() => {
    if (proofActions?.complete && (seq.phase === "wipe"
      || (seq.phase === "play" && !seq.locked))) proofActions.onComplete();
  }, [proofActions, seq.phase, seq.locked, seq.lastOutcome]);
  const currentAudioFamily = ambienceFamily(seq.displayHole);
  useEffect(() => golfAudio.setFamily(currentAudioFamily), [currentAudioFamily]);
  const { dockSituation, dockHole, viewport: displayViewport, aimPoint: displayAimPoint } = stagePlaybackState({
    playbackShot: seq.playbackShot, displaySituation: seq.displaySituation, displayHole: seq.displayHole,
    liveSituation: situation, liveHole: hole, shotViewport, liveViewport: stageViewport,
    shotAimPoint, liveAimPoint: aimPoint,
  });
  const onShotResolved = (outcome: Outcome, shotContext?: { hole: HoleGeom | null; situation: Situation }) => {
    if (!outcome.physicalPutt) {
      setShotViewport(stageViewport ?? null);
      setShotAimPoint(outcome.trace?.aimPoint ?? aimPoint);
    }
    seq.onShotResolved(outcome, shotContext);
  };

  // Lock body scroll while the immersive surface is up; restore on exit.
  useEffect(() => {
    const previous = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.body.style.overflow = previous;
    };
  }, []);

  const position = playerGolferId ? (leaderboard.find((r) => r.golfer.id === playerGolferId)?.position ?? null) : null;
  const showParklandPrototype = process.env.NODE_ENV === "development" && id !== "fixture-evidence"
    && isParklandFamily(seq.displayHole);
  const selectedPresentation = proofActions ? "premium" : playPresentation(seq.displayHole, parklandPresentation, showParklandPrototype);
  const stageFringePutting = seq.displaySituation.lie === "FRINGE" && (seq.playbackShot?.physicalPutt != null
    || fringePuttSelection?.revision === seq.displaySituation.shotRevision && fringePuttSelection.selected);
  const fullBleed = selectedPresentation === "premium" && !!seq.displayHole && layoutOverride !== "stacked";
  const courseLimitsAvailable = !!dockHole?.geometry
    && selectPlayableView(dockHole, dockHole.ball?.lie ?? dockSituation.lie).view === "full-hole";
  if (previousCourseLimitsAvailability !== courseLimitsAvailable) {
    setPreviousCourseLimitsAvailability(courseLimitsAvailable);
    if (!courseLimitsAvailable) {
      setCourseLimitsState((current) => current.active ? { ...current, active: false } : current);
    }
  }
  const interactionLocked = seq.locked || nonPuttSubmitting || !!proofActions && (puttSubmitting || proofActions.complete);
  const exitBusy = interactionLocked || puttSubmitting || foreground.hasPendingForegroundOperation;
  const toggle = (t: DrawerTab) => setTab((prev) => (prev === t ? null : t));

  return (
    <div ref={rootRef}
      role="dialog"
      aria-label={`Playing ${event ? eventDisplayName(event.name, event.commercialIdentity) : "your event"}`}
      className="bg-background fixed inset-0 z-[var(--z-modal)] isolate flex flex-col overflow-hidden"
    >
      <div ref={headerRef} className={cn(fullBleed && "relative z-20 shrink-0")}><PlayHud
        event={event}
        round={scorecard?.roundNumber ?? null}
        toPar={scorecard?.toPar ?? null}
        position={position}
        tab={tab}
        onToggle={toggle}
        onLeave={() => proofActions ? void proofActions.exit() : setConfirmLeave(true)}
        leaveDisabled={exitBusy}
      /></div>

      <div className={cn("relative flex min-h-0 flex-1 overflow-hidden", fullBleed && "absolute inset-0 z-0")}>
        <section className={cn("relative flex min-w-0 flex-1 items-center justify-center overflow-hidden", !fullBleed && "p-4")}
          style={!fullBleed && hudLayout.height > 0
            ? { paddingTop: stackedShotHudPadding(hudLayout.height, hudLayout.overlapsCourseCentre) } : undefined}>
          <StageHole
            displayHole={seq.displayHole}
            situation={seq.displaySituation}
            pressure={pressure}
            playbackShot={seq.playbackShot}
            previousOobContact={previousOobContact(seq.lastOutcome,
              nonPuttSubmitting || puttSubmitting || foreground.hasPendingForegroundOperation || !!seq.playbackShot)}
            phase={seq.phase}
            postHole={seq.postHole}
            aimPoint={displayAimPoint}
            onAimPoint={interactionLocked ? undefined : setCourseAimPoint}
            showAimMarker={shotAimMarkerVisible(nonPuttSubmitting, seq.playbackShot)}
            physicalAimDirection={physicalAimDirection}
            onPhysicalAimDirection={setPhysicalAimDirection}
            fringePutting={stageFringePutting}
            showGreenReading={showGreenReading}
            showCourseLimits={showCourseLimits && courseLimitsAvailable && !nonPuttSubmitting && !puttSubmitting
              && !foreground.hasPendingForegroundOperation && !seq.playbackShot}
            onPhysicalPlaybackComplete={seq.onPhysicalPlaybackComplete}
            onTracePlaybackComplete={seq.onTracePlaybackComplete}
            presentation={selectedPresentation}
            stageViewport={fullBleed ? displayViewport : undefined}
            hudTop={fullBleed ? hudLayout.top : 16}
            hudRef={hudRef}
          />
          {showParklandPrototype && !(hole?.puttingPolicy === "PHYSICAL_V1" && situation.lie === "GREEN") ? (
            <div className="border-border bg-background/90 absolute right-4 bottom-4 z-10 flex items-center gap-1 rounded-md border p-1 shadow-lg" aria-label="Development Parkland presentation comparison">
              <span className="text-subtle-foreground px-2 text-[10px] uppercase tracking-wider">Visual test</span>
              <button type="button" aria-pressed={selectedPresentation === "polished"} onClick={() => setParklandPresentation("polished")}
                className={cn("rounded px-2 py-1 text-xs", selectedPresentation === "polished" ? "bg-primary text-primary-foreground" : "text-muted-foreground hover:text-foreground")}>Current</button>
              <button type="button" aria-pressed={selectedPresentation === "premium-v1"} onClick={() => setParklandPresentation("premium-v1")}
                className={cn("rounded px-2 py-1 text-xs", selectedPresentation === "premium-v1" ? "bg-primary text-primary-foreground" : "text-muted-foreground hover:text-foreground")}>V1</button>
              <button type="button" aria-pressed={selectedPresentation === "premium"} onClick={() => setParklandPresentation("premium")}
                className={cn("rounded px-2 py-1 text-xs", selectedPresentation === "premium" ? "bg-primary text-primary-foreground" : "text-muted-foreground hover:text-foreground")}>V2</button>
            </div>
          ) : null}
        </section>
      </div>

      <div ref={dockRef} className={cn(fullBleed && "relative z-20 mt-auto shrink-0")}><ActionDock
        key={`${dockSituation.holeNumber}-${dockSituation.shotNumber}-${dockSituation.shotRevision}`}
        id={id}
        proofActions={proofActions}
        situation={dockSituation}
        hole={dockHole}
        aimPoint={displayAimPoint}
        onAimPoint={setAimPoint}
        usedCourseAim={aimState.usedCourseAim}
        onShot={onShotResolved}
        onSimJump={() => { golfAudio.stopEffects(); seq.onSimJump(); }}
        onSimStart={dismissCourseLimits}
        lastOutcome={seq.lastOutcome}
        locked={interactionLocked}
        onNonPuttSubmissionStart={() => { dismissCourseLimits(); setNonPuttSubmitting(true); }}
        onNonPuttSubmissionEnd={() => setNonPuttSubmitting(false)}
        onPuttSubmissionStart={() => { dismissCourseLimits(); setPuttSubmitting(true); }}
        onPuttSubmissionEnd={() => setPuttSubmitting(false)}
        physicalAimDirection={physicalAimDirection}
        aroundGreen={aroundGreenEligible(dockHole, dockHole?.ball?.lie ?? dockSituation.lie)}
        physicalFringeEligible={physicalFringeOptionAvailable(dockHole, dockSituation.lie, selectedPresentation)}
        onFringePuttSelection={(selected) => setFringePuttSelection({ revision: dockSituation.shotRevision, selected })}
        showGreenReading={showGreenReading}
        onToggleGreenReading={toggleGreenReading}
        showCourseLimits={showCourseLimits && courseLimitsAvailable}
        courseLimitsAvailable={courseLimitsAvailable}
        onToggleCourseLimits={toggleCourseLimits}
        floating={fullBleed}
      /></div>
      <div className="pointer-events-none absolute inset-0 z-30" aria-hidden={!tab}>
        <InfoDrawer tab={tab} onTab={setTab} onClose={() => setTab(null)} event={event}
          scorecard={scorecard} leaderboard={leaderboard} playerGolferId={playerGolferId}
          courseGeneratorVersion={courseGeneratorVersion} hole={hole} />
      </div>
      <ExitConfirmationDialog open={confirmLeave} title="Leave tournament?" icon={Flag}
        subtitle={event ? eventDisplayName(event.name, event.commercialIdentity) : "Current tournament"} resumeFrom="the Career Hub"
        keepLabel="Keep playing" leaveLabel="Leave tournament" busy={exitBusy}
        onCancel={() => setConfirmLeave(false)}
        onConfirm={() => { if (exitBusy) return; golfAudio.stopScene(); router.push(`/career/${id}`); }}>
        <dl aria-label="Tournament progress" className="divide-border grid grid-cols-3 divide-x text-center">
          <div className="min-w-0 px-2"><dt className="text-subtle-foreground text-[10px] font-semibold tracking-wider uppercase">Round</dt>
            <dd className="text-foreground mt-1 text-xl font-semibold tabular-nums">{scorecard?.roundNumber ?? "—"}</dd></div>
          <div className="min-w-0 px-2"><dt className="text-subtle-foreground text-[10px] font-semibold tracking-wider uppercase">Hole</dt>
            <dd className="text-foreground mt-1 text-xl font-semibold tabular-nums">{situation.holeNumber}{scorecard ? <span className="text-muted-foreground text-sm font-normal"> / 18</span> : null}</dd></div>
          <div className="min-w-0 px-2"><dt className="text-subtle-foreground text-[10px] font-semibold tracking-wider uppercase">Score</dt>
            <dd className={cn("mt-1 text-xl font-semibold tabular-nums", scorecard?.toPar == null ? "text-foreground" : scoreToneClass(scorecard.toPar))}>{scorecard?.toPar == null ? "—" : formatScore(scorecard.toPar)}</dd></div>
        </dl>
      </ExitConfirmationDialog>
    </div>
  );
}

function cupDirection(hole: HoleGeom | null): { x: number; y: number } {
  const ball = hole?.ball?.position ?? hole?.geometry?.tee;
  const cup = hole?.geometry?.cup;
  if (!ball || !cup) return { x: 0, y: 1 };
  return cupDirectedLine(ball, cup);
}

/** Preserve the established fringe-putt option independently of the camera's wider eligibility. */
export function physicalFringeOptionAvailable(hole: HoleGeom | null, lie: string,
                                              presentation: PlayPresentation): boolean {
  return hole?.puttingPolicy === "PHYSICAL_V1" && lie === "FRINGE" && presentation === "premium"
    && aroundGreenEligible(hole, lie);
}

function PlayHud({
  event,
  round,
  toPar,
  position,
  tab,
  onToggle,
  onLeave,
  leaveDisabled,
}: {
  event: CurrentEvent | null;
  round: number | null;
  toPar: number | null;
  position: number | null;
  tab: DrawerTab | null;
  onToggle: (t: DrawerTab) => void;
  onLeave: () => void;
  leaveDisabled: boolean;
}) {
  return (
    <header className="border-border bg-background/70 flex items-center gap-2 border-b px-4 py-2.5 backdrop-blur-md sm:gap-4 md:px-6">
      <button
        onClick={onLeave}
        type="button"
        disabled={leaveDisabled}
        aria-label="Leave tournament"
        className="text-muted-foreground hover:text-foreground inline-flex shrink-0 items-center gap-1.5 text-sm transition-colors disabled:opacity-50"
      >
        <ArrowLeft className="size-4" aria-hidden="true" />
        <span className="sm:hidden">Leave</span><span className="hidden sm:inline">Leave round</span>
      </button>
      {event ? (
        <span className="min-w-0 truncate font-serif text-base font-medium tracking-[-0.01em]">
          {eventDisplayName(event.name, event.commercialIdentity)}
          <span className="text-subtle-foreground ml-2 hidden text-xs font-normal md:inline">{event.location}</span>
        </span>
      ) : null}
      <div className="ml-auto flex shrink-0 items-center gap-1.5 sm:gap-3 md:gap-4">
        <AudioControls />
        <HudStat k="Round" v={round ? `${round}` : "—"} />
        <HudStat k="Score" v={toPar == null ? "—" : formatScore(toPar)} tone={toPar == null ? undefined : scoreToneClass(toPar)} />
        <HudStat k="Pos" v={position ? `${position}` : "—"} />
        <div className="ml-1 flex items-center gap-1 sm:gap-1.5">
          {TABS.map((t) => (
            <button
              key={t}
              onClick={() => onToggle(t)}
              aria-pressed={tab === t}
              className={cn(
                "rounded-md border px-1.5 py-1 text-xs capitalize transition-colors sm:px-2.5",
                tab === t
                  ? "border-primary text-primary"
                  : "border-border text-muted-foreground hover:text-foreground",
              )}
            >
              <span className="hidden sm:inline">{t}</span>
              <span className="sm:hidden">{t.charAt(0).toUpperCase()}</span>
            </button>
          ))}
        </div>
      </div>
    </header>
  );
}

function HudStat({ k, v, tone }: { k: string; v: string; tone?: string }) {
  return (
    <div className="flex items-baseline gap-1.5">
      <span className="text-subtle-foreground text-[10px] tracking-[0.08em] uppercase">{k}</span>
      <span className={cn("font-mono text-sm font-semibold tabular-nums", tone)}>{v}</span>
    </div>
  );
}

function ActionDock({
  id,
  situation,
  hole,
  aimPoint,
  onAimPoint,
  usedCourseAim,
  onShot,
  onSimJump,
  onSimStart,
  lastOutcome,
  locked,
  onNonPuttSubmissionStart,
  onNonPuttSubmissionEnd,
  onPuttSubmissionStart,
  onPuttSubmissionEnd,
  physicalAimDirection,
  aroundGreen,
  physicalFringeEligible,
  onFringePuttSelection,
  showGreenReading,
  onToggleGreenReading,
  showCourseLimits,
  courseLimitsAvailable,
  onToggleCourseLimits,
  floating,
  proofActions,
}: {
  id: string;
  situation: Situation;
  hole: HoleGeom | null;
  aimPoint: { x: number; y: number };
  onAimPoint: (point: { x: number; y: number }) => void;
  usedCourseAim: boolean;
  onShot: (outcome: Outcome, shotContext?: { hole: HoleGeom | null; situation: Situation }) => void;
  onSimJump: () => void;
  onSimStart: () => void;
  lastOutcome: Outcome | null;
  /** True through every transitional phase — the controls are disabled so the sequence can't be broken. */
  locked: boolean;
  onNonPuttSubmissionStart: () => void;
  onNonPuttSubmissionEnd: () => void;
  onPuttSubmissionStart: () => void;
  onPuttSubmissionEnd: () => void;
  physicalAimDirection: { x: number; y: number };
  aroundGreen: boolean;
  physicalFringeEligible: boolean;
  onFringePuttSelection: (selected: boolean) => void;
  showGreenReading: boolean;
  onToggleGreenReading: () => void;
  showCourseLimits: boolean;
  courseLimitsAvailable: boolean;
  onToggleCourseLimits: () => void;
  floating: boolean;
  proofActions?: ImageProofActions;
}) {
  const play = usePlayShot(id);
  const putt = usePlayPutt(id);
  const physicalPutt = usePlayPhysicalPutt(id);
  const foreground = useForegroundOperation();
  const [requestedSelection, setRequestedSelection] = useState(() => validShotSelection(situation));
  const [formError, setFormError] = useState<string | null>(null);
  const clubs = situation.guidance?.clubs ?? [];
  // Re-derive on every server situation so a stale browser selection is never submitted.
  const physicalFringe = physicalFringeEligible;
  const legacyFringe = hole?.puttingPolicy !== "PHYSICAL_V1" && situation.lie === "FRINGE";
  const allowFringePutt = physicalFringe || legacyFringe;
  const selection = validShotSelection(situation, requestedSelection, allowFringePutt);
  const { club, technique } = selection;
  const selectedClub = clubs.find((candidate) => candidate.club === club);
  const puttingAvailable = situation.lie === "GREEN" || allowFringePutt;
  const puttRoute = situation.lie === "GREEN" || legacyFringe && technique === "PUTT";
  const physicalRoute = hole?.puttingPolicy === "PHYSICAL_V1"
    && (situation.lie === "GREEN" || physicalFringe && technique === "PUTT");
  const techniques = puttRoute && situation.lie === "GREEN"
    ? [{ family: "PUTT", available: true, reason: null }]
    : [
      ...(puttingAvailable ? [{ family: "PUTT", available: true, reason: null }] : []),
      ...(selectedClub?.families.filter((candidate) => candidate.available
        && candidate.shapes.some((candidateShape) => candidateShape.available)) ?? []),
    ];
  const origin = hole?.ball?.position ?? hole?.geometry?.tee ?? { x: 0, y: 0 };
  const cup = hole?.geometry?.cup ?? origin;
  const physicalControlSource = physicalPuttControlSource(situation.shotRevision, origin, cup);
  const [physicalControls, setPhysicalControls] = useState(() => currentPhysicalPuttControls(physicalControlSource, origin, cup, null));
  const activePhysicalControls = currentPhysicalPuttControls(physicalControlSource, origin, cup, physicalControls);
  const physicalDefaultPace = currentPhysicalPuttControls(physicalControlSource, origin, cup, null).paceFeet;
  const paceFeet = activePhysicalControls.paceFeet;
  const paceSliderMaximum = Math.max(20, Math.ceil((physicalDefaultPace * 1.5 + (physicalFringe ? 9 : 0)) / 5) * 5);
  const controlsDisabled = locked || foreground.hasPendingForegroundOperation;
  const lastShotText = lastOutcome
    ? `${lastOutcome.physicalPutt ? "Last putt" : "Last shot"}: ${lastOutcome.holed ? "Holed" : formatShotDistance(lastOutcome.carry, lastOutcome.physicalPutt != null)} · ${humanize(lastOutcome.finalSurface)}`
    : physicalRoute ? "Tap the scene to set a starting line" : usedCourseAim ? "" : "Tap the course to aim";
  const onSimShot = (outcome: Outcome) => onShot(outcome, { hole, situation });

  function updateSelection(update: Partial<typeof selection>) {
    const next = validShotSelection(situation, { ...selection, ...update }, allowFringePutt);
    setRequestedSelection(next);
    if (physicalFringe) onFringePuttSelection(next.technique === "PUTT");
  }

  async function onPlay() {
    golfAudio.unlock();
    setFormError(null);
    const shotContext = { hole, situation };
    onPuttSubmissionStart();
    try {
      const physicalIntent = { direction: physicalAimDirection, intendedRollFeet: paceFeet, expectedShotRevision: situation.shotRevision };
      const submission = physicalRoute
        ? proofActions ? await proofActions.putt(physicalIntent) : (await physicalPutt.mutateAsync(physicalIntent)).playPhysicalPutt
        : (await putt.mutateAsync(situation.shotRevision)).playPutt;
      if (submission.stale || !submission.outcome) {
        proofActions?.commit();
        setFormError("That shot plan is stale. Choose the target again.");
        return;
      }
      onShot(submission.outcome, shotContext);
      proofActions?.commit();
    } catch (error) {
      setFormError(shotSubmissionFeedback(error));
    } finally {
      onPuttSubmissionEnd();
    }
  }

  if (!puttRoute && !physicalRoute) {
    return <BallStrikeDock situation={situation} origin={origin} aimPoint={aimPoint} onAimPoint={onAimPoint}
      allowFringePutt={allowFringePutt}
      selection={selection} onSelection={updateSelection} locked={controlsDisabled} submitting={play.isPending}
      lastOutcome={lastOutcome} externalError={formError} floating={floating}
      statusText={lastShotText}
      extraDetails={hole?.effectiveWind ? <Detail label="Wind speed" value={`${hole.effectiveWind.magnitude} ${hole.effectiveWind.unit}`} /> : null}
      auxiliary={<div className="flex items-center gap-2">
        {courseLimitsAvailable ? <CourseLimitsButton active={showCourseLimits}
          onToggle={onToggleCourseLimits} disabled={controlsDisabled} /> : null}
        {aroundGreen ? <ReadGreenButton active={showGreenReading} onToggle={onToggleGreenReading}
          disabled={controlsDisabled} aroundGreen /> : null}
        <SimMenu id={id} proofActions={proofActions} onShot={onSimShot} onSimJump={onSimJump} onSimStart={onSimStart}
          onError={setFormError} disabled={controlsDisabled} />
      </div>}
      review={aroundGreenSlopeReview(aroundGreen)}
      onSubmit={async (intent) => {
        onNonPuttSubmissionStart();
        try {
          const submission = proofActions ? await proofActions.strike(intent) : (await play.mutateAsync(intent)).playShot;
          if (submission.stale || !submission.outcome) { proofActions?.commit(); throw new Error("That shot plan is stale. Choose the target again."); }
          onShot(submission.outcome, { hole, situation });
          proofActions?.commit();
        } finally { onNonPuttSubmissionEnd(); }
      }} />;
  }

  return (
    <footer className={cn("border-border relative shrink-0 px-4 py-2.5 md:px-6", floating
      ? "bg-background/80 mx-3 mb-3 rounded-xl border shadow-lg backdrop-blur-md md:mx-6"
      : "bg-surface border-t")}>
      <div className="mx-auto grid max-w-6xl gap-2">
        {formError ? <p role="alert" className="text-destructive text-sm">{formError}</p> : null}
        <div className="flex min-w-0 items-center gap-2">
          <div className="min-w-0 flex-1" aria-live="polite">
            <span className="text-muted-foreground whitespace-nowrap text-xs">To pin <strong className="text-foreground font-mono font-medium">{formatShotDistance(situation.distanceToPin, physicalRoute)}</strong></span>
          </div>
          <details name="shot-dock-panel" className="group relative shrink-0">
            <summary className="text-muted-foreground hover:text-foreground cursor-pointer select-none text-xs font-medium">Shot details</summary>
            <div className="border-border bg-surface absolute right-0 bottom-full z-[var(--z-popover)] mb-3 max-h-[30dvh] w-80 max-w-[calc(100vw-2rem)] space-y-3 overflow-y-auto rounded-lg border p-3 shadow-lg sm:w-[28rem]">
              <div className="grid grid-cols-2 gap-2 text-xs">
                <Detail label="Lie" value={humanize(situation.lie)} />
                {physicalRoute ? <Detail label="Neutral pace" value={`${physicalDefaultPace.toFixed(1)} ft`} /> : null}
                {hole?.effectiveWind ? <Detail label="Wind speed" value={`${hole.effectiveWind.magnitude} ${hole.effectiveWind.unit}`} /> : null}
              </div>
              {lastOutcome ? <div className="border-border border-t pt-3"><p className="text-subtle-foreground mb-2 text-xs">Previous shot</p><OutcomeNote outcome={lastOutcome} situation={situation} /></div> : null}
            </div>
          </details>
        </div>
        {isOutOfBoundsOutcome(lastOutcome) ? <OobDockStatus outcome={lastOutcome} />
          : <p className="text-subtle-foreground min-h-4 min-w-0 truncate text-xs" title={lastShotText}>{lastShotText}</p>}
        {physicalRoute ? <div className="grid min-w-0 gap-2 lg:grid-cols-[minmax(7rem,1fr)_minmax(12rem,2fr)_auto] lg:items-end">
          {physicalFringe ? <ShotTechniqueControl technique={technique} techniques={techniques}
            onTechnique={(value) => updateSelection({ technique: value })} disabled={controlsDisabled} />
            : <p className="text-muted-foreground hidden text-xs lg:block">Starting line: tap the green</p>}
          <DockField label={`Pace · ${paceFeet.toFixed(1)} ft`}>
            <div className="flex min-w-0 items-center gap-2">
              <Input type="range" min="0.1" max={paceSliderMaximum} step="0.1" value={Math.min(paceFeet, paceSliderMaximum)} disabled={controlsDisabled}
                onChange={(event) => setPhysicalControls({ ...activePhysicalControls, paceFeet: validPaceFeet(Number(event.target.value)) })}
                className="min-w-0 flex-1" aria-label="Intended rolling distance in feet" />
              <Input type="number" min="0.1" step="0.1" value={paceFeet} disabled={controlsDisabled}
                onChange={(event) => setPhysicalControls({ ...activePhysicalControls, paceFeet: validPaceFeet(Number(event.target.value)) })}
                className="w-20 shrink-0" aria-label="Exact intended rolling distance in feet" />
            </div>
          </DockField>
          <div className="flex flex-wrap items-center gap-2">
            <ReadGreenButton active={showGreenReading} onToggle={onToggleGreenReading} disabled={controlsDisabled} />
            <SimMenu id={id} proofActions={proofActions} onShot={onSimShot} onSimJump={onSimJump} onSimStart={onSimStart}
              onError={setFormError} disabled={controlsDisabled} />
            <Button size="lg" onClick={onPlay} disabled={play.isPending || putt.isPending || physicalPutt.isPending || controlsDisabled}>
              {physicalPutt.isPending ? "Playing…" : "Roll putt"}
            </Button>
          </div>
        </div> : puttRoute ? <div className="grid min-w-0 grid-cols-[minmax(0,1fr)_auto] items-end gap-2 sm:grid-cols-[minmax(0,1fr)_auto_auto]">
          {situation.lie === "FRINGE" ? <ShotTechniqueControl technique={technique} techniques={techniques}
            onTechnique={(value) => updateSelection({ technique: value })} disabled={controlsDisabled} /> : <span className="text-muted-foreground text-xs">Putting from the green</span>}
          <div className="col-start-2 row-start-2 flex flex-wrap items-center gap-2 sm:row-start-1">
            {courseLimitsAvailable ? <CourseLimitsButton active={showCourseLimits}
              onToggle={onToggleCourseLimits} disabled={controlsDisabled} /> : null}
            <SimMenu id={id} proofActions={proofActions} onShot={onSimShot} onSimJump={onSimJump} onSimStart={onSimStart}
              onError={setFormError} disabled={controlsDisabled} />
          </div>
          <Button className="col-start-2 row-start-1 sm:col-start-3" size="lg" onClick={onPlay} disabled={putt.isPending || controlsDisabled}>{putt.isPending ? "Playing…" : "Putt"}</Button>
        </div> : null}
      </div>
    </footer>
  );
}

/** The terrain explanation occupies the same dock space before and after reading is toggled. */
export function aroundGreenSlopeReview(aroundGreen: boolean) {
  return aroundGreen
    ? <p className="text-muted-foreground text-xs">Green slopes affect roll on the green; contours do not predict a shot path.</p>
    : undefined;
}

export function ReadGreenButton({ active, onToggle, disabled, aroundGreen = false }: {
  active: boolean; onToggle: () => void; disabled: boolean; aroundGreen?: boolean;
}) {
  return <Button variant="secondary" size="sm" onClick={onToggle} disabled={disabled}
    aria-label="Green reading" aria-pressed={active}
    title={aroundGreen ? "Green slopes affect roll on the green; contours do not predict a shot path." : undefined}>
    {active ? <EyeOff className="size-4" aria-hidden="true" /> : <Eye className="size-4" aria-hidden="true" />}
    Read green
  </Button>;
}

export function CourseLimitsButton({ active, onToggle, disabled }: {
  active: boolean; onToggle: () => void; disabled: boolean;
}) {
  return <Button variant="secondary" size="sm" onClick={onToggle} disabled={disabled}
    aria-pressed={active} className={cn("text-xs", active && "border-info bg-info/10 text-info")}>
    {active ? <EyeOff className="size-4" aria-hidden="true" /> : <Eye className="size-4" aria-hidden="true" />}
    Course limits
  </Button>;
}

function SimMenu({
  id,
  onShot,
  onSimJump,
  onSimStart,
  onError,
  disabled,
  proofActions,
}: {
  id: string;
  onShot: (outcome: Outcome) => void;
  onSimJump: () => void;
  onSimStart: () => void;
  onError: (message: string) => void;
  disabled?: boolean;
  proofActions?: ImageProofActions;
}) {
  const simShot = useSimShot(id);
  const simHole = useSimHole(id);
  const simRound = useSimRound(id);
  const simEvent = useSimEvent(id);
  const foreground = useForegroundOperation();
  const busy = simShot.isPending || simHole.isPending || simRound.isPending || simEvent.isPending || foreground.isPending || (disabled ?? false);

  async function simulate<T>(
    label: string,
    presentation: "immediate" | "none",
    work: () => Promise<T>,
    onSuccess: (result: T) => void,
  ) {
    onError("");
    onSimStart();
    try {
      const result = await foreground.run({ label, presentation }, work);
      if (result !== undefined) onSuccess(result);
    } catch {
      onError("The simulation couldn't be completed. Your career state is unchanged; please try again.");
    }
  }

  // A single simmed shot plays back like a manual one; simming a hole/round/event jumps past whole holes, so it
  // skips the between-hole ceremony and greets the landed hole with its intro.
  const items: { label: string; run: () => void }[] = proofActions ? [
    { label: "Sim this shot", run: () => void simulate("Simulating proof shot", "none", () => proofActions.simShot(), result => {
      if (result.stale || !result.outcome) { proofActions.commit(); throw new Error("Stale proof shot"); }
      onShot(result.outcome);
      proofActions.commit();
    }) },
  ] : [
    { label: "Sim this shot", run: () => void simulate("Simulating shot", "none", () => simShot.mutateAsync(), (result) => onShot(result.simShot)) },
    { label: "Sim to end of hole", run: () => void simulate("Simulating hole", "none", () => simHole.mutateAsync(), onSimJump) },
    { label: "Sim to end of round", run: () => void simulate("Simulating round", "immediate", () => simRound.mutateAsync(), onSimJump) },
    { label: "Sim to end of event", run: () => void simulate("Simulating event", "immediate", () => simEvent.mutateAsync(), onSimJump) },
  ];

  return (
    <div className="w-24 shrink-0">
      <Select aria-label="Simulation actions" value="" disabled={busy} className="h-[var(--control-lg)]"
        onChange={(event) => items[Number(event.target.value)]?.run()}>
        <option value="" disabled>Sim</option>
        {items.map((item, index) => <option key={item.label} value={index}>{item.label}</option>)}
      </Select>
    </div>
  );
}

function InfoDrawer({
  tab,
  onTab,
  onClose,
  event,
  scorecard,
  leaderboard,
  playerGolferId,
  courseGeneratorVersion,
  hole,
}: {
  tab: DrawerTab | null;
  onTab: (t: DrawerTab) => void;
  onClose: () => void;
  event: CurrentEvent | null;
  scorecard: Scorecard | null;
  leaderboard: LeaderboardRow[];
  playerGolferId: string | null;
  courseGeneratorVersion: number;
  hole: HoleGeom | null;
}) {
  const open = tab !== null;
  return (
    <>
      {open ? (
        <div className="bg-background/40 pointer-events-auto absolute inset-0 z-0" onClick={onClose} aria-hidden="true" />
      ) : null}
      <aside
        aria-hidden={!open}
        inert={!open}
        className={cn(
          "border-border bg-surface pointer-events-auto absolute top-0 right-0 bottom-0 z-10 flex w-full max-w-sm flex-col border-l shadow-2xl transition-transform duration-200 ease-out motion-reduce:transition-none",
          open ? "translate-x-0" : "translate-x-full",
        )}
      >
        <div className="border-border flex items-center gap-1 border-b px-3 py-2.5">
          {TABS.map((t) => (
            <button
              key={t}
              onClick={() => onTab(t)}
              className={cn(
                "rounded-md px-3 py-1.5 text-sm capitalize transition-colors",
                tab === t ? "bg-background text-foreground" : "text-muted-foreground hover:text-foreground",
              )}
            >
              {t}
            </button>
          ))}
          <button onClick={onClose} className="text-muted-foreground hover:text-foreground ml-auto p-1.5" aria-label="Close panel">
            <X className="size-4" aria-hidden="true" />
          </button>
        </div>
        <div className="min-h-0 flex-1 overflow-y-auto p-4">
          {tab === "leaderboard" ? <Leaderboard rows={leaderboard} playerGolferId={playerGolferId} /> : null}
          {tab === "scorecard" ? <ScorecardTab scorecard={scorecard} /> : null}
          {tab === "details" ? <DetailsTab event={event} scorecard={scorecard} courseGeneratorVersion={courseGeneratorVersion} hole={hole} /> : null}
        </div>
      </aside>
    </>
  );
}

function ScorecardTab({ scorecard }: { scorecard: Scorecard | null }) {
  if (!scorecard) {
    return <p className="text-muted-foreground text-sm">No round in progress.</p>;
  }
  return (
    <div className="flex flex-col gap-3">
      <div className="flex items-baseline justify-between">
        <span className="text-sm font-medium">
          Round {scorecard.roundNumber} of {ROUNDS_PER_EVENT}
          <span className="text-muted-foreground font-normal"> · Hole {scorecard.currentHole} of 18</span>
        </span>
        <span className="text-subtle-foreground text-sm">
          <span className={cn("font-mono tabular-nums", scoreToneClass(scorecard.toPar))}>{formatScore(scorecard.toPar)}</span>
        </span>
      </div>
      {scorecard.holes.length > 0 ? (
        <ScorecardStrip scorecard={scorecard} />
      ) : (
        <p className="text-muted-foreground text-sm">No holes played yet this round.</p>
      )}
    </div>
  );
}

function DetailsTab({ event, scorecard, courseGeneratorVersion, hole }: {
  event: CurrentEvent | null;
  scorecard: Scorecard | null;
  courseGeneratorVersion: number;
  hole: HoleGeom | null;
}) {
  return (
    <div className="grid grid-cols-2 gap-5">
      {event ? <Stat label="Event" value={eventDisplayName(event.name, event.commercialIdentity)} /> : null}
      {event ? <div className="col-span-2"><EventCommercialCredits identity={event.commercialIdentity} partners /></div> : null}
      {event ? <Stat label="Location" value={event.location} /> : null}
      {event?.hostName ? <Stat label="Host venue" value={`${event.hostName} · ${event.hostRegion}`} /> : null}
      {event ? <Stat label="Scene biome" value={humanize(event.courseType)} /> : null}
      {scorecard ? <Stat label="Round" value={`${scorecard.roundNumber} of ${ROUNDS_PER_EVENT}`} /> : null}
      {scorecard ? <Stat label="Hole" value={`${scorecard.currentHole} of 18`} /> : null}
      <Stat label="Saved world generator" value={hole?.artwork ? "Not applicable — unsaved proof" : `${courseGeneratorVersion}`} />
      {hole ? <Stat label="Active course generator" value={hole.artwork ? "Authored fixture" : hole.courseGeneratorVersion == null ? "Unavailable" : `${hole.courseGeneratorVersion}`} /> : null}
      {hole ? <div className="col-span-2"><Stat label="Canonical course biome" value={humanize(hole.canonicalBiome ?? event?.courseType ?? "unknown")} /></div> : null}
      {hole ? <div className="col-span-2"><Stat label="Hole layout seed" value={hole.layoutSeed} /></div> : null}
      {hole ? <div className="col-span-2"><Stat label="Geometry source" value={hole.geometry ? `${hole.canonicalGeometrySource ?? "Backend canonical"} · ${hole.geometry.regions.length} regions` : "Unavailable"} /></div> : null}
    </div>
  );
}
