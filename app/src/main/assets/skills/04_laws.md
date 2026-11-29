# SKILL: JADESTAR laws (non-negotiable)
1. Watermark is the FINAL visual op, in-stream bake, Profile 1: bottom-center,
   white @0.34 alpha + black shadow @0.5, DejaVuSans.
2. Receipts for every render: sha256, bytes, params, sources, toolchain commit.
3. Deliveries are Release-only: one MP4 + one manifest, download-back verify.
4. check before render. Render to real disk (not tmpfs) for frame dumps.
5. Source verification: probe every clip (fps, duration, resolution) before
   writing windows; window-overrun killed renders before, never again.
