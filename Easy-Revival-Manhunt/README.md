# Easy Revival Manhunt server setup

This is a preconfigured Minecraft Java 26.3 server template for Manhunt games
with multiple runners. The release ZIP includes the precompiled UGrevive mod,
starter configuration, a compass datapack, and scripts to install the official
Fabric server and fetch compatible third-party mods. Minecraft and third-party
mod binaries are not bundled.

## Requirements

- Minecraft Java Edition 26.3 and Java 25
- Internet access
- `curl` and Python 3 for the installers

## Windows quick setup

Windows users can use the PowerShell guide and scripts instead of the Bash
commands. Open PowerShell in the extracted setup directory and run:

```powershell
.\install-server.ps1
.\start.ps1
```

See [WINDOWS-QUICK-START.md](./WINDOWS-QUICK-START.md) for Java 25 installation,
PowerShell execution-policy help, optional mods, stopping the server, and
troubleshooting.

## Install

1. Download and extract the release ZIP. If `unzip` is unavailable, Python can
   extract it with
   `python3 -m zipfile -e UGrevive-Server-Setup-26.3.zip .`.
2. From this directory run `bash install-server.sh`. It installs Minecraft
   26.3 with Fabric Loader 0.20.1 using Fabric's official installer, then
   downloads the listed server mods from their upstream sources and verifies
   their published hashes. Existing server files and mismatched mod files are
   not overwritten.
3. Optional additions can be downloaded with:

   ```bash
   python3 install-mods.py --with-skinrestorer
   python3 install-mods.py --with-piglin-bartering
   ```

   SkinRestorer is useful for offline-mode skins. Custom Piglin Bartering is
   optional and is not required for revival. See
   [mods-and-versions.md](./mods-and-versions.md) for all versions, links,
   roles, and license details.
4. Review `server.properties`, especially `online-mode`, `white-list`, and
   `server-port`. The template keeps online authentication and the whitelist
   enabled; RCON and the management server are disabled.
5. Read and agree to the [Minecraft EULA](https://www.minecraft.net/eula).
   Only then change `eula=false` to `eula=true` in `eula.txt`.
6. Start the server with `bash start.sh`. Add trusted players to the whitelist
   and grant operator access through the server console.

## Offline mode and skins

The server gameplay and UGrevive work with `online-mode=false`. SkinRestorer
can restore skins for offline-mode players when installed and configured.
Offline mode disables Mojang authentication, so do not expose an offline
backend directly to the internet. Use a correctly configured trusted proxy
with secure forwarding or keep the server on a private network. Keep
`online-mode=true` unless you have deliberately secured the offline backend.
Changing between online and offline mode changes player UUIDs.

## Included gameplay

- UGrevive integrates with Universal Graves. Hold diamonds by default and
  right-click a grave to pay; right-click with an empty hand to open its
  normal inventory.
- Multiple ManHunt runners are supported. Each dead runner stays in spectator
  mode until revived or a WorldReset occurs. The integration uses the
  `runners` scoreboard team; add each runner with
  `/team join runners <player>`.
- WorldReset is installed by the default profile, and UGrevive has built-in
  reset compatibility. A completed reset clears revive costs and tracked
  death/portal records, restores runner game modes, full health and hunger,
  advancement progress, and the world border.
- The compass datapack reissues hunter compasses. It does not impose a fixed
  world border.
- Vanilla drop rates are unchanged. If you want increased drops, install a
  Minecraft 26.3-compatible loot datapack in `world/datapacks/` or a
  server-side loot mod in `mods/`, follow its setup instructions, and verify
  it with `/datapack list` or a server restart.
- `start.sh` launches the Fabric server with 2-4 GB of memory. Adjust the Java
  memory arguments for your host as needed.

The UGrevive config is generated at `config/ugrevive.json`. Existing legacy
`config/axrevive*.json` files are migrated automatically. When moving an existing
server to UGrevive, stop it, remove the old Fabric mod and FaGraves jars, and do
not keep both the previous mod and UGrevive jars installed together. Keep the
existing UGrevive config/data
files if you want to retain their settings and revive costs. Back up `world/` and
`config/` before replacing a server or changing mods.

## Project disclosure and redistribution

This project is almost 100% vibe-coded and the Universal Graves integration
has not been runtime-tested. Test the exact setup before a real event.
Third-party mods are downloaded from their respective upstream sources when
you run the installer; they are not included in this archive and retain their
own licenses and terms. See the repository's
[third-party notices](../THIRD_PARTY_NOTICES.md).
