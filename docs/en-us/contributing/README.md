# Contributing

This document describes the standard contribution flow for NeoOptiFine, including issues, code changes, documentation updates, and pull requests.

## 1. Before You Change Anything

Confirm four things first:

1. the target Minecraft version line
2. whether the change belongs to the shared layer or the Fabric adaptation layer
3. whether the change affects player-facing wording
4. whether documentation, tests, and the completion record also need updates

## 2. Branch Scope

Organize work by target version line and keep each pull request focused.

One PR should ideally solve one category of problem, for example:

- restoring one menu or submenu
- fixing one mapping path
- resolving one runtime compatibility issue
- completing one public documentation area

## 3. Code And Wording Rules

### Code rules

- keep shared logic in the shared layer
- keep Fabric-specific work in the Fabric adaptation layer
- prefer existing `Vanilla`, `Sodium`, `Sodium Extra`, and `Iris` capabilities first
- add a Neo-owned runtime path only when backend linkage cannot safely meet the target

## 4. Documentation Requirements

The following changes usually require documentation updates:

- version-line strategy changes
- build, test, or run flow changes
- module responsibility changes
- contribution or verification rule changes

Public repository docs live under `docs/`, and both Chinese and English should be updated together.

## 5. Verification Before A PR

At minimum, run:

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

Manual verification is expected when the change affects:

- UI screens
- runtime mapping behavior
- rendering or resource compatibility
- F3, shaders, capes, or zoom

## 6. What A PR Should Include

A good PR description should at least include:

- the change goal
- the target version line
- the layer being changed: shared or Fabric adaptation
- verification results
- known risk
- whether docs and tests were updated

## 7. What To Avoid

Try to avoid:

- mixing UI, runtime, version-policy, and documentation rewrites in one PR
- fixing only the visible symptom without the underlying mapping or test coverage
- leaving verification details only in temporary discussion and not in the PR itself
