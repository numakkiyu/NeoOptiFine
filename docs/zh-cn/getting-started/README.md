# 快速开始

本文档用于帮助贡献者在最短时间内完成以下事情：

- 了解仓库定位
- 准备本地开发环境
- 跑通首次构建与测试
- 找到主要模块和代码入口

## 1. 仓库定位

NeoOptiFine 是一个以 Fabric 为主线的客户端模组项目。它的目标不是重写渲染后端，而是在现代后端之上恢复经典 OptiFine 风格的使用体验。

当前主线围绕以下方向展开：

- 经典视频设置外观层
- 内嵌 `Sodium`、`Sodium Extra`、`Iris`
- Neo 自有恢复链路，例如动态光源、披风、经典缩放、F3 恢复
- 共享层 + Fabric 适配层 + 版本线分支的长期维护结构

## 2. 环境要求

当前 `1.20.4` 主线建议使用：

- `Git`
- `JDK 17`
- 稳定网络环境，用于拉取 Maven 与 Modrinth 依赖
- 任一可运行 Gradle Wrapper 的系统环境

如果后续切换到 `1.20.5-1.20.6` 或更高版本线，请按对应分支使用 `JDK 21`。

## 3. 首次获取代码

```bash
git clone <repository-url>
cd NeoOptiFine
```

如果本地已经有仓库副本，建议先确认当前分支对应的目标版本线，再开始改动。

## 4. 首次构建

建议按以下顺序执行：

```bash
./gradlew :neooptifine-common:compileJava
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

如果只需要完整构建，也可以直接执行：

```bash
./gradlew build
```

## 5. 运行开发客户端

```bash
./gradlew :neooptifine-fabric:runClient
```

运行前请注意：

- 当前默认开发运行基线是 `Minecraft 1.20.4 / Java 17`
- Fabric 运行态会加载 `neooptifine-fabric` 以及其 JiJ / 本地运行时依赖
- 如果改动涉及 UI、渲染或资源兼容链路，除了编译测试外，还应做手动验证

## 6. 目录速览

| 路径 | 作用 |
| --- | --- |
| `neooptifine-common/` | 共享配置、映射、格式化、服务接口与通用逻辑 |
| `neooptifine-dynamiclights/` | Neo 自有动态光源核心 |
| `neooptifine-fabric/` | Fabric 入口、Mixin、运行时适配、UI 路由 |
| `neooptifine-testkit/` | JUnit 测试、映射与策略回归 |
| `docs/` | 公开 GitHub 文档 |

## 7. 第一次改动前建议阅读

常见入口如下：

- UI：先看 [架构说明](../architecture/README.md) 与 [模块说明](../modules/README.md)
- 构建或运行逻辑：先看 [构建与运行](../build-and-run/README.md)
- 测试或回归：先看 [测试规范](../testing/README.md)
- 提交 PR：先看 [贡献指南](../contributing/README.md)
