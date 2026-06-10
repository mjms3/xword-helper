package com.example.xwordhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import com.example.xwordhelper.data.db.AppDatabase
import com.example.xwordhelper.data.repository.RoomSessionRepository
import com.example.xwordhelper.data.repository.SessionRepository
import com.example.xwordhelper.data.settings.SettingsRepository
import com.example.xwordhelper.data.settings.appPreferences
import com.example.xwordhelper.ui.GridScreen
import com.example.xwordhelper.ui.theme.XwordHelperTheme
import com.example.xwordhelper.viewmodel.GridViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Room database — created once per process; not inside setContent (see RESEARCH.md anti-patterns)
        // fallbackToDestructiveMigration: session data is a scratch pad; safe to drop on schema change.
        val db =
            Room
                .databaseBuilder(
                    applicationContext,
                    AppDatabase::class.java,
                    "xword.db",
                ).fallbackToDestructiveMigration()
                .build()

        val sessionRepo: SessionRepository = RoomSessionRepository(db.sessionDao())
        val settingsRepo = SettingsRepository(applicationContext.appPreferences)

        // ViewModelProvider.Factory — per D-14: no DI framework; manual wiring via factory DSL.
        val factory =
            viewModelFactory {
                initializer { GridViewModel(sessionRepo, settingsRepo) }
            }

        setContent {
            XwordHelperTheme {
                GridScreen(viewModel = viewModel(factory = factory))
            }
        }
    }
}
