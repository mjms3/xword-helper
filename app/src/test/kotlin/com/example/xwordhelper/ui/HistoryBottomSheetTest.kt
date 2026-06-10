package com.example.xwordhelper.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.xwordhelper.data.db.SessionEntity
import com.example.xwordhelper.ui.theme.XwordHelperTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HistoryBottomSheetTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val session1 = SessionEntity(id = 1L, wordLengths = "7,3", tilesJson = "[]", createdAt = 1000L)
    private val session2 = SessionEntity(id = 2L, wordLengths = "5", tilesJson = "[]", createdAt = 2000L)

    @Test
    fun sessionRowDisplaysWordLengthsLabel() {
        composeTestRule.setContent {
            XwordHelperTheme {
                HistoryBottomSheet(
                    sessions = listOf(session1, session2),
                    activeSessionId = 1L,
                    onSessionSelected = {},
                    onSessionDeleted = {},
                    onDismiss = {},
                )
            }
        }
        composeTestRule.onNodeWithText("7,3", substring = true).assertIsDisplayed()
    }

    @Test
    fun activeSessionRowHasDistinctTestTag() {
        composeTestRule.setContent {
            XwordHelperTheme {
                HistoryBottomSheet(
                    sessions = listOf(session1, session2),
                    activeSessionId = 1L,
                    onSessionSelected = {},
                    onSessionDeleted = {},
                    onDismiss = {},
                )
            }
        }
        composeTestRule.onNodeWithTag("active_session_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_row_2").assertIsDisplayed()
    }
}
