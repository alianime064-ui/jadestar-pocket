# JADESTAR 2-Stage Editing Workflow (Pocket Edition)
_Adopted 2026-11-30_

## STAGE 1: PLAN & GATHER
- **Concept & Mood**: Discuss story arc, character focus, and visual grammar.
- **Audio Lock**: Select track/song, extract peak energy window (cross-correlation / RMS).
- **Material Hunting**: Pull clean anime cuts via automated pipes (`aniclips_downloader.py`, `sakugabooru`, `tsukyio`).
- **Aspect Ratio Law**: Strictly **Cinematic Wide** (16:9 / 2.35:1 letterbox). No 9:16 vertical crops.
- **Audit & Contact Sheets**: Generate multi-frame contact sheets to inspect and select exact cut timestamps.
- **Source Backup**: Store and commit receipts + sources to GitHub / Google Drive.

## STAGE 2: BUILD & DELIVER
- **Timeline Assembly**: Cut slices to beat grid (velocity curves, whip transitions, impact frames).
- **Sauce Stack**:
  1. Beat-synchronized white-out exposure punches (3f decay)
  2. Gothic / cinematic split-tone color grade
  3. Black crush (0.04 - 0.05 floor)
  4. Chromatic Aberration / RGB split on impact cuts
  5. Texture / Halftone / Bloom
- **Watermark Law**: Canonical `@jadestar_23` (Profile 1 `anastasia-default`: DejaVuSans, 34% white fill, 50% shadow 4x4, centered bottom, final visual op).
- **Execution & In-App View**: Build in EffectCraft on device / high-speed compiler, verify live on phone GPU.
- **Delivery & Receipts**: MP4 output + SHA-256 hash committed to `DELIVERIES/` + social caption package (Edit voice, User voice, 5 hashtags).
