# AxRevive Fabric

This project builds the Fabric version of AxRevive for the un-obfuscated
Minecraft 26.2 and 26.3 runtimes. It uses Mojang's current class names instead
of intermediary `class_...` names, which the Fabric loader cannot remap on these
versions.

Use Java 25 and Gradle to build each version:

```bash
gradle build -Pminecraft_version=26.2
gradle build -Pminecraft_version=26.3
```

Each build writes a Minecraft-version-specific jar under `build/libs/`. Install
the jar matching the server's Minecraft version alongside Fabric API and
FaGraves.
