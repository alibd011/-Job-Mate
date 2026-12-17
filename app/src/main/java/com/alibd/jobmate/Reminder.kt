package com.alibd.jobmate

data class Reminder(
    val id: Long, val title: String, val type: String, val timeMillis: Long,
    val note: String = "", val enabled: Boolean = true, val completed: Boolean = false
) {
    fun typeLabel(): String = type
}
