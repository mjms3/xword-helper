@file:OptIn(ExperimentalMaterial3Api::class)
@file:Suppress("LongParameterList")

package com.example.xwordhelper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.xwordhelper.data.db.SessionEntity
import com.example.xwordhelper.data.db.TileListConverter
import com.example.xwordhelper.ui.theme.FixedTileGreen
import com.example.xwordhelper.ui.theme.FixedTileGreenDark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal fun buildSessionLabel(
    wordLengths: String,
    tilesJson: String,
    fixedLetterColor: Color = FixedTileGreenDark,
) = buildAnnotatedString {
    append(wordLengths)
    append(" · ")
    val tiles =
        try {
            TileListConverter().toTileList(tilesJson)
        } catch (_: Exception) {
            emptyList()
        }
    tiles.forEach { tile ->
        if (tile.isFixed) {
            withStyle(SpanStyle(color = fixedLetterColor)) {
                append(tile.letter?.uppercaseChar()?.toString() ?: " ")
            }
        } else {
            append(tile.letter?.uppercaseChar()?.toString() ?: "·")
        }
    }
}

internal fun formatSessionTimestamp(createdAt: Long): String {
    val todayStart =
        Calendar
            .getInstance()
            .apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
    return if (createdAt >= todayStart) {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        "Today ${sdf.format(Date(createdAt))}"
    } else {
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        sdf.format(Date(createdAt))
    }
}

@Composable
private fun SessionRow(
    session: SessionEntity,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val backgroundColor =
        if (isActive) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surface
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .clickable(enabled = !isActive, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag(if (isActive) "active_session_${session.id}" else "session_row_${session.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val fixedLetterColor = if (isSystemInDarkTheme()) FixedTileGreen else FixedTileGreenDark
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildSessionLabel(session.wordLengths, session.tilesJson, fixedLetterColor),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = formatSessionTimestamp(session.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (isActive) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Active session",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun HistoryBottomSheet(
    sessions: List<SessionEntity>,
    activeSessionId: Long,
    onSessionSelected: (Long) -> Unit,
    onSessionDeleted: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            items(sessions, key = { it.id }) { session ->
                val isActive = session.id == activeSessionId
                if (isActive) {
                    SessionRow(
                        session = session,
                        isActive = true,
                        onClick = {},
                    )
                } else {
                    val dismissState = rememberSwipeToDismissBoxState()
                    LaunchedEffect(dismissState.currentValue) {
                        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                            onSessionDeleted(session.id)
                        }
                    }
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.error)
                                        .padding(end = 16.dp),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete session",
                                    tint = MaterialTheme.colorScheme.onError,
                                )
                            }
                        },
                    ) {
                        SessionRow(
                            session = session,
                            isActive = false,
                            onClick = {
                                onSessionSelected(session.id)
                                onDismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}
