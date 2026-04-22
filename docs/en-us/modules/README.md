# Modules

This document explains the responsibility boundary of each module, the kind of code that belongs there, and the mistakes that usually cause structural drift.

## Module Overview

| Module | Primary role | Typical contents | Watch out for |
| --- | --- | --- | --- |
| `neooptifine-common` | shared layer | config, mapping, formatting, policy enums, shared service contracts | do not leak Fabric API or Mixin details into it |
| `neooptifine-dynamiclights` | Neo-owned dynamic lights core | light-source models, attenuation logic, reusable algorithm code | keep it as decoupled from Minecraft APIs as practical |
| `neooptifine-fabric` | Fabric adaptation layer | entrypoints, Mixins, UI, resource bridges, runtime wiring | this is where version-specific side effects belong |
| `neooptifine-testkit` | automated regression coverage | JUnit, mapping tests, policy tests, language tests | shared-logic changes should usually add or update tests here |

## 1. `neooptifine-common`

Good fits:

- strategy definitions such as `VersionLine` and `ProjectVersionPolicy`
- configuration enums and shared config models
- classic option-mapping abstractions
- dynamic label and value formatting
- platform-agnostic service contracts

Bad fits:

- Fabric event registration
- Mixins
- code that directly depends on concrete client-only Minecraft classes when it can be avoided

## 2. `neooptifine-dynamiclights`

Good fits:

- dynamic light source objects
- sampling and attenuation algorithms
- logic that should be reusable across version lines

Bad fits:

- Fabric lifecycle wiring
- logic that is only meaningful inside a single version-specific Mixin

## 3. `neooptifine-fabric`

Good fits:

- `fabric.mod.json`
- Fabric entry classes
- Mixin configs and concrete Mixins
- classic menu screens
- runtime compatibility bridges
- resource and rendering refresh paths

This is also the main landing zone for:

- video-settings interception
- F3 and debug HUD restoration
- shader bridging
- runtime resource-compatibility work
- local development launch behavior

## 4. `neooptifine-testkit`

Good fits:

- `JUnit 5` coverage
- classic option-mapping assertions
- config default regressions
- version-policy assertions
- language-resource and formatting checks

Add tests when you change:

- shared enums or config defaults
- classic button to backend mapping behavior
- dynamic label and value formatting
- version-line strategy

## 5. Dependency Direction

The intended dependency direction is:

- `neooptifine-dynamiclights` should not depend back on other modules
- `neooptifine-common` may depend on `neooptifine-dynamiclights`
- `neooptifine-fabric` depends on `neooptifine-common` and `neooptifine-dynamiclights`
- `neooptifine-testkit` depends on the modules under test

## 6. Common Placement Mistakes

These patterns usually cause long-term drift:

- putting Mixin target knowledge or Fabric API wiring into the shared layer
- leaving temporary version-specific hacks in shared enums or shared behavior
- changing shared logic without extending `neooptifine-testkit`
- mixing UI state, backend writes, and runtime refresh side effects inside one button callback
