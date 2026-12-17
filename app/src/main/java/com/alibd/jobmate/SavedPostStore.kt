package com.alibd.jobmate

import android.content.Context

object SavedPostStore {
    private const val PREFS = "saved_post_tracking"
    private const val KEY_POSTS = "post_titles"

    fun all(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_POSTS, emptySet()).orEmpty().toList().sorted()

    fun add(context: Context, title: String): Boolean {
        val clean = title.trim().replace(Regex("\\s+"), " ")
        if (clean.isBlank()) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_POSTS, emptySet()).orEmpty().toMutableSet()
        if (current.any { it.equals(clean, ignoreCase = true) }) return false
        current.add(clean)
        prefs.edit().putStringSet(KEY_POSTS, current).apply()
        return true
    }

    fun remove(context: Context, title: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_POSTS, emptySet()).orEmpty().toMutableSet()
        current.remove(title)
        prefs.edit().putStringSet(KEY_POSTS, current).apply()
    }
}
