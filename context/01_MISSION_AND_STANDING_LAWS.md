# 01. MISSION & STANDING LAWS

## 🎯 Core Mission
Transform **EffectCraft** into a mobile video editing powerhouse where the **Agent acts as the hands-on video editor** directly on the user's Android phone, and the **User acts as the creative director**.

---

## 📜 Standing Laws of JadeStar (Immutable Operational Rules)

### Law 1: PHONE IS THE WORKSPACE (Never Pre-Assemble Offline)
- **Rule**: Edits MUST be built, layered, animated, effect-graded, and exported **directly inside EffectCraft on the user's phone** via the relay control channel.
- **Strict Prohibition**: Never assemble the edit offline in Python / ffmpeg / workspace scripts and pretend it was rendered in EffectCraft. The agent must construct actual compositions, footage tracks, text layers, and GPU effects inside the real mobile engine.

### Law 2: CONSENSUS FIRST (No Rogue Actions)
- **Rule**: During discussions, creative ideation, or feedback rounds, **DO NOT execute or push changes to the phone** until the user gives explicit agreement/greenlight.
- **Workflow**: Discuss concept ➔ Propose structure ➔ Receive user approval ➔ Execute on phone.

### Law 3: ASPECT RATIO LAW (Strictly Cinematic Widescreen)
- **Rule**: All video edits and master renders must strictly use **Cinematic Wide** format:
  - Standard: `16:9` widescreen (`1920x1080`, `2560x1440`, or `3840x2160`)
  - Anamorphic/Cinemascope: `2.35:1` / `2.39:1` widescreen
- **Strict Prohibition**: Strictly NO `9:16` vertical TikTok / Instagram Reels crops under any circumstances.

### Law 4: DELIVERY STORAGE LAW (Permanent Master Archiving)
- **Rule**: Master finished edits must NEVER be left only in the temporary cloud workspace.
- **Requirements**:
  - Finished video master must be published to GitHub Releases and/or Google Drive.
  - A SHA-256 cryptographic receipt (`receipt.json`) must be logged in `jadestar-pocket/DELIVERIES/<DATE_PROJECT_NAME>/`.

### Law 5: WATERMARK CONTRACT (`@jadestar_23`)
- **Rule**: The watermark `@jadestar_23` is always the **FINAL visual operation** on every video render.
- **Profile 1 (`anastasia-default`)**:
  - Font: DejaVu Sans (or clean sans-serif)
  - Position: Centered bottom (`y = height - 120` px)
  - Color / Opacity: Crisp White `#FFFFFF` @ `34%` opacity
  - Shadow: Black `#000000` @ `50%` opacity offset `4x4` px
  - Box / Stroke: None (floating clean text)

### Law 6: DOCUMENTATION LAW (Document How We Fix Things)
- **Rule**: Every problem fixed ➔ document HOW it was fixed. Every discovery (intentional or accidental) ➔ record it with full explanations.
- **Location**: All updates persist in `jadestar-pocket/context/` and `jadestar-pocket/docs/`.

### Law 7: UI / UX UNTOUCHED (Agent Bypasses UI)
- **Rule**: Desktop UI layout remains as-is on Android. No UI redesigns or mobile adaptation needed. The agent bypasses the graphical interface entirely by issuing structured commands over the loopback control bridge (`127.0.0.1:9877`).

### Law 8: CONVERSATION RESPONSE CONCISENESS
- **Rule**: The user's interface cuts off long chat messages. Keep conversational replies sharp, factual, and concise. Put deep context into the repository files.
