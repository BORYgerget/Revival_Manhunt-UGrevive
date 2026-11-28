# AxRevive

AxRevive is a multiplayer revival project primarily focused on Manhunt. The
current, maintained edition is a Fabric mod for Minecraft 26.2 and 26.3. It
integrates grave-based revives with ManHunt and WorldReset.

## Fabric edition

Players can pay diamonds into their own FaGraves grave to revive. The Fabric
edition also includes a revive-cost sidebar and `/revive` commands, runner
spectator handling, ManHunt compass portal tracking, and WorldReset behavior
for costs, players, advancements, and the world border.

FaGraves is required. ManHunt and WorldReset integrations are optional; the
Fabric edition also runs alongside other server mods. See the
[Fabric README](./AxRevive-Fabric/README.md) for details.

The [latest release](https://github.com/BORYgerget/axrevive/releases/latest)
includes the 26.2 and 26.3 mod jars and sources, plus a
[sanitized 26.3 Manhunt server setup pack](https://github.com/BORYgerget/axrevive/releases/download/v1.4.5/AxRevive-Manhunt-Server-Setup-26.3.zip).
The setup pack contains configuration, datapacks, a startup script, and a
mod/version manifest. It is not a ready-to-run server image: it does not
redistribute Minecraft or third-party mod binaries, saved worlds, player data,
or server secrets. Install the listed software and mods from their official
sources.

The [third-party notices](./THIRD_PARTY_NOTICES.md) identify external
dependencies and clarify that their projects remain under their owners'
licenses.

## Legacy Paper plugin

The original Paper plugin (v1.0.0) is available as the
[Paper source archive](https://github.com/BORYgerget/axrevive/releases/download/v1.4.5/AxRevive-Paper-1.0.0-source.zip).
It works with AxGraves only and provides a simpler plugin-form version of
revival. It is outdated and will not receive further updates or bug fixes.

## Project disclosure

This project is almost 100% vibe-coded. Expect bugs; test carefully and keep
backups before using it on a live server.

## Licensing

The Fabric mod and sanitized server setup pack are MIT-licensed; see their
individual `LICENSE` files. The archived Paper plugin source has no separate
reuse license.

## Build

Build the legacy Paper source from `AxRevive/` with Maven. Build the current
Fabric edition from `AxRevive-Fabric/` with Gradle; see the linked README for
Minecraft-version-specific commands.
