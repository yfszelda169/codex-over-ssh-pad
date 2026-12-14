# SSH Pad 版

## 产品边界

SSH Pad 版不是在手机版运行时切换布局，而是独立安装包：

| 项目 | SSH 手机版 | SSH Pad 版 |
| --- | --- | --- |
| applicationId | `com.codex.remote` | `com.codex.remote.pad` |
| 仓库 | `codex-over-ssh` | `codex-over-ssh-pad` |
| 版本 | `0.5.8` | `0.6.7-pad` |
| 分支 | `main` | `main` |
| 私有源码 | 无 Pad 源码 | `app/src/pad` |

两个包可以同时安装并连接同一台主机。

## 私有能力

- `>= 1100dp` 时启用三栏工作区：会话列表、对话、Pad 工作台。
- 工作台可以收起为窄条，重新展开时保留当前页签。
- `侧聊` 使用 app-server 的 ephemeral thread，不写入会话列表。
- `概览` 常驻显示连接、任务、权限、上下文和今日用量，并提供快捷操作和最近活动。
- `终端` 在右侧直接运行远端 PTY，支持实时输入输出、快捷键和停止。

## 构建

```powershell
.\gradlew.bat :app:assemblePhoneRelease
.\gradlew.bat :app:assemblePadRelease
```

后续共享层重构时，`app/src/main` 将迁入公共模块，这些 Pad 私有文件继续留在 Pad 产品层。
