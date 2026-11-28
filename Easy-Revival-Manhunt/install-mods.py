#!/usr/bin/env python3
"""Install the pinned Minecraft 26.3 server mods from their upstream sources."""

import argparse
import hashlib
import json
import os
import sys
import tempfile
import urllib.error
import urllib.request
from pathlib import Path


ROOT = Path(__file__).resolve().parent
MODS_DIR = ROOT / "mods"
USER_AGENT = "UGrevive Easy-Revival-Manhunt/1.5.0 (https://github.com/BORYgerget/Revival_Manhunt-UGrevive)"
MODRINTH_PROJECTS = [
    ("P7dR8mSH", "0.167.0+26.3"),
    ("yn9u3ypm", "3.13.0+26.3"),
    ("xGdtZczs", "0.18.7+26.3"),
    ("LfV3RCjF", "18+mod"),
    ("Ha28R6CL", "1.14.2+kotlin.2.4.21"),
    ("Rt1mrUHm", "1.11.0+26.3"),
]
OPTIONAL_PROJECTS = {
    "skinrestorer": ("ghrZDhGW", "2.11.1+26.3-fabric"),
    "piglin-bartering": ("mojyuTzN", "1.10.0+MC26.3.x"),
}
WORLDRESET_URL = (
    "https://github.com/Libreh/WorldReset/releases/download/"
    "0.2.2%2B26.3/worldreset-0.2.2%2B26.3.jar"
)
WORLDRESET_SHA256 = "9f4e5e76d9db60a06ce96a256822e88ce62cce70321f9d1fc0b0c73a3862b0e3"
UGREVIVE_JAR = "UGrevive-fabric-mc26.3-1.5.0+mc26.3.jar"


def fetch_json(url):
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.load(response)


def file_hash(path, algorithm):
    digest = hashlib.new(algorithm)
    with path.open("rb") as file:
        for chunk in iter(lambda: file.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def download_verified(url, filename, algorithm, expected_hash):
    if Path(filename).name != filename:
        raise ValueError(f"Upstream supplied an invalid file name: {filename!r}")

    target = MODS_DIR / filename
    if target.exists():
        if file_hash(target, algorithm) == expected_hash:
            print(f"Already installed and verified: {filename}")
            return
        raise FileExistsError(f"Refusing to overwrite an existing, unverified file: {target}")

    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    temp_path = None
    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            with tempfile.NamedTemporaryFile(dir=MODS_DIR, prefix=".download-", delete=False) as temp:
                temp_path = Path(temp.name)
                while True:
                    chunk = response.read(1024 * 1024)
                    if not chunk:
                        break
                    temp.write(chunk)

        actual_hash = file_hash(temp_path, algorithm)
        if actual_hash != expected_hash:
            raise ValueError(
                f"Hash verification failed for {filename}: expected {expected_hash}, got {actual_hash}"
            )
        os.replace(temp_path, target)
        temp_path = None
        print(f"Installed and verified: {filename}")
    finally:
        if temp_path is not None:
            temp_path.unlink(missing_ok=True)


def install_modrinth(project_id, version_number):
    versions = fetch_json(f"https://api.modrinth.com/v2/project/{project_id}/version")
    version = next(
        (
            candidate
            for candidate in versions
            if candidate["version_number"] == version_number
            and "26.3" in candidate["game_versions"]
            and "fabric" in candidate["loaders"]
        ),
        None,
    )
    if version is None:
        raise ValueError(f"No Fabric 26.3 release found for {project_id} version {version_number}")

    files = version["files"]
    selected = next((item for item in files if item.get("primary")), files[0] if files else None)
    if selected is None or not selected.get("hashes", {}).get("sha512"):
        raise ValueError(f"Missing primary file or SHA-512 hash for {project_id} {version_number}")

    download_verified(
        selected["url"],
        selected["filename"],
        "sha512",
        selected["hashes"]["sha512"],
    )


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--with-skinrestorer",
        action="store_true",
        help="also install optional SkinRestorer for player skins",
    )
    parser.add_argument(
        "--with-piglin-bartering",
        action="store_true",
        help="also install optional Custom Piglin Bartering",
    )
    args = parser.parse_args()

    MODS_DIR.mkdir(exist_ok=True)
    ugrevive_path = MODS_DIR / UGREVIVE_JAR
    if not ugrevive_path.is_file():
        raise FileNotFoundError(
            f"{UGREVIVE_JAR} is missing. Use the Easy Revival Manhunt release setup ZIP "
            "or build UGrevive and place its 26.3 jar in ./mods."
        )

    for project_id, version_number in MODRINTH_PROJECTS:
        install_modrinth(project_id, version_number)

    download_verified(
        WORLDRESET_URL,
        "worldreset-0.2.2+26.3.jar",
        "sha256",
        WORLDRESET_SHA256,
    )

    optional = []
    if args.with_skinrestorer:
        optional.append(OPTIONAL_PROJECTS["skinrestorer"])
    if args.with_piglin_bartering:
        optional.append(OPTIONAL_PROJECTS["piglin-bartering"])
    for project_id, version_number in optional:
        install_modrinth(project_id, version_number)

    print("Server mods are installed. Review server.properties and the EULA before starting.")


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, urllib.error.URLError, json.JSONDecodeError) as error:
        print(f"Mod installation failed: {error}", file=sys.stderr)
        sys.exit(1)
