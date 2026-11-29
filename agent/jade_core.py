#!/usr/bin/env python3
"""JADE agent core — P0.

Runs inside the workshop (proot Debian python3). Same tool-loop shape we use
in the studio: declared tools, JSON args, streaming log lines to stdout that
the Kotlin bridge parses into chat tool-cards.

LLM backend: OpenAI-compatible chat completions (user key, env JADE_API_KEY,
base env JADE_API_BASE). Offline on-device backend lands in P4 via llama.cpp.

Everything is stdlib-only so it runs on the bare workshop python.
"""
import json, os, subprocess, sys, time, urllib.request

TOOLS = [
    {"name": "bash", "desc": "run a shell command in the workshop",
     "params": {"cmd": "str"}},
    {"name": "ffmpeg", "desc": "run ffmpeg with args",
     "args": {"args": "str"}},
    {"name": "fetch", "desc": "download a URL to the work dir",
     "args": {"url": "str", "out": "str"}},
    {"name": "render", "desc": "run composer on a project JSON",
     "args": {"project": "str", "out": "str"}},
    {"name": "check", "desc": "pre-flight validate a project JSON",
     "args": {"project": "str"}},
]

WORK = os.environ.get("JADE_WORK", os.path.expanduser("~/work"))
os.makedirs(WORK, exist_ok=True)


def log(kind, **kw):
    print(json.dumps({"t": kind, **kw}), flush=True)


def call_tool(name, args):
    try:
        if name == "bash":
            p = subprocess.run(args["cmd"], shell=True, cwd=WORK,
                               capture_output=True, text=True, timeout=600)
            return {"code": p.returncode, "out": (p.stdout + p.stderr)[-4000:]}
        if name == "ffmpeg":
            p = subprocess.run(["ffmpeg", "-hide_banner"] + args["args"].split(),
                               cwd=WORK, capture_output=True, text=True, timeout=3600)
            return {"code": p.returncode, "out": p.stderr[-3000:]}
        if name == "fetch":
            req = urllib.request.Request(args["url"], headers={"User-Agent": "jade/0.1"})
            with urllib.request.urlopen(req, timeout=120) as r, \
                 open(os.path.join(WORK, args["out"]), "wb") as f:
                while True:
                    chunk = r.read(1 << 20)
                    if not chunk:
                        break
                    f.write(chunk)
            return {"ok": True, "path": args["out"]}
        if name in ("render", "check"):
            flag = ["--check"] if name == "check" else []
            p = subprocess.run(
                ["python3", os.path.expanduser("~/tools/composer.py"),
                 "--project", args["project"], "--out",
                 args.get("out", os.path.join(WORK, "out.mp4"))] + flag,
                cwd=WORK, capture_output=True, text=True, timeout=14400)
            return {"code": p.returncode, "out": (p.stdout + p.stderr)[-4000:]}
        return {"error": f"unknown tool {name}"}
    except Exception as e:
        return {"error": str(e)}


def chat(messages):
    """One LLM round-trip, OpenAI-compatible."""
    key = os.environ.get("JADE_API_KEY")
    base = os.environ.get("JADE_API_BASE", "https://api.openai.com/v1")
    if not key:
        return {"role": "assistant",
                "content": "[no JADE_API_KEY set — add one in Settings]"}
    body = json.dumps({
        "model": os.environ.get("JADE_MODEL", "gpt-4o-mini"),
        "messages": messages,
        "stream": False,
    }).encode()
    req = urllib.request.Request(
        f"{base}/chat/completions", data=body,
        headers={"Authorization": f"Bearer {key}",
                 "Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=180) as r:
        return json.loads(r.read())["choices"][0]["message"]


def main():
    log("boot", msg="jade core up", tools=[t["name"] for t in TOOLS])
    history = [{"role": "system", "content":
                "You are JADE, an AI video-editing agent with a real workshop: "
                "bash, ffmpeg, fetch, composer render, project check. Plan in "
                "composer project-JSON grammar. Be concrete, verify with check."}]
    for line in sys.stdin:
        line = line.strip()
        if not line:
            continue
        try:
            req = json.loads(line)
        except json.JSONDecodeError:
            log("error", detail="bad json")
            continue
        if req.get("op") == "say":
            history.append({"role": "user", "content": req["text"]})
            try:
                msg = chat(history)
            except Exception as e:
                log("agent", text=f"[llm error: {e}]")
                continue
            history.append(msg)
            log("agent", text=msg.get("content", ""))
        elif req.get("op") == "tool":
            log("tool", name=req["name"], phase="start")
            t0 = time.time()
            res = call_tool(req["name"], req.get("args", {}))
            log("tool", name=req["name"], phase="done",
                ms=int((time.time() - t0) * 1000), result=res)


if __name__ == "__main__":
    main()
