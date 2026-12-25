package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object CircularDetailsDialog {
    fun show(context: Context, posts: List<LiveJob>, english: Boolean = false) {
        if (posts.isEmpty()) return
        val first = posts.first()
        val items = posts.map { job ->
            val vacancy = job.vacancy?.takeIf { it.isNotBlank() }?.let {
                if (english) " — Vacancies: $it" else " — শূন্যপদ: $it"
            }.orEmpty()
            job.title + vacancy
        }.toTypedArray()
        android.app.AlertDialog.Builder(context)
            .setTitle(if (english) "${first.organization} — Recruitment circular" else "${first.organization} — নিয়োগ বিজ্ঞপ্তি")
            .setItems(items) { _, which ->
                val job = posts[which]
                val target = job.applyUrl.takeIf { it.startsWith("http") } ?: job.url
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                } catch (_: Exception) {
                    Toast.makeText(context, if (english) "Unable to open application link" else "আবেদনের লিংক খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(if (english) "Close" else "বন্ধ করুন", null)
            .show()
    }
}
