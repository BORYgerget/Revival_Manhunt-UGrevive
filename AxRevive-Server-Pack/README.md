# AxRevive Manhunt server setup pack

This is a sanitized setup/template based on the AxRevive Minecraft 26.3
multiplayer Manhunt server. It is not a byte-for-byte copy or a ready-to-run
server image.

## Requirements

- Minecraft Java server 26.3
- Java 25
- Fabric Loader 0.19.3
- The mod versions listed in [mods-and-versions.md](./mods-and-versions.md)

The release does not contain Minecraft server files or mod jars. Obtain those
from their official distribution pages, install the listed versions, then
place the Fabric launcher and server jar in this folder. Install the mods in
the server's `mods/` directory.

## Setup

1. Install the Fabric 26.3 server with Loader 0.19.3 using the official Fabric
   installer.
2. Add the mod jars listed in `mods-and-versions.md` to `mods/`.
3. Keep the included `config/` and `world/datapacks/` paths. The `start.sh`
   script expects `fabric-server-launch.jar` and `server.jar` in this folder.
4. Review `server.properties`, then add trusted players to the whitelist and
   grant operator access from the server console.
5. Read Mojang's EULA. Only if you agree, change `eula=false` to `eula=true`.
6. Start with `bash start.sh`.

The template enables online-mode and the whitelist, and disables RCON and the
management server. Change these settings deliberately before deployment.

## Included gameplay setup

- AxRevive is configured for diamond grave deposits, automatic item collection,
  revival teleporting, and a 2x next-cost multiplier.
- The WorldReset configuration has no private world seed; set one if desired.
- The included datapack reissues hunter compasses. The old tick function that
  forced the border to 6000 is not enabled, so it will not override a border
  restored by AxRevive. Configure any WorldReset lobby datapack required by
  your chosen WorldReset setup separately.

## Privacy and redistribution

This pack excludes the saved world, player/skin caches, operator and ban lists,
logs, crash reports, server secrets, and Minecraft/third-party mod binaries.
Each recipient must acquire the game server and mods under their respective
licenses and terms.

This project is almost 100% vibe-coded. Test carefully and keep backups.
