@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xwordhelper.model.Tile
import com.example.xwordhelper.ui.theme.FixedTileGreen

private val TILE_CORNER_RADIUS = RoundedCornerShape(6.dp)
private val TILE_BORDER_WIDTH = 1.5.dp
private val CURSOR_BORDER_WIDTH = 3.dp
private const val FIXED_TILE_MARKER = "fixed"
private const val UNFIXED_TILE_MARKER = "unfixed"
private const val ACTIVE_TILE_MARKER = "active_tile"

@Composable
fun TileCard(
    tile: Tile,
    size: Dp,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onClick: () -> Unit = {},
) {
    val backgroundColor = if (tile.isFixed) FixedTileGreen else Color.Transparent
    val marker = if (tile.isFixed) FIXED_TILE_MARKER else UNFIXED_TILE_MARKER
    val borderColor =
        if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val borderWidth = if (isActive) CURSOR_BORDER_WIDTH else TILE_BORDER_WIDTH

    // Wrapper gives active_tile its own semantic node (can't share testTag with "tile" on same Box)
    Box(modifier = if (isActive) Modifier.testTag(ACTIVE_TILE_MARKER) else Modifier) {
        Box(
            modifier =
                modifier
                    .size(size)
                    .testTag("tile")
                    .semantics { contentDescription = marker }
                    .background(color = backgroundColor, shape = TILE_CORNER_RADIUS)
                    .border(width = borderWidth, color = borderColor, shape = TILE_CORNER_RADIUS)
                    // pointerInput instead of clickable: avoids mergeDescendants = true,
                    // which would swallow the inner tile_N testTag (parent wins the merge)
                    .pointerInput(onClick) { detectTapGestures(onTap = { onClick() }) },
            contentAlignment = Alignment.Center,
        ) {
            // Inner Box carries tile_N testTag and the semantics onClick action so that
            // composeTestRule.onNodeWithTag("tile_N").performClick() works in instrumented tests
            Box(
                modifier =
                    Modifier
                        .testTag("tile_${tile.id}")
                        .semantics {
                            onClick(label = null, action = {
                                onClick()
                                true
                            })
                        },
            ) {
                Text(
                    text = tile.letter?.toString() ?: "",
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
