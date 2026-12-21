package com.illias27.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.illiasDataStore by preferencesDataStore(name = "illias27_prefs")

data class IlliasPreferences(
    val themeId: String = "aurore",
    val clockScale: Float = 1.0f,
    val dockPackages: Set<String> = emptySet()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val CLOCK_SCALE = floatPreferencesKey("clock_scale")
        val DOCK_PACKAGES = stringSetPreferencesKey("dock_packages")
    }

    val preferencesFlow: Flow<IlliasPreferences> = context.illiasDataStore.data.map { prefs ->
        IlliasPreferences(
            themeId = prefs[Keys.THEME_ID] ?: "aurore",
            clockScale = prefs[Keys.CLOCK_SCALE] ?: 1.0f,
            dockPackages = prefs[Keys.DOCK_PACKAGES] ?: emptySet()
        )
    }

    suspend fun setTheme(themeId: String) {
        context.illiasDataStore.edit { it[Keys.THEME_ID] = themeId }
    }

    suspend fun setClockScale(scale: Float) {
        context.illiasDataStore.edit { it[Keys.CLOCK_SCALE] = scale.coerceIn(0.8f, 1.35f) }
    }

    suspend fun toggleDockPackage(packageName: String) {
        context.illiasDataStore.edit { prefs ->
            val current = prefs[Keys.DOCK_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) {
                current.remove(packageName)
            } else if (current.size > 4) {
                current.remove(current.first())
            }
            prefs[Keys.DOCK_PACKAGES] = current
        }
    }
}
