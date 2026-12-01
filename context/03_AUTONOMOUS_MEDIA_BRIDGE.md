# 03. AUTONOMOUS MEDIA BRIDGE

## ⚡ Overview
The **Autonomous Media Bridge** allows the agent to transfer any media asset (MP4 clips, MP3/M4A/WAV audio, PNG/JPG overlays, TTF/OTF fonts, SVGs) directly into EffectCraft's internal storage sandbox on the Android device without any manual user handling.

---

## 🛠️ Step-by-Step Technical Execution

### 1. Asset Staging in GitHub Releases
When the agent prepares editing clips in Stage 1, it uploads the files to the `artifacts` release tag in `alianime064-ui/jadecraft-relay`:
- Endpoint: `POST https://uploads.github.com/repos/alianime064-ui/jadecraft-relay/releases/<REL_ID>/assets?name=<FILENAME>`
- Supported formats: `.mp4`, `.mov`, `.mp3`, `.m4a`, `.wav`, `.png`, `.jpg`, `.svg`, `.ttf`, `.otf`.

### 2. Autonomous Download Dispatch via Relay
The agent writes a relay comment to Issue #1 containing the `"download"` array and optional `"project"` folder:
```json
{
  "download": [
    "lotm_cut_01.mp4",
    "lotm_cut_02.mp4",
    "lotm_beat.m4a",
    "Cinzel-Bold.ttf"
  ],
  "project": "LOTM_TRAILER"
}
```

### 3. Relay Thread Processing (`relay.rs`)
The background thread running inside EffectCraft on Android executes:
1. **Asset Name Resolution**: Calls `resolve_release_asset(token, filename)` to locate the asset's binary download URL from GitHub Releases API.
2. **Authenticated Streaming with 3x Retry**: Streams binary data over HTTPS with `Authorization: Bearer <EC_RELAY_TOKEN>` and atomic `.part` rename to guarantee zero partial-file corruption.
3. **Internal Storage Target**: Writes files to:
   - Default: `/data/user/0/ai.storyteller.effectcraft/files/media/<FILENAME>`
   - Project: `/data/user/0/ai.storyteller.effectcraft/files/projects/<PROJECT>/media/<FILENAME>`
4. **Hot Font Registration**: When `.ttf` / `.otf` files are downloaded, they are dynamically registered with `effectcraft_text::fonts::add_font_data` for instant availability in text layers.
5. **Download Confirmation & Result**: Returns a structured response on Issue #1:
   ```json
   {
     "reply": {
       "downloads": [
         {"name": "lotm_cut_01.mp4", "path": "/data/user/0/ai.storyteller.effectcraft/files/media/lotm_cut_01.mp4", "bytes": 491137},
         {"name": "lotm_cut_02.mp4", "path": "/data/user/0/ai.storyteller.effectcraft/files/media/lotm_cut_02.mp4", "bytes": 596418},
         {"name": "lotm_beat.m4a", "path": "/data/user/0/ai.storyteller.effectcraft/files/media/lotm_beat.m4a", "bytes": 232762}
       ],
       "id": 1796139212,
       "response": {
         "ok": true,
         "result": {
           "pong": true,
           "version": "0.26.0"
         }
       }
     }
   }
   ```
*(Live verified on Android hardware in Comment ID `7317563988`)*.

### 4. Direct In-App Timeline Import & Command Execution
Once files exist in sandbox, the agent executes engine commands:
```json
{
  "cmd": {
    "id": "import_job_01",
    "method": "engine.execute",
    "params": {
      "id": "file.import",
      "params": {
        "paths": [
          "/data/user/0/ai.storyteller.effectcraft/files/media/lotm_cut_01.mp4",
          "/data/user/0/ai.storyteller.effectcraft/files/media/lotm_beat.m4a"
        ],
        "addToComp": true
      }
    }
  }
}
```
