#!/usr/bin/env python3
"""aniclips.site automated fetch & decrypt tool.
Usage: python3 aniclips_downloader.py <anime_slug> <ep_num> <out_dir>
"""
import sys, os, urllib.request, json, hmac, hashlib
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes
from cryptography.hazmat.backends import default_backend

API_URL = "https://api.aniclips.site/api"
HEADERS = {"User-Agent": "Mozilla/5.0"}

def fetch_json(url):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=15) as r:
        return json.load(r)

def download_episode_clips(slug, ep_num, out_dir, limit=10):
    os.makedirs(out_dir, exist_ok=True)
    anime = fetch_json(f"{API_URL}/animes/{slug}")
    mal_id = anime["mal_id"]
    print(f"Anime: {anime['title']} (MAL ID: {mal_id}), Ep: {ep_num}")
    
    key_data = fetch_json(f"{API_URL}/episodes/{mal_id}/{ep_num}/key")
    key_bytes = bytes.fromhex(key_data["key"])
    iv_seed_bytes = bytes.fromhex(key_data["iv_seed"])
    
    clips = fetch_json(f"{API_URL}/animes/{slug}/episodes/{ep_num}/clips")
    print(f"Total clips available in episode: {len(clips)}")
    
    downloaded = []
    for c in clips[:limit]:
        cid = c["id"]
        hq_url = c["sources"].get("hq", "")
        # convert jsdelivr url to raw github url
        raw_url = hq_url.replace("cdn.jsdelivr.net/gh/", "raw.githubusercontent.com/").replace("@main", "/main")
        out_path = os.path.join(out_dir, f"{cid}.mp4")
        if os.path.exists(out_path):
            downloaded.append(out_path)
            continue
        try:
            req = urllib.request.Request(raw_url, headers=HEADERS)
            with urllib.request.urlopen(req, timeout=30) as r:
                encrypted = r.read()
            clip_iv = hmac.new(iv_seed_bytes, cid.encode("utf-8"), hashlib.sha256).digest()[:16]
            cipher = Cipher(algorithms.AES(key_bytes), modes.CTR(clip_iv), backend=default_backend())
            dec = cipher.decryptor()
            decrypted = dec.update(encrypted) + dec.finalize()
            with open(out_path, "wb") as f:
                f.write(decrypted)
            print(f"  Downloaded & decrypted: {cid}.mp4 ({len(decrypted)/1024/1024:.2f} MB)")
            downloaded.append(out_path)
        except Exception as e:
            print(f"  Error on {cid}: {e}")
    return downloaded

if __name__ == "__main__":
    slug = sys.argv[1] if len(sys.argv) > 1 else "lord_of_mysteries"
    ep = int(sys.argv[2]) if len(sys.argv) > 2 else 1
    out = sys.argv[3] if len(sys.argv) > 3 else "/home/user/lotm_clips"
    download_episode_clips(slug, ep, out, limit=6)
