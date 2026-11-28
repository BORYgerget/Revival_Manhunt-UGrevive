# UGrevive

UGrevive is a server-side Fabric mod for Minecraft 26.2 and 26.3. It connects
revival payments to [Universal Graves](https://modrinth.com/mod/universal-graves)
and is intended primarily for multiplayer Manhunt, including games with
multiple runners.

## Reviving a player

Hold the configured currency and right-click the Universal Graves block. The
default currency is diamonds. Universal Graves displays its grave contents in
an output-only menu, so UGrevive uses the grave's block interaction for
payments; right-click with an empty hand to open the normal grave inventory.
Partial payments are tracked per grave owner.

After the configured cost is paid, UGrevive can collect the remaining grave
items, equip recovered armor and offhand items, teleport an online owner above
the grave, and increase that owner's next revive cost. For balance and for fun,
revival doubles the next revive cost by default (a 2x multiplier). Items that
do not fit are dropped instead of discarded.

## Configuration and commands

The existing config and player-data filenames are deliberately retained for
upgrades: `config/ugrevive.json`, `config/ugrevive-data.json`, and
`config/ugrevive-runner-states.json`. Existing legacy `axrevive*.json` files
are migrated automatically. Default settings are a one-diamond base
cost, a 2x next-cost multiplier, no maximum cost, automatic item collection,
teleporting, and carry-over of excess payment.

When upgrading, stop the server and remove the old legacy mod jar and FaGraves
jar before adding UGrevive, Universal Graves, Polymer, and Fabric API. Do not
keep both the previous mod and UGrevive jars in `mods/`. Keep the existing
config and data files if you want to retain settings and revive costs.

Use `/revive cost [player]` to view a cost, `/revive status` to view your
status, and `/revive reset [player]` to reset a cost. Operators can use
`/revive reset all` to reset every player's cost. Positive costs for online
players are shown in the `Revive Cost` sidebar.

## ManHunt and WorldReset

The ManHunt integration reads the vanilla scoreboard team named `runners`,
which the included ManHunt pack uses. Add each runner with
`/team join runners <player>`; every team member is handled independently.
When a runner dies, they automatically enter spectator mode. They remain
spectators and do not enter survival again unless they are revived or a world
reset occurs. Each revival or world reset puts them back into survival.
When no runner is in the compass holder's dimension, a hunter compass points
to the nearest recorded runner portal in that dimension.

WorldReset compatibility is built in and optional at runtime. When WorldReset
finishes a reset, UGrevive clears revive costs and death/portal records,
restores runner game modes, refreshes the scoreboard, restores online players
to full health and hunger, clears their advancement progress, and restores the
world border snapshot. This lets a new run begin without restarting the server
or manually rebuilding the ManHunt roster. Install WorldReset separately; it
is not bundled with the mod.

## Offline-mode servers

UGrevive does not require Mojang account authentication and works with
`online-mode=false`. SkinRestorer is an optional third-party mod that can
restore skins in offline mode. Offline mode does not authenticate player
identities, however: use a correctly configured trusted proxy or a private
network, and never expose an unprotected offline backend directly to the
internet. Changing a server between online and offline mode changes player
UUIDs and can make existing per-player revive data appear to belong to
different identities.

## Build

Use Java 25 and Gradle:

```bash
gradle build -Pminecraft_version=26.2
gradle build -Pminecraft_version=26.3
```

Each build writes a Minecraft-version-specific jar under `build/libs/`. Install
the jar alongside the matching Fabric API, Universal Graves, and Polymer
versions listed in the [Easy Revival Manhunt server manifest](../Easy-Revival-Manhunt/mods-and-versions.md).

The [Easy Revival Manhunt setup guide](../Easy-Revival-Manhunt/README.md)
describes the preconfigured server pack, optional mods, and installation
steps. The project is almost 100% vibe-coded; this integration has not been
runtime-tested. Back up worlds and test the exact mod set before use.
