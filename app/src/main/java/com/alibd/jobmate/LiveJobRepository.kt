package com.alibd.jobmate

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.jsoup.Jsoup
import org.json.JSONArray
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
    val applyUrl: String = url,
    val vacancy: String? = null
) {
    fun status(now: Long = System.currentTimeMillis()): String = when {
        !verifiedDates || endDate == null -> "যাচাই হয়নি"
        startDate != null && now < startDate -> "আবেদন আসন্ন"
        now > endDate -> "আবেদন শেষ"
        isLive -> "চলমান"
        else -> "যাচাই হয়নি"
    }
}

object LiveJobRepository {

    private const val CACHE_PREFS = "jobmate_live_job_cache"
    private const val CACHE_DATA = "jobs_json"
    private const val CACHE_TIME = "last_fetch_at"
    private const val CACHE_TTL_MS = 20 * 60 * 1000L
    private val cacheLock = Any()
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile private var memoryCache: Pair<List<LiveJob>, List<String>>? = null
    private var lastFetchAt = 0L
    private var refreshing = false
    private val refreshCallbacks = mutableListOf<(Pair<List<LiveJob>, List<String>>) -> Unit>()

    /** Returns the last successful circular list immediately, including after app restart. */
    fun getCached(context: Context): Pair<List<LiveJob>, List<String>> = synchronized(cacheLock) {
        memoryCache?.let { return@synchronized it }
        val prefs = context.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
        lastFetchAt = prefs.getLong(CACHE_TIME, 0L)
        val raw = prefs.getString(CACHE_DATA, null)
        val jobs = try {
            if (raw.isNullOrBlank()) emptyList() else {
                val array = JSONArray(raw)
                MutableList(array.length()) { index ->
                    val item = array.getJSONObject(index)
                    LiveJob(
                        title = item.optString("title"),
                        organization = item.optString("organization"),
                        url = item.optString("url"),
                        source = item.optString("source"),
                        group = runCatching { JobGroup.valueOf(item.optString("group")) }.getOrDefault(JobGroup.OTHER),
                        startDate = item.optLong("startDate").takeIf { item.has("startDate") && !item.isNull("startDate") },
                        endDate = item.optLong("endDate").takeIf { item.has("endDate") && !item.isNull("endDate") },
                        verifiedDates = item.optBoolean("verifiedDates"),
                        isLive = item.optBoolean("isLive"),
                        applyUrl = item.optString("applyUrl").ifBlank { item.optString("url") },
                        vacancy = item.optString("vacancy").takeIf { it.isNotBlank() && it != "null" }
                    )
                }
            }
        } catch (_: Exception) { emptyList() }
        (jobs to emptyList<String>()).also { memoryCache = it }
    }

