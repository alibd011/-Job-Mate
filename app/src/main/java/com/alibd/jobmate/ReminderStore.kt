package com.alibd.jobmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ReminderStore {
    private const val PREFS = "jobmate_reminders"
    private const val KEY_ITEMS = "items"

    fun all(context: Context): List<Reminder> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ITEMS, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(Reminder(o.optLong("id"), o.optString("title"), o.optString("type"),
                        o.optLong("timeMillis"), o.optString("note"), o.optBoolean("enabled", true),
                        o.optBoolean("completed", false)))
                }
            }.sortedBy { it.timeMillis }
        } catch (_: Exception) { emptyList() }
    }

    fun save(context: Context, reminder: Reminder) {
        write(context, all(context).filterNot { it.id == reminder.id } + reminder)
    }
    fun delete(context: Context, id: Long) {
        write(context, all(context).filterNot { it.id == id })
    }
    fun setCompleted(context: Context, id: Long, completed: Boolean) {
        all(context).firstOrNull { it.id == id }?.let { save(context, it.copy(completed = completed)) }
    }
    private fun write(context: Context, items: List<Reminder>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id); put("title", item.title); put("type", item.type)
                put("timeMillis", item.timeMillis); put("note", item.note)
                put("enabled", item.enabled); put("completed", item.completed)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_ITEMS, array.toString()).apply()
    }
}
