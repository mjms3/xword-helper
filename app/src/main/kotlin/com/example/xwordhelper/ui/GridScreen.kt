@file:Suppress("MagicNumber")
@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.xwordhelper.ui

import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.model.GridUiState
import com.example.xwordhelper.model.Tile
import com.example.xwordhelper.viewmodel.GridViewModel
import com.mohamedrejeb.compose.dnd.DragAndDropContainer
import com.mohamedrejeb.compose.dnd.DragAndDropState
import com.mohamedrejeb.compose.dnd.drag.DraggableItem
import com.mohamedrejeb.compose.dnd.drop.dropTarget
import com.mohamedrejeb.compose.dnd.rememberDragAndDropState

private const val GHOST_SCALE = 1.1f
private val GHOST_SHADOW_ELEVATION_DP = 4.dp
private val SCREEN_HORIZONTAL_PADDING = 16.dp
private val SCREEN_VERTICAL_PADDING = 32.dp
private val INPUT_BELOW_SPACING = 24.dp
private val WORD_ROW_SPACING = 24.dp
private val TILE_HORIZONTAL_GAP = 4.dp
private val CONTINUATION_ROW_SPACING = 4.dp
private val TILE_MIN_SIZE = 24.dp
private val TILE_MAX_SIZE = 56.dp

