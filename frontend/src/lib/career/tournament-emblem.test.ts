import { existsSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { describe, expect, it } from "vitest";

import { TOURNAMENT_EMBLEM_PATHS } from "./tournament-emblem-map";
import { tournamentEmblem } from "./tournament-emblem";

describe("permanent tournament emblems", () => {
  it("covers each source catalogue exactly once with all three production variants", () => {
    const entries = Object.entries(TOURNAMENT_EMBLEM_PATHS);
    expect(entries).toHaveLength(40);
    expect(new Set(entries.map(([, path]) => path)).size).toBe(40);
    for (const [tour, file] of [
      ["development", "DevelopmentTourCatalogue.java"],
      ["pro", "ProTourCatalogue.java"],
    ]) {
      const source = readFileSync(
        join("..", "backend", "src", "main", "java", "com", "progolf", "sim", "world", file),
        "utf8",
      );
      const ids = [...source.matchAll(/event\("([^"]+)",\s*"([^"]+)"/g)].map((match) => match[1]);
      expect(ids).toHaveLength(20);
      expect(
        entries
          .filter(([, path]) => path.startsWith(`${tour}/`))
          .map(([id]) => id)
          .sort(),
      ).toEqual(ids.sort());
    }
    for (const [, path] of entries) {
      for (const size of [256, 512, 1024]) {
        expect(existsSync(join("public", "tournament-emblems", path, `${size}.webp`))).toBe(true);
      }
    }
  });

  it("offers browser-selected resolutions without guessing unknown or legacy identity", () => {
    expect(tournamentEmblem("ohio-valley")).toEqual({
      src: "/tournament-emblems/development/ohio-valley-open/256.webp",
      srcSet:
        "/tournament-emblems/development/ohio-valley-open/256.webp 256w, /tournament-emblems/development/ohio-valley-open/512.webp 512w, /tournament-emblems/development/ohio-valley-open/1024.webp 1024w",
    });
    expect(tournamentEmblem("pro-grandmaster")?.srcSet).toContain("1024.webp 1024w");
    expect(tournamentEmblem(null)).toBeNull();
    expect(tournamentEmblem("unrecognized-tour-event")).toBeNull();
  });
});
