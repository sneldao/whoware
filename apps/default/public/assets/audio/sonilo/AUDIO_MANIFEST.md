# Sonilo soundbank — whoware — atmospheric daily deduction

AI-generated audio bank created with [Sonilo](https://sonilo.com) (Pro trial, November 2026),
loudness-normalized (SFX −16 LUFS / music −18 LUFS / ambience −30 LUFS, TP −1.5) and encoded as OGG Vorbis q6.

## Usage doctrine

- **Round-robin the variations**: never play the same variant twice in a row; random pitch ±5% / volume ±1dB at runtime hides repetition further.
- Files are named `<event>_g<generation>v<variant>.ogg` — all files under one event folder are interchangeable variations.
- Beds (ambience/long music) are not seamless loops: crossfade ~2s at the loop point or alternate two cues.

## Events

### sfx/era_victorian_study (120s target)
- prompt: `Victorian study room ambience: faint crackling fireplace, distant clock ticking, very quiet room tone, sparse and subtle, heavy curtains muffling outside world, seamless bed, no music`

### sfx/era_wartime_office (120s target)
- prompt: `1940s wartime office ambience: faint radio static crackle, occasional distant typewriter clacks, quiet paper shuffles, sparse and subdued, seamless bed, no music`

### sfx/era_renaissance_workshop (120s target)
- prompt: `Renaissance workshop ambience: faint crackling fire, distant gentle hammering, quiet room tone with occasional wood shuffling, sparse and reverent, seamless bed, no music`

### sfx/era_1920s_street (120s target)
- prompt: `1920s city street at night through a window: distant muffled jazz, occasional passing vintage car, rain on cobblestones, quiet and sparse, seamless bed, no prominent music`

### sfx/era_space_lab (120s target)
- prompt: `retro space-age laboratory ambience: soft electronic hum, occasional quiet beeps and equipment whirs, sterile quiet room tone, sparse, seamless bed, no music`

### sfx/era_ancient_scriptorium (120s target)
- prompt: `ancient scriptorium ambience: stone room quietness, faint wind through high windows, occasional page turn and quill scratch, reverent silence, seamless bed, no music`

### sfx/era_artist_studio_paris (120s target)
- prompt: `Parisian artist studio ambience: soft city murmur through open window, occasional brush strokes on canvas, creaking easel, quiet creative solitude, seamless bed, no music`

### sfx/era_polar_expedition (120s target)
- prompt: `polar expedition cabin ambience: wind howling outside wooden walls, faint crackling stove, creaking timber, isolated cold quiet, seamless bed, no music`

### sfx/shot_clock_chime (2s target)
- prompt: `antique clock single chime: gentle brass bell tone with natural decay, quiet room, one strike`

### sfx/shot_floorboard_creak (1.5s target)
- prompt: `single floorboard creak in a quiet room: one slow wooden groan underfoot, intimate and slightly unnerving`

### sfx/shot_quill_scratch (2s target)
- prompt: `quill pen scratching on paper: delicate continuous writing strokes, close intimate detail`

### sfx/shot_door_close (1.5s target)
- prompt: `heavy wooden door closing gently in another room: soft thud with latch click, distant and slightly ominous`

### sfx/shot_page_turn (1s target)
- prompt: `single paper page turning slowly in a quiet room, delicate rustle, intimate detail`

### sfx/stinger_whisper (2s target)
- prompt: `mysterious whisper clue sting: soft breathy tonal shimmer, secret being revealed, subtle magical but grounded, quiet`

### sfx/stinger_correct (4s target)
- prompt: `warm revelation chime: gentle resonant bell tones blooming softly, quiet intellectual triumph, elegant and restrained, no bombast`

### sfx/stinger_wrong (3s target)
- prompt: `muted wrong answer thud: single soft low piano note with dampened resonance, quiet disappointment, elegant and brief`

### sfx/stinger_reveal_memory (3s target)
- prompt: `memory materializing shimmer: delicate glassy tonal swell, atmospheric and nostalgic, soft focus, mysterious`

### music/main_theme (90s)
- prompt: `quiet mysterious contemplation theme: soft felt piano with subtle strings, gentle historical melancholy, elegant and sparse, slow, no vocals, loopable`

### music/title_ambient (60s)
- prompt: `atmospheric title screen music: ethereal soft pads with distant piano notes, timeless quiet mystery, very gentle, no vocals, loopable`

## Integration design — how this bank is meant to be played

**Near-silence is a feature.** This is a deduction game; the mystery-audio
research behind this bank is unanimous that tension comes from quiet beds plus
*unpredictable* sparse events, not dense loops. Mix the era beds low — barely
present, felt more than heard.

**Era lookup**: each room/date maps to its bed — `era_victorian_study`,
`era_wartime_office`, `era_renaissance_workshop`, `era_1920s_street`,
`era_artist_studio_paris`, `era_polar_expedition`, `era_ancient_scriptorium`,
`era_space_lab`. Crossfade 3–5s when the scene changes; never hard-cut a bed.

**The sprinkle layer**: `shot_floorboard_creak`, `shot_clock_chime`,
`shot_door_close`, `shot_page_turn`, `shot_quill_scratch` fire on a randomized
timer (every 30–90s, jittered) regardless of era — they are cross-era. The
unpredictability is the point: do not quantize them to a fixed interval.

**Functional stingers**: `stinger_whisper` when a memory surfaces;
`stinger_correct` / `stinger_wrong` on deduction attempts (correct = warm
resolution, wrong = soft negative, never punishing); `stinger_reveal_memory`
for the daily reveal. `main_theme` for the title/entry; `title_ambient` as the
menu bed.

## Provenance & license

- Generated 2026-11-26 under the Sonilo Pro trial on the papaandthejimjams@gmail.com account.
- Full generation records (task JSON with timestamps, prompts, file ids) are archived in the
  `sonilo-audio-pipeline` repository under `out/provenance/tasks/` — keep them as license evidence.
- Original m4a masters + normalized wav masters live in `sonilo-audio-pipeline/out/whoware/`.
- Sonilo's license grants commercial use for assets generated on a paid plan; the Pro trial was an active paid-tier plan at generation time.
