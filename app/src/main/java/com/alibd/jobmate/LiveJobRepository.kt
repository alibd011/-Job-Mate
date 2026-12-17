package com.alibd.jobmate

import org.jsoup.Jsoup
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class JobGroup { GOVERNMENT, BANK, PRIVATE, OTHER }

data class LiveJob(
    val title: String,
    val organization: String,
    val url: String,
    val source: String,
    val group: JobGroup,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val verifiedDates: Boolean = false,
    val isLive: Boolean = false,
    val applyUrl: String = url
) {
    fun status(now: Long = System.currentTimeMillis()): String = when {
        startDate != null && now < startDate -> "আবেদন আসন্ন"
        endDate != null && now > endDate -> "আবেদন শেষ"
        isLive -> "চলমান"
        else -> "যাচাই হয়নি"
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
        fetchTeletalkApi(jobs, errors)
        sources.filterNot { it.name == "Alljobs by Teletalk" }.forEach { source ->
            try {
                val doc = Jsoup.connect(source.url)
                    .userAgent("Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131 Mobile Safari/537.36")
                    .timeout(TIMEOUT).followRedirects(true).get()

                if (source.name != "Alljobs by Teletalk") {
                    val candidates = doc.select("a[href]").mapNotNull { anchor ->
                        val href = anchor.absUrl("href")
                        val title = anchor.text().replace(Regex("\\s+"), " ").trim()
                        if (href.isBlank() || title.length < 7 || !href.startsWith("http")) null
                        else if (isLikelyJobLink(href, title, source.group)) title to href else null
                    }.distinctBy { it.second }.take(18)

                    candidates.forEach { (title, href) ->
                        jobs.putIfAbsent(href, LiveJob(
                            title, source.name, href, source.name, source.group,
                            verifiedDates = false
                        ))
                    }
                }
            } catch (_: Exception) {
                errors.add(source.name)
            }
        }

        return jobs.values.sortedWith(compareBy<LiveJob> {
            when {
                it.source == "Alljobs by Teletalk" -> 0
                it.group == JobGroup.GOVERNMENT -> 1
                it.group == JobGroup.BANK -> 2
                it.group == JobGroup.PRIVATE -> 3
                else -> 4
            }
        }.thenBy {
            when (it.status()) {
                "চলমান" -> 0
                "আবেদন আসন্ন" -> 1
                "যাচাই হয়নি" -> 2
                else -> 3
            }
        }.thenBy { it.startDate ?: Long.MAX_VALUE }.thenBy { it.endDate ?: Long.MAX_VALUE }) to errors
    }

    private fun fetchTeletalkApi(
        jobs: MutableMap<String, LiveJob>,
        errors: MutableList<String>
    ) {
        // Search several broad Bangla and English fragments; each response may be partial.
        val keywords = listOf("", "ক", "স", "প্র", "নিয়োগ", "নিয়োগ", "সহকারী", "অফিসার", "শিক্ষক", "প্রকৌশলী", "assistant", "officer", "teacher", "engineer", "operator", "computer", "medical", "driver")
        keywords.forEach { keyword ->
            try {
                val encoded = java.net.URLEncoder.encode(keyword, "UTF-8")
                val connection = (URL("https://alljobs.teletalk.com.bd/api/v1/published-jobs/search?searchKeyword=$encoded")
                    .openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT
                    readTimeout = TIMEOUT
                    setRequestProperty("User-Agent", "JobMate Android")
                    setRequestProperty("Accept", "application/json")
                }
                val statusCode = connection.responseCode
                val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                connection.disconnect()
                if (statusCode !in 200..299 || body.isBlank()) {
                    errors.add("Alljobs by Teletalk")
                    return@forEach
                }
                val response = JSONObject(body)
                val list = response.optJSONArray("govtJobs") ?: return@forEachIndexed
                for (i in 0 until list.length()) {
                    val item = list.optJSONObject(i) ?: continue
                    val id = item.optString("job_primary_id").trim()
                    if (id.isBlank() || id == "null") continue
                    val detailUrl = "https://alljobs.teletalk.com.bd/jobs/government/$id"
                    val title = item.optString("job_title_bn").takeIf { it.isNotBlank() && it != "null" }
                        ?: item.optString("job_title").takeIf { it.isNotBlank() && it != "null" }
                        ?: "Teletalk Live চাকরির বিজ্ঞপ্তি"
                    val organization = item.optString("org_name_bn").takeIf { it.isNotBlank() && it != "null" }
                        ?: item.optString("org_name").takeIf { it.isNotBlank() && it != "null" }
                        ?: "Teletalk নিয়োগ বিজ্ঞপ্তি"
                    val start = parseApiDate(item.optString("application_start_date"))
                    val end = parseApiDate(item.optString("deadline_date"))
                    val now = System.currentTimeMillis()
                    // Published API results are current listings; remove only explicitly expired jobs.
                    if (end != null && end < now) continue
                    val applyUrl = item.optString("application_site_url").takeIf {
                        it.isNotBlank() && it != "null" && it.startsWith("http")
                    } ?: detailUrl
                    jobs[detailUrl] = LiveJob(
                        title, organization, detailUrl, "Alljobs by Teletalk", JobGroup.GOVERNMENT,
                        start, end, start != null && end != null,
                        isLive = start == null || start <= now,
                        applyUrl = applyUrl
                    )
                }
            } catch (_: Exception) {
                errors.add("Alljobs by Teletalk")
            }
        }
        if (jobs.values.none { it.source == "Alljobs by Teletalk" } && "Alljobs by Teletalk" !in errors) errors.add("Alljobs by Teletalk")
    }

    private fun parseApiDate(value: String?): Long? {
        if (value.isNullOrBlank() || value == "null") return null
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd"
        )
        formats.forEach { pattern ->
            try {
                val formatter = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    if (pattern.endsWith("'Z'")) timeZone = TimeZone.getTimeZone("UTC")
                }
                return formatter.parse(value)?.time
            } catch (_: Exception) { }
        }
        return parseDate(value)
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
                val fragment = text.substring(index, (index + 140).coerceAtMost(text.length))
                val match = Regex("(20\\d{2}[-/]\\d{1,2}[-/]\\d{1,2}(?:\\s+\\d{1,2}:\\d{2})?|\\d{1,2}[-/]\\d{1,2}[-/]20\\d{2})")
                    .find(fragment)?.value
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
        if (value == null) return "তথ্য পাওয়া যায়নি"
        return SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(value))
    }
}
