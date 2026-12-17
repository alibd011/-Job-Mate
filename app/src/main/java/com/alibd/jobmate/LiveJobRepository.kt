package com.alibd.jobmate

import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class JobGroup { GOVERNMENT, BANK, PRIVATE, OTHER }

data class LiveJob(
    val title: String,
    val organization: String,
    val url: String,
    val source: String,
    val group: JobGroup,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val verifiedDates: Boolean = false
) {
    fun status(now: Long = System.currentTimeMillis()): String = when {
        !verifiedDates || (startDate == null && endDate == null) -> "যাচাই হয়নি"
        startDate != null && now < startDate -> "আবেদন আসন্ন"
        endDate != null && now > endDate -> "আবেদন শেষ"
        else -> "চলমান"
    }
}

object LiveJobRepository {
    private const val TIMEOUT = 12000
    private data class Source(val name: String, val url: String, val group: JobGroup)

    private val sources = listOf(
        Source("Alljobs by Teletalk", "https://alljobs.teletalk.com.bd/bn/", JobGroup.GOVERNMENT),
        Source("সরকারি চাকরি পোর্টাল", "https://jobs.gov.bd/", JobGroup.GOVERNMENT),
        Source("বাংলাদেশ সরকারি কর্ম কমিশন", "https://bpsc.gov.bd/site/view/notices", JobGroup.GOVERNMENT),
        Source("মুদ্রণ ও প্রকাশনা অধিদপ্তর", "https://dpp.gov.bd/index.php/document/notice/document/notice/", JobGroup.GOVERNMENT),
        Source("সামরিক ভূমি ও ক্যান্টনমেন্ট অধিদপ্তর", "https://dmlc.gov.bd/site/view/notices", JobGroup.GOVERNMENT),
        Source("বাংলাদেশ ব্যাংক e-Recruitment", "https://erecruitment.bb.org.bd/", JobGroup.BANK),
        Source("Bdjobs", "https://jobs.bdjobs.com/jobsearch.asp", JobGroup.PRIVATE),
        Source("বাংলাদেশ ব্যাংক", "https://www.bb.org.bd/en/index.php/career", JobGroup.BANK),
        Source("সোনালী ব্যাংক", "https://www.sonalibank.com.bd/career", JobGroup.BANK),
        Source("জনতা ব্যাংক", "https://www.jb.com.bd/career", JobGroup.BANK),
        Source("অগ্রণী ব্যাংক", "https://www.agranibank.org/en/career", JobGroup.BANK),
        Source("রূপালী ব্যাংক", "https://rupalibank.org/career", JobGroup.BANK)
    )

    fun fetchAll(): Pair<List<LiveJob>, List<String>> {
        val jobs = linkedMapOf<String, LiveJob>()
        val errors = mutableListOf<String>()
        sources.forEach { source ->
            try {
                val doc = Jsoup.connect(source.url).userAgent("Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131 Mobile Safari/537.36")
                    .timeout(TIMEOUT).followRedirects(true).get()
                val candidates = doc.select("a[href]").mapNotNull { a ->
                    val href = a.absUrl("href")
                    val title = a.text().replace(Regex("\\s+"), " ").trim()
                    if (href.isBlank() || title.length < 7 || !href.startsWith("http")) null
                    else if (isLikelyJobLink(href, title, source.group)) Triple(title, href, a) else null
                }.distinctBy { it.second }.take(if (source.name == "Alljobs by Teletalk") 35 else 18)

                if (source.name == "Alljobs by Teletalk") {
                    candidates.forEach { (linkTitle, href, _) ->
                        try {
                            val detail = Jsoup.connect(href).userAgent("Mozilla/5.0").timeout(TIMEOUT).get()
                            val text = detail.text()
                            val title = detail.select("h1,h2").firstOrNull()?.text()?.takeIf { it.length > 5 }
                                ?: detail.title().substringBefore("|").trim().takeIf { it.length > 5 }
                                ?: linkTitle
                            val start = extractDate(text, listOf("Application Start Date", "আবেদন শুরুর তারিখ"))
                            val end = extractDate(text, listOf("Application End Date", "Application Deadline", "আবেদনের শেষ তারিখ"))
                            val org = detail.select("h3,h4").firstOrNull()?.text()?.takeIf { it.isNotBlank() } ?: "সরকারি প্রতিষ্ঠান"
                            jobs[href] = LiveJob(title, org, href, source.name, JobGroup.GOVERNMENT, start, end, start != null && end != null)
                        } catch (_: Exception) { }
                    }
                } else {
                    candidates.forEach { (title, href, _) ->
                        val normalized = title.replace(Regex("\\s+"), " ").trim()
                        if (normalized.length >= 8) jobs.putIfAbsent(href, LiveJob(
                            normalized, source.name, href, source.name, source.group,
                            verifiedDates = false
                        ))
                    }
                }
            } catch (_: Exception) {
                errors.add(source.name)
            }
        }
        return jobs.values.sortedWith(compareBy<LiveJob> {
            when (it.status()) { "চলমান" -> 0; "আবেদন আসন্ন" -> 1; "যাচাই হয়নি" -> 2; else -> 3 }
        }.thenBy { it.startDate ?: Long.MAX_VALUE }.thenBy { it.endDate ?: Long.MAX_VALUE }) to errors
    }

    private fun isLikelyJobLink(url: String, title: String, group: JobGroup): Boolean {
        val u = url.lowercase(Locale.ROOT)
        val t = title.lowercase(Locale.ROOT)
        if (u.contains("facebook.com") || u.contains("youtube.com") || u.contains("login") ||
            t in listOf("apply now", "read more", "see openings", "view all", "login")) return false
        return when (group) {
            JobGroup.GOVERNMENT -> u.contains("/jobs/government/") ||
                ((u.contains("jobs.gov.bd") || u.contains("bpsc.gov.bd") || u.contains("dpp.gov.bd") || u.contains("dmlc.gov.bd")) &&
                    listOf("নিয়োগ", "নিয়োগ", "recruit", "circular", "vacancy", "চাকরি").any { t.contains(it) })
            JobGroup.BANK -> t.contains("career") || t.contains("recruit") || t.contains("job") ||
                u.contains("career") || u.contains("job") || u.contains("recruit")
            else -> t.contains("job") || t.contains("position") || t.contains("apply") ||
                u.contains("job") || u.contains("vacancy") || u.contains("career")
        }
    }

    private fun extractDate(text: String, labels: List<String>): Long? {
        labels.forEach { label ->
            val index = text.indexOf(label, ignoreCase = true)
            if (index >= 0) {
                val fragment = text.substring(index, (index + 110).coerceAtMost(text.length))
                val match = Regex("(20\\d{2}[-/]\\d{1,2}[-/]\\d{1,2}(?:\\s+\\d{1,2}:\\d{2})?|\\d{1,2}[-/]\\d{1,2}[-/]20\\d{2})").find(fragment)?.value
                if (match != null) return parseDate(match)
            }
        }
        return null
    }

    private fun parseDate(value: String): Long? {
        val patterns = listOf("yyyy-MM-dd HH:mm", "yyyy-MM-dd", "yyyy/MM/dd", "dd-MM-yyyy", "dd/MM/yyyy")
        patterns.forEach { pattern ->
            try {
                val formatter = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                val parsed = formatter.parse(value) ?: return@forEach
                return parsed.time
            } catch (_: Exception) { }
        }
        return null
    }

    fun formatDate(value: Long?): String {
        if (value == null) return "তারিখ যাচাই হয়নি"
        return SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(value))
    }
}
