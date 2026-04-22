# 构建与运行

本文档记录当前主线的常用构建、测试和本地运行命令。

## 1. 当前基线

- Minecraft：`1.20.4`
- Java：`17`
- Loader：`Fabric`
- 构建工具：仓库内置 `Gradle Wrapper`

## 2. 常用命令

### 完整构建

```bash
./gradlew build
```

### 仅编译共享层

```bash
./gradlew :neooptifine-common:compileJava
```

### 仅编译 Fabric 主线

```bash
./gradlew :neooptifine-fabric:compileJava
```

### 运行自动化测试

```bash
./gradlew :neooptifine-testkit:test
```

### 启动开发客户端

```bash
./gradlew :neooptifine-fabric:runClient
```

## 3. 推荐日常流程

### 改共享逻辑时

```bash
./gradlew :neooptifine-common:compileJava
./gradlew :neooptifine-testkit:test
```

### 改 Fabric UI、Mixin 或运行时时

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
./gradlew :neooptifine-fabric:runClient
```

### 发起 PR 前

```bash
./gradlew :neooptifine-fabric:compileJava
./gradlew :neooptifine-testkit:test
```

如果改动涉及界面、渲染、资源兼容或 F3，还应补充手动验证说明。

## 4. 运行时说明

`neooptifine-fabric` 当前会在开发运行环境中加载：

- Fabric Loader
- Fabric API
- 本地运行时所需的 embedded / local runtime 依赖
- 当前 `1.20.4` 主线锁定的后端与兼容模组

因此遇到运行问题时，先区分是：

- 编译期错误
- 测试失败
- 开发运行态冲突
- 资源或渲染副作用

## 5. 常见问题

### Java 版本不对

表现：

- 构建失败
- Loom 初始化失败
- 运行时直接退出

处理：

- 当前 `1.20.4` 主线确保使用 `JDK 17`
- 切换到未来 `1.20.5-1.20.6` 或更高版本线时，再按分支要求切到 `JDK 21`

### 依赖拉取失败

表现：

- Maven 或 Modrinth 依赖解析失败

处理：

- 检查网络环境
- 重新执行 Gradle 命令
- 必要时清理本地缓存后重试

### 开发客户端可以启动但行为异常

处理顺序建议：

1. 先确认 `:neooptifine-fabric:compileJava` 通过
2. 再确认 `:neooptifine-testkit:test` 通过
3. 再检查最近改动是否同时碰了 UI、映射和运行时刷新
4. 最后再看是否是上游兼容模组差异造成的副作用
