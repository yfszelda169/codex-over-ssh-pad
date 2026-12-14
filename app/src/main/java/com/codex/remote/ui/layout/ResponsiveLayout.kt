package com.codex.remote.ui.layout

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val CompactWidthBreakpoint = 600.dp
internal val ExpandedWidthBreakpoint = 840.dp
internal const val PadDockMinWidthDp = 280f
internal const val PadDockMinConversationWidthDp = 400f
internal const val PadDockHandleWidthDp = 12f

internal enum class ResponsiveLayoutMode {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

internal fun responsiveLayoutMode(width: Dp): ResponsiveLayoutMode = when {
    width >= ExpandedWidthBreakpoint -> ResponsiveLayoutMode.EXPANDED
    width >= CompactWidthBreakpoint -> ResponsiveLayoutMode.MEDIUM
    else -> ResponsiveLayoutMode.COMPACT
}

internal val ResponsiveLayoutMode.hasPermanentSidebar: Boolean
    get() = this != ResponsiveLayoutMode.COMPACT

internal val ResponsiveLayoutMode.sidebarWidth: Dp
    get() = when (this) {
        ResponsiveLayoutMode.COMPACT -> 0.dp
        ResponsiveLayoutMode.MEDIUM -> 252.dp
        ResponsiveLayoutMode.EXPANDED -> 286.dp
    }

internal fun maxPadDockWidthDp(availableWidthDp: Float, sidebarWidthDp: Float): Float =
    (availableWidthDp - sidebarWidthDp - PadDockHandleWidthDp - PadDockMinConversationWidthDp)
        .coerceAtLeast(PadDockMinWidthDp)

internal fun clampPadDockWidthDp(requestedWidthDp: Float, maxWidthDp: Float): Float =
    requestedWidthDp.coerceIn(
        PadDockMinWidthDp,
        maxWidthDp.coerceAtLeast(PadDockMinWidthDp),
    )
