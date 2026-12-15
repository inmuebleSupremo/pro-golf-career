import type { RegisteredArtwork } from "./registered-image";

/** Shared canonical yard-space point used by the play read model and SVG renderer. */
export interface Point {
  readonly x: number;
  readonly y: number;
}

/** The complete gameplay-bearing geometry supplied by the PlayingHole API. */
export interface HoleGeom {
  /** Explicit opt-in presentation metadata; absent from all ordinary career GraphQL responses. */
  readonly artwork?: RegisteredArtwork;
  readonly holeNumber: number;
  readonly par: number;
  readonly length: number;
  readonly fairwayHalfWidth: number;
  readonly greenHalfWidth: number;
  readonly greenDepth: number;
  readonly elevationDelta: number;
  readonly hasGreensideBunker: boolean;
  readonly hasWater: boolean;
  readonly hasTrees: boolean;
  readonly pinLateral: number;
  readonly pinDepth: number;
  readonly courseType: string;
  /** Active GraphQL rounds provide these; retained development-preview fixtures predate provenance fields. */
  readonly canonicalBiome?: string;
  /** Explicit world-policy interpretation; WOODLAND can be Parkland in new worlds or Heathland in older saves. */
  readonly courseFamily?: string;
  readonly courseGeneratorVersion?: number;
  readonly canonicalGeometrySource?: string;
  readonly layoutSeed: string;
  readonly effectiveWind: { readonly x: number; readonly y: number; readonly magnitude: number; readonly unit: string };
  readonly puttingPolicy?: string;
  readonly physicalGreen?: {
    readonly slopeSamples: readonly { readonly position: Point; readonly elevation: number; readonly downhillX: number; readonly downhillY: number; readonly slope: number }[];
    readonly contours: readonly { readonly elevation: number; readonly points: readonly Point[] }[];
  } | null;
  readonly geometry?: {
    readonly tee: Point;
    readonly cup: Point;
    readonly playableBoundary: readonly Point[];
    readonly regions: readonly { readonly surface: string; readonly boundary: readonly Point[] }[];
  };
  readonly ball?: { readonly position: Point; readonly lie: string };
}

/** A resolved observable shot, including the backend-authored spatial playback facts when available. */
export interface ResolvedShot {
  readonly holed?: boolean;
  readonly finalSurface: string;
  readonly carry: number;
  readonly lateral: number;
  readonly distanceRemaining: number;
  readonly settlement?: {
    readonly contact: { readonly position: Point; readonly surface: string };
    readonly recoveryPosition?: Point | null;
    readonly recoveryKind: string;
    readonly ball: { readonly position: Point; readonly lie: string };
  } | null;
  readonly trace?: {
    readonly club: string;
    readonly origin: Point;
    readonly aimPoint: Point;
    readonly contact: { readonly position: Point; readonly surface: string };
    readonly airbornePath?: readonly { readonly progress: number; readonly position: Point; readonly height: number }[];
    readonly backspinRpm?: number;
    readonly groundPath?: readonly { readonly kind: string; readonly position: Point; readonly heightYards: number }[];
    readonly roll?: { readonly from: Point; readonly to: Point } | null;
    readonly transition?: { readonly kind: string; readonly from: Point; readonly to: Point } | null;
    readonly finalPoint: Point;
  } | null;
  readonly physicalPutt?: {
    readonly trajectory: readonly { readonly timeSeconds: number; readonly position: Point; readonly speedYardsPerSecond: number }[];
    readonly finalPosition: Point;
    readonly holed: boolean;
    readonly terminalCondition: string;
  } | null;
}
