# Codex over SSH Pad

**Bring your Codex workspace on your computer to your tablet.**

The Pad edition is a separate tablet-focused build for larger layouts and parallel work. Your tablet handles viewing, composing, files, terminal access, changes, and approvals; code, credentials, tool calls, and task execution stay on your own computer.

[中文](README.md) | [**English**](README.en.md)

> Current version: `0.6.10-pad`
>
> Phone repository: [yfszelda169/codex-over-ssh](https://github.com/yfszelda169/codex-over-ssh)
>
> Based on Hao Liu's [codex-remote-android](https://github.com/liuhao-labs/codex-remote-android).

[![Android CI](https://github.com/yfszelda169/codex-over-ssh-pad/actions/workflows/android.yml/badge.svg)](https://github.com/yfszelda169/codex-over-ssh-pad/actions/workflows/android.yml)
[![GitHub release](https://img.shields.io/github/v/release/yfszelda169/codex-over-ssh-pad)](https://github.com/yfszelda169/codex-over-ssh-pad/releases)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)

## What it is

Codex over SSH Pad connects to your Codex host over SSH and uses the official `codex app-server` protocol to load projects and conversations, send messages, stream output, handle approvals, and operate the right-side workbench.

The Pad edition is an independent APK and does not replace the phone edition:

| Item | Phone edition | Pad edition |
| --- | --- | --- |
| Repository | `codex-over-ssh` | `codex-over-ssh-pad` |
| applicationId | `com.codex.remote` | `com.codex.remote.pad` |
| Current version | `0.5.8` | `0.6.10-pad` |
| Focus | Mobile viewing and approvals | Large-screen parallel workspace |

- Both editions can be installed together and connect to the same host.
- SSH, RPC, conversation, and base Compose code are shared; Pad-private capabilities live in `app/src/pad`.
- No agent runs on the tablet, and the tablet does not need Node.js, Codex, or project dependencies.
- SSH credentials are encrypted with Android Keystore and never pass through a third-party cloud relay.

See [Codex over SSH](https://github.com/yfszelda169/codex-over-ssh) for the shared feature guide and host setup.

## Pad experience

- At `>= 1100dp`, the workspace switches to three columns: conversation list, chat, and the Pad workbench.
- The Pad workbench collapses to a narrow rail and restores its active tab when expanded.
- The divider between chat and the workbench supports drag resizing while keeping a minimum chat width.
- `Side chat` creates an ephemeral thread from the current conversation without adding it to the remote thread list.
- `Overview` shows connection, task, permission, context, daily usage, quick actions, and recent activity.
- `Terminal` runs a remote PTY directly in the right panel with live input/output, shortcuts, and stop.
- `Changes` shows Git branch, status, line counts, expandable diffs, staging controls, and review actions.
- `600–839dp` uses a compact two-column layout, `840–1099dp` uses a wide two-column layout, and narrow windows keep the phone layout.
- Rotation, split-screen, and freeform resizing are supported, with state restoration for search, scroll position, and major dialogs.

## Cross-device and parallelism

- Keep one foreground conversation active and up to three background tasks running.
- The sidebar exposes running, approval-pending, completed, failed, and unread states, with notifications for background completions and approvals.
- When another device updates the same thread, the open conversation reacts to remote state changes and falls back to a 4-second foreground incremental sync.
- With the official app-server daemon enabled, the Pad releases its current thread subscription 15 seconds after entering the background without interrupting the remote task.
- Returning to the foreground or opening the same conversation on a phone resumes the thread and synchronizes live state for Pad-to-phone handoff.
- In-app snackbars dismiss when tapping elsewhere; lock-screen or long-background restoration reloads and scrolls to the latest message.
- Follow-up messages sent while a turn is running wait for turn-id synchronization; timed-out or failed messages persist across restarts and upgrades.

## Quick start

> [!IMPORTANT]
> **Confirm that the tablet can reach the Codex SSH host first.**
>
> - A direct connection works on the same LAN.
> - For remote access, configure Tailscale, Headscale, or WireGuard first.
> - Do not expose SSH port 22 directly to the public internet.

### 1. Prepare the host

The host needs OpenSSH Server, SFTP, and a signed-in Codex CLI. Use [Codex Remote Helper](https://github.com/yfszelda169/codex-remote-helper) for one-click setup, or follow the shared steps in [Codex over SSH Quick start](https://github.com/yfszelda169/codex-over-ssh#quick-start).

Verify daemon proxy support:

```bash
codex --version
codex app-server proxy --help
codex app-server daemon bootstrap
```

### 2. Install the Pad edition

Download a `codex-*-pad-release.apk` from [GitHub Releases](https://github.com/yfszelda169/codex-over-ssh-pad/releases).

Android 8.0 (API 26) and newer are supported, and the Pad APK can be installed alongside the phone edition.

### 3. Connect and open the workbench

Enter the host, SSH port, username, and either a password or OpenSSH/PEM private key. After confirming the host SHA-256 fingerprint, remote projects and conversations are imported automatically.

On wide screens, open a conversation to see the Pad workbench on the right. Smaller tablets automatically use the two-column layout.

## Features

- Three-column workspace, collapsible Pad workbench, draggable split pane, side chat, overview, terminal, and changes panel.
- Project and conversation browsing, archive, pin, rename, fork, compaction, and Goals.
- Streaming output, steering, Plan, stop, and complete approvals.
- Models, reasoning effort, service tiers, permission profiles, and remote reply language.
- Remote `@` file search, image input, file upload/download, audio/video previews, and Android sharing.
- MCP status and OAuth, Skills toggles, and plugin browsing/install.
- Changes, per-file diff, inline comments, staging, commit, revert, and base-branch review.
- Multi-session runtime, sidebar status, notifications, conversation cache, and daily Token totals.
- Simplified Chinese, Traditional Chinese, English, French, Russian, German, Spanish, and Japanese.

## Security, privacy, and permissions

- Passwords, private keys, and passphrases use AES-GCM keys generated in Android Keystore.
- Android backup and device transfer exclude app data.
- SSH host keys are pinned after explicit confirmation; a changed key blocks the connection.
- There is no cloud relay; code and credentials are not sent to a third-party service.
- The default remote policy is `workspace-write` with `on-request` approval. Full access requires an explicit opt-in.
- See the shared [Privacy Policy](https://github.com/yfszelda169/codex-over-ssh/blob/main/PRIVACY.md) and [Security Policy](https://github.com/yfszelda169/codex-over-ssh/blob/main/SECURITY.md).

## Requirements

### Tablet

- Android 8.0 (API 26) or newer.
- 1100dp+ width is recommended for the three-column Pad workbench.
- 300–500MB free storage is recommended for caches, images, and files.

### Host

- A host with a signed-in Codex CLI; the official app-server daemon is recommended.
- Host requirements, networking guidance, and compatibility notes from the phone README also apply to the Pad edition.

The current primary compatibility baseline is Codex CLI `0.164.0`.

## Build from source

Requirements:

- JDK 17
- Android SDK 35

```bash
git clone https://github.com/yfszelda169/codex-over-ssh-pad.git
cd codex-over-ssh-pad
```

macOS/Linux:

```bash
./gradlew :app:assemblePadDebug
```

Windows:

```powershell
.\gradlew.bat :app:assemblePadDebug
```

Set these variables before building a signed release:

```text
CODEX_REMOTE_KEYSTORE_PATH
CODEX_REMOTE_KEYSTORE_PASSWORD
CODEX_REMOTE_KEY_ALIAS
CODEX_REMOTE_KEY_PASSWORD
```

Then run:

```powershell
.\gradlew.bat :app:assemblePadRelease
```

The APK is written to `app/build/outputs/apk/pad/release/app-pad-release.apk`. Never commit signing material or APKs.

## Documentation

- [Pad edition notes](docs/PAD_EDITION.zh.md)
- [Pad layout and handoff](docs/PAD_LAYOUT.zh.md)
- [Architecture and protocol boundaries](docs/ARCHITECTURE.md)
- [Desktop parity matrix](docs/DESKTOP_PARITY.zh.md)
- [Resource and first-run optimization plan](docs/RESOURCE_AND_FIRST_RUN_PLAN.md)

## Feedback

File Pad-specific issues at [codex-over-ssh-pad Issues](https://github.com/yfszelda169/codex-over-ssh-pad/issues) and shared phone/SDK issues at [codex-over-ssh Issues](https://github.com/yfszelda169/codex-over-ssh/issues).

Remove passwords, private keys, host fingerprints, personal paths, and other sensitive data before posting. Include the app version, tablet model, Android version, host OS, Codex version, and reproduction steps.

## Acknowledgements

This project is based on Hao Liu's [codex-remote-android](https://github.com/liuhao-labs/codex-remote-android) and shares its core code with [Codex over SSH](https://github.com/yfszelda169/codex-over-ssh).

Thanks also to [OpenAI Codex](https://github.com/openai/codex) for the app-server protocol and open-source implementation.

- Original project: Copyright 2026 Hao Liu, Apache License 2.0
- OpenAI Codex: Copyright 2025 OpenAI, Apache License 2.0
- Fork modifications: Copyright 2026 yfszelda169

This is an unofficial community client. It is not affiliated with or endorsed by OpenAI.

## License

[Apache License 2.0](LICENSE). Copyright and attribution details are in [NOTICE](NOTICE).
