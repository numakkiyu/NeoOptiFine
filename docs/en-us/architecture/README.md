# Architecture

## 1. Product Direction

NeoOptiFine is not a new rendering backend. It is a player-facing facade and bridge layer that organizes:

- `Vanilla`
- `Sodium`
- `Sodium Extra`
- `Iris`
- `Neo-owned runtime paths`

into a stable, unified, classic OptiFine-facing experience.

## 2. Mainline Structure

The current mainline follows a three-part model:

- `Facade`: classic UI, labels, entry points, and user-facing behavior
- `Bridge`: maps classic controls to Vanilla, Sodium, Sodium Extra, Iris, or Neo-owned runtime state
- `Adapter`: handles Fabric entrypoints, Mixins, lifecycle wiring, resources, and version differences

## 3. Module Topology

```text
NeoOptiFine/
├── neooptifine-dynamiclights/
├── neooptifine-common/
├── neooptifine-fabric/
└── neooptifine-testkit/
```

### `neooptifine-common`

Use this module for:

- configuration models
- option-mapping abstractions
- dynamic value formatting
- shared service contracts
- version-policy enums

### `neooptifine-dynamiclights`

Use this module for:

- Neo-owned dynamic lights data structures
- algorithmic logic that should remain as decoupled as possible from specific Minecraft APIs

### `neooptifine-fabric`

Use this module for:

- Fabric entrypoints
- Mixins
- runtime wiring
- classic menus and UI routing
- resource-compatibility bridges

### `neooptifine-testkit`

Use this module for:

- JUnit coverage
- config-mapping tests
- version-policy tests
- language and formatting regressions

## 4. Shared Layer vs Adaptation Layer

### Belongs in the shared layer

- business rules that do not depend on a specific Minecraft patch line
- classic option semantics
- reusable formatting and enums
- service contracts that multiple lines can share

### Belongs in the Fabric adaptation layer

- client entrypoints
- Mixin injection points
- Minecraft API differences
- backend runtime availability checks
- version-bound resource and rendering hooks

## 5. How A Typical Setting Change Flows

1. The player clicks a control in the classic UI.
2. The UI layer describes the intended result and does not write backend fields directly.
3. The mapping layer decides whether the result belongs to `Vanilla`, `Sodium`, `Sodium Extra`, `Iris`, or a Neo-owned runtime path.
4. The Fabric adaptation layer performs the real write, refresh, or reload.
5. The test layer protects mapping behavior, formatting output, and policy boundaries from regressions.

## 6. Version-Line Strategy

The current planned version lines are:

- `1.18.x`
- `1.19.x`
- `1.20.4`
- `1.20.5-1.20.6`
- `1.21.x`
- `1.22.x`

Core rules:

- `1.20.4` is the first stable landing line
- `1.20.5-1.20.6` is the Java 21 migration boundary
- new version support must not rebuild the module topology

## 7. Quick Placement Guide

Before adding code, ask:

- Is this a classic option semantic, shared enum, or shared formatter? Start in `neooptifine-common`.
- Is this dynamic lights algorithm work? Start in `neooptifine-dynamiclights`.
- Is this Fabric lifecycle, Mixin, UI routing, resource, or rendering wiring? Start in `neooptifine-fabric`.
- Is this assertion, regression data, or policy coverage? Start in `neooptifine-testkit`.
