# Easy Revival Manhunt

**Easy Revival Manhunt** is a preconfigured, server-first Minecraft Java setup
for Manhunt games with single or multiple runners. The release includes a ready-to-run
starter pack and the precompiled **UGRevive** server mod; a short installer
fetches Minecraft's official Fabric server files and the required third-party
mods from their upstream sources.

The setup keeps vanilla drop rates by default. It includes built-in
compatibility with WorldReset, so you can reset a short or unsatisfying run
without restarting the server or manually re-adding runners and hunters.
UGRevive resets revive costs, runner game modes, recorded portal locations,
health, hunger, advancements, and the world border when a WorldReset completes.

## Get started

Download the Minecraft 26.3
[Easy Revival Manhunt server setup](https://github.com/BORYgerget/axrevive/releases/download/v1.5.0/Easy-Revival-Manhunt-Server-Setup-26.3.zip)
from the [v1.5.0 release](https://github.com/BORYgerget/axrevive/releases/tag/v1.5.0),
then follow the [installation guide](./Easy-Revival-Manhunt/README.md).
The release pack includes the UGRevive jar but not Minecraft or third-party
mod binaries. Its installer retrieves compatible mod files from Modrinth and
the upstream WorldReset release. The complete mod list, versions, and links
are in the [server manifest](./Easy-Revival-Manhunt/mods-and-versions.md).

The server gameplay works in offline mode as well as online mode, and
SkinRestorer is available as an optional mod for offline-mode skins. Offline
mode disables Minecraft account authentication: do not expose an offline
backend directly to the internet; use a correctly configured trusted proxy or
keep the server on a private network. The setup leaves `online-mode=true` by
default.

## UGRevive

UGRevive is the standalone server-side revival mod. It integrates with
[Universal Graves](https://modrinth.com/mod/universal-graves): hold the
configured currency (diamonds by default) and right-click the grave to pay.
It also provides per-player revive costs, commands, a scoreboard, support for
multiple ManHunt runners, portal tracking, and WorldReset integration. See the
[UGRevive README](./UGRevive/README.md).

## Optional gameplay changes

No increased-drop or loot-rate changes are enabled in the setup. If you want
different drops, add a Minecraft 26.3-compatible loot datapack to
`world/datapacks/` or a server-side loot mod to `mods/`, then follow its own
setup instructions and verify it with `/datapack list` or a server restart.
SkinRestorer and Custom Piglin Bartering are also optional; see the manifest.

## Legacy Paper plugin

The original Paper plugin source (v1.0.0) is preserved in the
[Paper source archive](https://github.com/BORYgerget/axrevive/releases/download/v1.4.5/AxRevive-Paper-1.0.0-source.zip).
It is outdated, AxGraves-only, and will not receive further updates or bug
fixes. The Paper source has no separate reuse license.

## Project and license notes

This project is almost 100% vibe-coded. The UGRevive mod and server setup
template are MIT-licensed; see their `LICENSE` files. Third-party mods retain
their own licenses and terms. See [third-party notices](./THIRD_PARTY_NOTICES.md).
The integration has not been runtime-tested; use backups and test it before a
real event.

## Build

Build the legacy Paper source from `AxRevive/` with Maven. Build UGRevive from
`UGRevive/` with Gradle and Java 25; see its README for Minecraft-version
commands.
