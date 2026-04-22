# Contributing

## English

### Before You Contribute

1. Confirm the target Minecraft version line.
2. Confirm whether the change belongs to the shared layer or the Fabric adaptation layer.
3. Confirm whether the change affects player-facing wording, menu behavior, or runtime linkage.
4. Check whether `docs/`, tests, or the completion record also need updates.

### Development Expectations

- Keep shared logic in `neooptifine-common`.
- Keep Neo-owned dynamic lights algorithms in `neooptifine-dynamiclights`.
- Keep Fabric entrypoints, Mixins, UI routing, and runtime wiring in `neooptifine-fabric`.
- Do not ship developer-facing, chat-style, or AI-style wording in player-facing content.
- Prefer `Vanilla`, `Sodium`, `Sodium Extra`, and `Iris` linkage before adding a Neo-owned runtime path for classic OptiFine-facing behavior.

### Documentation Expectations

Documentation updates are usually required when you change:

- version-line strategy
- build, run, or test flow
- module responsibilities
- contribution flow
- contributor-facing rules

Public documentation lives in `docs/`, and Chinese and English should be maintained together.

### Verification Before Submission

At minimum, run:

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

If the change affects UI, rendering, resource compatibility, or in-game behavior, add manual verification notes.

### What To Include In A PR

- change goal
- target version line
- changed layer
- verification results
- known risk
- whether documentation and tests were updated

## 中文

### 贡献前先确认

1. 当前改动的目标 Minecraft 版本线是什么。
2. 当前改动属于共享层还是 Fabric 适配层。
3. 当前改动是否会影响玩家可见文案、菜单行为或运行时联动。
4. 是否需要同步更新 `docs/`、测试或完成度记录。

### 开发要求

- 共享逻辑放在 `neooptifine-common`。
- Neo 自有动态光源算法放在 `neooptifine-dynamiclights`。
- Fabric 入口、Mixin、UI 路由和运行时接线放在 `neooptifine-fabric`。
- 不要把开发者口吻、聊天口吻或 AI 风格文案写进面向玩家的内容。
- 优先通过 `Vanilla / Sodium / Sodium Extra / Iris` 联动实现经典 OptiFine-facing 行为，只有联动无法满足目标时才增加 Neo 自有运行时路径。

### 文档要求

以下变化通常需要同步更新文档：

- 版本线策略变化
- 构建、运行或测试方式变化
- 模块职责变化
- 提交流程变化
- 面向贡献者的规则变化

公开文档写在 `docs/`，需要中英双语一起维护。

### 提交前验证

至少执行：

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

如果改动涉及 UI、渲染、资源兼容或游戏内行为，还应补充手动验证说明。

### PR 建议内容

- 改动目标
- 目标版本线
- 改动层级
- 验证结果
- 已知风险
- 文档与测试是否同步更新