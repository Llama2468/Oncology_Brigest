package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.RelDateWindow
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "oncodigest_prefs")

data class ReaderSettings(
    val themeMode: AppThemeMode = AppThemeMode.PAPER,
    val fontScale: Float = 1.0f,
    val autoSyncOnLaunch: Boolean = true,
    val unreadOnlyDefault: Boolean = false,
    val relDateWindow: RelDateWindow = RelDateWindow.D30,
    val hideCorrespondence: Boolean = false,
    val humanEvidenceOnly: Boolean = true,
    val journalOncoScopeOnly: Boolean = false,
)

class ReaderPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync_launch")
        val UNREAD_ONLY = booleanPreferencesKey("unread_only_default")
        val RELDATE_DAYS = intPreferencesKey("reldate_days")
        val HIDE_CORRESPONDENCE = booleanPreferencesKey("hide_correspondence")
        val HUMAN_EVIDENCE_ONLY = booleanPreferencesKey("human_evidence_only")
        val JOURNAL_ONCO_SCOPE = booleanPreferencesKey("journal_onco_scope_only")
    }

    val settingsFlow: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
        val mode = prefs[Keys.THEME_MODE]?.let {
            runCatching { AppThemeMode.valueOf(it) }.getOrNull()
        } ?: AppThemeMode.PAPER
        val days = prefs[Keys.RELDATE_DAYS] ?: 30
        val relWindow = RelDateWindow.entries.firstOrNull { it.days == days } ?: RelDateWindow.D30
        ReaderSettings(
            themeMode = mode,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            autoSyncOnLaunch = prefs[Keys.AUTO_SYNC] ?: true,
            unreadOnlyDefault = prefs[Keys.UNREAD_ONLY] ?: false,
            relDateWindow = relWindow,
            hideCorrespondence = prefs[Keys.HIDE_CORRESPONDENCE] ?: false,
            humanEvidenceOnly = prefs[Keys.HUMAN_EVIDENCE_ONLY] ?: true,
            journalOncoScopeOnly = prefs[Keys.JOURNAL_ONCO_SCOPE] ?: false,
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setAutoSyncOnLaunch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SYNC] = enabled }
    }

    suspend fun setUnreadOnlyDefault(enabled: Boolean) {
        context.dataStore.edit { it[Keys.UNREAD_ONLY] = enabled }
    }

    suspend fun setRelDateWindow(window: RelDateWindow) {
        context.dataStore.edit { it[Keys.RELDATE_DAYS] = window.days }
    }

    suspend fun setHideCorrespondence(hide: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_CORRESPONDENCE] = hide }
    }

    suspend fun setHumanEvidenceOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HUMAN_EVIDENCE_ONLY] = enabled }
    }

    suspend fun setJournalOncoScopeOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.JOURNAL_ONCO_SCOPE] = enabled }
    }
}
