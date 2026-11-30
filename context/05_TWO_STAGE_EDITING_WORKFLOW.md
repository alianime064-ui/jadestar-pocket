# 05. TWO-STAGE EDITING WORKFLOW

## 🎬 Architecture of the 2-Stage Pipeline

To balance computational efficiency and the strict requirement that **all edits are built natively inside EffectCraft on the phone**, we follow the **Two-Stage Workflow**.

```
STAGE 1: Material Collection & Curation (Cloud/Agent)
  ├── 1. Hunt high-bitrate raw source footage & audio stems
  ├── 2. Extract precise clip slices (lossless cuts)
  ├── 3. Build shot list and beat-matched timing sheet
  └── 4. Upload raw clips/audio to GitHub Artifacts Queue

                ▼ [Autonomous Bridge Push]

STAGE 2: Mobile Assembly, GPU Shaders & Master Export (EffectCraft on Phone)
  ├── 1. Download clips into app sandbox (/data/.../files/media/)
  ├── 2. Import assets into project item pool (file.import)
  ├── 3. Construct multi-track composition timeline
  ├── 4. Apply Vulkan GPU effects (Glow, Gaussian Blur, Color Curves, Shakes)
  ├── 5. Add typography & Watermark Contract (@jadestar_23 Profile 1)
  └── 6. Render master MP4 via RenderQueue & upload release artifact
```

---

## 📋 Stage 1 Breakdown (Cloud Preparation)
- **Tooling**: Python, ffmpeg (lossless stream copy `-c copy` or high-bitrate slice), audio beat detection.
- **Output**: Pure, un-edited raw footage snippets and audio files ready for layering.
- **No Pre-Assembly**: Never combine clips into a single finished video in Stage 1. Stage 1 only produces ingredients.

---

## 📱 Stage 2 Breakdown (On-Device Mobile Studio)
- **Tooling**: EffectCraft Vulkan engine on Snapdragon / Adreno GPU via Relay RPC.
- **Timeline Construction**:
  - Track 1 (Base): Video footage sequence with cut transitions.
  - Track 2 (Overlay): Blend modes (Screen/Add) for sparks, lighting, dust particles.
  - Track 3 (Audio): Background phonk / orchestral music + sound effects.
  - Track 4 (Typography): Japanese Kanji / English stylized impact titles.
  - Track 5 (Watermark): Final layer `@jadestar_23`.
- **Rendering**: Real-time Vulkan render graph compiled and exported directly to device storage.
