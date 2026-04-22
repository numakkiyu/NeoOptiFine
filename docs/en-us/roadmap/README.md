# Roadmap

## Current Direction

NeoOptiFine now follows this public maintenance direction:

- the first real implementation and verification target remains `Minecraft 1.20.4 / Java 17 / Fabric`
- the long support horizon is planned as `Fabric 1.18.x ~ 1.22.x`
- the repository keeps a `shared layer + Fabric adaptation layer + version-line branches` structure instead of rebuilding topology for each new Minecraft line

## Version Matrix

| Version line | Java baseline | Current role | Notes |
| --- | --- | --- | --- |
| `1.18.x` | `Java 17` | Reserved maintenance line | Legacy compatibility group with maximum shared reuse and version-specific Fabric adapters |
| `1.19.x` | `Java 17` | Reserved maintenance line | Same legacy side as `1.18.x`, but with its own mappings and Mixin adjustments |
| `1.20.4` | `Java 17` | First implementation line | All current restoration, stability, and UI verification work is accepted here first |
| `1.20.5-1.20.6` | `Java 21` | Migration line | Explicit Java 17 -> 21 and old-runtime -> new-data boundary |
| `1.21.x` | `Java 21` | Modern stable line | The main modern maintenance target after `1.20.4` is stabilized |
| `1.22.x` | `Java 21` | Reserved future line | Kept as a product-planning target as of `2026-04-22`; actual implementation waits for stable upstream carriers |


## Recommended Branches

- `main`
- `mc1.18.x`
- `mc1.19.x`
- `mc1.20.4`
- `mc1.20.5-1.20.6`
- `mc1.21.x`
- `mc1.22.x`

## Structural Rules

New version lines may change:

- Minecraft dependencies
- Fabric Loader / Fabric API / Loom / Gradle / Java baselines
- Mixin targets
- mappings and Fabric adaptation logic
- a small number of version-specific runtime bridges that cannot be shared safely

New version lines may not change:

- the `Facade + Bridge + Adapter` architecture
- the shared-layer vs Fabric-adaptation boundary
- the classic OptiFine-facing product definition
- the version plan by reintroducing an installer as a shortcut around compatibility work


