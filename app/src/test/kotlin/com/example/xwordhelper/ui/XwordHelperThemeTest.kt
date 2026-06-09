@file:Suppress("MagicNumber")

package com.example.xwordhelper.ui

import androidx.compose.material3.MaterialTheme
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

    private fun backgroundFor(dark: Boolean): Color {
        var captured = Color.Unspecified
        composeTestRule.setContent {
            XwordHelperTheme(darkTheme = dark) {
                captured = MaterialTheme.colorScheme.background
            }
        }
        return captured
    }

    @Test
    fun darkAndLightSchemesDifferInBackground() {
        val light = backgroundFor(dark = false)
        val dark = backgroundFor(dark = true)
        assertNotEquals(
            "Dark and light color schemes must differ",
            light,
            dark,
        )
    }
}
