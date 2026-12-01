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
