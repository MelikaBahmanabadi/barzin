package com.example.core.i18n

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortBadge: String,
    val isRtl: Boolean
) {
    ENGLISH("en", "English", "EN", false),
    ARABIC("ar", "العربية", "AR", true),
    GERMAN("de", "Deutsch", "DE", false),
    PERSIAN("fa", "فارسی", "فا", true);

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

private val Context.languageDataStore by preferencesDataStore(name = "opengym_prefs")

class LanguagePreferences(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("preferred_language")

    val preferredLanguage: Flow<AppLanguage> = context.languageDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage])
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.languageDataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }
}
