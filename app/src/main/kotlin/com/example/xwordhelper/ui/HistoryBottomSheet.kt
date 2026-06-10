package com.example.xwordhelper.ui

import androidx.compose.runtime.Composable
import com.example.xwordhelper.data.db.SessionEntity

@Suppress("UnusedParameter")
@Composable
fun HistoryBottomSheet(
    sessions: List<SessionEntity>,
    activeSessionId: Long,
    onSessionSelected: (Long) -> Unit,
    onSessionDeleted: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    // Stub: implementation in plan 08-05
}
