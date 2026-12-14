#!/usr/bin/env python3
"""
EffectCraft Local Bridge Controller for OpenCode (On-Device Direct Socket)
Connects to EffectCraft's native engine server at 127.0.0.1:9877.

Exact Protocol:
- Method wrapper: "engine.execute", params: {"command": "<cmd_name>", "params": {...}}
- UI inspection: "ui.inspect", params: {}
- Command discovery: "engine.commands", params: {}
- Frame render: "render.frame", params: {"comp": "MAIN", "path": "/sdcard/Download/frame.png"}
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

    def send_raw(self, method, params=None):
        """Sends a JSON-RPC request formatted exactly as required by EffectCraft."""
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
                "ok": False,
                "error": f"Connection refused to {self.host}:{self.port}. Is EffectCraft visible on your phone screen (split-screen / floating window)?"
            }
        except Exception as e:
            return {"ok": False, "error": str(e)}

    def execute_command(self, command_id, params=None):
        """Executes an engine command via the 'engine.execute' RPC method."""
        return self.send_raw("engine.execute", {
            "command": command_id,
            "params": params or {}
        })

    # High-level discovered methods
    def inspect_ui(self):
        """Returns the full UI state, viewport dimensions, and active comp."""
        return self.send_raw("ui.inspect")

    def list_commands(self, filter_str=None):
        """Lists all registered engine commands and schemas."""
        return self.send_raw("engine.commands", {"filter": filter_str} if filter_str else {})

    def create_comp(self, name="MAIN_EDIT", width=1920, height=1080, fps=30.0, duration=15.97):
        """Creates a new composition."""
        return self.execute_command("comp.new", {
            "name": name,
            "width": width,
            "height": height,
            "fps": fps,
            "duration": duration
        })

    def import_footage(self, file_path):
        """Imports media from storage into project footage pool."""
        return self.execute_command("file.import", {"path": file_path})

    def add_footage_layer(self, comp=None, footage=None, start=0.0, duration=5.0):
        """Adds a footage layer to the timeline."""
        return self.execute_command("layer.newFootage", {
            "comp": comp,
            "footage": footage,
            "start": start,
            "duration": duration
        })

    def add_text_layer(self, text="@jadestar_23", font_size=36.0, comp=None):
        """Adds a text layer."""
        return self.execute_command("layer.newText", {
            "comp": comp,
            "text": text,
            "fontSize": font_size
        })

    def render_frame(self, comp=None, time=0.0, output_path="/sdcard/Download/frame.png"):
        """Renders an exact frame to PNG."""
        return self.send_raw("render.frame", {
            "comp": comp,
            "time": time,
            "path": output_path,
            "write": True
        })

if __name__ == "__main__":
    client = EffectCraftClient()
    print("Testing native EffectCraft protocol at 127.0.0.1:9877...")
    res = client.inspect_ui()
    print("UI Inspect Response:\n", json.dumps(res, indent=2))
    
    if res.get("ok"):
        print("\nListing available engine commands...")
        cmds = client.list_commands()
        print(f"Found {len(cmds.get('result', []))} registered engine commands!")
