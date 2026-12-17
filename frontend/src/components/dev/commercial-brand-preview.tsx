"use client";
import { useRef, useState } from "react";
import { BrandLogo } from "@/components/app/brand-logo";
import { Select } from "@/components/ui/select";
import { Button } from "@/components/ui/button";
import { COMMERCIAL_BRANDS } from "@/lib/commercial/brands.generated";
import type { BrandFormat } from "@/lib/commercial/brands";

/** Isolated verification only; never reads or mutates a career. */
export function CommercialBrandPreview() {
  const [id, setId] = useState<string>("GE01");
  const [format, setFormat] = useState<BrandFormat>("primary");
  const [dark, setDark] = useState(false);
  const [narrow, setNarrow] = useState(false);
  const [attempt, setAttempt] = useState(0);
  const frame = useRef<HTMLDivElement>(null);
  const selected = COMMERCIAL_BRANDS.find((b) => b.id === id);
  return <main className="mx-auto flex max-w-4xl flex-col gap-6 p-6">
    <h1 className="text-2xl font-bold">Commercial brand verification</h1>
    <p>Identity rendering verification only. Live personal sponsorships are managed under Manage → Sponsorships. Tournament assignments remain inactive.</p>
    <label className="flex flex-col gap-2">Brand (all 34 approved identities)
      <Select value={id} onChange={(e) => setId(e.target.value)}>
        {COMMERCIAL_BRANDS.map((b) => <option key={b.id} value={b.id}>{b.id} — {b.name}</option>)}
        <option value="unresolved">Unresolved brand fallback</option>
      </Select>
    </label>
    <label className="flex flex-col gap-2">Logo format
      <Select value={format} onChange={(e) => setFormat(e.target.value as BrandFormat)}>
        <option value="primary">Primary — 1200 × 1200</option>
        <option value="horizontal">Horizontal — 1800 × 600</option>
        <option value="symbol">Symbol — 640 × 640</option>
      </Select>
    </label>
    <div className="flex flex-wrap gap-4">
      <label><input type="checkbox" checked={dark} onChange={(e) => setDark(e.target.checked)} /> Dark surface</label>
      <label><input type="checkbox" checked={narrow} onChange={(e) => setNarrow(e.target.checked)} /> Narrow frame</label>
      <Button variant="secondary" onClick={() => frame.current?.querySelector("img")?.dispatchEvent(new Event("error"))}>Simulate missing image</Button>
      <Button variant="secondary" onClick={() => setAttempt((a) => a + 1)}>Retry image</Button>
    </div>
    <section className={`${dark ? "command-centre" : ""} ${narrow ? "max-w-xs" : "max-w-2xl"} w-full rounded-lg border border-border bg-surface p-6 text-foreground`}>
      <h2 className="mb-4 text-lg font-bold break-words">{selected?.name ?? "Unresolved commercial brand"}</h2>
      <div ref={frame}><BrandLogo key={attempt} brandId={id} format={format} decorative={Boolean(selected)} /></div>
      {selected && <p className="mt-4 text-sm break-words">{selected.id} · {selected.origin} · Tier {selected.tier} · {selected.sector}<br />{selected.commercial_identity}</p>}
    </section>
    <p className="text-sm">Tier 1: highest prestige. Tier 4: most accessible. Switch brands/formats individually; originals are not all requested at startup. No artwork is recoloured. Compare both surfaces for pale/dark marks.</p>
  </main>;
}
