package com.codex.remote.pad

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codex.remote.AppViewModel
import com.codex.remote.PadExtension
import com.codex.remote.domain.AppUiState
import com.codex.remote.domain.ConnectionStatus
import com.codex.remote.domain.DiffLineKind
import com.codex.remote.domain.PermissionMode
import com.codex.remote.domain.RemoteChangedFile
import com.codex.remote.domain.ReviewTargetKind
import com.codex.remote.domain.TimelineItem
import com.codex.remote.domain.TimelineKind
import com.codex.remote.domain.parseUnifiedDiffLines
import com.codex.remote.ui.screens.ChangesDialog
import com.codex.remote.ui.screens.TimelinePresentationItem
import com.codex.remote.ui.screens.buildConversationPresentation
import com.codex.remote.ui.screens.permissionModeFor
import com.codex.remote.ui.screens.stripTerminalControl

private enum class PadDockTab(val label: String, val subtitle: String) {
    CHAT("侧聊", "临时对话"),
    OVERVIEW("概览", "状态与快捷操作"),
    TERMINAL("终端", "远端 PTY"),
    CHANGES("变更", "Git 与审查"),
}

private val DockTerminalBackground = Color(0xFF101216)
private val DockTerminalForeground = Color(0xFFE7E9EE)
private val DockTerminalMuted = Color(0xFF8B929E)

class PadExtensionImpl : PadExtension {
    @Composable
    override fun WorkspaceDock(
        viewModel: AppViewModel,
        state: AppUiState,
        onCollapse: () -> Unit,
    ) {
        var selectedTabName by rememberSaveable { mutableStateOf(PadDockTab.CHAT.name) }
        val selectedTab = PadDockTab.entries.firstOrNull { it.name == selectedTabName } ?: PadDockTab.CHAT

        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        ) {
            DockHeader(
                state = state,
                subtitle = selectedTab.subtitle,
                onCollapse = onCollapse,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PadDockTab.entries.forEach { tab ->
                    DockTabButton(
                        tab = tab,
                        selected = tab == selectedTab,
                        onClick = { selectedTabName = tab.name },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    PadDockTab.CHAT -> SideChatPane(viewModel, state)
                    PadDockTab.OVERVIEW -> OverviewPane(viewModel, state)
                    PadDockTab.TERMINAL -> TerminalPane(viewModel, state)
                    PadDockTab.CHANGES -> ChangesPane(viewModel, state)
                }
            }
        }
    }
}

@Composable
private fun DockHeader(
    state: AppUiState,
    subtitle: String,
    onCollapse: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, end = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Pad 工作台",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ConnectionBadge(state)
        IconButton(onClick = onCollapse) {
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "收起 Pad 工作台")
        }
    }
}

@Composable
private fun DockTabButton(
    tab: PadDockTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (selected) {
        FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        ) {
            Text(tab.label, maxLines = 1)
        }
    } else {
        TextButton(
            onClick = onClick,
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        ) {
            Text(tab.label, maxLines = 1)
        }
    }
}

@Composable
private fun OverviewPane(viewModel: AppViewModel, state: AppUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SessionCard(state)
        UsageCard(state)
        QuickActions(viewModel, state)
        ActivityCard(state)
    }
}

@Composable
private fun SideChatPane(viewModel: AppViewModel, state: AppUiState) {
    val sideChat = state.sideChat
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val canSend = state.connectionStatus == ConnectionStatus.CONNECTED &&
        state.remoteAccount?.canRunCodex == true &&
        state.models.isNotEmpty()
    val submit = {
        val prompt = input.trim()
        if (prompt.isNotEmpty() && canSend && !sideChat.isStarting) {
            viewModel.sendSideChat(prompt)
            input = ""
        }
    }
    val presentation = remember(sideChat.timeline, sideChat.isTurnRunning, state.showThinkingProcess) {
        buildConversationPresentation(sideChat.timeline, sideChat.isTurnRunning, state.showThinkingProcess)
    }

    LaunchedEffect(presentation.size, sideChat.activeTurnId, state.showThinkingProcess) {
        if (presentation.isNotEmpty()) {
            listState.animateScrollToItem(presentation.lastIndex)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("侧边聊天", style = MaterialTheme.typography.titleSmall)
                Text(
                    "临时对话，不写入会话列表",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (sideChat.threadId != null || sideChat.timeline.isNotEmpty()) {
                TextButton(
                    onClick = viewModel::resetSideChat,
                    enabled = !sideChat.isStarting,
                ) {
                    Text("新侧聊")
                }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (sideChat.timeline.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        "在右侧开一个临时对话",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "适合快速追问、查资料或讨论当前任务，不会打断主对话。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(presentation, key = { it.item.id }) { entry ->
                        if (entry.processItems.isNotEmpty()) {
                            SideChatProcessSummary(entry)
                        } else {
                            SideChatMessage(entry.item)
                        }
                    }
                }
            }
        }

        sideChat.error?.let { error ->
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    error,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        if (sideChat.isStarting) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "正在创建临时对话…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (sideChat.isTurnRunning) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "正在回复，可继续追加消息",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = viewModel::stopSideChat) {
                    Text("停止")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(if (sideChat.isTurnRunning) "追加消息…" else "问点什么…")
                },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submit() }),
                enabled = canSend,
            )
            IconButton(
                onClick = submit,
                enabled = canSend && input.isNotBlank() && !sideChat.isStarting,
            ) {
                Icon(Icons.Outlined.ArrowUpward, contentDescription = "发送侧聊消息")
            }
        }
        if (!canSend) {
            Text(
                "连接并登录远端 Codex 后可发送侧聊消息",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SideChatProcessSummary(presentation: TimelinePresentationItem) {
    var expanded by remember(presentation.item.id, presentation.item.status) { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (presentation.isActiveProcess) {
                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        Icons.Outlined.Psychology,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    presentation.item.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                )
                Icon(
                    if (expanded) Icons.Outlined.ExpandMore else Icons.Outlined.ChevronRight,
                    contentDescription = if (expanded) "收起处理过程" else "展开处理过程",
                    modifier = Modifier.size(18.dp),
                )
            }
            if (expanded) {
                HorizontalDivider()
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    presentation.processItems.forEach { child ->
                        SideChatMessage(child.item)
                    }
                }
            }
        }
    }
}

