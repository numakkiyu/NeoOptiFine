# 模块说明

本文档按模块说明当前仓库的职责边界、典型内容以及改动时的注意事项。

## 模块总览

| 模块 | 主要职责 | 典型内容 | 修改时关注点 |
| --- | --- | --- | --- |
| `neooptifine-common` | 共享层 | 配置、映射、格式化、策略枚举、共享服务接口 | 不要把 Fabric API 或 Mixin 细节塞进来 |
| `neooptifine-dynamiclights` | Neo 自有动态光源核心 | 光源模型、衰减算法、纯算法逻辑 | 尽量保持与 Minecraft API 解耦 |
| `neooptifine-fabric` | Fabric 适配层 | 入口、Mixin、UI、资源桥接、运行时接线 | 版本差异与运行时副作用集中在这里 |
| `neooptifine-testkit` | 自动化回归 | JUnit、映射测试、策略测试、语言测试 | 改动共享逻辑或映射逻辑时应同步补测试 |

## 1. `neooptifine-common`

适合放入：

- `VersionLine`、`ProjectVersionPolicy` 这类策略定义
- 配置项枚举与共享配置模型
- 经典选项映射抽象
- 动态文案格式化
- 不依赖具体平台的服务接口

不适合放入：

- Fabric 事件注册
- Mixin
- 直接依赖 Minecraft 客户端具体类的代码

## 2. `neooptifine-dynamiclights`

适合放入：

- 动态光源源对象
- 光照衰减与采样计算
- 可以被多个版本线复用的核心逻辑

不适合放入：

- Fabric 生命周期接线
- 与某个具体 Mixin 强绑定的逻辑

## 3. `neooptifine-fabric`

适合放入：

- `fabric.mod.json`
- Fabric 入口类
- Mixin 配置与具体 Mixin
- 经典菜单页面
- 运行时兼容桥接
- 资源与渲染刷新路径

这里也是以下改动的主要落点：

- 视频设置入口劫持
- F3 / Debug HUD 恢复
- 光影桥接
- 资源兼容运行时
- 本地开发运行配置

## 4. `neooptifine-testkit`

适合放入：

- `JUnit 5` 测试
- 经典选项映射断言
- 配置默认值回归
- 版本策略断言
- 语言资源与格式化检查

建议在这些情况下补测试：

- 改了共享枚举或配置默认值
- 改了经典按钮到后端的映射逻辑
- 改了动态文案格式化
- 改了版本线策略

## 5. 模块依赖方向

当前建议保持如下依赖方向：

- `neooptifine-dynamiclights` 不反向依赖其他模块
- `neooptifine-common` 可以依赖 `neooptifine-dynamiclights`
- `neooptifine-fabric` 依赖 `neooptifine-common` 与 `neooptifine-dynamiclights`
- `neooptifine-testkit` 依赖被测试模块

## 6. 常见放错位置的情况

这些情况最容易让仓库结构变乱：

- 把 Mixin 目标名、Fabric API 接线直接写进共享层
- 把只是为了通过当前版本编译的临时 hack 留在公共枚举里
- 改了共享逻辑却不补 `neooptifine-testkit`
- 为了快，把 UI 状态、副作用写回和运行时刷新混在一个按钮回调里
