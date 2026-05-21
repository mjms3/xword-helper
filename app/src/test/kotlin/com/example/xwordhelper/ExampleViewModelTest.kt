package com.example.xwordhelper

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleViewModelTest {
    @Test
    fun exerciseFrameworkWiring() =
        runTest {
            val supplier = mockk<() -> String>()
            every { supplier.invoke() } returns "wired"

            assertEquals("wired", supplier.invoke())

            flowOf("first").test {
                assertEquals("first", awaitItem())
                awaitComplete()
            }
        }
}
