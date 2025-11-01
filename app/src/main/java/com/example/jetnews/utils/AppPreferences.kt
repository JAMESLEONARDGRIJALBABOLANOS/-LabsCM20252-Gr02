/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.jetnews.utils

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import androidx.core.content.edit
import java.util.Locale

/**
 * Manager for app preferences including language and country settings.
 *
 * Demonstrates:
 * - SharedPreferences usage
 * - Singleton pattern
 * - Type-safe preference access
 */
object AppPreferences {

    private const val PREFS_NAME = "jetnews_preferences"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_COUNTRY = "country"

    // Default values
    const val DEFAULT_LANGUAGE = "en"
    const val DEFAULT_COUNTRY = "us"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Get the current language preference.
     *
     * @param context Application context
     * @return Language code (e.g., "en", "es")
     */
    fun getLanguage(context: Context): String {
        return getPrefs(context).getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
    }

    /**
     * Set the language preference.
     *
     * @param context Application context
     * @param language Language code (e.g., "en", "es")
     */
    fun setLanguage(context: Context, language: String) {
        getPrefs(context).edit {
            putString(KEY_LANGUAGE, language)
        }
    }

    /**
     * Get the current country preference.
     *
     * @param context Application context
     * @return Country code (e.g., "us", "co", "mx", "ar")
     */
    fun getCountry(context: Context): String {
        return getPrefs(context).getString(KEY_COUNTRY, DEFAULT_COUNTRY) ?: DEFAULT_COUNTRY
    }

    /**
     * Set the country preference.
     *
     * @param context Application context
     * @param country Country code (e.g., "us", "co", "mx", "ar")
     */
    fun setCountry(context: Context, country: String) {
        getPrefs(context).edit {
            putString(KEY_COUNTRY, country)
        }
    }

    /**
     * Language options available in the app.
     */
    enum class Language(val code: String) {
        ENGLISH("en"),
        SPANISH("es")
    }

    /**
     * Country options available for news.
     */
    enum class Country(val code: String) {
        USA("us"),
        COLOMBIA("co"),
        MEXICO("mx"),
        ARGENTINA("ar")
    }

    /**
     * Apply the saved language preference to the given context.
     * This creates a new context with the configured locale.
     *
     * @param context The base context
     * @return A new context with the configured locale
     */
    fun applyLanguageContext(context: Context): Context {
        val languageCode = getLanguage(context)
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            context
        }
    }
}
