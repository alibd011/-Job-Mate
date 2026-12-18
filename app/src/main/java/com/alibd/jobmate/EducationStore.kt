package com.alibd.jobmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object EducationStore {
    private const val PREFS = "jobmate_education"
    private const val KEY_RECORDS = "records"

    fun get(context: Context): MutableList<EducationRecord> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_RECORDS, "[]") ?: "[]"
        val array = JSONArray(raw)
        return MutableList(array.length()) { i ->
            val item = array.getJSONObject(i)
            EducationRecord(
                item.optString("degree"), item.optString("group"),
                item.optString("board"), item.optString("year"),
                item.optString("resultType"), item.optString("result"),
                item.optString("roll"), item.optString("registration"),
                item.optString("institute")
            )
        }
    }

    fun save(context: Context, records: List<EducationRecord>, syncCloud: Boolean = true) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(JSONObject().apply {
                put("degree", record.degree)
                put("group", record.group)
                put("board", record.board)
                put("year", record.passingYear)
                put("resultType", record.resultType)
                put("result", record.result)
                put("roll", record.roll)
                put("registration", record.registration)
                put("institute", record.institute)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
             .edit().putString(KEY_RECORDS, array.toString()).apply()
        if (syncCloud) ProfileCloudSync.saveEducation(records)
    }
}
