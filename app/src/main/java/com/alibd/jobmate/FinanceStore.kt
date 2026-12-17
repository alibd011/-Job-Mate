package com.alibd.jobmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class FinanceEntry(val id: Long, val amount: Double, val type: String, val category: String, val method: String, val note: String, val timeMillis: Long)

object FinanceStore {
    private const val PREF = "jobmate_finance"
    private const val KEY = "entries"
    fun all(context: Context): List<FinanceEntry> {
        val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        return (0 until array.length()).mapNotNull { i ->
            try {
                val x = array.getJSONObject(i)
                FinanceEntry(x.getLong("id"), x.getDouble("amount"), x.getString("type"), x.getString("category"), x.optString("method"), x.optString("note"), x.getLong("time"))
            } catch (_: Exception) { null }
        }.sortedByDescending { it.timeMillis }
    }
    fun save(context: Context, entry: FinanceEntry) {
        val items = all(context).filterNot { it.id == entry.id }.toMutableList().apply { add(entry) }
        val array = JSONArray()
        items.sortedByDescending { it.timeMillis }.forEach { e ->
            array.put(JSONObject().apply {
                put("id", e.id); put("amount", e.amount); put("type", e.type); put("category", e.category)
                put("method", e.method); put("note", e.note); put("time", e.timeMillis)
            })
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }
    fun delete(context: Context, id: Long) {
        val array = JSONArray()
        all(context).filterNot { it.id == id }.forEach { e ->
            array.put(JSONObject().apply {
                put("id", e.id); put("amount", e.amount); put("type", e.type); put("category", e.category)
                put("method", e.method); put("note", e.note); put("time", e.timeMillis)
            })
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }
}
