package com.alibd.jobmate

import android.content.Context

object AppPreferences {
    private const val PREFS = "jobmate_preferences"
    private const val LANGUAGE = "language"

    fun language(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(LANGUAGE, "bn") ?: "bn"

    fun setLanguage(context: Context, language: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(LANGUAGE, if (language == "en") "en" else "bn").apply()
    }

    fun isEnglish(context: Context): Boolean = language(context) == "en"
}
