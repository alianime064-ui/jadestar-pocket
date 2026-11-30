# 02. ARCHITECTURE & THE 4 REPOSITORIES

## 🏛️ The 4-Repo Lineage

| Repository | Role | Purpose & Description |
| :--- | :--- | :--- |
| **`alianime064-ui/jadestar-pocket`** | 🧠 **The Brain** | Central storage for all persistent documentation, workflow guides, context vault, delivery receipts, and Android CI build workflows. |
| **`alianime064-ui/effectcraft`** | 🎬 **The Studio** | Fork of the pure-Rust EffectCraft video compositor and Android app (`apps/effectcraft-android`). Contains rendering engine, shaders, and relay client. |
| **`alianime064-ui/jadecraft-relay`** | 📬 **The Mailbox** | Communication channel between the cloud agent and the phone app. Issue #1 serves as the command/reply message queue; GitHub Releases (`artifacts` tag) store media assets. |
| **`alianime064-ui/continuity-a91f`** | 🗄️ **Retired Archive** | Historical repository from early prototyping; strictly read-only reference archive. |

---

## 🔑 Build Architecture & Secrets

### Android App Packaging (`apps/effectcraft-android`)
- **Engine**: Pure Rust, `wgpu` (Vulkan on Android), `egui` for UI, `winit` for windowing/lifecycle, `craft-video` for media decoding.
- **NDK**: Android NDK `27.3.13750724` targeting `aarch64-linux-android26` (Android 8.0+ Oreo).
- **Keystore**: V2/V3 signed release APK using `upload-keystore.jks` with alias `jadestar-pocket`.
- **CI Pipeline**: `.github/workflows/android.yml` in `jadestar-pocket` automatically builds, signs, and releases the APK upon dispatch.

### Relay Credentials & Baked Environment Variables
During CI build, the following compile-time environment variables are injected into the Rust binary:
- `EC_RELAY_TOKEN`: Fine-grained GitHub PAT with read/write access to `jadecraft-relay` and `effectcraft`.
- `EC_RELAY_REPO`: `"alianime064-ui/jadecraft-relay"`
- `EC_KEYSTORE_BASE64` & `EC_KEYSTORE_PASSWORD`: Keystore signing secrets.

---

## 🌐 Network Model (Zero-Inbound Phone Bridge)
Android devices operate behind carrier-grade NAT (CGNAT) without public IP addresses or open inbound ports. The relay solves this by:
1. **Agent writes** a command JSON comment to `jadecraft-relay` Issue #1.
2. **Phone polls** `GET /repos/alianime064-ui/jadecraft-relay/issues/1/comments` every 5 seconds.
3. **Phone downloads** any requested media assets via authenticated HTTPS directly from GitHub Releases.
4. **Phone forwards** JSON-RPC commands to local control server at `127.0.0.1:9877`.
5. **Phone posts** response back as a comment on Issue #1.
