"""Read-only source guards for TestBench. Usage: python .testbench/static_guard.py <check>."""

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ANDROID = "{http://schemas.android.com/apk/res/android}"
TOOLS = "{http://schemas.android.com/tools}"
SELF_UPDATE = {
    "android.permission.REQUEST_INSTALL_PACKAGES",
    "android.permission.REQUEST_DELETE_PACKAGES",
}


def permissions(manifest):
    """Self-update permissions in a manifest, mapped to their tools:node value."""
    return {
        e.get(ANDROID + "name"): e.get(TOOLS + "node")
        for e in ET.parse(manifest).getroot().iter("uses-permission")
        if e.get(ANDROID + "name") in SELF_UPDATE
    }


def play_safe():
    """Manifests, network config, assets, and DEX sources that reach ProdRelease stay Play-safe."""
    errors = []
    for module in ("androidCMP", "composeApp"):
        for manifest in (ROOT / module / "src").glob("*/AndroidManifest.xml"):
            if manifest.parent.name in ("debug", "Git"):
                continue
            for name, node in permissions(manifest).items():
                if node != "remove":
                    errors.append(f"{manifest.relative_to(ROOT)} declares {name}")
    prod = permissions(ROOT / "androidCMP/src/Prod/AndroidManifest.xml")
    for name in sorted(SELF_UPDATE):
        if prod.get(name) != "remove":
            errors.append(f"Prod manifest no longer removes {name}")

    net_cfg = ROOT / "composeApp/src/androidMain/res/xml/network_security_config.xml"
    net_root = ET.parse(net_cfg).getroot()
    base_cfg = net_root.find("base-config")
    if base_cfg is None or base_cfg.get("cleartextTrafficPermitted") != "false":
        errors.append("composeApp network_security_config.xml must set base-config cleartextTrafficPermitted=false")
    for cert in net_root.iter("certificates"):
        if cert.get("src") == "user":
            errors.append("composeApp network_security_config.xml must not trust user CA certificates in Prod")

    if (ROOT / "androidCMP/src/main/assets/vm_new.js").exists():
        errors.append("Dead asset androidCMP/src/main/assets/vm_new.js must not ship")

    banned_updater = re.compile(r"android\.content\.pm\.PackageInstaller|ACTION_MANAGE_UNKNOWN_APP_SOURCES")
    prod_roots = [
        ROOT / "composeApp/src",
        ROOT / "androidCMP/src/main",
        ROOT / "androidCMP/src/Prod",
    ]
    for src_root in prod_roots:
        if not src_root.exists():
            continue
        for kt_file in src_root.rglob("*.kt"):
            text = kt_file.read_text(encoding="utf-8")
            if banned_updater.search(text):
                errors.append(f"{kt_file.relative_to(ROOT)} references PackageInstaller/unknown-sources in Prod sources")
    return errors


def strings(folder):
    found = {}
    for file in folder.glob("*.xml"):
        for e in ET.parse(file).getroot().findall("string"):
            found[e.get("name")] = "".join(e.itertext())
    return found


def format_args(value):
    return sorted(set(re.findall(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[sdf]", value.replace("%%", ""))))


def string_formats():
    """Every translated string keeps the placeholders of the English one."""
    res = ROOT / "composeApp/src/commonMain/composeResources"
    base = strings(res / "values")
    errors = []
    for folder in sorted(res.glob("values-*")):
        for name, value in strings(folder).items():
            if name in base and format_args(value) != format_args(base[name]):
                errors.append(f"{folder.name}/{name}: {format_args(value)} != {format_args(base[name])}")
    return errors


def theme():
    """Dark/Light only: no system-theme lookup and no Follow System option."""
    banned = re.compile(r"isSystemInDarkTheme\s*\(|[\">]Follow [Ss]ystem|ThemeMode\.(SYSTEM|FOLLOW_SYSTEM)")
    errors = []
    for module in ("composeApp", "androidCMP"):
        for file in (ROOT / module / "src").rglob("*"):
            if file.suffix not in (".kt", ".xml") or "test" in file.relative_to(ROOT).parts[2].lower():
                continue
            for number, line in enumerate(file.read_text(encoding="utf-8").splitlines(), 1):
                if banned.search(line):
                    errors.append(f"{file.relative_to(ROOT)}:{number}: {line.strip()}")
    return errors


if __name__ == "__main__":
    checks = {"play_safe": play_safe, "string_formats": string_formats, "theme": theme}
    problems = checks[sys.argv[1]]()
    print("\n".join(problems[:40]) or f"{sys.argv[1]}: OK")
    sys.exit(1 if problems else 0)
