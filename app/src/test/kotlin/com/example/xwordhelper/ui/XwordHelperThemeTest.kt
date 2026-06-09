@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.xwordhelper.ui.theme.XwordHelperTheme
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class XwordHelperThemeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun darkAndLightSchemesDifferInBackground() {
        var darkThemeEnabled by mutableStateOf(false)
        var capturedBackground = Color.Unspecified

        composeTestRule.setContent {
            XwordHelperTheme(darkTheme = darkThemeEnabled) {
                capturedBackground = MaterialTheme.colorScheme.background
            }
        }

        val lightBackground = capturedBackground

        composeTestRule.runOnIdle { darkThemeEnabled = true }
        composeTestRule.waitForIdle()

        val darkBackground = capturedBackground

        assertNotEquals(
            "Dark and light color schemes must differ",
            lightBackground,
            darkBackground,
        )
    }
}
