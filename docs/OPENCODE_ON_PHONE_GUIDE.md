# 📱 OpenCode ➔ EffectCraft Direct Wire Protocol Manual

> **Architecture Fact**: The socket at `127.0.0.1:9877` uses the **EffectCraft Native Control Protocol** (`docs/control-protocol.md`).  
> **Key Difference**: All commands are routed through the wrapper method `engine.execute` with `{"command": "<cmd_id>", "params": {...}}`.

---

## ⚡ The Exact JSON-RPC Wire Protocol

```json
// To create a composition:
{"id": 1, "method": "engine.execute", "params": {"command": "comp.new", "params": {"name": "MAIN", "width": 1920, "height": 1080, "fps": 30.0, "duration": 15.97}}}

// To inspect UI state / active comp / window:
{"id": 2, "method": "ui.inspect", "params": {}}

// To discover all available commands in the engine:
{"id": 3, "method": "engine.commands", "params": {}}

// To render an exact frame to storage:
{"id": 4, "method": "render.frame", "params": {"comp": "MAIN", "time": 0.0, "path": "/sdcard/Download/preview.png", "write": true}}
```

---

## 🚀 Split-Screen / Floating Window Requirement

On Android 14, background sockets are frozen by the OS power manager when switching apps:
1. Open **EffectCraft** in **Split-Screen** (or Floating Window).
2. Open **OpenCode** in the other half of the screen.
3. Both apps remain active and the socket never disconnects!

---

## 🛠️ Quick Probe Command for OpenCode

Run in OpenCode terminal:
```bash
python3 tools/local_controller.py
```
Or test with raw `nc`:
```bash
printf '{"id":1,"method":"ui.inspect","params":{}}\n' | nc 127.0.0.1 9877
```
