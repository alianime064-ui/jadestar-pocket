# Public Android Release Bundle (`public-release/`)

This folder contains everything needed to assemble, verify, and publish the standalone **public open-source EffectCraft for Android** repository — completely isolated from the private 3-repo workstation (`jadestar-pocket`, `effectcraft`, `jadecraft-relay`).

## Contents

- `bootstrap_public_repo.sh` — Clones upstream `storytold/effectcraft` (`cda0d04`), strips `docs/brand/` (as required by upstream's `LICENSE-brand.txt` for modified distributions), replaces internal CI workflows, overlays `overlay/`, initializes a fresh 1-commit `main` branch with zero private commit history, and runs `verify_clean_slate.sh`.
- `verify_clean_slate.sh` — Automated audit checking licence files (`LICENSE-MIT`, `LICENSE-APACHE`, `NOTICE`, `ATTRIBUTION.md`), trademark removal (`docs/brand/`), zero `INTERNET` permission, zero `relay.rs`/`ureq`, and zero private tokens or project strings.
- `overlay/`
  - `apps/effectcraft-android/` — Standalone public Android crate (`org.effectcraft.android`):
    - `lib.rs` — `eframe` Vulkan/GLES host, RAM-aware cache budgets, WASM plug-ins, startup/demo/recovery flow
    - `file_dialogs.rs` — Non-blocking touch file & media picker (`Hooks::file_dialog_async`)
    - `permissions.rs` — JNI runtime media permissions (`READ_MEDIA_VIDEO` / `IMAGES` / `AUDIO`)
    - `gallery.rs` — JNI `MediaStore` publisher (`Movies/EffectCraft/`, `Pictures/EffectCraft/`, `Music/EffectCraft/`)
    - `touch.rs` — Stationary hold → right-click context menu, 2-finger tap Undo, 3-finger tap Redo
    - `ime.rs` & `safe_area.rs` — Soft keyboard show/hide & cutout/keyboard safe-area insets
    - `diagnostics.rs` — Local-only `Crash & Bug Reporting System (Opt-in Diagnostics)`
    - `audio_out.rs` & `control_server.rs` — `cpal` live audio & opt-in `127.0.0.1` loopback control
  - `crates/engine/src/system/sysinfo.rs` — Android `/proc/meminfo`, `mountinfo`, SoC, and OS reporting
  - `apps/effectcraft-cli/Cargo.toml` — Android target dependency support
  - `scripts/android/` — Cross-platform NDK clang & linker wrappers (`ndk-env.sh`, `ndk-link.sh`)
  - `README.md`, `docs/android.md`, `CONTRIBUTING.md`, `SECURITY.md` — Human-authored open-source documentation
  - `.github/workflows/android-release.yml` — Public CI & GitHub Releases APK workflow

## Publishing to a brand-new public GitHub repository (for TelChat / Operator)

```sh
# 1. Generate the clean public repository from this branch
./public-release/bootstrap_public_repo.sh /tmp/effectcraft-android

# 2. Create the new public GitHub repository and push the clean single-commit main branch
cd /tmp/effectcraft-android
gh repo create effectcraft-android --public --source=. --remote=origin --push \
  --description "EffectCraft on Android — layer-based compositing, motion graphics and VFX on Vulkan"

# 3. Tag v0.26.0-android.1 to trigger the public APK release build automatically
git tag v0.26.0-android.1
git push origin v0.26.0-android.1
```

Optional signing secrets on the new public repository (use a **dedicated** keystore, never reuse private keys):

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`
