import { describe, expect, it } from "vitest";
import { getRedditDossier, redditDossiers } from "./reddit-dossiers";

describe("reddit dossier bridge", () => {
  it("uses unique stable slugs and sequential episode numbers", () => {
    expect(redditDossiers).toHaveLength(8);
    expect(new Set(redditDossiers.map((dossier) => dossier.slug)).size).toBe(redditDossiers.length);
    expect(redditDossiers.map((dossier) => dossier.episodeNumber)).toEqual([1, 2, 3, 4, 5, 6, 7, 8]);
  });

  it("resolves the Turing dossier used by the first bridge slice", () => {
    const dossier = getRedditDossier("whoware-002-the-machine-that-listened");
    expect(dossier?.figureName).toBe("Alan Turing");
    expect(dossier?.summary).toContain("Enigma");
  });

  it("keeps answer text out of the slug itself", () => {
    for (const dossier of redditDossiers) {
      const normalizedSlug = dossier.slug.toLowerCase();
      const nameParts = dossier.figureName.toLowerCase().split(/\s+/).filter((part) => part.length > 2);
      for (const part of nameParts) {
        expect(normalizedSlug).not.toContain(part);
      }
    }
  });
});
