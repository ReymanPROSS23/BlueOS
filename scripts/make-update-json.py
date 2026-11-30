#!/usr/bin/env python3
# Part of BlueOS by m89wppy: https://github.com/m89wppy/BlueOS
"""Adds a released BlueOS zip to updates/<device>.json — the list «Обновление системы» (LineageOS' Updater, pointed
here by config/blueos.mk) reads on the phone to install new builds over the air.

usage: scripts/make-update-json.py <BlueOS-…-<device>-<date>.zip> <download url> [--type UNOFFICIAL] [--dry-run]

The url is where the zip can be downloaded (the GitHub release asset). The phone offers an entry only if it is newer
than the build it runs (datetime), for the same Android (os_sdk_level) and release type (ro.lineage.releasetype).
ota_property_files lets the Updater install while downloading (A/B phones). Newest first; an entry with the same
file name is replaced. Publish = commit + push (the user's «да»), no build needed.
"""
import argparse
import hashlib
import json
import os
import re
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def metadata(zip_path):
    with zipfile.ZipFile(zip_path) as z:
        text = z.read("META-INF/com/android/metadata").decode()
    return dict(line.split("=", 1) for line in text.splitlines() if "=" in line)


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(1 << 20), b""):
            h.update(block)
    return h.hexdigest()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("zip")
    ap.add_argument("url")
    ap.add_argument("--type", default="UNOFFICIAL")
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args()
    if not a.url.startswith("https://"):
        sys.exit("the url must be https:// (the Updater refuses anything else)")
    name = os.path.basename(a.zip)
    m = re.match(r"BlueOS-([0-9][0-9.]*)-([a-z0-9_]+)-", name)
    if not m:
        sys.exit("not a BlueOS zip name: " + name)
    version, device = m.group(1), m.group(2)
    md = metadata(a.zip)
    if md.get("pre-device", device) != device:
        sys.exit("the zip is for %s, its name says %s" % (md.get("pre-device"), device))
    entry = {
        "datetime": int(md["post-timestamp"]),
        "type": a.type,
        "version": version,
        "files": [{
            "filename": name,
            "url": a.url,
            "size": os.path.getsize(a.zip),
            "sha256": sha256(a.zip),
            "os_sdk_level": int(md["post-sdk-level"]),
            "os_patch_level": md.get("post-security-patch-level"),
            "ota_property_files": md.get("ota-property-files", "").strip() or None,
        }],
    }
    out = os.path.join(ROOT, "updates", device + ".json")
    entries = json.load(open(out)) if os.path.exists(out) else []
    entries = [e for e in entries if e["files"][0]["filename"] != name] + [entry]
    entries.sort(key=lambda e: e["datetime"], reverse=True)
    text = json.dumps(entries, indent=2, ensure_ascii=False) + "\n"
    if a.dry_run:
        print(text)
        return
    os.makedirs(os.path.dirname(out), exist_ok=True)
    open(out, "w").write(text)
    print("%s: %d build(s), newest %s" % (out, len(entries), entries[0]["files"][0]["filename"]))


if __name__ == "__main__":
    main()