internal fun resolveSwap(
    from: Int?,
    to: Int?,
    onSwap: (Int, Int) -> Unit,
) {
    if (from != null && to != null && from != to) {
        onSwap(from, to)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Suppress("LongMethod")
@Composable
fun GridScreen(viewModel: GridViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessions by viewModel.sessionsFlow.collectAsStateWithLifecycle()
    val maxSessions by viewModel.maxSessionsFlow.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var historySheetVisible by remember { mutableStateOf(false) }
    var settingsDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.focusTileRequested, uiState.keyboardRequested) {
        if (uiState.focusTileRequested || uiState.keyboardRequested) {
            focusRequester.requestFocus()
            if (uiState.keyboardRequested) {
                keyboardController?.show()
            }
            viewModel.handleIntent(GridIntent.ClearKeyboardRequested)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Xword Helper") },
                navigationIcon = {
                    IconButton(onClick = { historySheetVisible = true }) {
                        Icon(Icons.Default.History, contentDescription = "Session history")
                    }
                },
                actions = {
                    IconButton(onClick = { settingsDialogVisible = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
    ) { innerPadding ->
        GridScreenContent(
            uiState = uiState,
            extraTopPadding = innerPadding.calculateTopPadding(),
            onWordLengthsSubmitted = { raw ->
                val parsed = parseSmartInput(raw)
                if (parsed != null) {
                    viewModel.handleIntent(
                        GridIntent.SetWordLengths(parsed.wordLengths, parsed.letters),
                    )
                    true
                } else {
                    false
                }
            },
            cursorIndex = uiState.cursorIndex,
            onTileTap = { index ->
                viewModel.handleIntent(GridIntent.MoveCursor(index))
                focusRequester.requestFocus()
                keyboardController?.show()
            },
            onSwap = { from, to ->
                viewModel.handleIntent(GridIntent.SwapTiles(from, to))
            },
            onDoubleTap = { flatIndex ->
                viewModel.handleIntent(GridIntent.ToggleFixed(flatIndex))
            },
            tileInput = {
                TileGridInput(
                    tiles = uiState.tiles,
                    cursorIndex = uiState.cursorIndex,
                    focusRequester = focusRequester,
                    onTypeChar = { i, c -> viewModel.handleIntent(GridIntent.TypeLetter(i, c)) },
                    onMoveCursor = { i -> viewModel.handleIntent(GridIntent.MoveCursor(i)) },
                    onBackspace = { viewModel.handleIntent(GridIntent.Backspace) },
                )
            },
        )
    }

    if (historySheetVisible) {
        HistoryBottomSheet(
            sessions = sessions,
            activeSessionId = viewModel.activeSessionId,
            onSessionSelected = { id ->
                viewModel.handleIntent(GridIntent.SwitchSession(id))
                historySheetVisible = false
            },
            onSessionDeleted = { id ->
                viewModel.handleIntent(GridIntent.DeleteSession(id))
            },
            onDismiss = { historySheetVisible = false },
        )
    }

    if (settingsDialogVisible) {
        MaxSessionsDialog(
            currentMaxSessions = maxSessions,
            onMaxSessionsChanged = { n -> viewModel.setMaxSessions(n) },
            onDismiss = { settingsDialogVisible = false },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun GridScreenContent(
    uiState: GridUiState,
    onWordLengthsSubmitted: (String) -> Boolean,
    cursorIndex: Int = 0,
    extraTopPadding: Dp = 0.dp,
    onTileTap: (Int) -> Unit = {},
    onSwap: (Int, Int) -> Unit = { _, _ -> },
    onDoubleTap: (Int) -> Unit = {},
    tileInput: @Composable () -> Unit = {},
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    PaddingValues(
                        top = SCREEN_VERTICAL_PADDING + extraTopPadding,
                        bottom = SCREEN_VERTICAL_PADDING,
                        start = SCREEN_HORIZONTAL_PADDING,
                        end = SCREEN_HORIZONTAL_PADDING,
                    ),
                ).pointerInput(Unit) {
                    detectTapGestures {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }
                },
    ) {
        tileInput()
        Column {
            WordLengthInput(
                onSubmit = onWordLengthsSubmitted,
            )
            Spacer(modifier = Modifier.height(INPUT_BELOW_SPACING))
            TileGrid(
                uiState = uiState,
                cursorIndex = cursorIndex,
                onTileTap = onTileTap,
                onSwap = onSwap,
                onDoubleTap = onDoubleTap,
            )
        }
    }
}

@Composable
private fun TileGrid(
    uiState: GridUiState,
    cursorIndex: Int,
    onTileTap: (Int) -> Unit,
    onSwap: (Int, Int) -> Unit,
    onDoubleTap: (Int) -> Unit,
) {
    if (uiState.wordRanges.isEmpty()) return

    val dragState = rememberDragAndDropState<Int>()
    var draggingFromIndex by remember { mutableStateOf<Int?>(null) }
    var hoverTargetIndex by remember { mutableStateOf<Int?>(null) }

    BoxWithConstraints {
        val longestWord = uiState.wordLengths.maxOrNull() ?: 1
        val rawTileSize = (maxWidth - TILE_HORIZONTAL_GAP * (longestWord - 1)) / longestWord
        val tileSizeDp = rawTileSize.coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)
        val tilesPerRow = computeTilesPerRow(maxWidth, tileSizeDp, TILE_HORIZONTAL_GAP)

        DragAndDropContainer(state = dragState) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                uiState.wordRanges.forEachIndexed { wordIndex, range ->
                    if (wordIndex > 0) {
                        Spacer(modifier = Modifier.height(WORD_ROW_SPACING))
                    }
                    val rows = computeRowChunks(range.toList(), tilesPerRow)
                    rows.forEachIndexed { rowIndex, rowIndices ->
                        if (rowIndex > 0) {
                            Spacer(modifier = Modifier.height(CONTINUATION_ROW_SPACING))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(TILE_HORIZONTAL_GAP)) {
                            rowIndices.forEach { flatIndex ->
                                DraggableTile(
                                    tile = uiState.tiles[flatIndex],
                                    flatIndex = flatIndex,
                                    tileSizeDp = tileSizeDp,
                                    cursorIndex = cursorIndex,
                                    hoverTargetIndex = hoverTargetIndex,
                                    dragState = dragState,
                                    onTileTap = onTileTap,
                                    onSwap = onSwap,
                                    onDoubleTap = onDoubleTap,
                                    onDragStarted = { draggingFromIndex = flatIndex },
                                    onHoverEnter = { hoverTargetIndex = flatIndex },
                                    onHoverExit = { if (hoverTargetIndex == flatIndex) hoverTargetIndex = null },
                                    onDropped = {
                                        draggingFromIndex = null
                                        hoverTargetIndex = null
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableTile(
    tile: Tile,
    flatIndex: Int,
    tileSizeDp: Dp,
    cursorIndex: Int,
    hoverTargetIndex: Int?,
    dragState: DragAndDropState<Int>,
    onTileTap: (Int) -> Unit,
    onSwap: (Int, Int) -> Unit,
    onDoubleTap: (Int) -> Unit,
    onDragStarted: () -> Unit,
    onHoverEnter: () -> Unit,
    onHoverExit: () -> Unit,
    onDropped: () -> Unit,
) {
    val fontSize: TextUnit = (tileSizeDp.value * 0.5f).coerceIn(10f, 22f).sp
    DraggableItem(
        state = dragState,
        key = flatIndex,
        data = flatIndex,
        enabled = !tile.isFixed,
        dropAnimationSpec = snap(),
        draggableContent = {
            Box(
                modifier =
                    Modifier
                        .size(tileSizeDp)
                        .graphicsLayer {
                            scaleX = GHOST_SCALE
                            scaleY = GHOST_SCALE
                            shadowElevation = GHOST_SHADOW_ELEVATION_DP.toPx()
                            clip = false
                        },
            ) {
                TileCard(tile = tile, size = tileSizeDp, fontSize = fontSize)
            }
        },
    ) {
        val isThisTileDragging = isDragging
        if (isThisTileDragging) {
            onDragStarted()
        }
        Box(
            modifier =
                Modifier.dropTarget(
                    key = flatIndex,
                    state = dragState,
                    onDragEnter = { onHoverEnter() },
                    onDragExit = { onHoverExit() },
                    onDrop = { dropState ->
                        resolveSwap(from = dropState.data, to = flatIndex, onSwap = onSwap)
                        onDropped()
                    },
                ),
        ) {
            TileCard(
                tile = tile,
                size = tileSizeDp,
                fontSize = fontSize,
                isActive = flatIndex == cursorIndex,
                isDragging = isThisTileDragging,
                isDropTarget = flatIndex == hoverTargetIndex,
                onClick = { onTileTap(flatIndex) },
                onDoubleTap = { onDoubleTap(flatIndex) },
            )
        }
    }
}
