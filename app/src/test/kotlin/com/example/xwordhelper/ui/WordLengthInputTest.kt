@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WordLengthInputTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun placeholderShowsLetterFormatExample() {
        composeTestRule.setContent {
            WordLengthInput(onSubmit = { true })
        }
        composeTestRule.onNodeWithText("New session (e.g. decanters4,3)").assertExists()
    }

    @Test
    fun acceptedSubmitClearsField() {
        composeTestRule.setContent {
            WordLengthInput(onSubmit = { true })
        }
        composeTestRule.onNodeWithTag("word_length_input").performTextInput("decanters4,3")
        composeTestRule.onNodeWithTag("word_length_input").performImeAction()
        composeTestRule.onNodeWithText("New session (e.g. decanters4,3)").assertExists()
        composeTestRule.onNodeWithText("decanters4,3").assertDoesNotExist()
    }

    @Test
    fun rejectedSubmitKeepsField() {
        composeTestRule.setContent {
            WordLengthInput(onSubmit = { false })
        }
        composeTestRule.onNodeWithTag("word_length_input").performTextInput("xyz")
        composeTestRule.onNodeWithTag("word_length_input").performImeAction()
        composeTestRule.onNodeWithText("xyz").assertExists()
    }
}
