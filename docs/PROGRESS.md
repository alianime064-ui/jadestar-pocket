# EffectCraft Android Port — FULL PROGRESS BIBLE (LIVING DOCUMENT)
_Last updated: 2026-11-30 ~17:15 UTC. Read this first in any new chat. Everything needed to continue is here._

## 0. TL;DR — where we are
EffectCraft (upstream: storytold/effectcraft) is ported to Android and running on the user's phone.
**Stage C is DONE**: the agent drives the app on the phone end-to-end (create comps, layers, effects, render frames, pull screenshots back) via a GitHub-issue relay. Icon + splash (upstream unicorn art) shipped. Current work: planning a remake of montori's "HEADLOCK — Death Note" AMV; user picking an anime (suggested: Tokyo Ghoul, AoT, Monster, Berserk, Vinland Saga).

## 1. Accounts, tokens, repos
- GitHub user: `alianime064-ui`
- **Classic PAT**: stored at `/home/user/.ec_gh_token` (600 perms). Also inside `/tmp/ec-fork/.git/config` (ephemeral). If lost, user must mint a new one (repo scope) — TELL THE USER, don't guess.
- Repos:
  - `alianime064-ui/effectcraft` (PUBLIC fork of upstream). Android app code lives here: `apps/effectcraft-android/`.
  - `alianime064-ui/jadestar-pocket` (private). CI workflows + pocket wrapper app. Workflow file `.github/workflows/android.yml`, dispatch id **434837225**.
  - `alianime064-ui/jadecraft-relay` (PRIVATE). Agent↔phone command relay. Issue **#1 "COMMAND CHANNEL"** carries `{"cmd":…}` / `{"reply":…}` comments. Release tag `artifacts` holds phone-uploaded files (PNGs).
- GitHub Actions secret `EC_RELAY_TOKEN` = the PAT, set on **jadestar-pocket** (baked into APK at build time via `option_env!`).
- Release keystore: backup in `/home/user/ec-apk/` + password at `/home/user/.ec_ks_pass`; CI secrets `EC_RELEASE_KEYSTORE_B64`, `EC_RELEASE_KEYSTORE_PASSWORD` on jadestar-pocket. Never regenerate — updates must keep the same signature.
- Appetize (cloud emulator): token exists but **dead end, do not retry** (see §8).

## 2. The shipped APK
- Download URL (always newest): `https://github.com/alianime064-ui/effectcraft/releases/download/android-stageB/effectcraft-android.apk`
- Current build = **Stage C + icon/splash**: 49,185,757 B, sha256 starts `3b408da324656eaf`, built by run **46464875727**, artifact id in that run. Contains: relay (token baked), control server, unicorn icon mipmaps, dark splash theme.
- Package id `ai.storyteller.effectcraft`, minSdk 26, targetSdk 34, arm64 release. Renderer: wgpu Vulkan+GL. Same versionCode each build (updates allowed; signature constant).
- Local copies: `/home/user/ec-apk/effectcraft-android-stageC.apk` (relay-only build) and `effectcraft-android-stageC-icon.apk` (current).

## 3. Relay protocol (agent ↔ phone) — THE KEY MECHANISM
- Phone polls GitHub issue #1 comments every 5 s (in `apps/effectcraft-android/src/relay.rs`).
- Agent posts a comment: `{"cmd": {"id":"<12hex>","method":"<control method>","params":{…}}}` optionally with `"upload": ["abs path on phone", …]`.
- Phone forwards `cmd` to the in-app control server (JSON-lines TCP on **127.0.0.1:9877**, always on), executes on UI thread, posts reply comment: `{"reply":{"id":…,"response":{…},"uploads":[{"name","url"}]}}`.
- Ping: `{"cmd":{"id":…,"relay":"ping"}}` → pong without touching the engine (checks relay liveness).
- **render.frame special-case**: phone rewrites relative `path` into its data dir (`files/relay_shots/`), forces write, strips base64, then auto-uploads the PNG to the `artifacts` release. The `browser_download_url` 404s for private-repo assets — download via assets API: `GET /repos/…/releases/tags/artifacts`, find asset by name, GET asset `url` with `Accept: application/octet-stream`.
- Replies with inline base64 `png` > 4000 chars are scrubbed (note left instead) — always use the path+upload flow.
- State file `files/relay_state` on phone = last processed comment id (no replay on restart).
- **Agent-side client: `/home/user/ec-test/relay.py`** — CLI: `relay.py ping` · `relay.py cmd <method> '<json params>' [--upload p…]` · `relay.py shot [max_side]`. Importable: `send(method, params)`, `ping()`, `shot()`.

