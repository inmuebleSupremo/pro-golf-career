import type { Point } from "./hole-geometry";
import type { PhysicalPuttingProjector } from "./physical-putting";

export type ImageContext = "full-hole" | "short-game" | "putting";
export type RegisteredImage = Readonly<{
  url: string;
  width: number;
  height: number;
  cropOrigin: readonly number[];
}>;
export type RegisteredArtwork = Readonly<{
  id: string;
  worldYardsPerNativePixel: number;
  teePixel: readonly number[];
  cupPixel: readonly number[];
  views: Readonly<Record<ImageContext, RegisteredImage>>;
  bakedMarkers: boolean;
  sourceCommit: string;
}>;
export type ImageProjector = PhysicalPuttingProjector & {
  imageRect: { x: number; y: number; width: number; height: number };
  image: RegisteredImage;
  notice: string | null;
};

/** Fixed Gate A similarity map. Crop origins translate pixels, never world geometry. */
export function worldToImage(art: RegisteredArtwork, image: RegisteredImage, point: Point): Point {
  const dx = art.cupPixel[0] - art.teePixel[0],
    dy = art.teePixel[1] - art.cupPixel[1];
  return {
    x: art.teePixel[0] + (dy * point.x + dx * point.y) / 572 - image.cropOrigin[0],
    y: art.teePixel[1] + (dx * point.x - dy * point.y) / 572 - image.cropOrigin[1],
  };
}
export function imageToWorld(art: RegisteredArtwork, image: RegisteredImage, point: Point): Point {
  const dx = art.cupPixel[0] - art.teePixel[0],
    dy = art.teePixel[1] - art.cupPixel[1],
    den = dx * dx + dy * dy;
  const x = point.x + image.cropOrigin[0] - art.teePixel[0],
    y = point.y + image.cropOrigin[1] - art.teePixel[1];
  return { x: (572 * (dy * x + dx * y)) / den, y: (572 * (dx * x - dy * y)) / den };
}
export function imageContains(art: RegisteredArtwork, image: RegisteredImage, p: Point): boolean {
  const q = worldToImage(art, image, p);
  return q.x >= -1e-8 && q.x <= image.width + 1e-8 && q.y >= -1e-8 && q.y <= image.height + 1e-8;
}

/** Presentation fallback preserves gameplay context and exact coordinates. */
export function registeredImageProjector(
  art: RegisteredArtwork,
  context: ImageContext,
  scene: { x: number; y: number; width: number; height: number },
  required: readonly Point[] = [],
): ImageProjector {
  const requested = art.views[context];
  const image = required.every((p) => imageContains(art, requested, p))
    ? requested
    : art.views["full-hole"];
  const missing = required.some((p) => !imageContains(art, image, p));
  const points = required.map((p) => worldToImage(art, image, p));
  // Only exceptional off-art traces expand the frame. Unpainted space remains visible,
  // with an explicit notice; no ball/aim/trace is clipped or relocated to hide it.
  const minX = Math.min(0, ...points.map((p) => p.x)),
    maxX = Math.max(image.width, ...points.map((p) => p.x));
  const minY = Math.min(0, ...points.map((p) => p.y)),
    maxY = Math.max(image.height, ...points.map((p) => p.y));
  const padding = 12;
  const scale = Math.max(
    0.001,
    Math.min(
      Math.max(1, scene.width - padding * 2) / (maxX - minX),
      Math.max(1, scene.height - padding * 2) / (maxY - minY),
    ),
  );
  const ox = scene.x + (scene.width - (maxX - minX) * scale) / 2 - minX * scale;
  const oy = scene.y + (scene.height - (maxY - minY) * scale) / 2 - minY * scale;
  return {
    width: scene.width,
    height: scene.height,
    visibleSpanYards: scene.height / (scale / art.worldYardsPerNativePixel),
    pixelsPerYard: scale / art.worldYardsPerNativePixel,
    project: (p) => {
      const q = worldToImage(art, image, p);
      return { x: ox + q.x * scale, y: oy + q.y * scale };
    },
    unproject: (p) => imageToWorld(art, image, { x: (p.x - ox) / scale, y: (p.y - oy) / scale }),
    imageRect: { x: ox, y: oy, width: image.width * scale, height: image.height * scale },
    image,
    notice: missing
      ? "Shot extends beyond artwork coverage; unpainted space is shown at its true position."
      : image !== requested
        ? "Target or shot outside close-view artwork: Full Hole background temporarily shown; gameplay context is unchanged."
        : null,
  };
}
export function exactPolygonPath(points: readonly Point[], project: (p: Point) => Point): string {
  return (
    points
      .map((p, i) => {
        const q = project(p);
        return `${i ? "L" : "M"}${q.x} ${q.y}`;
      })
      .join(" ") + " Z"
  );
}
