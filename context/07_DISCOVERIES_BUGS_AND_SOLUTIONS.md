# 07. DISCOVERIES, BUGS & SOLUTIONS

## 🐛 Technical Gotchas and Proven Fixes

### 1. `ureq 3.x` RequestBuilder Dispatch
- **Problem**: In `ureq 3.x`, `agent.get()` returns `RequestBuilder<WithoutBody>` (which implements `.call()`), whereas `agent.post()` returns `RequestBuilder<WithBody>` (which does NOT implement `.call()`, but implements `.send_empty()` and `.send_json()`). Calling `.call()` on a POST request builder caused compiler error `E0599`.
- **Solution**: Explicitly match both method and body state:
  ```rust
  ("GET", _) => agent.get(&url)...call(),
  ("POST", Some(b)) => agent.post(&url)...send_json(&b),
  ("POST", None) => agent.post(&url)...send_empty(),
  ```

### 2. CJK Kanji Font Fallback in egui
- **Problem**: When rendering raw Japanese Kanji characters (e.g. `領域展開`), egui on Android displayed `NO GLYPH` fallback rectangles because the default font pack lacked CJK unicode tables.
- **Solution**: Use English/Romaji text for title cards (e.g. `RYŌIKI TENKAI: HOLLOW PURPLE`), or import pre-rendered transparent PNG calligraphy assets.

### 3. Relay Polling Performance & Pagination
- **Problem**: Fetching comments on Issue #1 by iterating from page 1 through all historical pages caused latency to scale linearly up to >25 seconds per command.
- **Solution**: Calculate the target page directly using `page = (total_comments + per_page - 1) / per_page` and query the tail directly. Polling latency dropped to `< 6 seconds`.

### 4. Android Scoped Storage & Sandbox Direct Access
- **Problem**: Android 11+ enforces strict Scoped Storage permissions for `/sdcard/Download`, requiring system file-picker intent interactions.
- **Solution**: Download media assets directly into the application's private internal sandbox directory `/data/user/0/ai.storyteller.effectcraft/files/media/`. This requires zero runtime Android OS permissions and allows fast synchronous I/O.
