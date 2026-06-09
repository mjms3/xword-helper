package com.example.xwordhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.xwordhelper.ui.GridScreen
import com.example.xwordhelper.ui.theme.XwordHelperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XwordHelperTheme {
                GridScreen()
            }
        }
    }
}
