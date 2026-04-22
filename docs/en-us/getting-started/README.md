# Getting Started

This document helps new contributors do four things quickly:

- understand what the repository is for
- prepare a working local environment
- complete the first successful build and test run
- find the main modules and code entry points

## 1. Repository Overview

NeoOptiFine is a Fabric-first client mod project. It does not aim to replace modern rendering backends; it aims to restore a classic OptiFine-facing experience on top of them.

The current mainline is built around:

- a classic video-settings facade
- embedded `Sodium`, `Sodium Extra`, and `Iris`
- Neo-owned restoration paths such as dynamic lights, capes, classic zoom, and F3 restoration
- a long-lived structure based on a shared layer, a Fabric adaptation layer, and version-line branches

## 2. Environment Requirements

For the current `1.20.4` mainline, use:

- `Git`
- `JDK 17`
- a stable network connection for Maven and Modrinth dependencies
- any environment that can run the Gradle Wrapper

For `1.20.5-1.20.6` or higher version lines, move to `JDK 21` on the corresponding branch.

## 3. Clone The Repository

```bash
git clone <repository-url>
cd NeoOptiFine
```

For an existing local checkout, confirm the target branch and version line before starting implementation work.

## 4. First Build

Recommended order:

```bash
./gradlew :neooptifine-common:compileJava
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

For a full build, run:

```bash
./gradlew build
```

## 5. Run The Development Client

```bash
./gradlew :neooptifine-fabric:runClient
```

Before launching, keep in mind:

- the default development baseline is `Minecraft 1.20.4 / Java 17`
- the Fabric runtime loads `neooptifine-fabric` plus its JiJ and local runtime dependencies
- UI, rendering, and resource-compatibility changes require manual verification in addition to compile and test checks

## 6. Directory Guide

| Path | Purpose |
| --- | --- |
| `neooptifine-common/` | shared config, mapping, formatting, service contracts, and common logic |
| `neooptifine-dynamiclights/` | Neo-owned dynamic lights core |
| `neooptifine-fabric/` | Fabric entrypoints, Mixins, runtime adaptation, and UI routing |
| `neooptifine-testkit/` | JUnit tests and regression coverage for mapping and policy behavior |
| `docs/` | public GitHub documentation |

## 7. Read This Before Your First Change

Typical starting points:

- UI: start with [Architecture](../architecture/README.md) and [Modules](../modules/README.md)
- build or runtime setup: read [Build And Run](../build-and-run/README.md)
- tests or regression flow: read [Testing](../testing/README.md)
- pull request flow: read [Contributing](../contributing/README.md)
