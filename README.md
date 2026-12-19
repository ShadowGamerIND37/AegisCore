# AegisCore

A configurable Paper plugin with SMP utilities, kits, item and enchantment limits, rituals, and gameplay controls.

## Requirements

- Paper 1.21.8 (or compatible)
- Java 21

## Build

```sh
mvn clean package
```

The plugin JAR is created at `target/AegisCore-1.4.2.jar`. The `paper-api` dependency is provided by the server and is not bundled.

GitHub Actions also builds the plugin on pushes, pull requests, and manual runs. Download the `AegisCore` artifact from the completed workflow run's **Artifacts** section. Workflow artifacts are temporary (30-day retention).

## Install

Copy the JAR into your Paper server's `plugins/` directory and restart. On first startup, AegisCore copies existing files from the old `plugins/SMPUtils/` data folder if the matching file does not yet exist in `plugins/AegisCore/`. Permission nodes now use the `aegiscore.*` prefix; update any permission-manager assignments that used `smputils.*`.
