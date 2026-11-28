# Minecraft 26.3 server mod manifest

Recommended profile: Minecraft Java 26.3, Java 25, Fabric Loader 0.20.1.
`install-server.sh` downloads the default profile and verifies Modrinth SHA-512
hashes or the WorldReset GitHub SHA-256 hash. The release ZIP includes only the
UGrevive jar; all third-party mod jars are downloaded from their upstream
sources when you install.

| Mod | Recommended version | Profile | Role | Project/download page | License |
|---|---|---|---|---|---|
| UGrevive | 1.5.0+mc26.3 | Included | Revive integration and WorldReset compatibility | [GitHub release](https://github.com/BORYgerget/Revival_Manhunt-UGrevive/releases/tag/v1.5.0) | MIT |
| Fabric API | 0.167.0+26.3 | Default | Required by the Fabric server mods | [Modrinth](https://modrinth.com/mod/fabric-api) | Apache-2.0 |
| Universal Graves | 3.13.0+26.3 | Default | Grave storage and UI for UGrevive | [Modrinth](https://modrinth.com/mod/universal-graves) | LGPL-3.0-only |
| Polymer (bundled) | 0.18.7+26.3 | Default | Required Universal Graves dependency | [Modrinth](https://modrinth.com/mod/polymer) | LGPL-3.0-only |
| ManHunt | 18+mod | Default | Manhunt roles and multiple-runner integration | [Modrinth](https://modrinth.com/datapack/manhunt_pack) | MIT |
| WorldReset | 0.2.2+26.3 | Default | In-place world resets and UGrevive reset hook | [GitHub release](https://github.com/Libreh/WorldReset/releases/tag/0.2.2%2B26.3) | LGPL-3.0 |
| Fabric Language Kotlin | 1.14.2+kotlin.2.4.21 | Default | Required by WorldReset | [Modrinth](https://modrinth.com/mod/fabric-language-kotlin) | Apache-2.0 |
| Player Roles | 1.11.0+26.3 | Default | Optional role/config support | [Modrinth](https://modrinth.com/mod/player-roles) | MIT |
| Custom Piglin Bartering | 1.10.0+MC26.3.x | Optional | Optional bartering changes; not required for revival | [Modrinth](https://modrinth.com/mod/custom-piglin-bartering) | MIT |
| SkinRestorer | 2.11.1+26.3-fabric | Optional | Skin restoration, including for offline-mode players | [Modrinth](https://modrinth.com/mod/skinrestorer) | MIT |

Use `python3 install-mods.py --with-skinrestorer` or
`python3 install-mods.py --with-piglin-bartering` to add optional mods. Vanilla
drop rates are unchanged; no drop-increasing mod or datapack is installed.

## Server software and terms

- [Fabric server download and setup](https://fabricmc.net/use/server/)
- [Fabric Loader metadata](https://meta.fabricmc.net/)
- [Minecraft EULA](https://www.minecraft.net/eula)
- [Java 25 downloads](https://adoptium.net/temurin/releases/?version=25)
- [Universal Graves source and license](https://github.com/Patbox/UniversalGraves)
- [Polymer source and license](https://github.com/Patbox/polymer)
- [WorldReset source and license](https://github.com/Libreh/WorldReset)

The versions above are pinned for this starter profile, not a promise of
upstream support beyond the time of this release. Check the upstream project
pages before updating. License names identify upstream terms; they are not
legal advice.
