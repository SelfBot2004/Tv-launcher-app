from pathlib import Path
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
manifest = ET.parse(root / "app/src/main/AndroidManifest.xml").getroot()
android = "{http://schemas.android.com/apk/res/android}"
app = manifest.find("application")
if app is None:
    raise SystemExit("Missing application element")
if app.get(android + "allowBackup") != "false":
    raise SystemExit("Android backup must remain disabled")
if app.get(android + "usesCleartextTraffic") != "false":
    raise SystemExit("Cleartext network traffic must remain disabled")
if manifest.findall("uses-permission"):
    raise SystemExit("Mobile app should not request Android permissions without a reviewed feature requirement")
workflow = (root / ".github/workflows/android.yml").read_text(encoding="utf-8")
if "permissions:" not in workflow or "contents: read" not in workflow or "persist-credentials: false" not in workflow:
    raise SystemExit("Mobile CI permissions/checkout hardening missing")
for line in workflow.splitlines():
    if "uses:" in line and "@" in line:
        ref = line.rsplit("@", 1)[1].strip()
        if len(ref) != 40 or any(c not in "0123456789abcdef" for c in ref.lower()):
            raise SystemExit("CI action is not pinned to a full commit SHA: " + line.strip())
print("Mobile security configuration checks passed.")
