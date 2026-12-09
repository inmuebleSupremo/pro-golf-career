import { canonicalRenderModel, type CanonicalPlayingGeometry } from "@/lib/play/canonical-geometry";
import { formatShotDistance } from "@/lib/play/distance";
import { humanize } from "@/lib/play/options";
import type { Situation } from "@/components/play/play-shared";
import { nextSportingStroke } from "@/lib/play/out-of-bounds-presentation";
import { WindDisplay, type EffectiveWindDisplay } from "@/components/play/wind-display";

import styles from "./shot-information-hud.module.css";

type ShotContext = Pick<Situation, "holeNumber" | "par" | "strokesThisHole" | "distanceToPin" | "lie">;

/** One backend-authored shot readout shared by the full-hole, short-game and putting cameras. */
export function ShotInformationHud({ situation, wind, geometry }: {
  readonly situation: ShotContext;
  readonly wind: EffectiveWindDisplay;
  readonly geometry: CanonicalPlayingGeometry;
}) {
  const distance = formatShotDistance(situation.distanceToPin, situation.lie === "GREEN");
  const lie = humanize(situation.lie);
  const stroke = nextSportingStroke(situation);
  const windUnit = wind.unit === "EFFECTIVE_YARDS" ? "effective yd" : wind.unit;
  const model = canonicalRenderModel(geometry);

  return <section className={`${styles.hud} border-border bg-background/80 rounded-xl border shadow-lg backdrop-blur-md text-foreground`}
    aria-label="Shot and wind information" data-shot-information-hud="true">
    <div className={styles.context}>
      <div className={styles.heading}>
        <span className={styles.hole}>Hole {situation.holeNumber}</span>
        <span className={styles.par}>Par {situation.par}</span>
      </div>
      <p className={styles.desktopShot}>
        Stroke {stroke} <span aria-hidden="true">·</span>{" "}
        <strong>{distance}</strong> to pin <span aria-hidden="true">·</span> {lie}
      </p>
      <p className={styles.mobileShot}>
        <span>Stroke {stroke} <span aria-hidden="true">·</span> {lie}</span>
        <span><strong>{distance}</strong> to pin</span>
      </p>
    </div>
    <div className={styles.divider} aria-hidden="true" />
    <div className={styles.wind}>
      <svg viewBox="0 0 64 64" className={styles.compass} role="img"
        aria-label={wind.magnitude === 0 ? "Calm wind" : `Wind toward, ${wind.magnitude.toFixed(1)} ${windUnit}`}>
        <WindDisplay wind={wind} model={model} tee={geometry.tee} variant="compass" />
      </svg>
      <div className={styles.windText}>
        <span className={styles.windLabel}>{wind.magnitude === 0 ? "Calm" : "Wind toward"}</span>
        <span className={styles.windReading}>
          <strong>{wind.magnitude.toFixed(1)}</strong><span>{windUnit}</span>
        </span>
      </div>
    </div>
  </section>;
}
