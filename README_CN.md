<div align="center">

<h1>NeoOptiFine</h1>

<p><b>把经典 OptiFine 风格视频设置，重新带回现代 Fabric 生态</b></p>

<br>

<img src="./neooptifine2.png" alt="NeoOptiFine Banner" width="100%" />

<br><br>

<p>
  <a href="https://www.minecraft.net/"><img src="https://img.shields.io/badge/Minecraft-1.20.4-5E7C16?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft" /></a>
  <a href="https://fabricmc.net/"><img src="https://img.shields.io/badge/Loader-Fabric-F3F99D?style=for-the-badge" alt="加载器" /></a>
  <a href="https://adoptium.net/"><img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" /></a>
  <a href="./docs/README.md"><img src="https://img.shields.io/badge/Status-Active%20Development-2EA043?style=for-the-badge" alt="状态" /></a>
  <a href="./LICENSE"><img src="https://img.shields.io/badge/License-LGPLv3-0A7EA4?style=for-the-badge" alt="协议" /></a>
</p>

<br>

<p><b><a href="./README.md">English</a> · <a href="./README_CN.md">简体中文</a></b></p>

</div>

---

> [!IMPORTANT]
> NeoOptiFine 是独立开源项目，与官方 OptiFine 没有隶属、赞助或合作关系。

## 项目概述

NeoOptiFine 是一个面向客户端的 Fabric 模组，目标是在现代渲染与兼容后端之上，重新构建经典 OptiFine 风格的前台体验。

它并不打算重新发明一套底层渲染器，而是通过统一的经典外观层，把熟悉的设置语义连接到 `Vanilla`、`Sodium`、`Sodium Extra`、`Iris` 与 Neo 自有运行时功能。

Fabric 主线默认朝 **单 `NeoOptiFine.jar`** 的公开交付形态推进，同时保持长期版本线可维护的工程结构。

## 项目定位

| 核心方向 | 说明 |
| :--- | :--- |
| **经典前台体验** | 重新组织视频设置、子菜单结构与 F3 相关体验，不直接把后端原生工程化界面暴露给玩家 |
| **现代后端承接** | 以现代渲染与光影后端提供真实性能与功能基础，而不是重复重写底层渲染 |
| **Neo 自有功能线** | 在必要位置由 Neo 自己承接经典缩放、动态光源、披风流程与调试叠加层等能力 |
| **长期版本维护** | 从一开始就按共享层 + 版本适配层来组织，不走一次性单版本骨架 |

## 架构图

<details>
<summary><b>点击展开架构图</b></summary>

```mermaid
flowchart TD
    A["Minecraft 客户端"] --> B["NeoOptiFine 外观层"]
    B --> C["经典界面层"]
    B --> D["ConfigMapper 映射层"]
    B --> E["Neo 自有运行时"]
    D --> F["Vanilla"]
    D --> G["Sodium"]
    D --> H["Sodium Extra"]
    D --> I["Iris"]
    E --> J["经典缩放"]
    E --> K["动态光源"]
    E --> L["披风流程"]
    E --> M["调试叠加层 / F3 / FPS"]
```

NeoOptiFine 采用 `Facade + Bridge + Adapter` 组合架构。

- **Facade** 负责保持前台语义、界面结构与使用习惯稳定。
- **Bridge** 负责把经典按钮写回真实后端所有者。
- **Adapter** 负责收敛不同后端之间的差异，让界面层不被实现细节拖乱。
</details>

## 当前公开主线

| 项目 | 当前值 |
| :--- | :--- |
| **Minecraft 目标版本** | `1.20.4` |
| **Java 基线** | `17` |
| **模组加载器** | `Fabric` |
| **交付方向** | 单 `NeoOptiFine.jar` |
| **工程拆分** | `neooptifine-common`<br/>`neooptifine-fabric`<br/>`neooptifine-dynamiclights`<br/>`neooptifine-testkit` |

## 技术栈

| 层级 | 技术组成 |
| :--- | :--- |
| **平台** | Fabric Loader `0.18.6`、Fabric API `0.97.3+1.20.4` |
| **核心渲染后端** | Sodium `0.5.8` |
| **细节 / 动画承接层** | Sodium Extra `0.5.4` |
| **光影后端** | Iris `1.7.2+1.20.4` |
| **资源兼容链** | Continuity、Indium、CIT Resewn、BetterGrassify、OptiGUI、Polytone、Nuit、Nuit Interop |
| **开发与构建** | Java 17、Gradle、Fabric Loom |
| **实现方式** | Mixin、经典界面路由、配置映射、Neo 自有运行时服务 |

## 项目范围

| 方向 | 范围 |
| :--- | :--- |
| **经典设置恢复** | 视频设置入口、子菜单路由、经典文案语义、动态值显示与 OptiFine 风格行为恢复 |
| **内嵌渲染栈** | `Sodium`、`Sodium Extra`、`Iris` 在 Fabric 主线中按内嵌后端组件组织 |
| **Neo 运行时能力** | 经典缩放、动态光源、披风流程、调试叠加层等由 Neo 自己承接的功能线 |
| **兼容桥接层** | 在适合桥接的地方通过选定兼容组件承接资源与表现兼容能力 |

## 仓库结构

```text
NeoOptiFine/
├── neooptifine-common/         共享映射、表现层、配置与通用功能逻辑
├── neooptifine-fabric/         Fabric 入口、Mixin、运行时钩子、打包链路
├── neooptifine-dynamiclights/  Neo 自有动态光源模块
├── neooptifine-testkit/        映射、配置、i18n 与回归测试
└── docs/                       文档
```

## 版本策略

NeoOptiFine 不是只做一次性的 `1.20.4` 项目。当前文档定义的长期维护线为：

- `1.18.x`
- `1.19.x`
- `1.20.4`
- `1.20.5-1.20.6`
- `1.21.x`
- `1.22.x`

> [!NOTE]
> 当前实现重点仍然是 `1.20.4 / Java 17 / Fabric`。

## 本地构建

<details>
<summary><b>查看构建命令</b></summary>

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
./gradlew :neooptifine-fabric:runClient
```

完整构建：

```bash
./gradlew build
```
</details>

## 📚 资源链接

<div align="center">

| [文档索引](./docs/README.md) | [贡献指南](./CONTRIBUTING.md) | [行为准则](./CODE_OF_CONDUCT.md) | [安全策略](./SECURITY.md) |
| :---: | :---: | :---: | :---: |

</div>

---

<div align="center">
  <p>NeoOptiFine 使用 <a href="./LICENSE">LGPL-3.0-only</a> 开源。</p>
</div>
