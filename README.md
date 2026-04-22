<div align="center">

<h1>NeoOptiFine</h1>

<p><b>Classic OptiFine-style video settings, rebuilt for the modern Fabric ecosystem</b></p>

<br>

<img src="./neooptifine2.png" alt="NeoOptiFine Banner" width="100%" />

<br><br>

<p>
  <a href="https://www.minecraft.net/"><img src="https://img.shields.io/badge/Minecraft-1.20.4-5E7C16?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft" /></a>
  <a href="https://fabricmc.net/"><img src="https://img.shields.io/badge/Loader-Fabric-F3F99D?style=for-the-badge" alt="Loader" /></a>
  <a href="https://adoptium.net/"><img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" /></a>
  <a href="./docs/README.md"><img src="https://img.shields.io/badge/Status-Active%20Development-2EA043?style=for-the-badge" alt="Status" /></a>
  <a href="./LICENSE"><img src="https://img.shields.io/badge/License-LGPLv3-0A7EA4?style=for-the-badge" alt="License" /></a>
</p>

<br>

<p><b><a href="./README.md">English</a> · <a href="./README_CN.md">简体中文</a></b></p>

</div>

---

> [!IMPORTANT]
> NeoOptiFine is an independent open-source project. It is not affiliated with or endorsed by the official OptiFine project.

## Overview

NeoOptiFine is a client-side Fabric mod that rebuilds the familiar OptiFine-facing workflow on top of a modern rendering and compatibility stack.

It does not replace Sodium or Iris with a brand new renderer. Instead, it provides a unified classic front-end over `Vanilla`, `Sodium`, `Sodium Extra`, `Iris`, and Neo-owned runtime features.

The Fabric mainline is designed around a single `NeoOptiFine.jar` delivery target, classic menu restoration, and a version-separated project structure that can continue across future Minecraft lines.

## Why NeoOptiFine

| Pillar | Description |
| :--- | :--- |
| **Familiar front-end** | Rebuilds classic Video Settings, submenu structure, and F3-facing behavior in a form that remains readable to ordinary players |
| **Modern backend stack** | Uses modern rendering and shader backends instead of reimplementing low-level rendering from scratch |
| **Neo-owned feature lines** | Keeps Smooth Zoom, Dynamic Lights, cape flow, and debug presentation inside NeoOptiFine where direct backend linkage is insufficient |
| **Long maintenance line** | Uses a shared/common layer plus version-specific Fabric adaptation layers instead of a one-off single-version layout |

## Architecture

<details>
<summary><b>Click to expand architecture diagram</b></summary>

```mermaid
flowchart TD
    A["Minecraft Client"] --> B["NeoOptiFine Facade"]
    B --> C["Classic UI Layer"]
    B --> D["ConfigMapper"]
    B --> E["Neo Runtime Features"]
    D --> F["Vanilla"]
    D --> G["Sodium"]
    D --> H["Sodium Extra"]
    D --> I["Iris"]
    E --> J["Smooth Zoom"]
    E --> K["Dynamic Lights"]
    E --> L["Cape Flow"]
    E --> M["Debug Overlay / F3 / FPS"]
```

NeoOptiFine uses a `Facade + Bridge + Adapter` model.

- The **Facade** keeps the public-facing experience classic and consistent.
- The **Bridge** routes each classic option into its real backend owner.
- The **Adapter** layer keeps backend differences contained so the UI can stay stable.
</details>

## Current Public Mainline

| Item | Current line |
| :--- | :--- |
| **Minecraft target** | `1.20.4` |
| **Java baseline** | `17` |
| **Mod loader** | `Fabric` |
| **Packaging direction** | Single `NeoOptiFine.jar` |
| **Architecture split** | `neooptifine-common`<br/>`neooptifine-fabric`<br/>`neooptifine-dynamiclights`<br/>`neooptifine-testkit` |

## Tech Stack

| Layer | Stack |
| :--- | :--- |
| **Platform** | Fabric Loader `0.18.6`, Fabric API `0.97.3+1.20.4` |
| **Core rendering backend** | Sodium `0.5.8` |
| **Classic detail / animation carrier** | Sodium Extra `0.5.4` |
| **Shader backend** | Iris `1.7.2+1.20.4` |
| **Resource compatibility line** | Continuity, Indium, CIT Resewn, BetterGrassify, OptiGUI, Polytone, Nuit, Nuit Interop |
| **Language / build** | Java 17, Gradle, Fabric Loom |
| **Implementation model** | Mixins, classic screen routing, config mapping, Neo-owned runtime services |

## Project Scope

| Area | Scope |
| :--- | :--- |
| **Classic settings restoration** | Video Settings, submenu routing, classic wording, dynamic option labels, and OptiFine-facing behavior |
| **Embedded render stack** | Sodium, Sodium Extra, and Iris are treated as embedded backend components on the Fabric mainline |
| **Neo runtime features** | Smooth Zoom, Dynamic Lights, cape flow, debug overlay behavior, and other classic-facing runtime features |
| **Compatibility bridges** | Resource and presentation compatibility through selected integrations where backend linkage is safer than duplicating the whole feature |

## Repository Layout

```text
NeoOptiFine/
├── neooptifine-common/         Shared mapping, presentation, config, and feature logic
├── neooptifine-fabric/         Fabric entrypoints, Mixins, runtime hooks, packaging
├── neooptifine-dynamiclights/  Neo-owned dynamic lights module
├── neooptifine-testkit/        Tests for mappings, config, i18n, and regressions
└── docs/                       Contributor-facing published documentation
```

## Version Strategy

NeoOptiFine is not intended to stay a one-off `1.20.4` project. The documented maintenance lines are:

- `1.18.x`
- `1.19.x`
- `1.20.4`
- `1.20.5-1.20.6`
- `1.21.x`
- `1.22.x`

> [!NOTE]
> Current implementation focus remains `1.20.4 / Java 17 / Fabric`.

## Build From Source

<details>
<summary><b>View Build Commands</b></summary>

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
./gradlew :neooptifine-fabric:runClient
```

Full build:

```bash
./gradlew build
```
</details>

## 📚 Resources

<div align="center">

| [Docs Index](./docs/README.md) | [Contributing Guide](./CONTRIBUTING.md) | [Code of Conduct](./CODE_OF_CONDUCT.md) | [Security Policy](./SECURITY.md) |
| :---: | :---: | :---: | :---: |

</div>

---

<div align="center">
  <p>NeoOptiFine is licensed under <a href="./LICENSE">LGPL-3.0-only</a>.</p>
</div>
