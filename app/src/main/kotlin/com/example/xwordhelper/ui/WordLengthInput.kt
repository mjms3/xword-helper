package com.example.xwordhelper.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

private const val INPUT_PLACEHOLDER = "New session (e.g. decanters4,3)"
private const val INPUT_TEST_TAG = "word_length_input"

@Composable
fun WordLengthInput(
    onSubmit: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    var textValue by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(
        value = textValue,
        onValueChange = { textValue = it },
        placeholder = { Text(INPUT_PLACEHOLDER) },
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
        keyboardActions =
            KeyboardActions(
                onDone = {
                    if (onSubmit(textValue)) {
                        textValue = ""
                    }
                },
            ),
        singleLine = true,
        modifier =
            modifier
                .fillMaxWidth()
                .testTag(INPUT_TEST_TAG),
    )
}
