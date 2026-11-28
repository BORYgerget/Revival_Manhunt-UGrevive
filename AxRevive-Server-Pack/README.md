# AxRevive Manhunt server setup

This is a sanitized Minecraft Java 26.3 server template, not a prebuilt server.
It contains safe starter configuration, an AxRevive setup, a compass datapack,
and scripts to install the official Fabric server and start it. It excludes
Minecraft and third-party binaries, worlds, player/operator data, caches, and
secrets.

## Requirements

- Minecraft Java Edition 26.3 and Java 25
- Fabric Loader 0.20.1
- Internet access for the Fabric installer and manually acquired mods

## Install

1. Download and extract this setup pack. On systems without `unzip`, Python
   can extract it with `python3 -m zipfile -e AxRevive-Manhunt-Server-Setup-26.3.zip .`.
2. From this directory, run `bash install-server.sh`. It downloads the
   Fabric Installer from Fabric's official Maven repository and installs
   Minecraft 26.3 with Fabric Loader 0.20.1. It refuses to overwrite an
   existing installation.
3. Download the mod versions listed in
   [mods-and-versions.md](./mods-and-versions.md) from their linked upstream
   pages. Put the `.jar` files in this directory's `mods/` folder. Do not
   rename mod files or install client-only files.
4. Review `server.properties`, especially `online-mode`, `white-list`, and
   `server-port`. The template keeps online authentication and the whitelist
   enabled; RCON and the management server are disabled.
5. Read and agree to the [Minecraft EULA](https://www.minecraft.net/eula).
   Only then change `eula=false` to `eula=true` in `eula.txt`.
6. Start the server with `bash start.sh`. Add trusted players to the whitelist
   and grant operator access through the server console.

The recommended mod versions and their roles, project links, and jar-declared
licenses are in the manifest. AxRevive requires FaGraves; its jar metadata
declares `UNLICENSED`, and it is not included here. Obtain permission from
the FaGraves owner before use. ManHunt and WorldReset provide optional AxRevive
integrations. WorldReset's lobby datapack is not included; configure that
separately if your WorldReset setup needs one.

## Included gameplay defaults

- AxRevive uses diamond grave deposits, automatic item collection, revival
  teleporting, and a 2x next-cost multiplier.
- The compass datapack reissues hunter compasses. It does not force a fixed
  world border, so it will not override the border restored by AxRevive.
- `start.sh` launches the Fabric server with 2-4 GB of memory. Adjust the
  Java memory arguments for your host as needed.

## Redistribution and project disclosure

Do not add Minecraft or third-party mod jars, saved worlds, player/operator
data, logs, caches, or credentials to a public copy of this pack. Third-party
projects retain their own licenses and terms. This project is almost 100%
vibe-coded; test carefully and keep backups.
