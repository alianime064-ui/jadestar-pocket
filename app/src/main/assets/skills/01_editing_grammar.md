# SKILL: Edit grammar (composer timeline JSON)
Timeline = ordered segments; types: clip {src, frames:[a,b]}, hold {src, frame, frames,
zoom:[z0,z1]}, velocity {src, skill, start, span, frames, curve}, impact {src, frame,
frames, direction, intensity}, transition {a, b, frameA, startB, frames, direction},
composite {a, b, frames, mode}.
Rules: 24-60f per segment (1-2.4s @25fps); whip transitions 8-14f; hold+slow-zoom
for emotional beats; peak audio = widest shot. ALWAYS run `check` before render.
