package com.example.xwordhelper.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val MIN_SESSIONS = 3
private const val MAX_SESSIONS = 50

@Composable
fun MaxSessionsDialog(
    currentMaxSessions: Int,
    onMaxSessionsChanged: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var sliderValue by remember { mutableFloatStateOf(currentMaxSessions.toFloat()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Session limit") },
        text = {
            Column {
                Text(
                    text = "Store up to ${sliderValue.roundToInt()} sessions",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = MIN_SESSIONS.toFloat()..MAX_SESSIONS.toFloat(),
                    steps = MAX_SESSIONS - MIN_SESSIONS - 1,
                )
                Text(
                    text = "$MIN_SESSIONS – $MAX_SESSIONS",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onMaxSessionsChanged(sliderValue.roundToInt())
                    onDismiss()
                },
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
