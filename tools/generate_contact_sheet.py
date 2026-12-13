#!/usr/bin/env python3
"""
generate_contact_sheet.py
Extracts evenly spaced frames or specific beat timestamps from an MP4 video
and arranges them into a high-resolution review contact sheet (PNG) for visual inspection.
"""

import sys, os, subprocess, json
from pathlib import Path

def extract_contact_sheet(video_path: str, output_png: str, num_frames: int = 9, columns: int = 3):
    video = Path(video_path)
    if not video.exists():
        print(f"Error: Video file not found at {video_path}", file=sys.stderr)
        return False
        
    out = Path(output_png)
    out.parent.mkdir(parents=True, exist_ok=True)
    
    # Get video duration using ffprobe
    probe_cmd = [
        "ffprobe", "-v", "error", "-show_entries", "format=duration",
        "-of", "default=noprint_wrappers=1:nokey=1", str(video)
    ]
    try:
        duration = float(subprocess.check_output(probe_cmd).decode().strip())
    except Exception as e:
        print(f"Failed to probe video duration: {e}", file=sys.stderr)
        return False

    print(f"Video: {video.name} | Duration: {duration:.2f}s | Generating {num_frames} review frames...")
    
    rows = (num_frames + columns - 1) // columns
    
    # Calculate timestamps
    # Avoid first 0.1s and last 0.1s
    step = (duration - 0.2) / (num_frames - 1) if num_frames > 1 else 0
    timestamps = [0.1 + i * step for i in range(num_frames)]
    
    temp_dir = Path("/tmp/ec_contact_sheet")
    temp_dir.mkdir(parents=True, exist_ok=True)
    
    frame_files = []
    for idx, t in enumerate(timestamps):
        frame_file = temp_dir / f"frame_{idx:02d}.png"
        cmd = [
            "ffmpeg", "-y", "-ss", f"{t:.3f}", "-i", str(video),
            "-vframes", "1", "-vf", f"scale=640:-1,drawtext=text='T={t:.2f}s':fontcolor=white:fontsize=24:box=1:boxcolor=black@0.6:x=10:y=10",
            str(frame_file)
        ]
        subprocess.run(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        if frame_file.exists():
            frame_files.append(frame_file)
            
    if not frame_files:
        print("Error: No frames extracted", file=sys.stderr)
        return False
        
    # Tile frames using ffmpeg montage filter
    filter_inputs = "".join(f"[{i}:v]" for i in range(len(frame_files)))
    tile_filter = f"{filter_inputs}xstack=inputs={len(frame_files)}:layout="
    
    # Build xstack layout grid
    layouts = []
    for i in range(len(frame_files)):
        r = i // columns
        c = i % columns
        if c == 0 and r == 0:
            layouts.append("0_0")
        elif r == 0:
            layouts.append(f"{'+'.join([f'w0'] * c)}_0")
        elif c == 0:
            layouts.append(f"0_{'+'.join([f'h0'] * r)}")
        else:
            w_expr = "+".join(["w0"] * c)
            h_expr = "+".join(["h0"] * r)
            layouts.append(f"{w_expr}_{h_expr}")
            
    tile_filter += "|".join(layouts)
    
    montage_cmd = ["ffmpeg", "-y"]
    for f in frame_files:
        montage_cmd.extend(["-i", str(f)])
    montage_cmd.extend(["-filter_complex", tile_filter, str(out)])
    
    subprocess.run(montage_cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    
    # Cleanup temp frames
    for f in frame_files:
        f.unlink(missing_ok=True)
        
    if out.exists():
        print(f"✅ Contact sheet saved to {out} ({out.stat().st_size:,} bytes)")
        return True
    return False

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python3 generate_contact_sheet.py <input.mp4> <output.png> [num_frames]")
        sys.exit(1)
    n = int(sys.argv[3]) if len(sys.argv) > 3 else 9
    success = extract_contact_sheet(sys.argv[1], sys.argv[2], num_frames=n)
    sys.exit(0 if success else 1)
