package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GoalSortOrder
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "goals_settings")

class SettingsRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHOW_COMPLETED = booleanPreferencesKey("show_completed_goals")
        val SHOW_BANNER = booleanPreferencesKey("show_motivational_banner")
        val SORT_ORDER = stringPreferencesKey("goal_sort_order")
    }

    val preferencesFlow: Flow<UserPreferences> = appContext.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.safeFromName(prefs[Keys.THEME_MODE]),
            showCompletedGoals = prefs[Keys.SHOW_COMPLETED] ?: true,
            showMotivationalBanner = prefs[Keys.SHOW_BANNER] ?: true,
            sortOrder = GoalSortOrder.safeFromName(prefs[Keys.SORT_ORDER])
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        appContext.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setShowCompletedGoals(show: Boolean) {
        appContext.dataStore.edit { it[Keys.SHOW_COMPLETED] = show }
    }

    suspend fun setShowMotivationalBanner(show: Boolean) {
        appContext.dataStore.edit { it[Keys.SHOW_BANNER] = show }
    }

    suspend fun setSortOrder(order: GoalSortOrder) {
        appContext.dataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }
}
