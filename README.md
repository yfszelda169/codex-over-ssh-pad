# Codex over SSH Pad

**把电脑上的 Codex 工作区带到平板。**

Pad 版是面向大屏和并行工作的独立安装包。平板负责查看、输入、文件、终端、变更和审批；代码、账号、工具调用与任务执行仍留在你自己的电脑上。

[**中文**](README.md) | [English](README.en.md)

> 当前版本：`0.6.11-pad`
>
> 手机版仓库：[yfszelda169/codex-over-ssh](https://github.com/yfszelda169/codex-over-ssh)
>
> 基于 Hao Liu 的 [codex-remote-android](https://github.com/liuhao-labs/codex-remote-android) 修改。

[![Android CI](https://github.com/yfszelda169/codex-over-ssh-pad/actions/workflows/android.yml/badge.svg)](https://github.com/yfszelda169/codex-over-ssh-pad/actions/workflows/android.yml)
[![GitHub release](https://img.shields.io/github/v/release/yfszelda169/codex-over-ssh-pad)](https://github.com/yfszelda169/codex-over-ssh-pad/releases)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)

## 它是什么

Codex over SSH Pad 通过 SSH 连接你的 Codex 主机，并使用官方 `codex app-server` 协议加载项目与会话、发送消息、查看流式输出、处理审批和打开右侧工作台。

Pad 版是独立安装包，不会替换手机版：

| 项目 | 手机版 | Pad 版 |
| --- | --- | --- |
| 仓库 | `codex-over-ssh` | `codex-over-ssh-pad` |
| applicationId | `com.codex.remote` | `com.codex.remote.pad` |
| 当前版本 | `0.5.8` | `0.6.11-pad` |
| 定位 | 便携查看与审批 | 大屏并行工作台 |

- 两个版本可以同时安装并连接同一台主机。
- 两端共用 SSH、RPC、会话和基础 Compose 代码；Pad 私有能力位于 `app/src/pad`。
- 平板不运行 Agent，也不需要安装 Node.js、Codex 或项目依赖。
- SSH 凭据由 Android Keystore 加密，不经过第三方云中转。

手机版介绍、完整功能说明和通用配置步骤请见 [Codex over SSH](https://github.com/yfszelda169/codex-over-ssh)。

## Pad 特有体验

- `>= 1100dp` 时启用三栏工作区：会话列表、对话、Pad 工作台。
- Pad 工作台可以收起为窄条，重新展开时保留当前页签。
- 对话区与右侧工作台之间的分隔条支持拖动调宽，同时保留对话区最小阅读宽度。
- `侧聊` 基于当前会话创建 ephemeral thread，不写入远端会话列表。
- `概览` 常驻显示连接、任务、权限、上下文、今日用量、快捷操作和最近活动。
- `终端` 在右侧直接运行远端 PTY，支持实时输入输出、常用快捷键和停止。
- `变更` 显示远端 Git 分支、状态、增删行数和可展开 diff，支持逐文件暂存、取消暂存、全部暂存和发起审查。
- `600–839dp` 使用紧凑双栏，`840–1099dp` 使用宽双栏，窄屏可继续使用手机布局。
- 支持窗口旋转、分屏和自由窗口缩放，并保存会话搜索、滚动位置和主要弹窗状态。

## 跨设备与并行

- 前台保留 1 个可操作会话，并最多保留 3 个后台运行会话。
- 侧栏显示运行中、待审批、已完成、失败和未读状态；后台任务完成或等待审批时发送通知。
- 同一会话在 Pad、手机或桌面端更新时，当前打开的会话会处理远端状态变化，并以每 4 秒的前台增量同步兜底刷新时间线。
- 启用官方 app-server daemon 时，Pad 进入后台 15 秒后会释放当前会话订阅，但不会中断远端任务。
- 回到前台或在手机打开同一会话时，会重新 `thread/resume` 并同步运行状态，支持 Pad 与手机之间交接。
- 应用内提示条可点击其他空白区域关闭；锁屏或长时间后台恢复后会重新同步并滚动到最新消息。
- 运行中追加消息会等待 turn id 同步；同步超时或发送失败的内容会落盘保存，重启和覆盖安装后仍可恢复。

## 快速开始

> [!IMPORTANT]
> **先确认平板能访问 Codex SSH 主机。**
>
> - 同一局域网可以直接连接。
> - 跨网络时先配置 Tailscale、Headscale 或 WireGuard。
> - 不要把 SSH 的 22 端口直接暴露到公网。

### 1. 准备主机

主机需要 OpenSSH Server、SFTP 和已登录的 Codex CLI。推荐使用 [Codex Remote Helper](https://github.com/yfszelda169/codex-remote-helper) 一键部署，详细步骤与手机版共用，见 [Codex over SSH 快速开始](https://github.com/yfszelda169/codex-over-ssh#快速开始)。

确认主机支持官方 daemon 代理：

```bash
codex --version
codex app-server proxy --help
codex app-server daemon bootstrap
```

### 2. 安装 Pad 版

从 [GitHub Releases](https://github.com/yfszelda169/codex-over-ssh-pad/releases) 下载 `codex-*-pad-release.apk`。

Android 8.0（API 26）及以上可以直接安装；Pad 版可以和手机版同时安装。

### 3. 连接并打开工作台

在 App 中填写主机地址、SSH 端口、用户名，以及密码或 OpenSSH/PEM 私钥。首次连接确认主机 SHA-256 指纹后，远端项目与会话会自动导入。

在宽屏设备上打开会话即可看到右侧 Pad 工作台；小尺寸平板会自动使用双栏布局。

## 主要功能

- 三栏工作区、可折叠 Pad 工作台、可拖动分栏、侧聊、概览、终端和变更面板。
- 项目与会话浏览、归档、置顶、重命名、Fork、上下文压缩和 Goals。
- 流式输出、运行中追加消息、Plan、停止和完整审批。
- 模型、推理强度、服务等级、权限配置和远端回复语言。
- `@` 文件搜索、图片输入、文件上传下载、音视频预览和 Android 分享。
- MCP 状态与 OAuth、Skills 启停、插件浏览和安装。
- Changes、逐文件 diff、行内评论、暂存、提交、撤销和基线分支审查。
- 多会话并行、侧栏状态、通知、会话缓存和今日 Token 统计。
- 简体中文、繁体中文、英语、法语、俄语、德语、西班牙语和日语。

## 安全、隐私与权限

- 密码、私钥和口令使用 Android Keystore 中的 AES-GCM 密钥加密。
- Android 备份和设备迁移不包含 App 数据。
- SSH 主机指纹首次显式确认；主机密钥变化后连接会被阻止。
- App 不提供云中转，不把代码或凭据发送到第三方服务。
- 默认远程权限为 `workspace-write` + `on-request`；完全访问需要用户明确开启。
- 完整说明见 [隐私政策](https://github.com/yfszelda169/codex-over-ssh/blob/main/PRIVACY.md) 与 [安全策略](https://github.com/yfszelda169/codex-over-ssh/blob/main/SECURITY.md)。

## 系统要求

### 平板

- Android 8.0（API 26）及以上。
- 推荐 1100dp 以上宽度以启用三栏 Pad 工作台。
- 建议预留 300–500MB 用于缓存、图片和文件。

### 主机

- 目标主机为已安装并登录的 Codex CLI，推荐使用官方 app-server daemon。
- 手机版 README 中的主机要求、网络与兼容性说明同样适用于 Pad 版。

当前重点验证基线为 Codex CLI `0.164.0`。

## 从源码构建

要求：

- JDK 17
- Android SDK 35

```bash
git clone https://github.com/yfszelda169/codex-over-ssh-pad.git
cd codex-over-ssh-pad
```

macOS/Linux：

```bash
./gradlew :app:assemblePadDebug
```

Windows：

```powershell
.\gradlew.bat :app:assemblePadDebug
```

构建签名 Release 前设置：

```text
CODEX_REMOTE_KEYSTORE_PATH
CODEX_REMOTE_KEYSTORE_PASSWORD
CODEX_REMOTE_KEY_ALIAS
CODEX_REMOTE_KEY_PASSWORD
```

然后执行：

```powershell
.\gradlew.bat :app:assemblePadRelease
```

APK 位于 `app/build/outputs/apk/pad/release/app-pad-release.apk`。签名材料和 APK 不要提交到源码仓库。

## 文档

- [Pad 版说明](docs/PAD_EDITION.zh.md)
- [Pad 布局与交接](docs/PAD_LAYOUT.zh.md)
- [架构与协议边界](docs/ARCHITECTURE.md)
- [桌面功能对照](docs/DESKTOP_PARITY.zh.md)
- [资源与首启优化计划](docs/RESOURCE_AND_FIRST_RUN_PLAN.md)

## 反馈

Pad 相关问题请提交到 [codex-over-ssh-pad Issues](https://github.com/yfszelda169/codex-over-ssh-pad/issues)；手机版通用问题请提交到 [codex-over-ssh Issues](https://github.com/yfszelda169/codex-over-ssh/issues)。

提交前请移除密码、私钥、主机指纹、个人路径和其他敏感信息，并附上 App 版本、平板型号、Android 版本、主机系统、Codex 版本和复现步骤。

## 致谢

本项目基于 Hao Liu 的 [codex-remote-android](https://github.com/liuhao-labs/codex-remote-android) 修改而来，并与 [Codex over SSH](https://github.com/yfszelda169/codex-over-ssh) 共用核心代码。

也感谢 [OpenAI Codex](https://github.com/openai/codex) 提供的 app-server 协议和开源实现。

- 原项目：Copyright 2026 Hao Liu，Apache License 2.0
- OpenAI Codex：Copyright 2025 OpenAI，Apache License 2.0
- 本分支修改：Copyright 2026 yfszelda169

本项目是非官方社区客户端，与 OpenAI 没有隶属关系，也未获得其背书。

## 许可证

[Apache License 2.0](LICENSE)。版权与归属信息见 [NOTICE](NOTICE)。
