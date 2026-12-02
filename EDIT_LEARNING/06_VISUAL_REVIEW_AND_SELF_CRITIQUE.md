# 06. Visual Review & Self-Critique Protocol

## 🔍 The Mandatory Pre-Delivery Visual Audit

Before any rendered video is marked as final or delivered to the continuity vault, it must pass the **Human Editor Visual Critique**.

---

## 📋 The 5-Point Quality Checklist

### 1. 👁️ Gaze & Eye Flow Audit
- [ ] Does the viewer's eye stay anchored across cuts, or is it jumping wildly across corners?
- [ ] If an off-center action occurs, does the next clip match the quadrant or use a directional transition?
- [ ] Does the climax cut reset cleanly to center?

### 2. ⚡ Kinetic Vector & Velocity Audit
- [ ] Are all motion keyframes using eased Bezier curves (ZERO linear interpolation on camera/scale)?
- [ ] Does the physical motion vector (Left/Right/Up/Down) flow continuously across non-clash transitions?
- [ ] Do impact frames land **frame-perfectly on the musical downbeat**?

### 3. 🎨 Color, Contrast & Lighting Balance
- [ ] Are adjacent clips color-balanced so one isn't muddy while the next is blindingly overexposed?
- [ ] Is black level consistent across clips (no washed-out gray shadows)?
- [ ] Do text elements / watermarks have sufficient contrast separation from the footage background?

### 4. 🔤 Typography & Graphic Polish
- [ ] Are text layers rendered with sharp sub-pixel font rendering?
- [ ] Is text placed inside the 90% title-safe margin (not clipped by phone notch, status bar, or UI)?
- [ ] Do text animations follow the edit velocity (snappy pop with the beat)?

### 5. 🎚️ Sound Design & Transient Alignment
- [ ] Does the audio waveform show the impact hit aligned with the video contact frame?
- [ ] Are dialogue clips cleanly mixed without clipping or harsh digital distortion?
- [ ] Is the audio mastered to standard streaming levels (-14 LUFS to -11 LUFS for punchy mobile playback)?

---

## 🛠️ Automated Contact Sheet Inspection

To inspect the composite timeline visually without guessing:
1. Render a **6-to-9 frame contact sheet** capturing the critical transition points and climax frames.
2. Inspect the contact sheet visually:
   - Check character face framing.
   - Check color harmony across shots.
   - Verify zero artifacting or frame tearing.
