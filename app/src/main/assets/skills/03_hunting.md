# SKILL: Material hunting
yt-dlp: ALWAYS update to latest nightly before concluding a site is blocked —
stale builds fake bot-walls. Preferred formats: best mp4 video + m4a/webm audio,
merge with ffmpeg. Reference-first workflow: when imitating an edit, download the
reference video itself, extract audio, envelope-cross-correlate vs the original
track to find the exact song window (0.25s RMS windows, corr > 0.5). Never guess
offsets from vibes. tsukyio: file pages embed displayedItems JSON; download via
/api/stream?file=<path>&download=true (no auth, ranges OK).
