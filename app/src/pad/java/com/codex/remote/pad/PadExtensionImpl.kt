package com.codex.remote.pad

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codex.remote.AppViewModel
import com.codex.remote.PadExtension
import com.codex.remote.domain.AppUiState
import com.codex.remote.domain.ConnectionStatus
import com.codex.remote.domain.PermissionMode
import com.codex.remote.domain.TimelineItem
import com.codex.remote.domain.TimelineKind
import com.codex.remote.ui.screens.permissionModeFor

class PadExtensionImpl : PadExtension {
    @Composable
    override fun WorkspaceDock(viewModel: AppViewModel, state: AppUiState) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Pad 工作台",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "常驻会话概览与桌面操作",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ConnectionBadge(state)
            }

            SessionCard(state)
            UsageCard(state)
            QuickActions(viewModel, state)
            ActivityCard(state)
        }
    }
}

@Composable
private fun ConnectionBadge(state: AppUiState) {
    val (label, color) = when (state.connectionStatus) {
        ConnectionStatus.CONNECTED -> "在线" to MaterialTheme.colorScheme.primary
        ConnectionStatus.CONNECTING -> "连接中" to MaterialTheme.colorScheme.tertiary
        ConnectionStatus.ERROR -> "异常" to MaterialTheme.colorScheme.error
        ConnectionStatus.DISCONNECTED -> "离线" to MaterialTheme.colorScheme.outline
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Spacer(
            Modifier
                .size(8.dp)
                .background(color, MaterialTheme.shapes.small),
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun SessionCard(state: AppUiState) {
    val thread = state.threads.firstOrNull { it.id == state.selectedThreadId }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("当前任务", style = MaterialTheme.typography.labelMedium)
            Text(
                thread?.title?.takeIf(String::isNotBlank) ?: "新任务",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            DockLine("项目", state.selectedProjectPath ?: thread?.cwd ?: "未选择")
            DockLine("连接", state.activeConnection?.let { "${it.name} · ${it.host}" } ?: "未连接")
            DockLine("模型", state.selectedModel ?: "未加载")
            DockLine("权限", permissionLabel(state))
            DockLine(
                "状态",
                when {
                    state.pendingApproval != null -> "等待审批"
                    state.isTurnRunning -> "运行中"
                    else -> "空闲"
                },
            )
        }
    }
}

@Composable
private fun UsageCard(state: AppUiState) {
    val usage = state.threadTokenUsage
    val window = usage?.modelContextWindow?.takeIf { it > 0 }
    val fraction = window?.let { usage.totalTokens.toFloat().div(it.toFloat()).coerceIn(0f, 1f) } ?: 0f
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("用量", style = MaterialTheme.typography.labelMedium)
            DockLine("本任务", formatTokens(usage?.totalTokens ?: 0))
            DockLine(
                "上下文窗口",
                window?.let { "${formatTokens(usage.totalTokens)} / ${formatTokens(it)} (${(fraction * 100).toInt()}%)" }
                    ?: "等待用量数据",
            )
            if (window != null) {
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                )
            }
            DockLine("今日", formatTokens(state.todayTokenUsage.totalTokens))
        }
    }
}

@Composable
private fun QuickActions(viewModel: AppViewModel, state: AppUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("快捷操作", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DockAction("新任务", Icons.Outlined.Add, viewModel::newThread, Modifier.weight(1f))
            DockAction("项目", Icons.Outlined.FolderOpen, viewModel::openProjectPicker, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DockAction("设置", Icons.Outlined.Settings, viewModel::openSettings, Modifier.weight(1f))
            DockAction(
                "连接",
                Icons.Outlined.Cable,
                { viewModel.showConnections(true) },
                Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.isTurnRunning) {
                DockAction("停止任务", Icons.Outlined.Stop, viewModel::interruptTurn, Modifier.weight(1f))
            } else {
                DockAction(
                    "重新连接",
                    Icons.Outlined.Refresh,
                    viewModel::reconnectActiveConnection,
                    Modifier.weight(1f),
                )
            }
            DockAction(
                "压缩上下文",
                Icons.Outlined.Compress,
                viewModel::compactThread,
                Modifier.weight(1f),
                enabled = !state.isTurnRunning,
            )
        }
        if (state.hasOlderHistory) {
            DockAction(
                "加载更早记录",
                Icons.Outlined.SwapHoriz,
                viewModel::loadOlderHistory,
                Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ActivityCard(state: AppUiState) {
    val items = state.timeline.takeLast(7).asReversed()
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("最近活动", style = MaterialTheme.typography.labelMedium)
            if (items.isEmpty()) {
                Text(
                    "当前任务还没有活动记录",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                items.forEach { item ->
                    ActivityRow(item)
                }
            }
        }
    }
}

@Composable
private fun ActivityRow(item: TimelineItem) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            kindLabel(item.kind),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(48.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                activityTitle(item),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val status = item.status
            if (status.isNotBlank()) {
                Text(
                    status,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DockAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, maxLines = 1)
    }
}

@Composable
private fun DockLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(62.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun permissionLabel(state: AppUiState): String = when (
    permissionModeFor(state.selectedPermissionProfile, state.approvalPolicy, state.approvalsReviewer)
) {
    PermissionMode.ASK -> "询问"
    PermissionMode.AUTO_REVIEW -> "替我审批"
    PermissionMode.FULL_ACCESS -> "完全访问"
    PermissionMode.READ_ONLY -> "只读"
    null -> state.selectedPermissionProfile?.removePrefix(":") ?: "询问"
}

private fun kindLabel(kind: TimelineKind): String = when (kind) {
    TimelineKind.USER -> "用户"
    TimelineKind.AGENT -> "回复"
    TimelineKind.REASONING -> "思考"
    TimelineKind.COMMAND -> "命令"
    TimelineKind.FILE_CHANGE -> "文件"
    TimelineKind.TOOL -> "工具"
    TimelineKind.PLAN -> "计划"
    TimelineKind.COMPACTION -> "压缩"
    TimelineKind.REVIEW -> "审查"
    TimelineKind.ERROR -> "错误"
}

private fun activityTitle(item: TimelineItem): String = when (item.kind) {
    TimelineKind.USER, TimelineKind.AGENT -> item.body.lineSequence().firstOrNull().orEmpty()
    else -> item.title.ifBlank { item.body.lineSequence().firstOrNull().orEmpty() }
}.ifBlank { "无详情" }

private fun formatTokens(value: Long): String = when {
    value >= 1_000_000 -> "${(value / 100_000) / 10.0}M"
    value >= 1_000 -> "${(value / 100) / 10.0}K"
    else -> value.toString()
}
