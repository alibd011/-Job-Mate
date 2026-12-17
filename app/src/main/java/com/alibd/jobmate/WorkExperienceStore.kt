package com.alibd.jobmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object WorkExperienceStore {
    private const val PREFS = "jobmate_work_experience"
    private const val KEY_RECORDS = "records"

    fun get(context: Context): MutableList<WorkExperience> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_RECORDS, "[]") ?: "[]"
        val array = JSONArray(raw)
        return MutableList(array.length()) { i ->
            val item = array.getJSONObject(i)
            WorkExperience(
                item.optString("company"),
                item.optString("designation"),
                item.optString("joiningDate"),
                item.optString("leavingDate"),
                item.optBoolean("currentlyWorking"),
                item.optString("responsibilities")
            )
        }
    }

    fun save(context: Context, records: List<WorkExperience>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(JSONObject().apply {
                put("company", record.company)
                put("designation", record.designation)
                put("joiningDate", record.joiningDate)
                put("leavingDate", record.leavingDate)
                put("currentlyWorking", record.currentlyWorking)
                put("responsibilities", record.responsibilities)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_RECORDS, array.toString()).apply()
    }
}
