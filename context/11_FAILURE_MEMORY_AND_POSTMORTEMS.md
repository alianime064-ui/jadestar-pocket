# 11. FAILURE MEMORY & HISTORICAL POSTMORTEMS

> *"Failures are studio knowledge, not clutter to erase."*

---

## 🛑 Critical Traps & Anti-Patterns to Avoid

### 1. Destructive Sequential Fades
- **Trap**: Applying opacity fades directly across adjacent clips can cause frames to multiply to pitch black.
- **Rule**: Always preserve an intact base layer and composite bounded crossfades.

### 2. Transition Endpoint Black Frames
- **Trap**: Off-by-one frame durations in cut transitions leaving a 1-frame gap between footage items.
- **Rule**: Explicitly clamp track boundaries (`in_point + duration == next_in_point`).

### 3. False Capability Claims
- **Trap**: Claiming an effect was rendered when the parameter was never hooked into the shader graph.
- **Rule**: Every visual effect must be proven via rendered frame verification (`render.frame`).

### 4. Overly Aggressive Audio Limiting
- **Trap**: Slamming audio masters into hard clippers causing distorted clipping on bass kicks.
- **Rule**: Maintain `-1.0 dBTP` ceiling with smooth multiband compression.
