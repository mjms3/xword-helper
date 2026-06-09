@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.xwordhelper.model.Tile
import com.example.xwordhelper.ui.theme.FixedTileGreen
import com.example.xwordhelper.ui.theme.FixedTileGreenDark

private val TILE_CORNER_RADIUS = RoundedCornerShape(6.dp)
private val TILE_BORDER_WIDTH = 1.5.dp
private val CURSOR_BORDER_WIDTH = 3.dp
private const val FIXED_TILE_MARKER = "fixed"
private const val UNFIXED_TILE_MARKER = "unfixed"
private const val ACTIVE_TILE_MARKER = "active_tile"
private const val DROP_TARGET_MARKER = "drop_target"

private fun Modifier.doubleTapDetector(onDoubleTap: () -> Unit): Modifier =
    pointerInput(onDoubleTap) {
        detectDoubleTap(onDoubleTap)
    }

private suspend fun PointerInputScope.detectDoubleTap(onDoubleTap: () -> Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
        val secondDown =
            withTimeoutOrNull(viewConfiguration.doubleTapTimeoutMillis) {
                waitForUpOrCancellation(pass = PointerEventPass.Final)
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
            }
        if (secondDown != null) {
            secondDown.consume()
            onDoubleTap()
        }
    }
}

@Composable
fun TileCard(
    tile: Tile,
    size: Dp,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    isDragging: Boolean = false,
    isDropTarget: Boolean = false,
    onClick: () -> Unit = {},
    onDoubleTap: () -> Unit = {},
) {
    val marker = if (tile.isFixed) FIXED_TILE_MARKER else UNFIXED_TILE_MARKER
    val (borderColor, borderWidth) =
        when {
            isDragging -> Pair(MaterialTheme.colorScheme.primary, CURSOR_BORDER_WIDTH)
            isDropTarget -> Pair(MaterialTheme.colorScheme.secondary, CURSOR_BORDER_WIDTH)
            isActive -> Pair(MaterialTheme.colorScheme.primary, CURSOR_BORDER_WIDTH)
            else -> Pair(MaterialTheme.colorScheme.outline, TILE_BORDER_WIDTH)
        }
    val backgroundColor =
        when {
            isDragging -> Color.Transparent
            tile.isFixed -> if (isSystemInDarkTheme()) FixedTileGreenDark else FixedTileGreen
            else -> Color.Transparent
        }

    Box(
        modifier =
            modifier
                .size(size)
                .testTag("tile")
                .semantics { contentDescription = marker }
                .background(color = backgroundColor, shape = TILE_CORNER_RADIUS)
                .border(width = borderWidth, color = borderColor, shape = TILE_CORNER_RADIUS),
    ) {
        if (isActive) Box(modifier = Modifier.testTag(ACTIVE_TILE_MARKER))
        if (isDropTarget) Box(modifier = Modifier.testTag(DROP_TARGET_MARKER))
        Box(
            modifier =
                Modifier
                    .minimumInteractiveComponentSize()
                    .size(size)
                    .testTag("tile_${tile.id}")
                    .clickable(onClick = onClick)
                    .doubleTapDetector(onDoubleTap),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (!isDragging) tile.letter?.toString() ?: "" else "",
                style =
                    MaterialTheme.typography.titleLarge.copy(
                        fontSize = fontSize,
                        fontWeight = FontWeight.SemiBold,
                    ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
