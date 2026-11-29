# JADESTAR POCKET — Android AI Editing Agent
## Master Plan v1.0 — 2026-11-29

> "An editing agent we build however we want, the way we want."
> Everything the sandbox couldn't give us, on-device.

---

## 1. VISION

A self-contained Android app that is an **AI video-editing agent** — not an editor
with AI bolted on, but an agent that *has* an editor. You talk to it ("make a
Look Back edit, slowdive style, darker grade"), and it:

1. **plans** the edit (structure, pacing, reference style),
2. **hunts** material (yt-dlp, web search, tsukyio-style sources),
3. **builds** it with a real render engine on the phone,
4. **shows** you, takes notes, revises.

Everything we learned runs underneath: composer grammar, pack effects, sauce
stack, reference fingerprinting, watermark discipline, receipts.

Working title: **JADESTAR Pocket** · agent name: **JADE**.

---

## 2. WHY THE ~5GB IS REAL (and where it goes)

| Chunk | Size | What |
|---|---|---|
| Debian rootfs (proot) | ~1.2 GB | REAL apt, bash, coreutils — the sandbox terminal |
| ffmpeg + codecs | ~300 MB | full build: x264, x265, av1, drawtext, frei0r |
| Python 3.12 + numpy/PIL/torch-lite | ~600 MB | composer engine + image math |
| On-device LLM (Gemma-3n / Qwen 4B Q4) | ~2.5 GB | offline brain (optional download) |
| App + UI + voice models | ~300 MB | Kotlin app, Whisper-tiny for voice commands |
| **Total** | **~4.9 GB** | downloaded in modules, not in the APK |

APK itself stays ~40MB. Everything else is a **module manager** download on
first launch (wifi-only option, resumable, per-module opt-in).

---

## 3. ARCHITECTURE — FOUR LAYERS

```
┌─────────────────────────────────────────────────────┐
│ UI (Kotlin + Jetpack Compose, Material 3)           │
│   Chat · Timeline · Terminal · Files · Settings     │
├─────────────────────────────────────────────────────┤
│ BRIDGE (JNI / Chaquopy / local socket)              │
│   Kotlin ⇄ Python message bus, streaming tokens     │
├─────────────────────────────────────────────────────┤
│ AGENT CORE (Python)                                 │
│   planner → tool loop → memory → receipts           │
│   LLM: cloud API (user key) OR on-device llama.cpp  │
├─────────────────────────────────────────────────────┤
│ THE WORKSHOP (proot Debian + native libs)           │
│   bash · apt · ffmpeg · yt-dlp · composer.py        │
│   packs · sauce engine · watermark · web fetch      │
└─────────────────────────────────────────────────────┘
```

### Layer 4 is the crown jewel: THE WORKSHOP
A real Debian userland in proot (no root needed) — the same trick Termux uses,
but bundled our way, preloaded with OUR arsenal:

- `ffmpeg` full codec build (the sandbox's static build was crippled — no
  drawtext; on-device we ship the full thing)
- `yt-dlp` (auto-updated in-app — remember: stale build = fake "blocked")
- `python3` + numpy/PIL → **composer.py runs natively, unchanged**
- pack skills (MOTION_VELOCITY, IMPACT_EFFECTS, HEAVY_TRANSITIONS, COMPOSITING)
- sauce engine v1.4 (bloom/halation/leaks/grain/vignette)
- caption engine v1.5 (scramble/words/chars)
- `check` pre-flight validator
- busybox + curl + git + openssh + jq + imagemagick + sox
- **real `apt install`** for whatever we forgot

### Layer 3: AGENT CORE (the intelligence)
Ported from how this workspace actually works:

- **Planner**: user intent → edit blueprint (JSON timeline grammar — same
  schema as our composer projects, so everything we build here is compatible)
- **Tool loop**: bash, ffmpeg, fetch, search, file ops, render, check —
  each a declared tool with JSON schema (mirrors MCP shape, so Claude/Desktop
  interop later is free)
- **Memory**: three tiers — session scratch, project memory, and
  `RESOURCE_MINES.md`-style distilled knowledge (ships preloaded with
  everything we mined: tsukyio routes, YT fingerprinting, audio offset tricks)
- **Receipts**: every render emits a receipt JSON (sha, params, sources) —
  our discipline, baked in
- **Watermark**: Profile 1 spec, final op, non-negotiable, built into render path
- **LLM backends**: (a) user-supplied API key (OpenAI-compatible/Anthropic/
  Gemini/OpenRouter — their choice), streaming; (b) on-device Q4 model via
  llama.cpp for offline/private mode (slower, dumber, but *yours*)

### Layer 1: UI/UX

Five screens, bottom nav:

1. **CHAT** (home) — the agent. Streaming replies, tool-call cards that
   expand ("ran ffmpeg…", "downloaded 32 clips…"), inline video results,
   quick-reply chips ("darker", "faster cuts", "more grain")
2. **STUDIO** — timeline view of the current project: segment blocks,
   audio waveform, tap a segment → tweak (frames, grade, transition);
   renders preview thumbnails from composer captures
3. **TERMINAL** — raw workshop shell (proot bash) with session history;
   agent commands visible here live (transparency = trust)
4. **FILES** — project folders, source clips, receipts; share sheet out
5. **SETTINGS** — API keys, model downloads, module manager, watermark
   identity (default @jadestar_23 → user-settable), quality presets

Design language: dark, editorial, monospace accents (the receipts aesthetic),
accent color from the watermark brand. Big preview surface, controls recede.

---

## 4. THE BUILD/DEBUG LOOP (GitHub as the compiler)

- Repo: `jadestar-pocket` (private), GitHub-first like everything
- **GitHub Actions**: on every push → assemble debug APK (ubuntu runner,
  Android SDK, Gradle) → artifact upload
- User installs APK from Actions artifacts / Releases
- Crash/logs: in-app "copy debug log" → user pastes to me → I fix → push →
  new APK. Tight loop.
- Releases: signed APK per milestone, same Releases-only discipline

Phased rollout (each phase = installable APK):

- **P0 — Skeleton**: app shell, chat UI, settings, module manager downloads
  workshop rootfs, terminal runs bash. *Proof: `ffmpeg -version` on phone.*
- **P1 — Engine**: composer.py + packs running in workshop; render a project
  JSON from chat command; preview in Studio. *Proof: render 10s test on device.*
- **P2 — Agent**: tool loop + cloud LLM; natural-language → blueprint → render.
  *Proof: "make me a 15s dusk montage from these 5 clips" works end-to-end.*
- **P3 — Senses**: yt-dlp hunts, audio fingerprinting, reference analysis
  (the WSH workflow, on-device).
- **P4 — Offline brain**: llama.cpp on-device model, voice input (Whisper).
- **P5 — Polish**: transitions gallery, presets marketplace (JSON packs),
  per-project receipts viewer.

---

## 5. RISKS & HONEST LIMITS

- **Render speed**: phone SoCs do h264 fine (hardware encode via MediaCodec
  where possible); heavy numpy sauce will be slow on low-end — provide
  "preview" (720p, no grain) vs "master" split, like we already do
- **Battery/thermals**: long renders throttle; foreground service + thermal
  check + pause/resume renders
- **Storage**: module manager with per-module delete; warn at <8GB free
- **LLM cost**: cloud mode uses user's key, user's bill — show token counter
- **Play Store**: yt-dlp + ffmpeg full-codec + proot = sideload/GitHub
  distribution only. Fine — we're GitHub-first anyway.
- **ffmpeg-kit license**: use LGPL build config (no GPL filters) or Termux
  packages; keep receipts of license choices

---

## 6. FIRST SPRINT (what's in this scaffold)

- Gradle project (AGP 8.x, Kotlin, Compose, minSdk 26, targetSdk 35)
- Chat screen with streaming mock + tool-card component
- Settings screen (API key, module manager stub)
- Workshop bootstrapper (downloads rootfs manifest → extracts → proot shell)
- `agent/` Python core: tool registry + loop + composer invocation (real code,
  not pseudocode — same grammar as our repo composer)
- `.github/workflows/android.yml` — push → debug APK artifact
- This plan in `docs/PLAN.md`

Definition of done for scaffold: Actions build goes green, APK installs,
terminal screen prints `ffmpeg -version` from the bundled (or downloaded)
binary.
