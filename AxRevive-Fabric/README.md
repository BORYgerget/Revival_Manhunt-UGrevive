# AxRevive Fabric

This project builds the Fabric version of AxRevive for the un-obfuscated
Minecraft 26.2 and 26.3 runtimes. It uses Mojang's current class names instead
of intermediary `class_...` names, which the Fabric loader cannot remap on these
versions.

When diamonds are added to a FaGraves grave, AxRevive tracks the deposit
toward that owner's revive cost. Once paid, it removes the cost, optionally
collects the remaining items, equips recovered armor and offhand items,
teleports the online owner one block above the grave, and increases that
owner's next cost by the configured multiplier. Items that do not fit are
dropped rather than lost.

The settings are generated in `config/axrevive.json`. Defaults are a one-diamond
base cost, a 2x multiplier, no maximum cost, automatic collection, teleporting,
and carry-over of excess payment.

AxRevive also displays positive revive costs for online players in the
`Revive Cost` sidebar, updating every two seconds. Use `/revive` or
`/revive cost [player]` to view a cost, `/revive status` to view your status,
and `/revive reset [player]` to reset a cost. Operators can use
`/revive reset all` to reset every player's cost.

ManHunt and WorldReset integrations are optional. With ManHunt installed,
dead runners stay in spectator mode until revived or the world is reset.
When no runner is in the compass holder's dimension, the hunter compass points
to the nearest recorded runner portal in that dimension. A WorldReset resets
all revive costs, restores runner game modes, clears recorded portal locations,
preserves the current world border, restores online players to full health and
hunger, and clears their advancement progress. Without ManHunt, revival and
scoreboard features continue to work as usual.

AxRevive is primarily focused on multiplayer Manhunt and has integrations
with FaGraves, ManHunt, and WorldReset. The latest release also includes a
[sanitized Minecraft 26.3 server setup pack](https://github.com/BORYgerget/axrevive/releases/download/v1.4.5/AxRevive-Manhunt-Server-Setup-26.3.zip)
with configuration, datapacks, a startup script, and a mod/version manifest.
It intentionally excludes Minecraft and third-party mod binaries,
world/player data, and credentials; install those dependencies from their
official sources. See the root [README](../README.md) for the legacy Paper
plugin status, license scope, and project disclosure.

For a complete Minecraft 26.3 server setup, use the sanitized
[server pack](../AxRevive-Server-Pack/README.md) and its
[mod/version manifest](../AxRevive-Server-Pack/mods-and-versions.md). The
pack does not redistribute Minecraft or mod binaries. FaGraves is required
and its jar metadata says `UNLICENSED`; get permission from its owner before
using it.

Use Java 25 and Gradle to build each version:

```bash
gradle build -Pminecraft_version=26.2
gradle build -Pminecraft_version=26.3
```

Each build writes a Minecraft-version-specific jar under `build/libs/`. Install
the jar matching the server's Minecraft version alongside a matching Fabric
API and FaGraves version.
