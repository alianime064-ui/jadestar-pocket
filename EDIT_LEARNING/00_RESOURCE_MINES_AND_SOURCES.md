# 💎 The Master Anime Resource Mines & Clip Registry

> **Purpose**: A definitive, quality-ranked catalog of raw anime footage, scenepacks, BDRips, and audio assets for AMV editors and AI editing agents.  
> **Gold Standard**: Subtitle-free, watermark-free, high-bitrate 1080p/4K video at native framerates (23.976 fps or 60/120 fps Twixtor).

---

## 🏆 Top 10 Anime Clip Sources (Ranked by Quality & Catalog)

```
+----+-----------------------+--------------------+----------------+-------------------------------------+
| #  | Source Name           | Quality Tier       | Catalog Scope  | Primary Best Use Case               |
+----+-----------------------+--------------------+----------------+-------------------------------------+
| 1  | Anime Raws            | 1080p / 4K MP4     | Massive        | Subtitle-free clean episodes & DDL  |
| 2  | Nyaa.si               | Untouched BDMV/Remux| Complete World | Master source quality (BDRip 10-bit)|
| 3  | Anime Clips Online    | 4K / 1080p Clips   | 10,000+ Clips  | Instant pre-cut fight scenes (No ad)|
| 4  | KayoAnime             | 1080p BDRip MKV    | Huge Series    | High-speed Google Drive downloads   |
| 5  | Erai-Raws             | 1080p WEB-DL / BD  | Weekly Seasonal| Brand new airing seasonal anime     |
| 6  | Comp.Squad Archives   | 1080p Scene Packs  | Character-based| Character fight packs (Mega/Drive)  |
| 7  | Ringwithdaclips       | 1080p / 4K Packs   | Shonen Action  | Curated arc & character packs       |
| 8  | Hi Twixtor            | 4K 60/120fps Flow  | Action / Slomo | Velocity edits & smooth speed ramps |
| 9  | YouTube 4K Scenepacks | 1080p / 4K 60fps   | Infinite Search| Rapid automated slicing with yt-dlp |
| 10 | Sakugabooru           | Variable WebM/MP4  | Keyframe Cuts  | Animator reference & credit lookup  |
+----+-----------------------+--------------------+----------------+-------------------------------------+
```

---

## 1. 🥇 Anime Raws (`https://www.animeraws.site/` & Master List)
* **Quality**: ⭐⭐⭐⭐⭐ (1080p / 4K High-bitrate MP4s, original 23.976 fps, 100% subtitle-free and watermark-free).
* **Catalog**: Hundreds of popular, seasonal, and classic series, movies, and OVAs.
* **Special Features**: Built-in AI screenshot search — upload any frame/screenshot to find the exact show, episode, and timestamp.
* **Download Method**: Direct DDL, Mega, and Google Drive links.

---

## 2. 🥈 Nyaa.si (`https://nyaa.si/`)
* **Quality**: ⭐⭐⭐⭐⭐ (Untouched master tier — 10-bit HEVC/x264 BDRips, bitrates 10Mbps–40Mbps, lossless FLAC audio).
* **Catalog**: Unrivaled. Contains every anime series, movie, and OVA in existence.
* **Extraction Command**: Clean raw video stream from `.mkv` without re-encoding:
  ```bash
  # Instant lossless extraction of video stream 0 (drops subtitles & audio clutter)
  ffmpeg -i episode.mkv -map 0:v:0 -c:v copy raw_episode.mp4
  ```

---

## 3. 🥉 Anime Clips Online (`https://animeclips.online/`)
* **Quality**: ⭐⭐⭐⭐⭐ (4K & 1080p pre-clipped anime cuts at native 23.976 fps, clean audio, no logos).
* **Catalog**: 10,000+ pre-trimmed scenes categorized by fight, action, emotion, character, and aesthetic vibe.
* **Download Method**: 100% free direct MP4 download with zero ads, login, or surveys. Built by AMV editors for AMV editors.

---

