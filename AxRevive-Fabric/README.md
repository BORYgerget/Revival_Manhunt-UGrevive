# AxRevive Fabric

This project builds the Fabric version of AxRevive for the un-obfuscated
Minecraft 26.2 and 26.3 runtimes. It uses Mojang's current class names instead
of intermediary `class_...` names, which the Fabric loader cannot remap on these
versions.

When diamonds are added to a FaGraves grave, AxRevive tracks the deposit
toward that owner's revive cost. Once paid, it removes the cost, optionally
collects the remaining items, teleports the online owner to the grave, and
increases that owner's next cost by the configured multiplier.

The settings are generated in `config/axrevive.json`. Defaults are a one-diamond
base cost, a 2x multiplier, no maximum cost, automatic collection, teleporting,
and carry-over of excess payment.

Use Java 25 and Gradle to build each version:

```bash
gradle build -Pminecraft_version=26.2
gradle build -Pminecraft_version=26.3
```

Each build writes a Minecraft-version-specific jar under `build/libs/`. Install
the jar matching the server's Minecraft version alongside a matching Fabric
API and FaGraves version.
