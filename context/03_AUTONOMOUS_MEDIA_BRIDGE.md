# 03. AUTONOMOUS MEDIA BRIDGE

## ⚡ Overview
The **Autonomous Media Bridge** allows the agent to transfer any media asset (MP4 clips, MP3/M4A/WAV audio, PNG/JPG overlays, SVGs) directly into EffectCraft's internal storage sandbox on the Android device without any manual user handling.

---

## 🛠️ Step-by-Step Technical Execution

### 1. Asset Staging in GitHub Releases
When the agent prepares editing clips in Stage 1, it uploads the files to the `artifacts` release tag in `alianime064-ui/jadecraft-relay`:
- Endpoint: `POST https://uploads.github.com/repos/alianime064-ui/jadecraft-relay/releases/<REL_ID>/assets?name=<FILENAME>`
- Supported formats: `.mp4`, `.mov`, `.mp3`, `.m4a`, `.wav`, `.png`, `.jpg`, `.svg`.

### 2. Autonomous Download Dispatch via Relay
The agent writes a relay comment to Issue #1 containing the `"download"` array:
```json
{
  "download": [
    "lotm_clip_01.mp4",
    "lotm_clip_02.mp4",
    "vendetta_phonk.mp3",
    "card_overlay.png"
  ]
}
```

### 3. Relay Thread Processing (`relay.rs`)
The background thread running inside EffectCraft on Android executes:
1. **Asset Name Resolution**: Calls `resolve_release_asset(token, filename)` to locate the asset's binary download URL from GitHub Releases API.
2. **Authenticated Streaming**: Streams the binary data over HTTPS with `Authorization: Bearer <EC_RELAY_TOKEN>` and `Accept: application/octet-stream`.
3. **Internal Storage Target**: Writes the downloaded file to the app's internal private storage directory:
   `/data/user/0/ai.storyteller.effectcraft/files/media/<FILENAME>`
4. **Download Confirmation**: Returns a structured response on Issue #1:
   ```json
   {
     "reply": {
       "downloads": [
         {"name": "lotm_clip_01.mp4", "path": "/data/user/0/ai.storyteller.effectcraft/files/media/lotm_clip_01.mp4", "bytes": 4829104},
         {"name": "vendetta_phonk.mp3", "path": "/data/user/0/ai.storyteller.effectcraft/files/media/vendetta_phonk.mp3", "bytes": 1284910}
       ]
     }
   }
   ```

### 4. Direct In-App Timeline Import
Once the files exist in the app sandbox, the agent executes `file.import`:
```json
{
  "cmd": {
    "id": "import_job_01",
    "method": "engine.execute",
    "params": {
      "id": "file.import",
      "params": {
        "paths": [
          "/data/user/0/ai.storyteller.effectcraft/files/media/lotm_clip_01.mp4",
          "/data/user/0/ai.storyteller.effectcraft/files/media/vendetta_phonk.mp3"
        ],
        "addToComp": true
      }
    }
  }
}
```
EffectCraft imports the media, decodes H.264/AAC streams using `craft-video`, and drops the tracks onto the active composition!
