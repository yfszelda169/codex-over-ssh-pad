# SSH Pad 版

## 产品边界

SSH Pad 版不是在手机版运行时切换布局，而是独立安装包：

| 项目 | SSH 手机版 | SSH Pad 版 |
| --- | --- | --- |
| applicationId | `com.codex.remote` | `com.codex.remote.pad` |
| 版本 | `0.5.2` | `0.6.0-pad` |
| 分支 | `codex/ssh-0.5.2` | `codex/ssh-pad-0.6.0` |
| 私有源码 | 无 Pad 源码 | `app/src/pad` |

两个包可以同时安装并连接同一台主机。

## 私有能力

- `>= 1100dp` 时启用三栏工作区：会话列表、对话、Pad 工作台。
- 工作台常驻显示连接、任务、权限、上下文和今日用量。
- 提供新任务、项目、设置、连接、停止/重连、压缩上下文和加载历史等快捷操作。
- 常驻最近活动流，减少在平板上反复打开任务菜单。

## 构建

```powershell
.\gradlew.bat :app:assemblePhoneRelease
.\gradlew.bat :app:assemblePadRelease
```

后续共享层重构时，`app/src/main` 将迁入公共模块，这些 Pad 私有文件继续留在 Pad 产品层。
