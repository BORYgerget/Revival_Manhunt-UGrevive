# Third-party names and dependencies

Easy Revival Manhunt and UGRevive are independent projects and are not
affiliated with or endorsed by the projects listed here. Names and links
identify compatibility, optional features, and dependencies only.

The server setup archive includes UGRevive, but not third-party mod binaries.
The installer fetches the pinned profile from Modrinth and the WorldReset
GitHub release when run. Third-party projects retain their own licenses and
terms; review them before installing, modifying, or redistributing those
projects.

| Project | Use | Upstream page |
|---|---|---|
| Fabric API | Required Fabric mod API | [Modrinth](https://modrinth.com/mod/fabric-api) |
| Universal Graves | Required grave mod | [Modrinth](https://modrinth.com/mod/universal-graves) · [source](https://github.com/Patbox/UniversalGraves) |
| Polymer | Universal Graves dependency | [Modrinth](https://modrinth.com/mod/polymer) · [source](https://github.com/Patbox/polymer) |
| ManHunt | Manhunt roles and runner integration | [Modrinth](https://modrinth.com/datapack/manhunt_pack) · [source](https://github.com/Lucasv-github/Manhunt) |
| WorldReset | Optional in-place world resets | [GitHub](https://github.com/Libreh/WorldReset) |
| Fabric Language Kotlin | WorldReset dependency | [Modrinth](https://modrinth.com/mod/fabric-language-kotlin) |
| Player Roles | Optional server roles | [Modrinth](https://modrinth.com/mod/player-roles) |
| Custom Piglin Bartering | Optional server gameplay feature | [Modrinth](https://modrinth.com/mod/custom-piglin-bartering) |
| SkinRestorer | Optional offline-mode skin restoration | [Modrinth](https://modrinth.com/mod/skinrestorer) |
| AxGraves | Legacy Paper plugin dependency only | [GitHub releases](https://github.com/Artillex-Studios/AxGraves/releases) |

Universal Graves and Polymer use LGPL-3.0-only terms; WorldReset uses
LGPL-3.0. Other license information and pinned versions are listed in the
[server mod manifest](./Easy-Revival-Manhunt/mods-and-versions.md). These
labels are provided for convenience and are not legal advice.

The legacy Paper plugin depends on AxGraves, a separate project owned by
Artillex Studios. The setup also uses the official
[Fabric server installer](https://fabricmc.net/use/server/), which obtains
Minecraft server files from their official distribution channels. Mojang's
[Minecraft EULA](https://www.minecraft.net/eula) applies to Minecraft.
