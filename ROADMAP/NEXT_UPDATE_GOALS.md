# UPDATE GOALS & ROADMAP

## 🚀 CURRENT UPDATE: Stage D Update (Desktop Parity, RAM Shrinker, Vulkan Reclaim & Live Audio)

### Expected Goals for this Update:
- [x] **Goal 1 (sysinfo.rs Android /proc/meminfo)**: Update `crates/engine/src/system/sysinfo.rs` from `#[cfg(target_os = "linux")]` to `#[cfg(any(target_os = "linux", target_os = "android"))]` across `memory()`, `disk_space()`, and `is_memory_backed()`. Unlocks `/proc/meminfo` reading on Android so EffectCraft's low-memory cache shrinker activates natively.
- [x] **Goal 2 (Built-in HEADLESS_MEDIA_CACHE Decoder Cap)**: Wire `session.footage_cap = Some(usize::try_from(effectcraft_engine::prefs::HEADLESS_MEDIA_CACHE).unwrap_or(usize::MAX));` and `session.take_memory_reading(...)` in `apps/effectcraft-android/src/lib.rs` to bound H.264 frame allocations.
- [x] **Goal 3 (Vulkan Memory Tuning & GpuFailureBridge)**: Configure `eframe` with `wgpu::MemoryHints::MemoryUsage`, `SurfaceConfig::LOW_LATENCY` (1 frame in flight), `device_limits(adapter.limits())`, and `GpuFailureBridge` to immediately return freed GPU memory to unified mobile RAM and shield against driver crashes.
- [x] **Goal 4 (Generic Project Auto-Recovery & Settings Parity)**: Wire `session.config = Some(Arc::new(DirConfig::new(profile_dir)))`, `session.load_settings()`, and an active project tracker pointer (`active_project.txt`) in `data_dir` for generic auto-reopen across relaunches without hardcoded names. Enable clipboard, IME reset hooks, engine logging, and WASM plugins scan.
- [x] **Goal 5 (Live Timeline Audio Preview via cpal/AAudio)**: Port `audio_out.rs` into `apps/effectcraft-android` using `cpal` AAudio backend so live timeline playback on mobile plays audio through device speakers.

---

## 📦 COMPLETED UPDATES ARCHIVE
### Stage C Update — Autonomous Media Bridge & Hardening (2026-12-01)
- [x] 100-comment cliff pagination fix in `relay.rs`.
- [x] Crash-loop replay prevention via persisted `relay_state`.
- [x] 600s heavy rendering / network timeouts.
- [x] Media/font downloader with 3x retry, `.part` atomic rename, project directory routing, and dynamic font hot-loading.
- [x] System CJK font scanner (`/system/fonts`, `/product/fonts`) and `KEEP_SCREEN_ON` flag.
- [x] Purge legacy PRoot/Debian wrapper files and obsolete releases.
