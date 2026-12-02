# PUBLIC ANDROID RELEASE PLAYBOOK — From Private R&D Lab to Clean Open-Source App
_Saved: 2026-12-01 · Reference blueprint for launching a clean, standalone public Android version of EffectCraft ("0 → 10k stars" edition)._

---

## 1. Core Strategy: Separate the Private Lab from the Public Repo

Right now, your current Trio (`jadestar-pocket` + `effectcraft` + `jadecraft-relay`) is your **private R&D lab**, built so an AI agent in Arena/cloud can edit videos directly on your phone without you touching the UI.

When you are ready to release **EffectCraft for Android** to the public, **do NOT make your private lab repos public as-is**. Instead, create a **brand-new, dedicated public repository** (fresh fork of upstream `storytold/effectcraft`) with one clear mission: **a clean, open-source, desktop-grade Android port of EffectCraft for everyone**.

---

## 2. The 3-Layer Code Map (What Stays vs What Goes)

Everything inside your current Android port separates cleanly into **3 layers**:

### Layer 1 — Original Upstream EffectCraft (~99.5% of the repo) → **KEEP 100%**
- All 308 `wgpu` GPU shaders, 2D/3D compositor, keyframes/graph editor, masks, AE-style expressions, pure-Rust `craft-video` / `craft-audio` codecs, and `egui` UI.
- **Upstream's built-in local AI / Automation system (`crates/automation` + `control_server.rs`):** Keep this! It is part of original desktop EffectCraft (localhost `127.0.0.1` JSON-RPC / MCP, zero cloud tokens, zero personal info). Power users and developers love it.

### Layer 2 — Pure Android Engine & Parity Improvements → **COPY TO PUBLIC REPO**
All the hard Android engineering proved in your private lab belongs in the public app too:
- `crates/engine/src/system/sysinfo.rs` — `any(target_os = "linux", target_os = "android")` so EffectCraft reads `/proc/meminfo` and shrinks caches automatically before OOM.
- `apps/effectcraft-android/src/lib.rs` (minus `relay`) — Vulkan/GLES initialization, Desktop `wgpu_options` (`MemoryHints::MemoryUsage`, `SurfaceConfig::LOW_LATENCY`, `device_limits` up to `16384px`), `GpuFailureBridge` crash shield, `HEADLESS_MEDIA_CACHE` multi-stream decoder cap, `DirConfig` settings/autosave/recovery, `/system/fonts` + `/product/fonts` scanning, and `KEEP_SCREEN_ON` during active playback/renders.
- `apps/effectcraft-android/src/audio_out.rs` (`cpal` Android AAudio live preview sound).
- `apps/effectcraft-android/res/` — clean EffectCraft launcher mipmap icons & dark splash theme.
- Local-only crash logs (`diagnostics.rs` writing to local storage *only*, without auto-posting to any personal GitHub repo).

