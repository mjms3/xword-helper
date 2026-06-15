@file:Suppress("MagicNumber", "LongParameterList")

package com.example.xwordhelper.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.xwordhelper.model.Tile

private const val SENTINEL_LENGTH = 28
private val SENTINEL = "0".repeat(SENTINEL_LENGTH)

internal data class TileInputContext(
    val tiles: List<Tile>,
    val cursorIndex: Int,
    val keyboardController: SoftwareKeyboardController?,
    val onTypeChar: (index: Int, char: Char) -> Unit,
    val onMoveCursor: (index: Int) -> Unit,
    val onBackspace: () -> Unit,
)

@Composable
fun TileGridInput(
    tiles: List<Tile>,
    cursorIndex: Int,
    focusRequester: FocusRequester,
    onTypeChar: (index: Int, char: Char) -> Unit,
    onMoveCursor: (index: Int) -> Unit,
    onBackspace: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var inputBuffer by remember { mutableStateOf(TextFieldValue(SENTINEL, TextRange(SENTINEL.length))) }

    BasicTextField(
        value = inputBuffer,
        onValueChange = { newValue ->
            val context =
                TileInputContext(
                    tiles = tiles,
                    cursorIndex = cursorIndex,
                    keyboardController = keyboardController,
                    onTypeChar = onTypeChar,
                    onMoveCursor = onMoveCursor,
                    onBackspace = onBackspace,
                )
            val resultText = handleBufferChange(previous = inputBuffer.text, next = newValue.text, context = context)
            inputBuffer = TextFieldValue(resultText, TextRange(resultText.length))
        },
        modifier =
            Modifier
                .size(0.dp)
                .focusRequester(focusRequester),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.None,
                autoCorrectEnabled = false,
                capitalization = KeyboardCapitalization.None,
            ),
        decorationBox = { },
    )
}

internal fun handleBufferChange(
    previous: String,
    next: String,
    context: TileInputContext,
): String =
    when {
        next.length > previous.length && context.tiles.isNotEmpty() -> {
            val ch = next.last().uppercaseChar()
            if (ch.isLetter()) {
                context.onTypeChar(context.cursorIndex, ch)
                val nextIndex = context.cursorIndex + 1
                if (nextIndex > context.tiles.lastIndex) {
                    context.keyboardController?.hide()
                } else {
                    context.onMoveCursor(nextIndex)
                }
            }
            SENTINEL
        }
        next.length < previous.length -> {
            val deleteCount = previous.length - next.length
            repeat(deleteCount) { context.onBackspace() }
            if (next.length <= 1) SENTINEL else next
        }
        else -> SENTINEL
    }
