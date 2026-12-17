package com.alibd.jobmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavingsGoal(val id: Long, val title: String, val target: Double, val saved: Double)

object BudgetSavingsStore {
    private const val PREF = "jobmate_budget_savings"
    private const val BUDGET = "monthly_budget"
    private const val GOALS = "goals"

    fun budget(context: Context): Double =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getFloat(BUDGET, 0f).toDouble()

    fun setBudget(context: Context, amount: Double) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putFloat(BUDGET, amount.toFloat()).apply()
    }

    fun goals(context: Context): List<SavingsGoal> {
        val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(GOALS, "[]") ?: "[]"
        val array = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        return (0 until array.length()).mapNotNull { i ->
            try {
                val x = array.getJSONObject(i)
                SavingsGoal(x.getLong("id"), x.getString("title"), x.getDouble("target"), x.getDouble("saved"))
            } catch (_: Exception) { null }
        }
    }

    fun saveGoal(context: Context, goal: SavingsGoal) {
        val all = goals(context).filterNot { it.id == goal.id } + goal
        val array = JSONArray()
        all.forEach { g ->
            array.put(JSONObject().apply {
                put("id", g.id); put("title", g.title); put("target", g.target); put("saved", g.saved)
            })
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(GOALS, array.toString()).apply()
    }

    fun deleteGoal(context: Context, id: Long) {
        val array = JSONArray()
        goals(context).filterNot { it.id == id }.forEach { g ->
            array.put(JSONObject().apply {
                put("id", g.id); put("title", g.title); put("target", g.target); put("saved", g.saved)
            })
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(GOALS, array.toString()).apply()
    }
}
