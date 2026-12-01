# 06. CHRONOLOGICAL LOG & DELIVERIES

## 📅 Milestones & Production Releases

### 🚀 Stage C — Autonomous Media Bridge & Hardening (2026-12-01)
- **Repo**: `alianime064-ui/effectcraft` & `alianime064-ui/jadestar-pocket`
- **Release**: `effectcraft-stageC-bridge` (APK: `effectcraft-android.apk`, 49.2 MB)
- **Key Deliverables**:
  1. Native GitHub Relay Thread (`apps/effectcraft-android/src/relay.rs`): Bidirectional polling over GitHub Issues mailbox with auto-download and auto-upload.
  2. Local Control Server (`apps/effectcraft-android/src/control_server.rs`): Non-blocking localhost JSON-RPC server listening on `127.0.0.1:9877`.
  3. GitHub API Format Fix: Resolved HTTP 422 by encapsulating all issue comment replies in `{"body": ...}` JSON strings.
  4. On-Device Diagnostics Engine (`apps/effectcraft-android/src/diagnostics.rs`): Panic hook, backtrace capture, ring-buffered breadcrumbs, and automated crash reporting via relay.
  5. 5-Point Android Hardening Suite:
     - 100-comment cliff pagination fix.
     - Crash-loop prevention with persisted `relay_state`.
     - 600s heavy rendering and network transfer timeouts.
     - Resilient downloader (3x retry, `.part` atomic rename, project directory routing, hot font loading).
     - System CJK font scanner (`/system/fonts`, `/product/fonts`) & `KEEP_SCREEN_ON` window flag.
  6. Verified Live E2E Bridge: Autonomous media download and ping reply verified on physical hardware (Comment ID `7317563988`).

### 🧹 Repository Cleanup & PRoot Deprecation (2026-12-01)
- **Cleaned**: Completely purged legacy PRoot/Debian wrapper files (`agent/`, `app/`, `build.gradle.kts`, obsolete releases `p0.3`, `p0.3.1`, `effectcraft-stageB`).
- **Streamlined**: CI workflow `android.yml` now exclusively builds native `effectcraft-apk` and `effectcraft-linux`.
