# AxRevive

AxRevive is a multiplayer revival project focused on Manhunt. The maintained
edition is a server-side Fabric mod for Minecraft Java 26.2 and 26.3. It
integrates grave-based revives with FaGraves and can integrate with ManHunt
and WorldReset.

## Get started

Download the Fabric jar matching your Minecraft version from the
[latest release](https://github.com/BORYgerget/axrevive/releases/latest).
For a guided Minecraft 26.3 server setup, download the sanitized
[Manhunt server setup pack](https://github.com/BORYgerget/axrevive/releases/download/v1.4.5/AxRevive-Manhunt-Server-Setup-26.3.zip)
and follow its [installation guide](./AxRevive-Server-Pack/README.md).

The setup pack does not include Minecraft server files or mod binaries. It
has an installer script for the official Fabric server distribution and links
to every mod in its [version manifest](./AxRevive-Server-Pack/mods-and-versions.md).
Acquire third-party mods from their own project pages and follow their terms.
FaGraves metadata says `UNLICENSED`; get permission from its owner before use.

## What it does

Players can pay diamonds into their FaGraves grave to revive. The Fabric
edition also provides revive-cost scoreboard and commands, runner spectator
handling, ManHunt compass portal tracking, and WorldReset behavior for costs,
players, advancements, and the world border. See the
[Fabric README](./AxRevive-Fabric/README.md) for details.

## Legacy Paper plugin

The original Paper plugin source (v1.0.0) is preserved in the
[Paper source archive](https://github.com/BORYgerget/axrevive/releases/download/v1.4.5/AxRevive-Paper-1.0.0-source.zip).
It is a simpler AxGraves-only version, is outdated, and will not receive
further updates or bug fixes. The Paper source has no separate reuse license.

## Project and license notes

This project is almost 100% vibe-coded. Test carefully and keep backups.
The Fabric mod and sanitized setup pack are MIT-licensed; see their individual
`LICENSE` files. Third-party projects retain their own licenses. See
[third-party notices](./THIRD_PARTY_NOTICES.md).

## Build

Build the legacy Paper source from `AxRevive/` with Maven. Build the current
Fabric edition from `AxRevive-Fabric/` with Gradle; see the linked README for
Minecraft-version-specific commands.