## 4. ⚡ KayoAnime (`https://kayoanime.com/`)
* **Quality**: ⭐⭐⭐⭐⭐ (1080p/720p Dual-Audio BDRips in clean soft-sub MKV containers).
* **Catalog**: Massive archive of complete anime series and movies.
* **Special Advantage**: Everything is hosted directly on **Google Drive** folders (fastest cloud downloads, direct import into Google Drive).

---

## 5. 📡 Erai-Raws (`https://www.erai-raws.info/raws/`)
* **Quality**: ⭐⭐⭐⭐⭐ (Untouched 1080p Crunchyroll/HIDIVE/Netflix WEB-DL raws + physical Blu-ray rips).
* **Catalog**: Complete weekly broadcast coverage — updated within minutes of Japanese TV broadcast.
* **Download Method**: Direct DDL, Magnet links, and Torrent files.

---

## 6. 📁 Comp.Squad Master List (`https://sites.google.com/view/compilationlist/home`)
* **Quality**: ⭐⭐⭐⭐⭐ (1080p character-specific scene packs).
* **Catalog**: Organized by anime character (e.g. all Gojo Satoru cuts, all Toji Fushiguro strikes, all Sukuna battles).
* **Download Method**: Google Drive and Mega folder directories.

---

## 7. 🥊 Ringwithdaclips / Ringwitdatwixtor (`https://ringwithdaclips.com/`)
* **Quality**: ⭐⭐⭐⭐⭐ (1080p / 4K Scene Packs).
* **Catalog**: Focused on high-intensity Shonen action anime (Jujutsu Kaisen, Demon Slayer, Solo Leveling, Chainsaw Man, Bleach TYBW).
* **Download Method**: Direct Google Drive folders.

---

## 8. 🌀 Hi Twixtor (`https://hiitwixtor.com/`)
* **Quality**: ⭐⭐⭐⭐⭐ (4K 60fps / 120fps Flowframes AI-interpolated smooth clips).
* **Catalog**: Action characters, slow-motion pans, weapon swings, and high-speed camera tracking.
* **Best Use Case**: Velocity edits, smooth motion ramping, and speed curve transitions.

---

## 9. 🎬 YouTube 4K Scenepacks (Automated Agent Extraction)
* **Quality**: ⭐⭐⭐⭐ (1080p / 4K 60fps community scenepack uploads).
* **Catalog**: Infinite community archive searchable by exact fight query (e.g., `"Sukuna vs Mahoraga 4k 60fps scenepack"`).
* **Automation Command**: Instant partial download of exact timecodes via `yt-dlp`:
  ```bash
  # Download only seconds 15 to 45 in native 1080p/4K 60fps MP4
  yt-dlp --download-sections "*00:15-00:45" -f "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]" "https://youtu.be/VIDEO_ID" -o "clip_01.mp4"
  ```

---

## 10. 🎨 Sakugabooru (`https://www.sakugabooru.com/`) — Specialized Reference
* **Quality**: ⭐⭐⭐ (WebM / MP4, variable resolutions, occasional animator tags).
* **Catalog**: Key animation cuts indexed by animator name (Yutaka Nakamura, Keiichiro Watanabe, Shingo Yamashita).
* **Role**: **Reference & Animator Lookup** — used for finding specific un-aired cut sketches, animator credits, and keyframe motion references, rather than primary raw episode sourcing.

---

## 🛠️ Automated Raw Normalization Script (`tools/normalize_clip.sh`)

When sourcing clips from different websites, run this script to ensure all clips have matching 1080p 30fps Rec.709 color space:

```bash
#!/usr/bin/env bash
# Normalizes any raw clip to 1080p 30fps 16:9 with clean AAC audio
INPUT="$1"
OUTPUT="$2"

ffmpeg -y -i "$INPUT" \
  -vf "scale=1920:1080:force_original_aspect_ratio=decrease,pad=1920:1080:(ow-iw)/2:(oh-ih)/2:black,fps=30" \
  -c:v libx264 -preset fast -crf 18 -pix_fmt yuv420p \
  -c:a aac -b:a 192k \
  "$OUTPUT"
```
