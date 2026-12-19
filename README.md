# AegisCore

A configurable Paper plugin with SMP utilities, kits, item and enchantment limits, rituals, and gameplay controls.

## Recent maintenance

- Validate persisted item-limit entries and reject negative limits instead of enforcing them as bans.
- Keep limits isolated from callers by returning a read-only snapshot.
- Preserve ground-item stacks correctly when an inventory only accepts part of an allowed pickup.
- Make `/ritual` and `/ritualcrafts` argument handling, validation, permissions, and help consistent with their implementations.
- Consume crafting ingredients safely for ritual recipes, validate durations, and prevent invalid grace-period or world-border arguments.
- Clean up ritual entities, boss bars, and force-loaded chunks when a ritual completes or the plugin disables; preserve chunks that were force-loaded beforehand.
- Allow authorized console use of SMP start controls and make grace timers restart safely without overlapping.

## Requirements

- Paper 1.21.8 (or compatible)
- Java 21

## Build

```sh
mvn clean package
```

The plugin JAR is created at `target/AegisCore-1.4.8.jar`. The `paper-api` dependency is provided by the server and is not bundled.

GitHub Actions also builds the plugin on pushes, pull requests, and manual runs. Download the `AegisCore` artifact from the completed workflow run's **Artifacts** section. Workflow artifacts are temporary (30-day retention).

## Install

Copy the JAR into your Paper server's `plugins/` directory and restart. AegisCore uses `aegiscore.*` permission nodes.
