# STANDING OPERATIONAL & INTEGRITY RULES

## 🏛️ Core Axioms

### 1. Absolute Truth & Zero Substitution (Anti-Simulation Law)
- **Never substitute sandbox files for on-device deliverables**: An on-device deliverable (APK, PNG render, MP4 export) MUST originate from the Android hardware via the Relay thread and possess verifiable on-device timestamps.
- **State reality explicitly**: If an edit, export, or render was NOT completed on the mobile app, say so immediately and explain why (e.g. memory pressure, OS kill, timeout, unhandled error). Never fake, pretend, or rush ahead with a placeholder.

### 2. Interruption & Crash Transparency
- **Detect and report interruptions immediately**: When communication with the mobile app drops (no relay reply within expected window, app closed by OS, phone sleep), report the exact interruption point to the user.
- **Root-Cause Analysis Before Action**: Analyze whether the interruption was caused by Out-Of-Memory (OOM), panic, EGL context loss, or command flooding before attempting a retry.

### 3. Verification & Receipt Discipline
- Every claimed on-device milestone must have:
  1. A Relay command ID and matching on-device response ID.
  2. Concrete physical metrics (`fps`, `renderMs`, `bytes`, `path`).
  3. Upload verification if media/frames were exported.

### 4. Workspace Cleanliness Law
- The workspace is rented capacity.
- Do not accumulate stale proof MP4s, temporary image sheets, or scratch cuts in `/home/user`.
- Permanent assets belong in Git and GitHub Releases. Transient scratch files are purged after use.

---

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
