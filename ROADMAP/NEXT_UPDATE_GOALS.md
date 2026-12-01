# ROADMAP & GOALS FOR UPDATES

## 🎯 Target Update: v0.27.0 — Stage D Stability & Render Queue Automation

| Priority | Goal / Feature | Status | Description |
| :--- | :--- | :--- | :--- |
| **P0** | **Android Large Heap & HW Acceleration** | `[x] FINISHED` (2026-12-01) | Added `large_heap = true` and `hardware_accelerated = true` in `apps/effectcraft-android/Cargo.toml` (commit `263030ea`) to expand app memory limit to 512MB–1GB. |
| **P1** | **Bounded Video Frame Decoder Cache** | `[ ] READY FOR EXECUTION` | Limit concurrent H.264 video decoding cache on Android to prevent OOM spikes during multi-track timeline playback. |
| **P2** | **On-Device MP4 Render Queue Automation** | `[ ] READY FOR EXECUTION` | Implement autonomous `renderQueue.add` + `renderQueue.render` job with progress reporting via Relay and automatic release upload. |
| **P3** | **Startup Project Auto-Recovery** | `[ ] READY FOR EXECUTION` | When EffectCraft launches on Android, automatically check for and restore the latest active project (`LOTM_PROJECT.ec`) if present. |
| **P4** | **E2E Phone-Rendered Master Verification** | `[ ] READY FOR EXECUTION` | Run complete end-to-end on-device render of Lord of the Mysteries and verify genuine MP4 bitstream from Android hardware. |

---

## 📋 Lifecycle & Management Doctrine
1. Goals are tackled strictly in order of priority (P0 → P1 → P2 → P3 → P4).
2. When a goal is implemented and verified on hardware, mark its status as `[x] FINISHED (YYYY-MM-DD)`.
3. Once all goals in a version are complete, archive the release log and initialize the next version targets.
