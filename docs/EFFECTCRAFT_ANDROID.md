# EffectCraft → Android Port — Investigation & Architecture
## 2026-11-29 · recon against storytold/effectcraft @ main (v0.26.0)

## TL;DR

The user's architecture is not just feasible — **EffectCraft was practically designed for it.**
Two upstream facts change everything:

1. **`crates/automation` — "Makes EffectCraft drivable by AI agents."** A hand-rolled
   MCP server (JSON-RPC 2.0 over stdio), a **bridge that drives a running app over a
   localhost JSON-lines control channel** (`effectcraft --control 9877`), and a shared
   tool catalogue (tools.rs, 1129 lines). The agent-control layer the plan asked
   "can we create?" — **already exists upstream. We don't build it, we inherit it.**
2. **Pure Rust, zero ffmpeg.** Media decode is `craft-video` — pure-Rust h264/HEVC/VP9/
   VP8/AV1/ProRes/DNxHD/MPEG2/FFV1/APV decoders. No native C codecs to port.
   GPU effects are `wgpu` (308 effects), which supports Android (Vulkan/GLES3).
   UI is `egui` via `eframe` — cross-platform, already runs **in the browser**
   (apps/effectcraft-web), proving platform abstraction.

License MIT/Apache-2.0 — cloning and porting is explicitly legal (keep NOTICE/
attribution).

---

## Answers to the investigation questions

### Q: How feasible is cloning EffectCraft faithfully?
We don't re-implement it — we **fork and cross-compile**. Faithfulness is automatic:
same UI code (egui), same engine, same effects, same keyframe/graph editors. The
desktop UI *is* the Android UI, pixel-for-pixel, because it's the same Rust code
drawing it. The only new code is the OS shell around it.

### Q: What's required to port architecture/render/UI to Android?
- **Rust → Android**: `aarch64-linux-android` NDK target, standard.
- **GPU**: wgpu → Vulkan (or GLES3 fallback). Phone GPU does real work.
- **UI shell**: `eframe` has no official Android backend → we write a thin
  `winit(android-activity) + wgpu + egui` shell (~1–2k lines; known pattern, egui
  Android examples exist). All EffectCraft UI code (crates/ui-egui) compiles
  unchanged on top of it. **This shell is the main porting effort.**
- **Media**: pure-Rust decoders compile as-is. Encode: reuse their export crate;
  hardware MediaCodec path is a later optimization.
- **Input**: egui maps touch → pointer events. Desktop UX survives; we may add
  pinch-zoom canvas + long-press right-click as *optional* touch affordances
  (additive, not a redesign).

### Q: How can the AI agent control the app on the phone?
Via the upstream automation layer, embedded in-process:

```
JADE chat UI (Kotlin)                      EffectCraft Android app
  └─ agent core (python/rust)  ──JSON-RPC──▶ automation::McpServer
        (in-app, localhost socket               └─ in-process Session
         or direct FFI)                            ├─ timeline/clips/effects/
        ── same protocol as                       │  keyframes/masks/render
           `effectcraft --control 9877` ──────────┘
```

The agent gets every capability the tool catalogue exposes (timeline, layers,
effects, keyframes, expressions, render queue) — plus screenshots/UI-input via
the bridge mode. **The phone's CPU/GPU/RAM/storage do all the work.**

### Q: Android-specific limitations & mitigations
| Limit | Mitigation |
|---|---|
| RAM (8GB typical) | memcap crate already exists upstream; preview at 1/2 res; swap projects |
| Thermals on long renders | render queue in foreground service, pause/resume, thermal API throttle |
| Scoped storage | app-private dir + SAF picker for import/export |
| No ffmpeg | not needed (pure-Rust codecs); yt-dlp lives in our Workshop layer |
| Screen size | egui zoom factor + scrollable panels; faithful ≠ frozen at 100% DPI |
| eframe Android gap | our winit shell (Stage B) |

### Q: Stages
- **Stage A — Engine spike (1–2 sessions):** cross-compile `effectcraft-cli`
  headless to aarch64 in GitHub Actions (NDK), run a headless render on the
  phone via our Terminal. *Proof: an MP4 rendered by EffectCraft on-device.*
- **Stage B — GUI shell:** winit/android-activity + wgpu + egui host; load
  ui-egui; package APK (Gradle + JNI .so). *Proof: the full desktop UI on phone.*
- **Stage C — Agent bridge:** embed MCP server; JADE chat → JSON-RPC → Session.
  *Proof: "add a glow to layer 1, keyframe it" from chat, done by the app.*
- **Stage D — Production path:** MediaCodec hw encode, SAF import/export,
  thermal-aware render queue.
- **Stage E — Polish:** presets, receipts integration, watermark Profile 1 as a
  render-final-op node (our law, enforced in pipeline).

### Where JADESTAR Pocket fits
The Kotlin app we've built becomes the **command deck**: chat brain + terminal +
files + settings — and the EffectCraft Android app is the **workstation**.
One app or two (decide at Stage C; two apps communicating over localhost keeps
upstream merges easy, one app keeps UX simple).

### Honest risk list
- Stage B shell is real work (winit Android lifecycle, surface re-creation,
  IME/keyboard). Biggest single risk; bounded by known egui-on-Android examples.
- EffectCraft is young ("usable", moving fast) — pin a rev, merge upstream
  deliberately.
- Desktop-mouse UX on touch: workable, not perfect; affordances optional.
- Big projects will thermally throttle phones — fine for our edit sizes
  (30–60s, ~1k frames).

### Recommendation
**Adopt.** This replaces JADESTAR Pocket's "build our own engine forever" track
with "stand on a 308-effect Rust studio we can legally fork." P0.2 work isn't
wasted: chat/settings/terminal/skills become the command deck, and the Workshop
(yt-dlp, hunting, python) stays as the material-hunting layer EffectCraft lacks.

Stage A spike first: it answers "does the engine even run on your phone" for
near-zero cost before any GUI work.