@Composable
private fun SideChatMessage(item: TimelineItem) {
    if (item.kind == TimelineKind.USER) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(0.9f),
            ) {
                Text(
                    item.body,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                kindLabel(item.kind),
                style = MaterialTheme.typography.labelSmall,
                color = if (item.kind == TimelineKind.ERROR) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
            if (item.status.isNotBlank()) {
                Spacer(Modifier.width(6.dp))
                Text(
                    item.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        val body = item.body.ifBlank { item.title }.ifBlank {
            if (item.status.isNotBlank()) "处理中…" else "无详情"
        }
        SelectionContainer {
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ChangesPane(viewModel: AppViewModel, state: AppUiState) {
    var expandedPath by rememberSaveable { mutableStateOf<String?>(null) }
    var showFullChanges by rememberSaveable { mutableStateOf(false) }
    val changes = state.changes

    LaunchedEffect(Unit) {
        viewModel.loadChanges()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Code, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("Changes", style = MaterialTheme.typography.titleSmall)
                Text(
                    listOfNotNull(
                        changes?.branch?.takeIf(String::isNotBlank),
                        changes?.files?.size?.let { "$it 个文件" },
                    ).joinToString(" · ").ifBlank { "远端 Git 工作区" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = viewModel::loadChanges, enabled = !state.isChangesLoading) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新变更")
            }
        }

        when {
            state.isChangesLoading -> Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            }

            state.changesError != null -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    state.changesError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = viewModel::loadChanges) {
                    Text("重试")
                }
            }

            changes == null || changes.files.isEmpty() -> Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "当前工作区没有未提交变更",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(changes.files, key = { it.path }) { file ->
                    CompactChangedFileCard(
                        file = file,
                        expanded = expandedPath == file.path,
                        actionRunning = state.isGitActionRunning,
                        onToggle = {
                            expandedPath = file.path.takeUnless { expandedPath == file.path }
                        },
                        onStage = { viewModel.stageChangedFile(file.path) },
                        onUnstage = { viewModel.unstageChangedFile(file.path) },
                    )
                }
            }
        }

        if (!state.isChangesLoading && changes != null && changes.files.isNotEmpty()) {
            state.gitActionError?.let { error ->
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = viewModel::stageAllChanges,
                    modifier = Modifier.weight(1f),
                    enabled = !state.isGitActionRunning && changes.files.any { it.hasUnstaged },
                ) {
                    Text("全部暂存", maxLines = 1)
                }
                Button(
                    onClick = { showFullChanges = true },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("完整页面", maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = {
                    viewModel.startReview(ReviewTargetKind.UNCOMMITTED_CHANGES, "")
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isGitActionRunning,
            ) {
                Text("审查全部变更", maxLines = 1)
            }
        }
    }

    if (showFullChanges) {
        ChangesDialog(
            state = state,
            onDismiss = { showFullChanges = false },
            onRefresh = viewModel::loadChanges,
            onStartReview = viewModel::startReview,
            onStage = viewModel::stageChangedFile,
            onUnstage = viewModel::unstageChangedFile,
            onStageAll = viewModel::stageAllChanges,
            onRevert = viewModel::revertChangedFile,
            onCommit = viewModel::commitChanges,
        )
    }
}

@Composable
private fun CompactChangedFileCard(
    file: RemoteChangedFile,
    expanded: Boolean,
    actionRunning: Boolean,
    onToggle: () -> Unit,
    onStage: () -> Unit,
    onUnstage: () -> Unit,
) {
    val added = remember(file.diff) {
        file.diff.lineSequence().count { it.startsWith("+") && !it.startsWith("+++") }
    }
    val removed = remember(file.diff) {
        file.diff.lineSequence().count { it.startsWith("-") && !it.startsWith("---") }
    }
    Card(Modifier.fillMaxWidth().clickable(onClick = onToggle)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(5.dp),
                ) {
                    Text(
                        file.status.trim().ifBlank { "M" },
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.width(7.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        file.path,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        changedFileStateLabel(file),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "+$added",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF2E7D32),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "-$removed",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (file.hasUnstaged) {
                    TextButton(onClick = onStage, enabled = !actionRunning) {
                        Text("暂存", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (file.isStaged) {
                    TextButton(onClick = onUnstage, enabled = !actionRunning) {
                        Text("取消暂存", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (expanded) {
                if (file.diff.isBlank()) {
                    Text(
                        "没有可显示的 diff",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val lines = remember(file.diff) { parseUnifiedDiffLines(file.diff, maxLines = 80) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                RoundedCornerShape(6.dp),
                            )
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                    ) {
                        lines.forEach { line ->
                            Text(
                                line.text.ifBlank { " " },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    color = when (line.kind) {
                                        DiffLineKind.ADDED -> Color(0xFF2E7D32)
                                        DiffLineKind.REMOVED -> MaterialTheme.colorScheme.error
                                        DiffLineKind.HUNK -> MaterialTheme.colorScheme.primary
                                        DiffLineKind.META -> MaterialTheme.colorScheme.outline
                                        DiffLineKind.CONTEXT -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun changedFileStateLabel(file: RemoteChangedFile): String = when {
    file.isUntracked -> "未跟踪"
    file.isStaged && file.hasUnstaged -> "已暂存，仍有未暂存修改"
    file.isStaged -> "已暂存"
    else -> "未暂存"
}

@Composable
private fun TerminalPane(viewModel: AppViewModel, state: AppUiState) {
    val terminal = state.terminal
    val output = remember(terminal.output) { stripTerminalControl(terminal.output) }
    val scrollState = rememberScrollState()
    var input by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(output) {
        if (scrollState.maxValue > 0) scrollState.scrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("终端", style = MaterialTheme.typography.titleSmall)
                Text(
                    terminal.cwd.ifBlank { state.selectedProjectPath.orEmpty() },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TerminalStatusLabel(terminal.isRunning, terminal.exitCode)
            IconButton(onClick = viewModel::clearTerminalOutput, enabled = output.isNotEmpty()) {
                Icon(Icons.Outlined.ClearAll, contentDescription = "清空终端")
            }
            if (terminal.isRunning) {
                IconButton(onClick = viewModel::stopTerminal) {
                    Icon(Icons.Outlined.Stop, contentDescription = "停止终端")
                }
            } else {
                IconButton(onClick = viewModel::startTerminal) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = "启动终端")
                }
            }
        }

        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(DockTerminalBackground, RoundedCornerShape(8.dp)),
        ) {
            val cols = (maxWidth.value / 8f).toInt().coerceIn(24, 120)
            val rows = (maxHeight.value / 18f).toInt().coerceIn(6, 100)
            LaunchedEffect(cols, rows, terminal.processId, terminal.isRunning) {
                if (terminal.isRunning) viewModel.resizeTerminal(cols, rows)
            }
            if (output.isBlank()) {
                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        if (terminal.isRunning) "终端已启动，等待输出…" else "终端未启动",
                        color = DockTerminalMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 9.dp, vertical = 8.dp),
                ) {
                    SelectionContainer {
                        Text(
                            output,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = DockTerminalForeground,
                            ),
                        )
                    }
                }
            }
        }

        terminal.error?.let { error ->
            Text(
                error,
                modifier = Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.labelSmall,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            TerminalKey("Ctrl+C", terminal.isRunning) { viewModel.sendTerminalInput("\u0003") }
            TerminalKey("Tab", terminal.isRunning) { viewModel.sendTerminalInput("\t") }
            TerminalKey("Esc", terminal.isRunning) { viewModel.sendTerminalInput("\u001b") }
            TerminalKey("↑", terminal.isRunning) { viewModel.sendTerminalInput("\u001b[A") }
            TerminalKey("↓", terminal.isRunning) { viewModel.sendTerminalInput("\u001b[B") }
            TerminalKey("←", terminal.isRunning) { viewModel.sendTerminalInput("\u001b[D") }
            TerminalKey("→", terminal.isRunning) { viewModel.sendTerminalInput("\u001b[C") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("输入命令…") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (input.isNotEmpty()) {
                        viewModel.sendTerminalInput("$input\r")
                        input = ""
                    }
                }),
                enabled = terminal.isRunning,
            )
            IconButton(
                onClick = {
                    viewModel.sendTerminalInput("$input\r")
                    input = ""
                },
                enabled = terminal.isRunning && input.isNotEmpty(),
            ) {
                Icon(Icons.Outlined.ArrowUpward, contentDescription = "发送终端命令")
            }
        }
    }
}

@Composable
private fun TerminalKey(label: String, enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun TerminalStatusLabel(running: Boolean, exitCode: Int?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .background(
                    color = when {
                        running -> MaterialTheme.colorScheme.primary
                        exitCode == null -> MaterialTheme.colorScheme.outline
                        exitCode == 0 -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.error
                    },
                    shape = CircleShape,
                ),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            when {
                running -> "运行中"
                exitCode == null -> "未启动"
                else -> "退出 $exitCode"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
                items.forEach { item -> ActivityRow(item) }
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
