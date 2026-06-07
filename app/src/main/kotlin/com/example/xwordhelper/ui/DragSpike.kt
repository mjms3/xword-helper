@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedrejeb.compose.dnd.DragAndDropContainer
import com.mohamedrejeb.compose.dnd.drag.DraggableItem
import com.mohamedrejeb.compose.dnd.drop.dropTarget
import com.mohamedrejeb.compose.dnd.rememberDragAndDropState

private val SPIKE_LETTERS = listOf("A", "B", "C", "D", "E")
private val TILE_SHAPE = RoundedCornerShape(6.dp)

@Composable
fun DragSpike() {
    val dragState = rememberDragAndDropState<Int>()
    var hoverIndex by remember { mutableStateOf<Int?>(null) }

    DragAndDropContainer(state = dragState, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Row 1: flat indices 0, 1, 2
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..2) {
                    SpikeTile(
                        dragState = dragState,
                        index = i,
                        isHoverTarget = hoverIndex == i,
                        onEnter = { hoverIndex = i },
                        onExit = { if (hoverIndex == i) hoverIndex = null },
                    )
                }
            }
            // Row 2: flat indices 3, 4
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 3..4) {
                    SpikeTile(
                        dragState = dragState,
                        index = i,
                        isHoverTarget = hoverIndex == i,
                        onEnter = { hoverIndex = i },
                        onExit = { if (hoverIndex == i) hoverIndex = null },
                    )
                }
            }
        }
    }
}

@Composable
private fun SpikeTile(
    dragState: com.mohamedrejeb.compose.dnd.DragAndDropState<Int>,
    index: Int,
    isHoverTarget: Boolean,
    onEnter: () -> Unit,
    onExit: () -> Unit,
) {
    DraggableItem(
        key = index,
        data = index,
        state = dragState,
        // draggableContent = the floating ghost drawn under the finger during drag
        draggableContent = {
            Box(
                modifier =
                    Modifier
                        .size(56.dp)
                        .graphicsLayer {
                            scaleX = 1.1f
                            scaleY = 1.1f
                            shadowElevation = 12f
                            clip = false
                        }.background(MaterialTheme.colorScheme.primaryContainer, TILE_SHAPE),
                contentAlignment = Alignment.Center,
            ) {
                Text(SPIKE_LETTERS[index], fontSize = 20.sp)
            }
        },
    ) {
        // isDragging == true means THIS tile is the drag source (show empty placeholder)
        val bgColor =
            when {
                isDragging -> MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                isHoverTarget -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.surface
            }
        val borderColor =
            when {
                isHoverTarget -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outline
            }

        Log.d("DRAG_SPIKE", "tile[$index] isDragging=$isDragging isHover=$isHoverTarget")

        Box(
            modifier =
                Modifier
                    .dropTarget(
                        key = index,
                        state = dragState,
                        onDragEnter = {
                            Log.d("DRAG_SPIKE", "ENTER target=$index from=${it.data}")
                            onEnter()
                        },
                        onDragExit = {
                            Log.d("DRAG_SPIKE", "EXIT target=$index")
                            onExit()
                        },
                        onDrop = {
                            Log.d("DRAG_SPIKE", "DROP: from=${it.data} to=$index")
                            onExit()
                        },
                    ).size(56.dp)
                    .background(bgColor, TILE_SHAPE)
                    .border(
                        width = if (isHoverTarget) 3.dp else 1.5.dp,
                        color = borderColor,
                        shape = TILE_SHAPE,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            if (!isDragging) {
                Text(SPIKE_LETTERS[index], fontSize = 20.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DragSpikePreview() {
    MaterialTheme { DragSpike() }
}
