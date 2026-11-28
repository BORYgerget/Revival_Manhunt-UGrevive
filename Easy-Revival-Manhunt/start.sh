#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [ ! -f fabric-server-launch.jar ] || [ ! -f server.jar ]; then
  echo "Install the Fabric 26.3 server files first; see README.md." >&2
  exit 1
fi

exec java -Xms2G -Xmx4G -jar fabric-server-launch.jar nogui
