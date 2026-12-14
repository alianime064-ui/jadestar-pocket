# 📱 OpenCode ➔ EffectCraft Direct On-Device Control Guide

> **Setup**: You have **OpenCode** and **EffectCraft** running on the same Android phone.  
> **Advantage**: Zero cloud latency, zero GitHub Issues relay polling. Commands travel instantly over your phone's internal loopback socket (`127.0.0.1:9877`).

---

## ⚡ How It Works Under the Hood

```
[ OpenCode on Phone ] ── (TCP Localhost: 127.0.0.1:9877) ──► [ EffectCraft Studio Engine ]
         │                                                            │
  (Downloads clips to                                          (Renders on Adreno/Mali
   /sdcard/Download/)                                           Vulkan GPU to MP4)
```

1. **EffectCraft** starts a local JSON-RPC server on port `9877`.
2. **OpenCode** runs Python scripts that connect directly to `127.0.0.1:9877`.
3. **Shared Storage**: Both apps have access to `/sdcard/Download/` (or `/storage/emulated/0/Download/`).

---

## 🚀 Step 1: Open Both Apps on Your Phone

1. **Launch EffectCraft**: Open the app and leave it running (or in split-screen / background).
2. **Launch OpenCode**: Open your terminal in OpenCode.

---

## 🛠️ Step 2: Test the Connection (1 Second)

In your OpenCode terminal, run:

```bash
cd jadestar-pocket
python3 tools/local_controller.py
```

If EffectCraft is running, you will instantly get:
```json
{
  "id": 1,
  "result": {
    "status": "ready",
    "engine": "EffectCraft Vulkan 0.2.0",
    "gpu": "Adreno (TM) 740"
  }
}
```

---

## 🎬 Step 3: Complete Workflow Example in OpenCode

Here is how OpenCode can download a clip, import it into EffectCraft, and build an edit automatically:

```python
from tools.local_controller import EffectCraftClient

ec = EffectCraftClient()

# 1. Create a 16:9 1080p Composition
comp = ec.create_comp(name="JJK_YOUTH", width=1920, height=1080, fps=30.0, duration=15.97)
comp_id = comp["result"]["compId"]

# 2. Import downloaded clips from your phone's Download folder
f1 = ec.import_file("/sdcard/Download/gojo_youth.mp4")
f2 = ec.import_file("/sdcard/Download/geto_departure.mp4")

# 3. Add footage layers to the timeline
ec.add_footage_layer(comp_id, footage_id=f1["result"]["footageId"], start_time=0.0, end_time=6.9)
ec.add_footage_layer(comp_id, footage_id=f2["result"]["footageId"], start_time=6.9, end_time=15.97)

# 4. Apply Watermark Contract (@jadestar_23)
ec.add_watermark(comp_id, text="@jadestar_23", font_size=36.0, opacity=0.34)

# 5. Export Master Video via Phone GPU
ec.render_project(comp_id, output_path="/sdcard/Download/JJK_MASTER_PHONE.mp4")
print("Rendering started on phone GPU!")
```

---

## 💡 Troubleshooting & Android Permissions

* **Permission Check**: Make sure EffectCraft has "All files access" (or Media permission) granted in Android Settings $\rightarrow$ Apps $\rightarrow$ EffectCraft $\rightarrow$ Permissions.
* **Background Keep-Alive**: On Android 14, disable "Battery Optimization" for EffectCraft so the OS doesn't sleep the socket when switching tabs.
