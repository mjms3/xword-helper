package com.example.xwordhelper.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.appPreferences: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")
val MAX_SESSIONS_KEY = intPreferencesKey("max_sessions")
const val DEFAULT_MAX_SESSIONS = 10
