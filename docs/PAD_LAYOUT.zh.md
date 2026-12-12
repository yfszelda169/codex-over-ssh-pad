# Android 平板适配

状态：Pad 独立产品层第一版

SSH 手机版和 SSH Pad 版现在是两个独立安装包：

- 手机版：`com.codex.remote`，分支 `codex/ssh-0.5.2`。
- Pad 版：`com.codex.remote.pad`，分支 `codex/ssh-pad-0.6.0`。

通用 SSH、RPC、会话和基础 Compose UI 继续位于 `app/src/main`。Pad 私有功能只位于
`app/src/pad`，不会编译进手机版。

## 断点

| 可用宽度 | 布局 |
| --- | --- |
| `< 600dp` | 手机布局，会话列表使用抽屉 |
| `600–839dp` | 平板紧凑双栏，左侧会话栏固定 252dp |
| `>= 840dp` | 平板宽双栏，左侧会话栏固定 286dp |

Pad 版在 `>= 1100dp` 时额外显示 320dp 常驻工作台，形成“会话栏 + 对话 + 工作台”
三栏布局。小尺寸平板仍使用双栏，不会挤压对话区。

## Pad 私有工作台

- 当前连接、项目、任务、模型、权限和运行状态概览。
- 本任务与今日 Token 用量。
- 新任务、项目、设置、连接、停止/重连、压缩上下文、加载更早记录等快捷操作。
- 最近 7 条思考、命令、文件和工具活动的常驻摘要。

断点逻辑位于 `ui/layout/ResponsiveLayout.kt`，由 `WorkspaceScreen` 根据
`BoxWithConstraints` 的可用宽度选择布局。窗口旋转、分屏和自由窗口缩放都会重新计算。

## 工作区

- 双栏模式下会话列表与对话同时可见，不再需要先打开抽屉。
- 对话正文保持 820dp 阅读宽度，输入区保持 840dp，避免在 13 英寸平板上被拉得过宽。
- 手机布局和抽屉行为保持不变。

## 设置与状态

- 设置页在 `>= 840dp` 时使用双列卡片；窄屏保持单列。
- 会话搜索、滚动位置、重命名/归档/删除确认、Goal、Review、MCP、状态和反馈弹窗
  使用 `rememberSaveable`，旋转屏幕或改变分屏尺寸后可恢复。

## Pad 工具台

- 交互式终端：通过 `command/exec` 的 PTY 模式运行远端 shell，支持实时输出、
  stdin、Ctrl+C、Tab、方向键、清屏、停止和窗口尺寸同步。
- Changes：完整页面展示 Git 分支、逐文件 diff、行内意见和发起审查；目前还没有
  commit/revert 快捷操作。
- 文件搜索：输入 `@` 直接调用远端 `fuzzyFileSearch`，插入工作区文件引用。
- MCP 浏览器：列出服务器、工具、资源；读取资源、用 JSON 参数调用工具，HTML
  资源在 WebView 中渲染。
- Skills 与插件：Skills 可启停；插件可查看已安装项、浏览市场、安装和卸载。

## 已验证

- `:app:compileDebugKotlin`
- `:app:assembleDebug`
- `ResponsiveLayoutTest`
- `WorkspaceBehaviorTest`
- 2560×1600、320dpi（1280×800dp）平板模拟器上的双栏仪器测试
- 同一平板模拟器上的终端、MCP、Skills/插件仪器测试

## 后续

- 在宽屏右侧增加 Changes、终端或 MCP 上下文面板。
- 增加外接键盘快捷键、焦点导航和触控板 hover 状态。
- 使用官方 `WindowSizeClass` / adaptive 组件覆盖更细的折叠屏和自由窗口姿态。
