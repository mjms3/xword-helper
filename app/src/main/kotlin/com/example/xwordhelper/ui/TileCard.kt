@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xwordhelper.model.Tile
import com.example.xwordhelper.ui.theme.FixedTileGreen

private val TILE_CORNER_RADIUS = RoundedCornerShape(6.dp)
private val TILE_BORDER_WIDTH = 1.5.dp
private const val FIXED_TILE_MARKER = "fixed"
private const val UNFIXED_TILE_MARKER = "unfixed"

@Composable
fun TileCard(
    tile: Tile,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (tile.isFixed) FixedTileGreen else Color.Transparent
    val marker = if (tile.isFixed) FIXED_TILE_MARKER else UNFIXED_TILE_MARKER
    Box(
        modifier =
            modifier
                .size(size)
                .testTag("tile")
                .semantics { contentDescription = marker }
                .background(color = backgroundColor, shape = TILE_CORNER_RADIUS)
                .border(
                    width = TILE_BORDER_WIDTH,
                    color = MaterialTheme.colorScheme.outline,
                    shape = TILE_CORNER_RADIUS,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.testTag("tile_${tile.id}")) {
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
