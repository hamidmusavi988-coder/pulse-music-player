package com.pulse.musicplayer.data.preferences
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
val Context.dataStore by preferencesDataStore(name = "pulse_settings")
enum class ThemeMode { SYSTEM, LIGHT, DARK }
data class AppSettings(val themeMode: ThemeMode = ThemeMode.SYSTEM, val sortOrder: String = "TITLE", val playbackSpeed: Float = 1f, val gapless: Boolean = true)
class PreferencesManager(private val context: Context) {
    private object Keys { val THEME = stringPreferencesKey("theme"); val SORT = stringPreferencesKey("sort"); val SPEED = floatPreferencesKey("speed"); val GAPLESS = booleanPreferencesKey("gapless") }
    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(ThemeMode.entries.firstOrNull { it.name == p[Keys.THEME] } ?: ThemeMode.SYSTEM, p[Keys.SORT] ?: "TITLE", p[Keys.SPEED] ?: 1f, p[Keys.GAPLESS] ?: true)
    }
    suspend fun setTheme(m: ThemeMode) { context.dataStore.edit { it[Keys.THEME] = m.name } }
    suspend fun setSort(s: String) { context.dataStore.edit { it[Keys.SORT] = s } }
    suspend fun setSpeed(v: Float) { context.dataStore.edit { it[Keys.SPEED] = v } }
    suspend fun setGapless(v: Boolean) { context.dataStore.edit { it[Keys.GAPLESS] = v } }
}
