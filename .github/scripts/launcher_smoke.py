"""Exercise the installed launcher on the Actions emulator using Android's UI hierarchy."""
import re
import subprocess
import time
from pathlib import Path
from xml.etree import ElementTree as ET


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=35)


def find(label, attribute=None):
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/amber-screen.xml")
            tree = ET.fromstring(adb("exec-out", "cat", "/sdcard/amber-screen.xml"))
            for node in tree.iter("node"):
                fields = [attribute] if attribute else ["text", "content-desc"]
                if any(node.get(field) == label for field in fields):
                    return node
        except (subprocess.CalledProcessError, ET.ParseError):
            pass
        time.sleep(.4)
    raise RuntimeError(f"Could not find {label!r} on the current screen")


def tap(label):
    bounds = find(label).get("bounds")
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", bounds))
    adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))


adb("shell", "wm", "dismiss-keyguard")
adb("install", "-r", "app/build/outputs/apk/debug/app-debug.apk")
adb("shell", "cmd", "package", "set-home-activity", "com.amberos.launcher/.MainActivity")
adb("shell", "input", "keyevent", "KEYCODE_HOME")
find("Add widget")
find("Library")
Path("amber-home.png").write_bytes(adb("exec-out", "screencap", "-p"))
tap("Library")
find("App Library")
tap("Home")
tap("Search")
find("Device shortcuts")
adb("shell", "input", "text", "12-5")
find("= 7")
tap("Close search")
tap("Add widget")
find("Add a widget")
tap("Close")
tap("Control Center")
find("Media volume")
adb("shell", "input", "keyevent", "KEYCODE_BACK")
find("Add widget")
print("Home role, library, search calculation, widget picker, and Control Center passed.")
