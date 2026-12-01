# 07. DISCOVERIES, BUGS & SOLUTIONS

## 🐞 Critical Bug Postmortems & Fixes

### 1. GitHub API Issue Comments HTTP 422 Payload Mismatch (2026-12-01)
- **Symptom**: Relay thread received commands and executed them, but failed to post replies back to GitHub Issue #1.
- **Root Cause**: `gh(token, "POST", "/repos/.../issues/1/comments", Some(json!({"reply": ...})))` sent raw JSON root object. GitHub's issue comment API strictly requires `{"body": "<string>"}`. Sending any other root fields causes GitHub to reject with `HTTP 422 Unprocessable Entity`.
- **Fix**: Wrapped reply serialization in `relay.rs`:
  ```rust
  let payload = json!({ "body": serde_json::to_string(&reply).unwrap_or_default() });
  ```

### 2. GitHub Issue Comments 100-Comment Pagination Cliff (2026-12-01)
- **Symptom**: After 100 total comments on the relay issue, the default `GET /issues/1/comments` endpoint truncates at comment 100, causing all subsequent commands on page 2+ to be ignored.
- **Fix**: Calculate `last_page = (issue_meta["comments"] + 99) / 100` and query `page=last_page&per_page=100` (plus `last_page - 1` if necessary).

### 3. Crash-Loop Replay Vulnerability (2026-12-01)
- **Symptom**: If an engine command causes a native crash, upon app relaunch the unpersisted `last_seen` resets to the issue tail, causing the app to immediately re-execute the crashing command and loop indefinitely.
- **Fix**: Persist `last_seen` comment ID to `data_dir/relay_state` *before* executing the command.

### 4. Heavy Render & Asset Transfer Timeouts (2026-12-01)
- **Symptom**: Control server channel and HTTP download clients timed out after 60s/120s when rendering multi-layer 4K compositions or uploading large MP4 masters.
- **Fix**: Extended all timeouts in `control_server.rs` and `relay.rs` to 600s (10 minutes).