## 4. Control protocol (what the phone executes)
From upstream `docs/control-protocol.md`. TCP 127.0.0.1 JSON-lines: request `{"id","method","params"}` → reply `{"id","ok","result"|"error"}`.
Key methods: `engine.execute` (runs ANY engine command: `{id:"comp.new", params:{…}}`, `layer.newText`, `effect.apply`, keyframes, etc.), `command.list`/`command.describe` (discover commands+params), `render.frame {comp?,time?,max_side?,path?,base64?,write?}`, queries: `project.summary`, `comp.info`, `layer.tree`, `prop.get`, `editor.state`, `app.capabilities`, `jobs.list`, `ui.menu.list`/`ui.menu.invoke`.
Proven sequence: `comp.new` → `layer.newText {text,size,position}` → `effect.apply {effect:"ec.stylize.glow"}` → `render.frame`.
**EffectCraft does NOT run AE plugins or open .aep** (official docs). Expressions use the AE object model (wiggle, loopOut, thisComp…); effect/param names mirror AE.

## 5. Source changes (all pushed to `alianime064-ui/effectcraft`)
Commits after fork sync (newest last):
- android shell fixes lineage (Stage B): android_logger, Vulkan|GL backends, `std::process::exit` after run_native, keystore CI.
- `8356b5ac` Stage C: ported `apps/effectcraft/src/control_server.rs` → `apps/effectcraft-android/src/control_server.rs` (tests trimmed); new `relay.rs`; `lib.rs` wires `control_server::start(9877, cc.egui_ctx)` + `app.with_control(rx)` + `relay::spawn(internal_data_path)`; Cargo.toml adds `egui`, `serde_json`, `ureq = { version = "3", features = ["json"] }` (target cfg not wasm32). INTERNET permission present.
- `aeeb4dda` ureq features fix (no `tls-rustls`; rustls is default).
- `54145d82` relay: render.frame path rewrite + auto-upload.
- `9346bbb2` icon/splash: `res/mipmap-{mdpi…xxxhdpi}/ic_launcher.png` (48/72/96/144/192 from `assets/app-icon/effectcraft-1024.png`), `res/drawable-nodpi/splash_icon.png` (512), `res/drawable/splash.xml` (layer-list bg+centered icon), `res/values/{colors,styles}.xml` (`splash_bg` #FF141419, style `EffectCraftSplash` parent `android:Theme.Material.NoActionBar.Fullscreen` + `windowSplashScreenBackground`). Cargo.toml: `resources = "res"`, `[package.metadata.android.application] icon/theme`. NOTE: `fullscreen = true` key was a no-op (not a cargo-apk field) — removed; theme handles it.
- jadestar-pocket `1228580`: workflow passes `EC_RELAY_TOKEN` env into arm64 build step.
cargo-apk in CI: **v0.10.0** (`cargo install cargo-apk --locked`), ndk-build 0.10, plain aapt (v1) — legacy PNG icons only (adaptive-icon XML untested). NDK 27.2.12479018, build-tools 34.

## 6. CI build & release procedure (do exactly this)
1. Push fork changes. 2. Dispatch: `POST /repos/alianime064-ui/jadestar-pocket/actions/workflows/434837225/dispatches {"ref":"main"}`. NOTE: workflow also triggers on push to pocket main — avoid duplicate runs (cancel one via `POST …/runs/<id>/cancel`).
3. arm64 job ~6 min warm cache / ~45 min cold. x86_64 job (`effectcraft-apk-x86-test`) is Appetize-era baggage; its runner-provisioning flake can fail the run — arm64 `effectcraft-apk` success is all that matters.
4. Get artifact: `GET …/runs/<id>/artifacts` → `effectcraft-android-apk` → `GET …/artifacts/<id>/zip` (follow redirect manually, no auth on redirect).
5. Publish: for repo `alianime064-ui/effectcraft` release **463236951** and `jadestar-pocket` release **462896986** (tag `android-stageB` / `effectcraft-stageB`): DELETE old `effectcraft-android.apk` asset, POST bytes to `https://uploads.github.com/repos/<repo>/releases/<id>/assets?name=effectcraft-android.apk`.

## 7. Local Xvfb test rig (`/home/user/ec-test/`)
- `start-control.sh`: pkill → Xvfb :99 → `./effectcraft --control 9877` (desktop binary re-downloaded from artifact 15386434100 / run 46433212219 — 150 MB, NOT persisted across sandbox restarts).
- Sandbox restart wipes apt + /tmp: reinstall `xvfb xdotool mesa-vulkan-drivers libgl1-mesa-dri libasound2t64 imagemagick libxkbcommon-x11-0` (app panics without libxkbcommon-x11-0), re-clone repos with PAT (`x-access-token:<PAT>@github.com/…`).
- `shots/`: agent-glow.png (first Xvfb render), phone-first.png (FIRST PHONE RENDER: "HELLO FROM THE AGENT" + glow), splash-preview.png.
- No `nc` in sandbox — use python sockets for TCP.

## 8. Dead ends (do NOT retry)
- **CJK fonts on Android egui (2026-11-30)**: raw Kanji text (`領域展開`) shows `NO GLYPH` fallback on device because egui default font lacks CJK tables. Fix: use Romaji (`RYŌIKI TENKAI`), English (`HOLLOW TECHNIQUE: PURPLE`), or import SVG/PNG graphics for Japanese calligraphy.
- **YouTube from the sandbox (2026-11-30)**: IP-level bot wall on datacenter IPs — nightly yt-dlp 2026.11.24.232653 + all player clients (default/android/tv/web_safari/android_vr/mweb/tv_simply) all hit "Sign in to confirm you're not a bot". Invidious instances 403, cobalt API needs JWT. **Workaround: user downloads on the phone (cobalt.tools in browser) and attaches the file or drops it in Google Drive (connector on).** Future: phone-side yt-dlp in the pocket workshop.
- **Appetize + wgpu**: Vulkan no adapters; GLES eglCreateWindowSurface BadAlloc; arm64 & x86_64, Android 15/17. Their emulator GPU translator is incompatible. Future option if needed: Firebase Test Lab.
- Private-repo `browser_download_url` 404s — use assets API (see §3).
- ureq feature `tls-rustls` doesn't exist (builds fail) — `rustls` is in defaults.
- Old traps: glibc (use ubuntu-22.04), `pkill -x`, pipefail, fork Actions disabled by default, cargo-apk signing env vars (`CARGO_APK_RELEASE_KEYSTORE[_PASSWORD]`), `#[unsafe(no_mangle)]` on android_main, crates.io API needs UA header.

## 9. User decisions & standing constraints
- **DELIVERY STORAGE LAW (user, 2026-11-30): Master edits are NEVER kept only in the temporary workspace. Always publish finished master edits to GitHub Releases (in repo releases) and/or upload directly to Google Drive.**
- **CONSENSUS FIRST (user, 2026-11-30): During discussions or when the user sends an idea/message, DO NOT execute or apply actions until we explicitly agree on it.**
- **DOCUMENTATION LAW (user, 2026-11-30): every problem we fix → save HOW we fixed it. Every discovery — intentional or accidental → save it too. Document whatever needs documenting, with the explanations a fresh agent needs. This file is the externalized brain: it serves the current chat (context relief), new chats (instant onboarding), and the user (nothing lost).**
- Keep name/branding **EffectCraft** (no rename, not launching publicly).
- **No UI/UX redesign** — desktop UI as-is on phone; user verified all panels reachable by dragging; agent doesn't care (control channel bypasses UI). Status-bar overlap fix deferred.
- Icon/splash: upstream unicorn art shipped; user may send own art later → regenerate mipmaps from their PNG, push, rebuild (easy).
- **The point of everything: agent does edits on the user's phone; user only directs.** Prioritize agent capability over polish.
- User's long chat messages get CUT OFF — keep replies SHORT.
- Relay requires the app open in foreground.

## 10. Current creative task
Remake of montori's "HEADLOCK — Death Note (+PF)" (youtu.be/bzCdhxVV3fI): 59 s, Imogen Heap "Headlock" violin cover, hand-animated manga panels, Light monologue, dark psychological slow-burn. User wants another anime. Suggested: Tokyo Ghoul (top pick), AoT, Monster, Berserk, Vinland Saga. AWAITING user's pick. Next: download ref video (yt-dlp), extract frames, analyze beat structure/effects, then build the edit on the phone via relay.

## 11. Related docs in this repo
- `docs/PLAN.md` — the master plan (vision, layers, build loop)
- `docs/EFFECTCRAFT_ANDROID.md` — port investigation & architecture recon
- This file (`docs/PROGRESS.md`) — operational state: tokens, procedures, dead ends, current task. UPDATE IT whenever anything changes.

## 12. REPO MAP (declared 2026-11-30, user-verified)
1. `jadestar-editing-continuity-a91f` (private, Aug→Nov 29 2026) = THE OLD STUDIO. Original continuity vault + CI factory (57 workflows, STUDIO/SYSTEM/APP/DELIVERIES). Retired museum; its DNA (skills, laws, receipts) lives on in pocket.
2. `jadestar-pocket` (private) = THE BRAIN. Created for the on-device JADESTAR Pocket agent app (Kotlin + proot + agent/jade_core.py + assets/skills). After the EffectCraft pivot it also became the CI build factory + living memory (this file).
3. `effectcraft` (public fork of storytold/effectcraft) = THE STUDIO. App code + Android port; what runs on the phone.
4. `jadecraft-relay` (private) = THE MAILBOX. Issue #1 command channel agent↔phone + `artifacts` release for phone-uploaded files.
Lineage: cloud studio → on-device pocket app → EffectCraft as engine → fork + relay close the loop.

## 13. NEW-CHAT BOOTSTRAP (the magic sentence)
User says in any new chat: **"Read the trio: docs/PROGRESS.md in jadestar-pocket — that's our memory. Here's my GitHub PAT: <token>."**
- The PAT is REQUIRED (pocket + relay are private). If the Arena workspace carried over, it's already at `/home/user/.ec_gh_token` — check there first; only ask the user if missing.
- After reading this file the agent knows: the 4-repo map, relay protocol, CI procedure, tokens/secrets, dead ends, user constraints, and the current creative task.
- Then verify liveness: `python3 /home/user/ec-test/relay.py ping` (needs §7 setup if sandbox is fresh) or simply post a `{"cmd":{"relay":"ping"}}` comment on relay issue #1 and watch for pong.


## 14. TWO-STAGE WORKFLOW & ASPECT RATIO LAW (2026-11-30)
1. **The 2-Stage Architecture**:
   - **Stage 1 (Plan & Gather)**: Concept, audio lock, automated clip hunt (aniclips/sakuga), wide-shot inspection, contact sheet audits.
   - **Stage 2 (Build & Deliver)**: Timeline assembly, sauce stack, Anastasia `@jadestar_23` watermark, in-app device verification, release delivery + receipts.
2. **Aspect Ratio Law (User Direct)**: **Cinematic Wide only** (16:9 native anime presentation or 2.35:1 letterbox). Strictly NO 9:16 vertical TikTok crops.
3. **App Lifecycle**: App must be in the **FOREGROUND** (screen on) during live relay execution.