    /**
     * One shared background refresh for Home and Jobs. Cached rows stay visible while
     * a stale cache refreshes; repeated tab visits reuse the same in-flight request.
     */
    fun refreshCached(
        context: Context,
        force: Boolean = false,
        onComplete: (Pair<List<LiveJob>, List<String>>) -> Unit
    ) {
        val cached = getCached(context)
        val now = System.currentTimeMillis()
        synchronized(cacheLock) {
            if (!force && now - lastFetchAt < CACHE_TTL_MS) {
                mainHandler.post { onComplete(cached) }
                return
            }
            refreshCallbacks.add(onComplete)
            if (refreshing) return
            refreshing = true
        }
        Thread {
            val fetched = try { fetchAll() } catch (_: Exception) {
                emptyList<LiveJob>() to listOf("সব উৎস")
            }
            val finalResult = synchronized(cacheLock) {
                val usable = if (fetched.first.isEmpty() && cached.first.isNotEmpty()) cached else fetched
                if (fetched.first.isNotEmpty()) {
                    val array = JSONArray()
                    fetched.first.forEach { job ->
                        array.put(org.json.JSONObject().apply {
                            put("title", job.title)
                            put("organization", job.organization)
                            put("url", job.url)
                            put("source", job.source)
                            put("group", job.group.name)
                            if (job.startDate != null) put("startDate", job.startDate)
                            if (job.endDate != null) put("endDate", job.endDate)
                            put("verifiedDates", job.verifiedDates)
                            put("isLive", job.isLive)
                            put("applyUrl", job.applyUrl)
                            job.vacancy?.let { put("vacancy", it) }
                        })
                    }
                    context.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE).edit()
                        .putString(CACHE_DATA, array.toString())
                        .putLong(CACHE_TIME, System.currentTimeMillis())
                        .apply()
                } else {
                    // Brief retry cooldown after a failed/empty fetch; keep old cache untouched.
                    context.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE).edit()
                        .putLong(CACHE_TIME, System.currentTimeMillis() - CACHE_TTL_MS + 2 * 60 * 1000L)
                        .apply()
                }
                lastFetchAt = if (fetched.first.isNotEmpty()) System.currentTimeMillis()
                    else System.currentTimeMillis() - CACHE_TTL_MS + 2 * 60 * 1000L
                memoryCache = usable
                refreshing = false
                usable
            }
            val callbacks = synchronized(cacheLock) {
                refreshCallbacks.toList().also { refreshCallbacks.clear() }
            }
            mainHandler.post { callbacks.forEach { callback -> runCatching { callback(finalResult) } } }
        }.start()
    }

    private const val TIMEOUT = 12000
    private data class Source(val name: String, val url: String, val group: JobGroup)

    private val sources = listOf(
        Source("Alljobs by Teletalk", "https://alljobs.teletalk.com.bd/bn/", JobGroup.GOVERNMENT),
        Source("সরকারি চাকরি পোর্টাল", "https://jobs.gov.bd/", JobGroup.GOVERNMENT),
        Source("বাংলাদেশ সরকারি কর্ম কমিশন", "https://bpsc.gov.bd/site/view/notices", JobGroup.GOVERNMENT),
        Source("বাংলাদেশ পুলিশ নিয়োগ", "https://www.police.gov.bd/en/recruitment_information", JobGroup.GOVERNMENT),
        Source("বাংলাদেশ পানি উন্নয়ন বোর্ড নিয়োগ", "https://bwdb.gov.bd/job", JobGroup.GOVERNMENT),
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
        // Read the official Live Jobs website first (including numbered pages), then
        // enrich/complete it with the official published-jobs search API.
        fetchTeletalkWebsite(jobs, errors)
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
                        val contextOptions = listOf(
                            anchor.parent()?.text().orEmpty(),
                            anchor.parent()?.parent()?.text().orEmpty(),
                            anchor.parent()?.parent()?.parent()?.text().orEmpty()
                        ).filter { it.isNotBlank() }
                        val dateLabels = listOf("আবেদন শুরু", "আবেদনের শুরু", "শুরুর তারিখ", "start date",
                            "application start", "আবেদনের শেষ তারিখ", "আবেদন শেষ", "শেষ তারিখ",
                            "deadline", "last date", "closing date")
                        val contextText = contextOptions.firstOrNull { text ->
                            dateLabels.any { label -> text.contains(label, ignoreCase = true) }
                        } ?: contextOptions.firstOrNull().orEmpty()
                        if (href.isBlank() || title.length < 7 || !href.startsWith("http")) null
                        else if (isLikelyJobLink(href, title, source.group)) Triple(title, href, contextText) else null
                    }.distinctBy { it.second }.take(18)

                    candidates.forEach { (title, href, contextText) ->
                        val startDate = extractDate(contextText, listOf("আবেদন শুরু", "আবেদনের শুরু", "শুরুর তারিখ", "start date", "application start"))
                        val endDate = extractDate(contextText, listOf("আবেদনের শেষ তারিখ", "আবেদন শেষ", "শেষ তারিখ", "deadline", "last date", "closing date"))
                        val now = System.currentTimeMillis()
                        if (endDate == null || endDate >= now) {
                            jobs.putIfAbsent(href, LiveJob(
                                title, source.name, href, source.name, source.group,
                                startDate = startDate,
                                endDate = endDate,
                                verifiedDates = endDate != null,
                                isLive = startDate == null || startDate <= now,
                                applyUrl = href
                            ))
                        }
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

    /**
     * Crawl the official Alljobs "Live Jobs" listing instead of relying only on
     * keyword search. The listing is the user's requested source of truth.
     *
     * The page parameter is intentionally bounded and duplicate-page detection
     * handles deployments that ignore conventional pagination parameters.
     */
    private fun fetchTeletalkWebsite(
        jobs: MutableMap<String, LiveJob>,
        errors: MutableList<String>
    ) {
        val baseUrl = "https://alljobs.teletalk.com.bd/jobs?keyword=&orgid=1&posted=YES"
        val seenPageSignatures = mutableSetOf<String>()
        var foundAny = false

        for (page in 1..100) {
            val pageUrl = if (page == 1) baseUrl else "$baseUrl&page=$page"
            try {
                val doc = Jsoup.connect(pageUrl)
                    .userAgent("Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131 Mobile Safari/537.36")
                    .header("Accept", "text/html,application/xhtml+xml")
                    .timeout(TIMEOUT)
                    .followRedirects(true)
                    .get()

                val pageJobs = linkedMapOf<String, LiveJob>()
                doc.select("a[href*=/jobs/government/]").forEach { anchor ->
                    val href = anchor.absUrl("href")
                    val id = Regex("/jobs/government/([A-Za-z0-9_-]+)")
                        .find(href)?.groupValues?.getOrNull(1)
                    if (id.isNullOrBlank()) return@forEach

                    val card = anchor.parents().take(5).firstOrNull { parent ->
                        parent.select("a[href*=/jobs/government/]").size <= 2 &&
                            (parent.select("img[alt], h1, h2, h3, h4, h5, h6").isNotEmpty() ||
                                parent.text().contains("Live", ignoreCase = true))
                    } ?: anchor.parent()
                    val headings = card.select("h1, h2, h3, h4, h5, h6")
                        .map { it.text().replace(Regex("\\s+"), " ").trim() }
                        .filter { it.isNotBlank() }
                    val imageTitle = card.selectFirst("img[alt]")?.attr("alt")?.trim().orEmpty()
                    val anchorTitle = anchor.text().replace(Regex("\\s+"), " ").trim()
                    val title = headings.firstOrNull { it.length > 2 }
                        ?: imageTitle.takeIf { it.length > 2 }
                        ?: anchorTitle.takeIf { it.length > 2 }
                        ?: "Teletalk চাকরির বিজ্ঞপ্তি"

                    val cardText = card.text().replace(Regex("\\s+"), " ").trim()
                    // The official listing is filtered with posted=YES (Live Jobs).
                    // Preserve only cards explicitly marked Live when a status is present.
                    if (cardText.contains("Status", ignoreCase = true) &&
                        !cardText.contains("Live", ignoreCase = true)) return@forEach

                    val organization = headings.drop(1).firstOrNull()
                        ?: Regex("(?:Organization|প্রতিষ্ঠান)\\s*:?\\s*([^|]+)", RegexOption.IGNORE_CASE)
                            .find(cardText)?.groupValues?.getOrNull(1)?.trim()
                        ?: "Alljobs by Teletalk"
                    val start = extractDate(cardText, listOf(
                        "Application Start Date", "আবেদন শুরুর তারিখ", "আবেদন শুরু"
                    ))
                    val end = extractDate(cardText, listOf(
                        "Application End Date", "Application Deadline", "আবেদনের শেষ তারিখ", "শেষ তারিখ"
                    ))
                    val now = System.currentTimeMillis()
                    if (end != null && end < now) return@forEach

                    val apply = card.select("a[href]").map { it.absUrl("href") }
                        .firstOrNull { it.startsWith("http") && !it.contains("/jobs/government/") }
                        ?: href
                    pageJobs[href] = LiveJob(
                        title = title,
                        organization = organization,
                        url = href,
                        source = "Alljobs by Teletalk",
                        group = JobGroup.GOVERNMENT,
                        startDate = start,
                        endDate = end,
                        verifiedDates = end != null,
                        isLive = end == null || end >= now,
                        applyUrl = apply
                    )
                }

                if (pageJobs.isEmpty()) {
                    if (page == 1) errors.add("Alljobs by Teletalk")
                    break
                }
                val signature = pageJobs.keys.sorted().joinToString("|")
                if (!seenPageSignatures.add(signature)) break
                foundAny = true
                pageJobs.forEach { (url, job) -> jobs[url] = job }

                // Stop when the server ignores page= and repeats the same first page.
                if (page > 1 && signature in seenPageSignatures.drop(1)) break
            } catch (_: Exception) {
                if (!foundAny) errors.add("Alljobs by Teletalk")
                break
            }
        }
    }

    private fun fetchTeletalkApi(
        jobs: MutableMap<String, LiveJob>,
        errors: MutableList<String>
    ) {
        // The endpoint is keyword-search based and a blank search returns only a partial list.
        // Sweep Bangla and English initials in parallel, then merge by Teletalk's stable job ID.
        val keywords = (
            listOf("") +
            "অআইঈউঊঋএঐওঔকখগঘঙচছজঝঞটঠডঢণতথদধনপফবভমযরলশষসহড়ঢ়য়".map { it.toString() } +
            ('a'..'z').map { it.toString() } +
            listOf("নিয়োগ", "নিয়োগ", "সহকারী", "অফিসার", "শিক্ষক", "প্রকৌশলী",
                "assistant", "officer", "teacher", "engineer", "operator",
                "computer", "medical", "driver")
        ).distinct()
        val pool = java.util.concurrent.Executors.newFixedThreadPool(6)
        try {
            val tasks = keywords.map { keyword ->
                pool.submit<Pair<List<LiveJob>, Boolean>> {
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
                        if (statusCode !in 200..299 || body.isBlank()) return@submit emptyList<LiveJob>() to true
                        val list = JSONObject(body).optJSONArray("govtJobs")
                            ?: return@submit emptyList<LiveJob>() to false
                        val found = ArrayList<LiveJob>(list.length())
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
                            // Teletalk's published-jobs endpoint is the source of live listings.
                            // Exclude only records whose deadline is explicitly in the past.
                            if (end != null && end < now) continue
                            val applyUrl = item.optString("application_site_url").takeIf {
                                it.isNotBlank() && it != "null" && it.startsWith("http")
                            } ?: detailUrl
                            found.add(LiveJob(
                                title, organization, detailUrl, "Alljobs by Teletalk", JobGroup.GOVERNMENT,
                                start, end, end != null,
                                isLive = end != null && end >= now && (start == null || start <= now),
                                applyUrl = applyUrl,
                                vacancy = item.opt("vacancy")?.toString()?.takeIf { it.isNotBlank() && it != "null" }
                                    ?: item.opt("total_vacancy")?.toString()?.takeIf { it.isNotBlank() && it != "null" }
                            ))
                        }
                        found to false
                    } catch (_: Exception) {
                        emptyList<LiveJob>() to true
                    }
                }
            }
            tasks.forEach { task ->
                val result = runCatching { task.get() }.getOrDefault(emptyList<LiveJob>() to true)
                if (result.second) errors.add("Alljobs by Teletalk")
                result.first.forEach { job -> jobs.putIfAbsent(job.url, job) }
            }
        } finally {
            pool.shutdownNow()
        }
        if (jobs.values.none { it.source == "Alljobs by Teletalk" } && "Alljobs by Teletalk" !in errors) {
            errors.add("Alljobs by Teletalk")
        }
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
                val parsed = formatter.parse(value)?.time ?: return@forEach
                return if (pattern == "yyyy-MM-dd") parsed + 24L * 60 * 60 * 1000 - 1 else parsed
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
                ((u.contains("jobs.gov.bd") || u.contains("bpsc.gov.bd") || u.contains("dpp.gov.bd") ||
                    u.contains("dmlc.gov.bd") || u.contains("police.gov.bd") || u.contains("bwdb.gov.bd") ||
                    u.contains("bepza.gov.bd") || u.contains("bbs.gov.bd") || u.contains("lged.gov.bd") ||
                    u.contains("dphe.gov.bd") || u.contains("railway.gov.bd") || u.contains("dpe.gov.bd")) &&
                    (listOf("নিয়োগ", "নিয়োগ", "recruit", "circular", "vacancy", "চাকরি", "job", "career").any { t.contains(it) } ||
                        listOf("/recruit", "/career", "/job", "/notice").any { u.contains(it) }))
            JobGroup.BANK -> t.contains("career") || t.contains("recruit") || t.contains("job") ||
                u.contains("career") || u.contains("job") || u.contains("recruit")
            else -> t.contains("job") || t.contains("position") || t.contains("apply") ||
                u.contains("job") || u.contains("vacancy") || u.contains("career")
        }
    }

    private fun normalizeDigits(value: String): String {
        val bangla = "০১২৩৪৫৬৭৮৯"
        val arabic = "٠١٢٣٤٥٦٧٨٩"
        return value.map { ch ->
            val banglaIndex = bangla.indexOf(ch)
            val arabicIndex = arabic.indexOf(ch)
            when {
                banglaIndex >= 0 -> ('0'.code + banglaIndex).toChar()
                arabicIndex >= 0 -> ('0'.code + arabicIndex).toChar()
                else -> ch
            }
        }.joinToString("")
    }

    private fun extractDate(text: String, labels: List<String>): Long? {
        val normalized = normalizeDigits(text)
        labels.forEach { label ->
            val index = normalized.indexOf(label, ignoreCase = true)
            if (index >= 0) {
                val fragment = normalized.substring(index, (index + 180).coerceAtMost(normalized.length))
                val match = Regex("(20\\d{2}[-/]\\d{1,2}[-/]\\d{1,2}(?:\\s+\\d{1,2}:\\d{2})?|\\d{1,2}[-/]\\d{1,2}[-/]20\\d{2})")
                    .find(fragment)?.value
                if (match != null) {
                    val parsed = parseDate(match) ?: return null
                    return if (!match.contains(":")) parsed + 24L * 60 * 60 * 1000 - 1 else parsed
                }
            }
        }
        return null
    }

    private fun parseDate(value: String): Long? {
        val normalizedValue = normalizeDigits(value)
        val patterns = listOf("yyyy-MM-dd HH:mm", "yyyy-MM-dd", "yyyy/MM/dd", "dd-MM-yyyy", "dd/MM/yyyy")
        patterns.forEach { pattern ->
            try {
                val formatter = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                val parsed = formatter.parse(normalizedValue) ?: return@forEach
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
