# UPDATE GOALS & ROADMAP

## 🚀 CURRENT UPDATE: Stage D Update (Stability, Large Heap & Render Queue)

### Expected Goals for this Update:
- [x] **Large Heap & Hardware Acceleration**: Enabled `large_heap = true` and `hardware_accelerated = true` in `apps/effectcraft-android/Cargo.toml` (commit `263030ea`) to prevent Android OOM kills.
- [ ] **Bounded Video Frame Decoder Cache**: Add mobile-aware LRU frame caching in `craft-video`/`engine` to prevent memory spikes when scrubbing multi-track timelines.
- [ ] **On-Device MP4 Render Queue Automation**: Automated `renderQueue.add` + `renderQueue.render` script to export genuine MP4 masters from Android GPU and auto-upload via Relay.
- [ ] **Startup Project Auto-Recovery**: Automatically check for and restore `LOTM_PROJECT.ec` on startup so timeline state persists across app relaunches.
- [ ] **Full E2E Phone-Rendered Master Verification**: Render the complete Lord of the Mysteries edit on-device, verify bitstream, and deliver genuine phone-rendered MP4.

---

## 📦 COMPLETED UPDATES ARCHIVE
*(When all goals for an update are finished and released, they move here and a fresh batch of expected goals is set for the next update).*

### Stage C Update — Autonomous Media Bridge & Hardening (2026-12-01)
- [x] 100-comment cliff pagination fix in `relay.rs`.
- [x] Crash-loop replay prevention via persisted `relay_state`.
- [x] 600s heavy rendering / network timeouts.
- [x] Media/font downloader with 3x retry, `.part` atomic rename, project directory routing, and dynamic font hot-loading.
- [x] System CJK font scanner (`/system/fonts`, `/product/fonts`) and `KEEP_SCREEN_ON` flag.
- [x] Purge legacy PRoot/Debian wrapper files and obsolete releases.
