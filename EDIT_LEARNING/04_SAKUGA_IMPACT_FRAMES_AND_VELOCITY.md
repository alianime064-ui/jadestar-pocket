# 04. Sakuga Impact Frames & Velocity Anatomy

## 💥 The Anatomy of a Sakuga Fight Cut

Top anime animators (Yutaka Nakamura, Keiichiro Watanabe, Shingo Yamashita) build action sequences around a very specific kinetic anatomy:

```
[ PHASE 1: WIND-UP ] ---> [ PHASE 2: IMPACT FRAME ] ---> [ PHASE 3: SHOCKWAVE ]
   (Anticipation)              (Peak Contact: 1-3f)            (Kinetic Follow-Through)
   Slow / Storing Energy       Monochrome / Smear              Debris, Shake, Dispersion
```

---

## 🎯 1. The Micro-Locking Rule (Downbeat on Impact Frame)

* **The Amateur Mistake**: Aligning the start of a video file with the start of a musical beat. The actual punch lands 0.6 seconds later when the beat has already passed, making the hit feel weak and off-time.
* **The Master Editor Rule**:  
  Scrub inside the clip to find the **exact 1st frame of physical contact (Phase 2)**.  
  Align **THAT exact frame** to the downbeat / snare transient of the soundtrack.

---

## 🎨 2. Impact Frames & Visual Inversion

Impact frames are 1 to 3 frames inserted at the instant of peak collision to convey immense destructive power:

1. **Black & White Inversion**:
   * Frame 0 (Pre-hit): Full Color.
   * Frame +1 (Impact): Invert colors or 100% stark B&W with high threshold.
   * Frame +2 (Impact): Negative contrast.
   * Frame +3 (Post-hit): Full Color with white radial glow.
2. **Monochrome Tint / Manga Style**:
   * Flash a solid crimson red or cursed blue silhouette for 2 frames during critical damage.
3. **The Micro-Freeze / Stutter (1–2 Frames)**:
   * Pause the footage for exactly 2 frames at the instant of weapon contact, paired with an instant **Scale Punch (1.00 $\rightarrow$ 1.08)**, then release into explosive speed. This simulates physical resistance and weight.

---

## 📈 3. The 5 Core Velocity Curves for AMVs

In After Effects and EffectCraft, all motion is defined by Bezier speed curves:

```
Speed
  ^
  |        * (Peak Speed)
  |       / \
  |      /   \____ (Slow Drift)
  +--------------------> Time
```

### 1. The Pop-In Snappy (Standard Action Transition)
* **Behavior**: Explosively snaps in during the first 15% of the clip duration, then coasts smoothly for the remaining 85%.
* **Use Case**: Entering a new scene after a cut, character appearance, title pops.
* **Curve Parameters**: `easeIn = 0.85`, `easeOut = 0.15` (Fast In, Smooth Float Out).

### 2. The Whip-Through (Seamless Transition)
* **Behavior**: Starts at medium speed, accelerates to maximum speed right at the cut point, then decelerates out on the new clip.
* **Use Case**: Camera pans, horizontal sword slashes that bridge two scenes.
* **Curve Parameters**: Continuous high velocity across boundary (`inTan: (0.7, 0.0)`, `outTan: (0.3, 1.0)`).

### 3. The Stutter Impact (Heavy Strike)
* **Behavior**: Normal speed $\rightarrow$ Hard stop (0% speed) for 2 frames on hit $\rightarrow$ 300% hyper-speed launch $\rightarrow$ settle.
* **Use Case**: Black Flash punches, meteor collisions, Domain Expansion clashes.

### 4. The Reverse Rubberband (Anticipation Snap)
* **Behavior**: Micro pull-back (-5% scale / position) for 4 frames $\rightarrow$ extreme forward acceleration.
* **Use Case**: Before an arrow release, gun shot, or sonic dash.

### 5. The Cinematic Drift (Atmospheric / Build-up)
* **Behavior**: Gentle 1.000 $\rightarrow$ 1.035 slow scale creeping over 3.0 seconds with zero sudden jumps.
* **Use Case**: Dialogue intros, eye close-ups, sunset vistas before the battle begins.
