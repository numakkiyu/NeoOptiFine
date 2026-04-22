# 架构说明

## 1. 产品方向

NeoOptiFine 不是新的渲染后端。它是一个面向玩家体验的经典外观层与桥接层，负责把：

- `Vanilla`
- `Sodium`
- `Sodium Extra`
- `Iris`
- `Neo 自有实现`

整理成稳定、统一、经典 OptiFine-facing 的使用体验。

## 2. 当前主线结构

当前主线采用三层思路：

- `Facade`：面向玩家的经典界面、经典文案和经典入口
- `Bridge`：把经典选项联动到 Vanilla、Sodium、Sodium Extra、Iris 或 Neo 自有运行时
- `Adapter`：处理 Fabric 入口、Mixin、生命周期、资源与版本差异

## 3. 模块拓扑

```text
NeoOptiFine/
├── neooptifine-dynamiclights/
├── neooptifine-common/
├── neooptifine-fabric/
└── neooptifine-testkit/
```

### `neooptifine-common`

放置这些内容：

- 配置模型
- 选项映射抽象
- 动态值格式化
- 共享服务接口
- 版本策略枚举

### `neooptifine-dynamiclights`

放置这些内容：

- Neo 自有动态光源数据结构
- 与具体 Minecraft API 尽量解耦的算法逻辑

### `neooptifine-fabric`

放置这些内容：

- Fabric 入口
- Mixins
- 运行时接线
- 经典菜单与导航
- 资源兼容桥接

### `neooptifine-testkit`

放置这些内容：

- JUnit 测试
- 配置映射测试
- 版本策略测试
- 语言与格式化回归

## 4. 共享层与适配层边界

### 应该放进共享层的内容

- 与具体 Minecraft 小版本无关的业务规则
- 经典选项语义
- 通用格式化与枚举
- 可复用的服务接口

### 应该放进 Fabric 适配层的内容

- 客户端入口
- Mixin 注入点
- Minecraft API 差异
- 后端运行时可用性判断
- 与具体版本绑定的资源和渲染挂接

## 5. 请求流转方式

典型的用户操作链路如下：

1. 玩家在经典菜单中点击某个选项。
2. UI 层只表达“玩家想要什么结果”，不直接改底层字段。
3. 映射层判断这个结果应该落到 `Vanilla / Sodium / Sodium Extra / Iris / Neo` 的哪一侧。
4. Fabric 适配层执行真实写入、刷新或运行时重载。
5. 测试层负责校验映射逻辑、格式化结果和策略边界没有回退。

## 6. 版本线策略

当前版本规划如下：

- `1.18.x`
- `1.19.x`
- `1.20.4`
- `1.20.5-1.20.6`
- `1.21.x`
- `1.22.x`

核心原则：

- `1.20.4` 是第一个稳定落点
- `1.20.5-1.20.6` 是 Java 21 迁移分界线
- 新版本适配时不重做模块拓扑

## 7. 放置代码前的判断方法

准备新增改动时，可以先这样判断：

- 改的是经典选项语义、共享枚举、统一格式化：优先看 `neooptifine-common`
- 改的是动态光源算法：优先看 `neooptifine-dynamiclights`
- 改的是 Fabric 生命周期、Mixin、UI 路由、资源或渲染接线：优先看 `neooptifine-fabric`
- 改的是断言、测试数据或回归覆盖：优先看 `neooptifine-testkit`
