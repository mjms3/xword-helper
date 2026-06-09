@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xwordhelper.model.Tile
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TileCardFontScaleTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tileCardRendersLetterWithSuppliedFontSize() {
        composeTestRule.setContent {
            TileCard(
                tile = Tile(id = 0, letter = 'Z', isFixed = false),
                size = 24.dp,
                fontSize = 12.sp,
            )
        }
        composeTestRule.onNodeWithText("Z").assertExists()
    }
}
