# 02. After Effects Project Import (`file.importAep`)

## 🚀 Live Mobile Parity Verification
- **AEP Import Command**: `file.importAep` with `{"path": "...", "allowLosses": true}`
- **Verified on Hardware**: Imported `MALA_Waguri_Kaoruko.aep` (8.97 MB) on Android phone.
- **Import Metrics**:
  - **40 Compositions** imported.
  - **166 Layers** (33 Adjustment Layers, 39 Nulls, 26 Footage, 54 Precomps).
  - **326 Keyframes** with bezier timing curves.
  - **97 Timeline Markers** for beat alignment.

## 💡 How to Use AEP Project Files for Edits
1. User provides an `.aep` project file link (e.g. Google Drive).
2. Download and upload `.aep` to Relay artifacts.
3. Phone downloads and runs `file.importAep`.
4. Relink/swap footage with `layer.replaceSource` or `file.relinkFootage` using clean anime clips.
5. The edit inherits the creator's exact professional motion curves, speed ramps, and camera dynamics!
