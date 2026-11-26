# Reddit ↔ web flywheel plan

This plan defines how the original WhoWare web/mobile edition and the Reddit Devvit edition in `/Dev/whoware-reddit` reinforce each other instead of becoming siloed copies.

## Product roles

- **Reddit is the daily ritual, acquisition surface, and discussion layer.** It owns fast onboarding, shared daily files, restraint comparison, spoiler-safe theories, streaks, and community statistics.
- **The web/mobile edition is the archive, identity, deep-dive, and eventual creation layer.** It owns rich historical context, long-term player history, collections, voting, and eventually curated community-created rooms.

Each edition must be complete alone, but better together. Do not make Reddit a thin advertisement for the web app. Do not duplicate Reddit-style comments inside the web app.

## Target loop

```text
Reddit daily post
  → low-friction daily solve
  → spoiler-free result comment
  → social proof inside the thread
  → more Reddit players tomorrow
  → post-solve archival dossier on the web
  → archive exploration, voting, and future episode feedback
  → better curated daily files
  → those files return to Reddit
```

## Canonical identity

Use `WW-YYYY-MM-DD` as the long-term canonical daily occurrence identifier.

Stable content slugs such as `whoware-002-the-machine-that-listened` identify the curated episode independent of the date. During the first bridge, web dossier routes are keyed by slug because old Reddit posts remain replayable after their original UTC date.

## Shared vocabulary

Cross-platform daily modes should use the same player-facing restraint vocabulary:

- memories / scenes
- evidence / clues / hotspots
- whispers / hints
- names / guesses
- restraint grade
- final score

The primary social hook is “I solved while touching less evidence than you,” not merely “I solved.”

## Phases

### Phase 1 — bridge slice

- Reddit exposes stable episode slugs and canonical metadata in the game payload.
- Reddit result cards link to spoiler-aware web dossiers.
- Web dossiers link back to the Reddit community.
- Result text includes a restraint challenge.
- Measure clickthrough with UTM parameters once analytics exist.

### Phase 2 — synchronized daily ritual

- Align daily episode selection, or clearly label edition-specific episodes.
- Show `WW-YYYY-MM-DD` in both interfaces.
- Keep scoring constants and grades comparable.
- Create spoiler-aware daily dossier pages for every daily occurrence.

### Phase 3 — community direction

- Vote on future eras, regions, or themes.
- Community restraint goals unlock epilogues or bonus archive material.
- Aggregate post-solve theory heat maps show where players looked and what they guessed.

### Phase 4 — shared progression

- Optional privacy-preserving account linking.
- Synchronized streaks and archive progress.
- Reddit usernames are never exposed externally without consent.

### Phase 5 — curated creation loop

- Web-based room creation tools.
- Editorial review for quality, historical accuracy, image rights, and spoiler balance.
- Selected community rooms become Reddit daily files with creator attribution.

## Non-goals for the Reddit hackathon surface

- no payments, wallets, blockchain, or external AI dependency in the core Reddit loop;
- no mandatory web-account creation;
- no unmoderated UGC;
- no external link that blocks completion of the daily mystery;
- no shallow re-skin that feels like an advertisement.

## Implementation principle

Start with canonical content identity and spoiler-aware deep links. Defer account-system integration until the daily ritual itself is proven. The web edition should add context after the solve; the Reddit edition should own communal play and discussion.
