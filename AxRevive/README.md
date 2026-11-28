# AxRevive 1.0.0 for Paper

A small companion plugin for **AxGraves** (Artillex Studios) that adds a
"pay diamonds to instantly revive" mechanic.

> **Legacy status:** This is the original Paper plugin edition (v1.0.0). It
> works with AxGraves only and provides a simpler plugin-form revival system.
> It is outdated and will not receive further updates or bug fixes. Its source
> is available in the [Paper source archive](https://github.com/BORYgerget/axrevive/releases/download/v1.4.5/AxRevive-Paper-1.0.0-source.zip).
> The maintained project is [Easy Revival Manhunt](../README.md), a
> preconfigured Fabric server setup centered on [UGRevive](../UGRevive/README.md).
> It supports multiple runners, Universal Graves, and WorldReset resets; this
> legacy Paper source does not provide those integrations.
>
> **License:** No separate reuse license is provided for this legacy Paper
> source. All rights remain reserved; do not copy, modify, or redistribute it
> without permission.

## How it works

1. A player dies, AxGraves spawns their grave as usual.
2. They walk to their own grave and open it (same 7-block range AxGraves
   already enforces).
3. They drop diamonds into the grave's inventory.
4. Once enough diamonds have been deposited to meet their current cost,
   AxRevive:
   - removes that many diamonds from the grave
   - (optionally) sweeps the rest of the grave's contents straight into
     their inventory
   - teleports them to the exact grave location
   - **doubles** the cost for their next revive
5. `/revive reset [player]` puts someone's cost back to the base amount.
   `/revive cost [player]` checks the current price.
6. A sidebar scoreboard shows everyone who has revived at least once and
   what their next revive will cost. Players who've never revived simply
   don't show up on it.

Costs are stored per-player in `plugins/AxRevive/revive-data.yml` and
persist across restarts.

## Commands & permissions

| Command | Permission | Default |
|---|---|---|
| `/revive cost [player]` | `axrevive.use` | true |
| `/revive reset` (self) | `axrevive.reset.self` | true |
| `/revive reset <player>` | `axrevive.reset.others` | op |

## Configuration

See `src/main/resources/config.yml` — every option (currency material,
base cost, multiplier, max cost cap, whether to auto-collect leftover
items, whether to actually teleport, whether overpaying carries over to
the next revive, scoreboard title/refresh rate, and every message) is
documented there.

## Building it

**Important:** AxGraves is *not* published to any Maven repository - not
Artillex's own repo, not Maven Central, nowhere. It's only ever
distributed as a plain jar (GitHub Releases / Modrinth / Spigot /
BuiltByBit). That means Maven can never auto-download it as a dependency
- you have to install the jar you already run into your own local Maven
repo (a one-time step per machine/version). This is expected, not a bug.

### Step 1 - get the exact AxGraves jar you run on your server

Easiest: just copy it straight out of your server's `plugins/` folder.
Or grab it fresh from the [GitHub releases page](https://github.com/Artillex-Studios/AxGraves/releases)
(latest at time of writing: `1.28.1`), Modrinth, or wherever you normally get it.

### Step 2 - install it into your local Maven repo

```bash
mvn install:install-file -Dfile=AxGraves-1.28.1.jar \
    -DgroupId=com.artillexstudios -DartifactId=AxGraves \
    -Dversion=1.28.1 -Dpackaging=jar
```

Replace `AxGraves-1.28.1.jar` and `1.28.1` with the actual filename/version
of the jar you downloaded in Step 1. Whatever version you pick here **must
match** the `<axgraves.version>` property near the top of `pom.xml` -
update that property if you used a different version.

### Step 3 - build AxRevive

```bash
cd AxRevive
mvn clean package
```

This still needs internet access to `repo.papermc.io` for `paper-api`
(that one *is* a normal public repo, no special step needed for it).

The resulting jar (`target/AxRevive-Paper-1.0.0.jar`) goes in your server's
`plugins/` folder alongside `AxGraves.jar`.

### If it still fails to find classes at compile time

If the build gets past resolving the `AxGraves` jar itself but then
complains about missing classes like `com.artillexstudios.axapi.*` (types
AxGraves' own `Grave` class references internally), that means javac is
trying to fully resolve types we never actually call. If that happens,
also install Artillex's `axapi` library the same way (it *is* on their
public repo `https://repo.artillex-studios.com/releases/`, so you can
likely just add that repository back into `pom.xml` for that one
dependency, or install it from your server's own copy the same way as
above.

## Notes / things worth knowing

- **AxGraves internals**: this plugin only uses AxGraves' small official
  API package (`GraveOpenEvent`) plus the public getters on the `Grave`
  class (`getGui()`, `getPlayer()`, `getLocation()`). Those getters aren't
  part of the *documented* API (only `AxGravesAPI.getGraveLimit()` and the
  event classes are), so a future AxGraves update that reworks the `Grave`
  class internals could break this plugin. Worth a quick smoke test after
  any AxGraves update.
- **Folia**: AxGraves supports Folia (region-threaded Paper fork). This
  add-on uses plain Bukkit scheduling/events and hasn't been written with
  Folia's region rules in mind, so treat it as Paper/Spigot-only unless
  you test it on Folia specifically.
- **XP is untouched**: the "auto-collect remaining items" option only
  sweeps items, not the stored XP, since AxGraves doesn't expose a public
  way to clear it out. Players can still grab XP normally by opening the
  grave (it's granted automatically the moment they interact with it).
- Diamonds are fungible - the plugin doesn't care whether the diamonds it
  removes are ones the player just deposited or diamonds that happened to
  be part of their own death loot; it just needs the total count in the
  grave to include enough new diamonds to cover the cost.
