"use client";

import type { EffectiveWindDisplay } from "./wind-display";
import type { CanonicalPlayingGeometry } from "../../lib/play/canonical-geometry";
import { ShotInformationHud } from "./shot-information-hud";

const previewGeometry: CanonicalPlayingGeometry = {
  tee: { x: 0, y: 0 },
  cup: { x: 0, y: 100 },
  playableBoundary: [{ x: -20, y: 0 }, { x: 20, y: 0 }, { x: 20, y: 110 }, { x: -20, y: 110 }],
  regions: [],
};

const fixtures: readonly { readonly name: string; readonly description: string; readonly wind: EffectiveWindDisplay }[] = [
  { name: "Tailwind", description: "+Y · airflow up the hole", wind: { x: 0, y: 5, magnitude: 5, unit: "EFFECTIVE_YARDS" } },
  { name: "Headwind", description: "-Y · airflow down the hole", wind: { x: 0, y: -5, magnitude: 5, unit: "EFFECTIVE_YARDS" } },
  { name: "Right crosswind", description: "+X · airflow screen-right", wind: { x: 5, y: 0, magnitude: 5, unit: "EFFECTIVE_YARDS" } },
  { name: "Left crosswind", description: "-X · airflow screen-left", wind: { x: -5, y: 0, magnitude: 5, unit: "EFFECTIVE_YARDS" } },
];

/** Development-only visual fixture: no API calls, event state, or resolver authority. */
export function WindDisplayPreview() {
  return <main className="bg-background text-foreground min-h-screen p-4 sm:p-10">
    <div className="mx-auto max-w-3xl space-y-10">
      <header className="space-y-2">
        <p className="text-info text-xs font-bold tracking-[0.12em] uppercase">Development-only preview</p>
        <h1 className="text-2xl font-bold">Effective wind display</h1>
        <p className="text-muted-foreground max-w-xl text-sm">Fixed server-shaped fixtures verify display direction only. They do not change live weather, shots, or player state.</p>
      </header>
      <section className="grid gap-4 sm:grid-cols-2" aria-label="Wind display fixtures">
        {fixtures.map((fixture) => <article key={fixture.name} className="border-border bg-surface rounded-[var(--r)] border p-4 sm:p-[22px]">
          <h2 className="text-base font-bold">{fixture.name}</h2>
          <p className="text-muted-foreground mt-1 text-xs">{fixture.description}</p>
          <div className="mt-4"><ShotInformationHud
            situation={{ holeNumber: 1, par: 4, strokesThisHole: 0, distanceToPin: 417, lie: "TEE_BOX" }}
            wind={fixture.wind} geometry={previewGeometry} /></div>
        </article>)}
      </section>
    </div>
  </main>;
}
