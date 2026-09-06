#!/usr/bin/env python3
"""Download Maven artifacts into the local .m2 repo using Python's TLS stack."""
from __future__ import annotations

import os
import ssl
import time
import urllib.error
import urllib.request
from pathlib import Path

M2 = Path.home() / ".m2" / "repository"
REPOS = [
    "https://maven.neoforged.net/releases",
    "https://repo.maven.apache.org/maven2",
    "https://maven.blamejared.com",
    "https://dl.cloudsmith.io/public/geckolib3/geckolib/maven",
    "https://maven.terraformersmc.com/releases",
]
CTX = ssl.create_default_context()

ARTIFACTS = [
    ("net.neoforged", "neoforge", "21.1.249", ["pom", "jar"]),
    ("net.neoforged.fancymodloader", "loader", "4.0.44", ["pom", "jar"]),
    ("io.github.llamalad7", "mixinextras-neoforge", "0.5.3", ["pom", "jar"]),
]


def dest_dir(group: str, name: str, version: str) -> Path:
    return M2 / group.replace(".", "/") / name / version


def download(url: str, dest: Path, retries: int = 8) -> bool:
    dest.parent.mkdir(parents=True, exist_ok=True)
    if dest.exists() and dest.stat().st_size > 0:
        print(f"exists {dest}")
        return True
    last_err = None
    for attempt in range(1, retries + 1):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0 prefetch"})
            with urllib.request.urlopen(req, context=CTX, timeout=60) as resp:
                data = resp.read()
            dest.write_bytes(data)
            print(f"ok {url} -> {dest} ({len(data)} bytes)")
            return True
        except Exception as exc:  # noqa: BLE001
            last_err = exc
            print(f"retry {attempt}/{retries} {url}: {exc}")
            time.sleep(min(2 ** attempt, 16))
    print(f"FAIL {url}: {last_err}")
    return False


def fetch_artifact(group: str, name: str, version: str, ext: str) -> bool:
    rel = f"{group.replace('.', '/')}/{name}/{version}/{name}-{version}.{ext}"
    target = dest_dir(group, name, version) / f"{name}-{version}.{ext}"
    for repo in REPOS:
        url = f"{repo.rstrip('/')}/{rel}"
        if download(url, target):
            return True
    return False


def main() -> int:
    failed = 0
    for group, name, version, exts in ARTIFACTS:
        for ext in exts:
            if not fetch_artifact(group, name, version, ext):
                failed += 1
    print(f"failed={failed}")
    return 1 if failed else 0


if __name__ == "__main__":
    raise SystemExit(main())
