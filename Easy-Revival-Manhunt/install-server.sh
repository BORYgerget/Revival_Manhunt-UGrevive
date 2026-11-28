#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v java >/dev/null 2>&1; then
  echo "Java 25 is required. Install it before setting up the server." >&2
  exit 1
fi

java_version=$(java -XshowSettings:properties -version 2>&1 |
  awk -F'= ' '/java.specification.version/ { print $2; exit }')
if [[ ! "$java_version" =~ ^[0-9]+$ ]] || (( java_version < 25 )); then
  echo "Java 25 or newer is required; found '${java_version:-unknown}'." >&2
  exit 1
fi

if ! command -v curl >/dev/null 2>&1; then
  echo "curl is required to download the official Fabric installer." >&2
  exit 1
fi

if ! command -v python3 >/dev/null 2>&1; then
  echo "Python 3 is required to download and verify the server mods." >&2
  exit 1
fi

if [[ -e fabric-server-launch.jar || -e server.jar || -d libraries || -d versions ]]; then
  echo "A server launcher or Minecraft server jar already exists here." >&2
  echo "Move it elsewhere before running this installer; existing files are not overwritten." >&2
  exit 1
fi

installer=$(mktemp "${TMPDIR:-/tmp}/fabric-installer.XXXXXX.jar")
trap 'rm -f "$installer"' EXIT

curl --fail --location --retry 3 \
  https://maven.fabricmc.net/net/fabricmc/fabric-installer/1.1.2/fabric-installer-1.1.2.jar \
  --output "$installer"
java -jar "$installer" server \
  -dir "$PWD" \
  -mcversion 26.3 \
  -loader 0.20.1 \
  -downloadMinecraft

python3 install-mods.py
echo "Fabric server and Easy Revival Manhunt mods are installed."
