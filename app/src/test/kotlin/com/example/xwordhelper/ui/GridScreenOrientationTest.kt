package com.example.xwordhelper.ui

import com.example.xwordhelper.intent.GridIntent
import com.example.xwordhelper.viewmodel.GridViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GridScreenOrientationTest {
    @Test
    fun settingWordLengthsRequestsKeyboard() {
        val vm = GridViewModel()
        vm.handleIntent(GridIntent.SetWordLengths(listOf(4)))
        assertTrue(vm.uiState.value.keyboardRequested)
    }

    @Test
    fun clearKeyboardRequestedResetsFlag() {
        val vm = GridViewModel()
        vm.handleIntent(GridIntent.SetWordLengths(listOf(4)))
        vm.handleIntent(GridIntent.ClearKeyboardRequested)
        assertFalse(vm.uiState.value.keyboardRequested)
    }
}
