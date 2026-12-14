#!/usr/bin/env python3
"""
EffectCraft Local Bridge Controller for OpenCode (On-Device Direct Socket)
Connects directly to EffectCraft's local TCP server at 127.0.0.1:9877 on Android.
"""

import socket
import json
import sys
import time

HOST = "127.0.0.1"
PORT = 9877
TIMEOUT = 5.0

class EffectCraftClient:
    def __init__(self, host=HOST, port=PORT):
        self.host = host
        self.port = port
        self.cmd_id = 1

    def send_command(self, method, params=None):
        """Sends a JSON-RPC command to EffectCraft over local TCP socket."""
        payload = {
            "id": self.cmd_id,
            "method": method,
            "params": params or {}
        }
        self.cmd_id += 1
        raw_data = (json.dumps(payload) + "\n").encode("utf-8")

        try:
            with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                s.settimeout(TIMEOUT)
                s.connect((self.host, self.port))
                s.sendall(raw_data)
                
                response_data = b""
                while True:
                    chunk = s.recv(4096)
                    if not chunk:
                        break
                    response_data += chunk
                    if b"\n" in chunk:
                        break
                        
                if response_data:
                    return json.loads(response_data.decode("utf-8").strip())
                return {"status": "ok", "message": "Command sent, no response data"}
        except ConnectionRefusedError:
            return {
                "status": "error",
                "error": f"Connection refused to {self.host}:{self.port}. Is EffectCraft open and running on your phone?"
            }
        except Exception as e:
            return {"status": "error", "error": str(e)}

    # High-level editing macros
    def ping(self):
        return self.send_command("ping")

    def create_comp(self, name="MAIN_EDIT", width=1920, height=1080, fps=30.0, duration=15.97):
        return self.send_command("comp.new", {
            "name": name,
            "width": width,
            "height": height,
            "fps": fps,
            "duration": duration
        })

    def import_file(self, file_path):
        return self.send_command("file.import", {"path": file_path})

    def add_footage_layer(self, comp_id, footage_id, start_time=0.0, end_time=5.0):
        return self.send_command("layer.newFootage", {
            "compId": comp_id,
            "footageId": footage_id,
            "startTime": start_time,
            "endTime": end_time
        })

    def add_watermark(self, comp_id, text="@jadestar_23", font_size=36.0, opacity=0.34):
        """Applies JadeStar Standing Law 5 Watermark Contract."""
        return self.send_command("layer.newText", {
            "compId": comp_id,
            "text": text,
            "fontSize": font_size,
            "color": [1.0, 1.0, 1.0, opacity],
            "position": [960.0, 960.0]  # bottom center
        })

    def render_project(self, comp_id, output_path="/sdcard/Download/MASTER_EDIT.mp4"):
        return self.send_command("renderQueue.add", {
            "compId": comp_id,
            "outputPath": output_path
        })

if __name__ == "__main__":
    client = EffectCraftClient()
    print("Testing connection to EffectCraft on phone (127.0.0.1:9877)...")
    res = client.ping()
    print("Response:", json.dumps(res, indent=2))