### Layer 3 — Personal "Arena ⇄ Phone" Frankenstein Bridge → **REMOVE COMPLETELY**
Only this thin personal bridge stays exclusively in your private lab and **never** enters the public repo:
- **Delete `apps/effectcraft-android/src/relay.rs`** (and remove `mod relay;` + `relay::spawn(...)` from `lib.rs`, plus `ureq` if unused).
- **Remove `apps/effectcraft-android/build.rs` token tracking** (`EC_RELAY_TOKEN`, `EC_RELAY_REPO`, `alianime064-ui/jadecraft-relay`).
- **Remove any `diagnostics.rs` GitHub Issue auto-upload** (never have public users' devices ping a personal repo).
- **Never copy `jadestar-pocket` personal files** (`@jadestar_23` watermark laws, anime edit receipts, `AGENT_SYNC/`, personal PATs, or your private release keystore).

---

## 3. Security & Clean-Slate Checklist (Before Making Anything Public)

- [ ] **Fresh Fork / Fresh Git History:** Start the public repo from a clean fork of `storytold/effectcraft` and copy only Layer 2 files in clean commits (so old commit history never contains personal repo names or test logs).
- [ ] **Zero Baked Tokens:** Verify `grep -rn "EC_RELAY\|ghp_\|github_pat_\|jadecraft\|jadestar" .` returns **zero matches** across the entire public repo and CI workflows.
- [ ] **Separate Public Keystore:** Generate a **brand-new signing keystore** exclusively for the public app (never reuse your private `EC_RELEASE_KEYSTORE_B64` across private and public builds).
- [ ] **Remove `INTERNET` Permission (Optional Trust Boost!):** Once `relay.rs` is removed, the public offline video editor doesn't even need `android.permission.INTERNET` in `Cargo.toml` — Android users love offline creative apps that ask for zero network permissions!
- [ ] **Keep Open-Source License & Credits Intact:** EffectCraft is dual-licensed **MIT OR Apache-2.0**, which legally permits public forks and distribution (including Play Store / GitHub Releases) as long as upstream `LICENSE*`, `NOTICE`, and `ATTRIBUTION.md` files remain intact.

---

## 4. The 5 Building Blocks Required so Normal Android Users Can Actually Edit

Because you drive your private build through the AI agent, touch UX didn't matter. For **real people editing manually on phones/tablets**, every great Android app needs **5 core pieces**:

### 1. Storage & System Bridge (OS Integration) — *Must-Have #1*
- **Native Android File Picker (SAF):** Wire `app.hooks` (`pick_files` / `file_dialog_async`) via JNI / Android `Intent.ACTION_OPEN_DOCUMENT` so tapping *File ▸ Import* opens Android's native photo/video/audio picker and copies or streams selected media cleanly.
- **Save / Export to Gallery (`Movies/EffectCraft`):** Wire export completion to Android `MediaStore` (or `ACTION_CREATE_DOCUMENT`) so rendered `.mp4` videos appear immediately in the user's Gallery, TikTok, YouTube, and Share Sheet without scary full-storage permissions.
- **System Share & Open-With:** Let users tap a video in their Gallery → *Share to EffectCraft*, or share a finished render straight out.

### 2. Touch-First UI / UX Mode — *Must-Have #2*
Keep the real desktop Rust engine and `egui` panels, and add a **Mobile Touch Ergonomics layer**:
- **DPI / UI Scale Preset:** Default `egui::Context::set_pixels_per_point` thoughtfully for phone screens + pinch-to-zoom on viewer and timeline.
- **Touch Gestures:** Long-press → right-click context menu; two-finger tap → Undo; three-finger tap → Redo; smooth single-finger timeline scrubbing & panel scrolling.
- **Safe-Area Insets (Camera Notch & Gesture Bar):** Pad top menu bar below the Android status bar/cutout and bottom timeline above the gesture navigation bar.
- **Soft Keyboard (IME) Integration:** Pop up the Android soft keyboard automatically whenever a user taps a text layer, rename box, or numeric value field, and wire Android Back-swipe to close popups/dialogs instead of instantly killing the app.

### 3. Android Lifecycle Survival — *Must-Have #3*
On desktop, windows stay open forever; on Android, phone calls, lock screens, and switching to WhatsApp happen constantly:
- **Instant Pause Auto-Save:** On `SaveState` / `Pause` lifecycle events, flush project state to disk immediately so nothing is ever lost if Android reclaims RAM while backgrounded.
- **Foreground Render Service (Notification Progress Bar):** When Render Queue exports a video, start an Android Foreground Service showing *"Rendering MP4 — 64%"* in the notification shade so the user can switch apps without Android killing the export.
- **Thermal & Battery Politeness:** Pause or throttle `egui` repaints when idle (don't burn 120fps GPU when nothing on screen is moving).

### 4. Audio & Hardware Encode Speed — *Must-Have #4*
- **Live Timeline Audio (`cpal` / AAudio):** Users editing music/YT/anime cuts by hand must hear frame-accurate audio while scrubbing and playing.
- **Hardware Video Encoding (`MediaCodec` — Phase 2 Speedup):** Pure-Rust `craft-video` works everywhere out of the box; adding an optional Android `MediaCodec` hardware H.264/HEVC encoder path later will make exports ~5× faster and much cooler on mid-range phones.

### 5. Clean GitHub Repo Presentation ("Wow, Mobile EffectCraft!" Look)
Mirror `storytold/effectcraft`'s clean, professional structure so visitors immediately trust and star it:
- **Hero `README.md`:** Crisp banner + 15-second screen-recorded GIF of real GPU shader/keyframe editing running at 60fps on an Android phone/tablet + one-tap **Download Latest APK** button pointing to GitHub Releases.
- **Honest Credit Up Top:** Clear line crediting upstream [`storytold/effectcraft`](https://github.com/storytold/effectcraft) and explaining what the Android port adds (Vulkan mobile shell, touch gestures, Android MediaStore/SAF, AAudio).
- **Automated Public CI (`.github/workflows/ci.yml`):** Clean workflow building `arm64-v8a` (phones) + `x86_64` (emulators/Chromebooks) APKs on every tagged release (`v0.26.0-android.1`, etc.) with SHA-256 checksums.
- **Device Compatibility Table:** Clear min requirements (Android 8.0+, 6GB+ RAM recommended, Vulkan 1.1+ GPU).

---

## 5. Recommended Order When You Decide to Launch It

1. **Finish proving the engine in your private lab first** (Stage D & E: RAM manager, GPU `MemoryUsage`, audio preview, stable renders). Every engine fix here transfers 1:1.
2. **Create the fresh public fork** from upstream `storytold/effectcraft` and port **only Layer 2** (zero `relay.rs`, zero tokens).
3. **Build the Android OS Shell upgrades** (SAF File Picker + Save to Gallery + Safe-Area Insets + Soft Keyboard + Touch Long-Press/Pinch).
4. **Record a real 60fps demo on your phone**, polish `README.md`, publish `v0.1.0` APK on GitHub Releases (and F-Droid / IzzyOnDroid / Play Store if desired), and share!
