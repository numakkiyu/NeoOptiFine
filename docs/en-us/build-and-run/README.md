# Build And Run

This document records the standard build, test, and local run commands for the current mainline.

## 1. Active Baseline

- Minecraft: `1.20.4`
- Java: `17`
- loader: `Fabric`
- build tool: the repository `Gradle Wrapper`

## 2. Common Commands

### Full build

```bash
./gradlew build
```

### Compile the shared layer only

```bash
./gradlew :neooptifine-common:compileJava
```

### Compile the Fabric mainline only

```bash
./gradlew :neooptifine-fabric:compileJava
```

### Run automated tests

```bash
./gradlew :neooptifine-testkit:test
```

### Launch the development client

```bash
./gradlew :neooptifine-fabric:runClient
```

## 3. Recommended Daily Flow

### When changing shared logic

```bash
./gradlew :neooptifine-common:compileJava
./gradlew :neooptifine-testkit:test
```

### When changing Fabric UI, Mixins, or runtime behavior

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
./gradlew :neooptifine-fabric:runClient
```

### Before opening a pull request

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

If the change touches UI, rendering, resource compatibility, or F3 behavior, add manual verification notes as well.

## 4. Runtime Notes

The `neooptifine-fabric` development runtime currently loads:

- Fabric Loader
- Fabric API
- embedded and local runtime dependencies required by the dev environment
- the backend and compatibility modules locked to the current `1.20.4` line

When something goes wrong, first separate the problem into:

- compile-time failure
- test failure
- dev-runtime conflict
- resource or rendering side effect

## 5. Common Problems

### Wrong Java version

Symptoms:

- build failure
- Loom initialization failure
- immediate runtime exit

Fix:

- use `JDK 17` on the current `1.20.4` line
- move to `JDK 21` only when working on `1.20.5-1.20.6` or higher version lines

### Dependency resolution failure

Symptoms:

- Maven or Modrinth artifacts fail to resolve

Fix:

- confirm network access
- rerun the Gradle command
- clear local Gradle cache and retry only when necessary

### The development client launches but behaves incorrectly

Suggested triage order:

1. confirm `:neooptifine-fabric:compileJava` passes
2. confirm `:neooptifine-testkit:test` passes
3. check whether the latest change touched UI, mapping, and runtime refresh at the same time
4. only then inspect possible upstream compatibility side effects
