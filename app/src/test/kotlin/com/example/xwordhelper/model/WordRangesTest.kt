package com.example.xwordhelper.model

import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.util.MainDispatcherRule
import com.example.xwordhelper.viewmodel.GridViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@Suppress("MagicNumber")
@RunWith(Parameterized::class)
class WordRangesTest(
    private val inputLengths: List<Int>,
    private val expectedRanges: List<IntRange>,
) {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun setWordLengthsDerivesWordRangesCorrectly() =
        runTest {
            val viewModel = GridViewModel()
            viewModel.handleIntent(GridIntent.SetWordLengths(inputLengths))
            val derived = viewModel.uiState.value.wordRanges
            assertEquals(expectedRanges.size, derived.size)
            expectedRanges.forEachIndexed { index, expected ->
                assertEquals(expected.first, derived[index].first)
                assertEquals(expected.last, derived[index].last)
            }
        }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "lengths={0}")
        fun data(): Collection<Array<Any>> =
            listOf(
                arrayOf(listOf(3), listOf(0 until 3)),
                arrayOf(listOf(7, 3), listOf(0 until 7, 7 until 10)),
                arrayOf(listOf(5, 5, 5), listOf(0 until 5, 5 until 10, 10 until 15)),
                arrayOf(emptyList<Int>(), emptyList<IntRange>()),
            )
    }
}
