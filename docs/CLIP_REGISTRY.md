# Anime Editing Resource Registry — tested 2026-11-26

Every link from the priority list, live-tested from the JADESTAR sandbox (curl + yt-dlp + API probes).
Verdicts: **PIPE-VERIFIED** (automated pull proven end-to-end) · **API-UP** (programmatic access exists) · **MANUAL-ONLY** (site works, JS-rendered, browser needed) · **BLOCKED** (bot-wall/rate-limit from our IP, may work in a browser) · **DEAD** (unreachable).

---

## 1. Anime clips & raw footage

| Site | HTTP | Verdict | Notes |
|---|---|---|---|
| **sakugabooru.com** | 200 | ✅ **PIPE-VERIFIED** | JSON API: `post.json?tags=X` → direct mp4 `file_url`. Downloaded + decoded a Lazarus EP13 cut (h264 854×480). 20+ `lazarus` posts, tagged by episode (`#12`, `#13`), animator, content (running/debris/smoke). **Strongest automated footage pipe we have.** |
| tsukyio.com | 200 | MANUAL-ONLY | File-manager categories confirmed: raw, precuts, flow, sfx, overlays, vocals, presets, green_screen, edit_audios — organized per-anime (Bleach, Cyberpunk…). Pages JS-rendered; no API found. Download via browser. |
| **aniclips.site** | 200 | MANUAL-ONLY | Episode-based library, search exists (`/search?q=`). JS-rendered results; no clean API endpoint found. Ad-heavy (ezoic). |
| aniclips.net | 200 | MANUAL-ONLY | Reachable; JS-rendered. The "old" aniclips.online (DNS-dead) was likely meant to be this or `.site`. |
| animeclips.online | 403 | BLOCKED | Cloudflare bot-wall from our IP. Different domain from aniclips.online (the dead one). |
| zenclips.in | 200 | MANUAL-ONLY | `/category/anime` exists; Discord-centered community. |
| 4KAnimedia (Discord) | 200 | MANUAL-ONLY | Invite resolves. Raw clips/flowframes/plugins/requests. Joining is manual. |
| Precut Brigade (Discord) | 200 | MANUAL-ONLY | Invite resolves (`discord.gg/precutbrigade`). |

**CLIP_MINES update:** original `aniclips.online` = DNS-dead (confirmed). Living successors: `aniclips.site` + `aniclips.net`.

## 2. Scene search & identification

| Site | HTTP | Verdict | Notes |
|---|---|---|---|
| trace.moe | 200 | ✅ API-UP | `api.trace.moe/search?url=…` responds — identify anime+episode+timestamp from a screenshot. |
| playphrase.me | 200 | API-UP | Site live; old API path changed ("Old page, reload"). Dialogue search works in browser. |
| getyarn.io | 403 | BLOCKED | Bot-wall. |
| animethemes.moe | 200/503 | BLOCKED-ish | Site 200; API behind Cloudflare challenge from our IP. OP/ED library with direct videos when reachable. |
| **motomu.io** | **000** | ❌ **DEAD** | Connection timeout — the priority list's #3 pick is unreachable. Removed from priorities. |

## 3. Communities & archives

4KAnimedia + Precut Brigade invites resolve (manual join). `patreon.com/cw/reeallion` → 403 bot-wall (alive, browser-only).

## 4. VFX, overlays & visual elements

| Site | HTTP | Verdict |
|---|---|---|
| productioncrate.com | 200 | MANUAL-ONLY |
| footagecrate.com | 200 | MANUAL-ONLY |
| mixkit.co | 200 | MANUAL-ONLY (direct mp4s in browser) |
| lottiefiles.com | 200 | MANUAL-ONLY |
| pixabay.com | 403 | BLOCKED (API exists w/ key) |
| freepik.com | 403 | BLOCKED |
| actionvfx.com | 429 | RATE-LIMITED (paid asset house anyway) |

## 5. Fonts

fonts.google.com ✅ 200 (direct TTF API — pipe-able) · dafont.com 200 · fontspace.com 200. All usable; Google Fonts is the automatable one.

## 6. Music & SFX

| Site | HTTP | Verdict | Notes |
|---|---|---|---|
| **soundcloud.com** | 200 | ✅ **PIPE-VERIFIED** | yt-dlp `scsearchN:` works — this is how the Quasimoto track was pulled (146s full). |
| freesound.org | 200/401 | ✅ API-UP | Needs free API key; then full SFX search/download. |
| audiomack.com | 200 | MANUAL-ONLY | |
| epidemicsound.com | 200 | MANUAL-ONLY (paid) | |
| audiio.com | 200 | MANUAL-ONLY (paid) | |
| uppbeat.io | 429 | RATE-LIMITED | |
| artlist.io | 403 | BLOCKED (paid) | |

## 7. Manga / manhwa / comics

mangadex.org ✅ 200 (excellent public API — pipe-able) · comick.io 200 · bato.to 200 · cubari.moe 200.

## 8. Inspiration

pinterest 200 · dribbble 202 · behance 429 · youtube.com 200 (site) but **yt-dlp bot-walled from this IP**.

---

## Evidence-based priority list (replaces the untested one)

1. **sakugabooru** — only fully-automated footage pipe: API → direct mp4, episode-tagged sakuga cuts. *Verified today.*
2. **SoundCloud** — verified audio pipe (yt-dlp `scsearch`). *Verified today.*
3. **aniclips.site** — best episode-based clip library; manual download in browser, then hand files to the agent.
4. **tsukyio** — broadest resource hub (raw/precuts/SFX/overlays/presets); manual download.
5. **trace.moe** — API-verified scene identification from screenshots.
6. **4KAnimedia / Precut Brigade (Discord)** — manual join; requests + flowframes.
7. **MangaDex API** — automatable manga source.

**Removed from priorities:** motomu.io (dead 2026-11-26), animeclips.online (bot-walled), animethemes API (CF challenge).

## Working recipes

```bash
# Sakugabooru: search + pull episode-tagged sakuga cuts
curl -s "https://www.sakugabooru.com/post.json?tags=lazarus+running&limit=5" \
  | python3 -c "import json,sys; [print(p['file_url']) for p in json.load(sys.stdin)]"

# SoundCloud: full-track audio pull
yt-dlp "scsearch3:ARTIST TRACK" -f bestaudio -o out.%(ext)s

# trace.moe: identify a scene from a screenshot
curl -s "https://api.trace.moe/search?url=<image_url>"
```
