export type RedditDossier = {
  slug: string;
  episodeNumber: number;
  difficulty: "iconic" | "field" | "research";
  figureName: string;
  era: string;
  region: string;
  summary: string;
};

export const REDDIT_COMMUNITY_URL = "https://www.reddit.com/r/whoware_dev/";

export const redditDossiers: RedditDossier[] = [
  {
    slug: "whoware-001-the-unkilned-hours",
    episodeNumber: 1,
    difficulty: "iconic",
    figureName: "Winston Churchill",
    era: "20th century",
    region: "Britain",
    summary:
      "Winston Churchill — Britain’s wartime prime minister, whose nights, speeches, maps, and broadcasts carried a country through its most dangerous years.",
  },
  {
    slug: "whoware-002-the-machine-that-listened",
    episodeNumber: 2,
    difficulty: "iconic",
    figureName: "Alan Turing",
    era: "20th century",
    region: "Britain",
    summary:
      "Alan Turing — mathematician, codebreaker, and founder of computing, whose wartime work helped decipher Enigma and whose later persecution became a national shame.",
  },
  {
    slug: "whoware-003-the-light-in-the-shed",
    episodeNumber: 3,
    difficulty: "iconic",
    figureName: "Marie Curie",
    era: "19th–20th century",
    region: "Poland / France",
    summary:
      "Marie Curie — physicist and chemist who discovered polonium and radium, coined radioactivity, and became the first person to win Nobel Prizes in two sciences.",
  },
  {
    slug: "whoware-004-the-mirrored-workshop",
    episodeNumber: 4,
    difficulty: "iconic",
    figureName: "Leonardo da Vinci",
    era: "Renaissance",
    region: "Italy",
    summary:
      "Leonardo da Vinci — Renaissance painter, engineer, anatomist, and polymath whose notebooks turned observation into a unified art of nature and machine.",
  },
  {
    slug: "whoware-005-the-city-of-current",
    episodeNumber: 5,
    difficulty: "iconic",
    figureName: "Nikola Tesla",
    era: "19th–20th century",
    region: "Serbia / USA",
    summary:
      "Nikola Tesla — inventor and electrical engineer whose alternating-current systems helped wire the modern world, and whose imagination often outran his financing.",
  },
  {
    slug: "whoware-006-the-frequency-under-the-marquee",
    episodeNumber: 6,
    difficulty: "field",
    figureName: "Hedy Lamarr",
    era: "20th century",
    region: "Austria / USA",
    summary:
      "Hedy Lamarr — film star and inventor whose frequency-hopping patent anticipated spread-spectrum techniques later used in wireless communications.",
  },
  {
    slug: "whoware-007-the-engine-in-the-margin",
    episodeNumber: 7,
    difficulty: "field",
    figureName: "Ada Lovelace",
    era: "19th century",
    region: "Britain",
    summary:
      "Ada Lovelace — mathematician and writer whose notes on Babbage’s Analytical Engine included what is often regarded as the first published computer program.",
  },
  {
    slug: "whoware-008-the-river-and-the-empire",
    episodeNumber: 8,
    difficulty: "iconic",
    figureName: "Cleopatra",
    era: "1st century BCE",
    region: "Egypt",
    summary:
      "Cleopatra VII — the last active Ptolemaic ruler of Egypt, a multilingual political strategist whose alliances with Caesar and Antony shaped the end of the Roman Republic.",
  },
];

export function getRedditDossier(slug: string | undefined): RedditDossier | undefined {
  return redditDossiers.find((dossier) => dossier.slug === slug);
}
