package com.alibd.jobmate

import org.jsoup.Jsoup
import java.util.Locale

data class JobNotice(
    val title: String,
    val url: String,
    val source: String,
    val date: String,
    val category: String
)

object NoticeRepository {
    private data class Source(val name: String, val url: String)

    private val sources = listOf(
        Source("বাংলাদেশ সরকারি কর্ম কমিশন", "https://bpsc.gov.bd/pages/notices/"),
        Source("মুদ্রণ ও প্রকাশনা অধিদপ্তর", "https://dpp.gov.bd/index.php/document/notice/document/notice/"),
        Source("সামরিক ভূমি ও ক্যান্টনমেন্ট অধিদপ্তর", "https://dmlc.gov.bd/site/view/notices")
    )

    private val keywords = listOf(
        "পরীক্ষা", "ফলাফল", "প্রবেশপত্র", "নিয়োগ", "নিয়োগ", "মৌখিক", "লিখিত",
        "ব্যবহারিক", "ভাইভা", "সাক্ষাৎকার", "mcq", "admit card", "result",
        "written", "viva", "practical", "exam schedule", "seat plan"
    )

    fun fetchAll(): Pair<List<JobNotice>, List<String>> {
        val found = linkedMapOf<String, JobNotice>()
        val errors = mutableListOf<String>()
        sources.forEach { source ->
            try {
                val document = Jsoup.connect(source.url)
                    .userAgent("Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131 Mobile Safari/537.36")
                    .timeout(15000)
                    .followRedirects(true)
                    .get()

                val anchors = document.select("a[href]")
                anchors.forEach { anchor ->
                    val row = anchor.parents().firstOrNull { it.tagName() == "tr" }
                    val title = (row?.text()?.takeIf { it.isNotBlank() } ?: anchor.text())
                        .replace(Regex("\\s+"), " ").trim()
                    val href = anchor.absUrl("href")
                    if (title.length < 8 || href.isBlank() || !href.startsWith("http")) return@forEach
                    if (keywords.none { title.contains(it, ignoreCase = true) }) return@forEach
                    if (title.contains("টেন্ডার", true) || title.contains("procurement", true) ||
                        title.contains("leave", true) || title.contains("এনওসি", true)) return@forEach
                    val category = classify(title)
                    val date = Regex("\\d{1,2}[-/]\\d{1,2}[-/]\\d{4}").find(title)?.value.orEmpty()
                    val item = JobNotice(title, href, source.name, date, category)
                    found[href] = item
                }
            } catch (error: Exception) {
                errors.add(source.name)
            }
        }
        return found.values.toList().sortedByDescending { it.date } to errors
    }

    fun matching(notices: List<JobNotice>, savedPosts: List<String>): List<JobNotice> =
        notices.filter { notice -> savedPosts.any { exactDesignationMatch(notice.title, it) } }

    // A general designation must not match a more specific post such as
    // "সহকারী শিক্ষক (প্রি-স্কুল)".
    fun exactDesignationMatch(noticeTitle: String, savedPost: String): Boolean {
        val title = normalize(noticeTitle)
        val post = normalize(savedPost)
        if (post.isBlank()) return false
        var from = 0
        while (from < title.length) {
            val index = title.indexOf(post, from, ignoreCase = true)
            if (index < 0) return false
            val end = index + post.length
            val before = if (index > 0) title[index - 1] else ' '
            val after = if (end < title.length) title[end] else ' '
            val validBefore = !before.isLetterOrDigit()
            val validAfter = !after.isLetterOrDigit()
            var next = end
            while (next < title.length && title[next].isWhitespace()) next++
            val hasExtraQualifier = next < title.length && title[next] == '(' && !post.endsWith(")")
            if (validBefore && validAfter && !hasExtraQualifier) return true
            from = index + 1
        }
        return false
    }

    private fun normalize(value: String): String =
        value.lowercase(Locale.ROOT).replace(Regex("\\s+"), " ").trim()

    private fun classify(title: String): String = when {
        title.contains("প্রবেশপত্র", true) || title.contains("admit card", true) -> "প্রবেশপত্র"
        title.contains("ভাইভা", true) || title.contains("মৌখিক", true) || title.contains("viva", true) -> "ভাইভা"
        title.contains("ব্যবহারিক", true) || title.contains("practical", true) -> "ব্যবহারিক"
        title.contains("ফলাফল", true) || title.contains("result", true) -> "ফলাফল"
        title.contains("লিখিত", true) || title.contains("written", true) -> "লিখিত পরীক্ষা"
        title.contains("mcq", true) || title.contains("প্রিলি", true) -> "MCQ / প্রিলি"
        else -> "পরীক্ষার নোটিশ"
    }
}
