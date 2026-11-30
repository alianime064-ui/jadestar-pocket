# 04. EFFECTCRAFT ENGINE & RELAY PROTOCOL

## ⚙️ In-App Control Bridge (`127.0.0.1:9877`)

EffectCraft runs a local TCP JSON-RPC server listening on `127.0.0.1:9877`. The background relay thread forwards commands received from GitHub Issue #1 directly into this socket.

---

## 📡 JSON-RPC API Reference

### 1. Composition Management
- **`comp.new`**: Creates a new composition.
  ```json
  {"id": 1, "method": "comp.new", "params": {"name": "MAIN_EDIT", "width": 1920, "height": 1080, "fps": 30.0, "duration": 30.0}}
  ```
- **`comp.list`**: Returns all compositions and active IDs.
  ```json
  {"id": 2, "method": "comp.list"}
  ```

### 2. Layer & Media Management
- **`layer.newFootage`**: Adds a footage layer referencing imported media.
  ```json
  {"id": 3, "method": "layer.newFootage", "params": {"compId": 1, "name": "Clown_Scene", "footageId": "f_01"}}
  ```
- **`layer.newText`**: Adds a text layer.
  ```json
  {"id": 4, "method": "layer.newText", "params": {"compId": 1, "text": "LORD OF MYSTERIES", "fontSize": 72.0, "color": [1.0, 1.0, 1.0, 1.0]}}
  ```
- **`layer.setTransform`**: Adjusts layer position, scale, rotation, and opacity.
  ```json
  {"id": 5, "method": "layer.setTransform", "params": {"compId": 1, "layerId": 2, "position": [960.0, 540.0], "scale": [1.0, 1.0], "opacity": 0.85}}
  ```

### 3. GPU Effects & Shaders
- **`effect.add`**: Attaches an AE-style GPU effect plugin to a layer.
  - `ec.stylize.glow`: High-intensity glow shader.
  - `ec.blur.gaussian`: Fast multi-pass separable gaussian blur.
  - `ec.color.curves` / `ec.color.levels`: Color grading and contrast mapping.
  - `ec.distort.transform`: Dynamic shake, zoom, and warp distortion.
  ```json
  {"id": 6, "method": "effect.add", "params": {"compId": 1, "layerId": 2, "effectId": "ec.stylize.glow", "properties": {"glowThreshold": 0.4, "glowRadius": 25.0, "glowIntensity": 1.8}}}
  ```

### 4. Frame Inspection & Rendering
- **`render.frame`**: Captures a single frame for preview and verification.
  ```json
  {"id": 7, "method": "render.frame", "params": {"compId": 1, "time": 4.5, "write": true}}
  ```
- **`renderQueue.add` & `renderQueue.render`**: Exports the entire composition to a high-bitrate `.mp4` video.
  ```json
  {"id": 8, "method": "renderQueue.add", "params": {"compId": 1, "outputPath": "/data/user/0/ai.storyteller.effectcraft/files/LOTM_FINAL.mp4", "codec": "h264", "bitrate": 18000000}}
  ```
