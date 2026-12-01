# 07. Engine Gotchas & Mistakes Avoidance Guide

| Command | ❌ Wrong Way (Mistake) | ✅ Correct Way (Engine Contract) | Reason |
| :--- | :--- | :--- | :--- |
| **`file.import`** | `{"path": "/..."}` | `{"paths": ["/..."]}` | `file.import` strictly requires an array parameter `paths`. |
| **`layer.newText`** | `{"text": "...", "in": 0.0, "out": 5.0}` | `{"text": "...", "font": "Cinzel", "size": 64.0}` | Text creation takes styling; layer in/out is adjusted via `layer.timing`. |
| **`comp.new`** | `{"width": 1080, "height": 1920}` | `{"width": 1920, "height": 1080}` | Always widescreen 16:9 (`1920x1080`), never 9:16 vertical. |
| **`renderQueue.add`** | `{"comp": 1, "format": "mp4"}` | `{"comp": 1, "format": "h264", "output": "..."}` | Format string is `"h264"` (not `"mp4"`), output must be an absolute path. |
| **`file.importAep`** | Passing `.aep` via `file.import` | Use `file.importAep` with `{"path": "...", "allowLosses": true}` | After Effects projects have a dedicated parser. |
