# 10. COMMUNITY EFFECTS & SHADER RECIPES

## ⚡ Mapping Community Editing Terms to EffectCraft

| Community Term | EffectCraft GPU Plugin | Mathematical Recipe / Parameters |
| :--- | :--- | :--- |
| **S_Glow / Deep Glow** | `ec.stylize.glow` | Threshold: `0.35 - 0.50`, Radius: `20.0 - 45.0`, Intensity: `1.5 - 2.2`, Multi-pass bloom. |
| **S_Shake / Impact Shake** | `ec.distort.transform` | High-frequency sinusoidal decay: `amplitude = exp(-decay * t) * sin(freq * t)`. |
| **Flash / Impact Frame** | `ec.color.levels` + `ec.stylize.glow` | Exposure boost `+2.5 EV` over 3 frames decaying to `0.0 EV`. Optional 1-frame inverted color. |
| **Gaussian Blur / Zoom Blur**| `ec.blur.gaussian` | Separable dual-pass kernel, sigma `4.0 - 16.0`. |
| **RGB Split / Chromatic Aberration** | `ec.distort.transform` (per-channel) | R/B channel offset `±4px` on high-impact beat hits. |
| **Motion Blur (RSMB-style)** | `ec.blur.motion` | Directional velocity-vector blur scaled with keyframe delta. |
