# AxRevive

AxRevive is a lightweight companion plugin for AxGraves that lets players pay diamonds into their own grave to revive instantly.

## What it does

- Players can deposit currency into their own grave to pay for revival.
- Progress is tracked in chat as deposits are added.
- Other players can contribute toward reviving the grave owner.
- The revive cost increases after each successful revive.
- A scoreboard can show the next revive cost for players who have revived before.

## Features

- Supports AxGraves integration.
- Configurable currency material, base cost, multiplier, and max cost.
- Optional auto-collect of leftover grave items.
- Optional teleport-on-revive.
- Optional carry-over of excess payment.

## Build

```bash
cd AxRevive
mvn clean package
```

The built jar will be created at:

```text
AxRevive/target/AxRevive-1.0.0.jar
```

The Fabric build is maintained separately in [AxRevive-Fabric](./AxRevive-Fabric/README.md)
and can be built for Minecraft 26.2 or 26.3.

## Notes

- AxGraves must be installed on the server for this plugin to work.
- The plugin expects the AxGraves jar to be available in your local Maven repository when building.

## License

This project is provided as-is for personal and server use.