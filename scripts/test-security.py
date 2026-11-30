from pathlib import Path
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
manifest = ET.parse(root / "app/src/main/AndroidManifest.xml").getroot()
gradle = (root / "app/build.gradle.kts").read_text(encoding="utf-8")
android = "{http://schemas.android.com/apk/res/android}"
app = manifest.find("application")
if app is None:
    raise SystemExit("Missing application element")
if app.get(android + "allowBackup") != "false":
    raise SystemExit("Android backup must remain disabled")
if app.get(android + "usesCleartextTraffic") != "false":
    raise SystemExit("Cleartext network traffic must remain disabled")
if "isMinifyEnabled = true" not in gradle or "isShrinkResources = true" not in gradle:
    raise SystemExit("Mobile release builds must enable code and resource shrinking")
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
import re

secret_patterns = [
    re.compile(r"gh[pousr]_[A-Za-z0-9]{20,}"),
    re.compile(r"github_pat_[A-Za-z0-9_]{20,}"),
    re.compile(r"AKIA[0-9A-Z]{16}"),
    re.compile(r"AIza[0-9A-Za-z_-]{35}"),
    re.compile(r"xox[baprs]-[A-Za-z0-9-]{20,}"),
    re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    re.compile(r"""(?:api[_-]?key|access[_-]?token|client[_-]?secret)\s*[:=]\s*[\'"][A-Za-z0-9_./+-]{24,}[\'"]""", re.IGNORECASE),
]
text_extensions = {".kt", ".java", ".js", ".json", ".xml", ".gradle", ".kts", ".properties", ".yml", ".yaml", ".sh", ".py", ".md", ".txt"}
for file in root.rglob("*"):
    if not file.is_file() or file.suffix.lower() not in text_extensions or ".git" in file.parts:
        continue
    try:
        source = file.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    for secret_pattern in secret_patterns:
        if secret_pattern.search(source):
            raise SystemExit("Possible hard-coded credential found in " + str(file.relative_to(root)))

print("Mobile security configuration checks passed.")
