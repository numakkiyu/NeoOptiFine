# Testing

This document defines the automated and manual verification baseline for NeoOptiFine.

## 1. Automated Tests

Automated coverage currently lives in `neooptifine-testkit/` and focuses on:

- config-mapping behavior
- shared enums and defaults
- version-policy logic
- dynamic labels and language resources
- runtime helper behavior

Run it with:

```bash
./gradlew :neooptifine-testkit:test
```

## 2. When Tests Are Required

Add or update automated tests when you change:

- policy code such as `VersionLine` or `ProjectVersionPolicy`
- shared config defaults
- classic option-to-backend mapping behavior
- dynamic value formatting
- language coverage rules

## 3. When Manual Verification Is Required

Automated tests are not enough for:

- classic menu layout changes
- F3, debug HUD, and Lagometer changes
- shader entry and shader bridging
- rendering, resource compatibility, and reload behavior
- real in-game interaction paths in the development client

## 4. Recommended Manual Checklist

### UI changes

- screens open and return correctly
- button positions, spacing, titles, and help areas are aligned
- labels do not overflow in Chinese or English

### Mapping changes

- the visible classic value matches the real backend state
- toggles save correctly or apply immediately when intended
- no fake toggle or accidental gray-placeholder activation is introduced

### Rendering and resource-compatibility changes

- worlds load correctly
- changing settings does not immediately crash the client
- resource reload results are repeatable
- no obvious double refresh, redundant reload, or heavy frame regression appears

## 5. Minimum Checks Before A PR

At minimum, run:

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

If runtime behavior changed, also run:

```bash
./gradlew :neooptifine-fabric:runClient
```

## 6. How To Report Verification In A PR

At minimum, record:

- whether compilation passed
- whether automated tests passed
- whether manual verification was performed
- which screens or features were checked manually
- any known risk that still remains
