# Security Policy

## English

### Currently Supported Verification Line

The active public verification line is:

- `Minecraft 1.20.4`
- `Java 17`
- `Fabric`

Planned future version lines are not automatically part of the active security-support scope. Only version lines that are actually verified on the current mainline should be treated as in scope for normal security reporting.

### Reporting

Please do not publish exploit details in a normal public issue before the problem has been reviewed.

For now:

- prefer a private report through the maintainer contact listed on the repository profile
- if a public post is unavoidable, keep it minimal, do not include a full exploit path, and explicitly request private follow-up

### What To Include In A Report

- target version line
- Java version
- impact scope
- reproduction steps
- relevant logs, crash reports, or screenshots
- whether the problem depends on external dependencies or a specific resource pack

### Priority Scope

Security reports are especially relevant when they affect:

- embedded dependency loading
- resource loading
- unsafe file writes
- runtime code execution surfaces
- unexpected behavior triggered by remote input, remote assets, or network interaction

## 中文

### 当前受支持的验证线

当前公开验证线为：

- `Minecraft 1.20.4`
- `Java 17`
- `Fabric`

未来版本线的规划不等于已经进入安全支持范围。只有当前主线实际验证通过的版本，才应视为可接受安全报告的目标环境。

### 如何报告

在问题完成审查前，不要把漏洞细节直接公开到普通 Issue 中。

当前建议：

- 优先通过仓库维护者在 GitHub 资料页中提供的私下联系方式报告
- 如果暂时只能公开发帖，请只提交最小化描述，不要附上完整利用细节，并明确请求后续私下跟进

### 报告中应包含的内容

- 目标版本线
- Java 版本
- 影响范围
- 复现步骤
- 相关日志、崩溃报告或截图
- 是否涉及外部依赖或特定资源包

### 优先关注的范围

- 内嵌依赖加载
- 资源加载
- 不安全文件写入
- 运行时代码执行面
- 远程输入、远程资源或网络交互带来的异常行为
