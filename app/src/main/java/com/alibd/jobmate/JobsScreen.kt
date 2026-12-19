package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.util.concurrent.Executors

class JobsScreen(private val context: Context, private val nav: AppNavigator) {
    private var selectedFilter = "সব"
    private var selectedDeadlineFilter: String? = DeadlineQuickFilter.consume()
    private var deadlineFilterBanner: View? = null
    private var query = ""
    private var jobs: List<LiveJob> = emptyList()
    private var sourceErrors: List<String> = emptyList()
    private var loading = false
    private lateinit var results: LinearLayout
    private lateinit var countLabel: TextView
    private val main = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()

    fun create(): View {
        val page = UiKit.page(context).apply {
            setPadding(UiKit.dp(context, 16), UiKit.dp(context, 12), UiKit.dp(context, 16), UiKit.dp(context, 18))
            gravity = Gravity.CENTER_HORIZONTAL
        }

        // Large rounded search field, matching the approved Jobs layout.
        val searchBox = UiKit.horizontal(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 14), 0, UiKit.dp(context, 12), 0)
            minimumHeight = UiKit.dp(context, 60)
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 30), AppColors.border)
            elevation = UiKit.dp(context, 1).toFloat()
        }
        searchBox.addView(UiKit.text(context, "⌕", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, UiKit.dp(context, 8), 0)
        })
        val search = EditText(context).apply {
            hint = "পদ বা প্রতিষ্ঠানের নাম লিখুন"
            textSize = 16f
            minHeight = UiKit.dp(context, 52)
            setSingleLine(true)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(UiKit.dp(context, 4), UiKit.dp(context, 10), UiKit.dp(context, 4), UiKit.dp(context, 10))
            setTextColor(AppColors.ink)
            setHintTextColor(AppColors.muted)
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    query = s?.toString().orEmpty()
                    updateResults()
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        searchBox.addView(search, LinearLayout.LayoutParams(0, -2, 1f))
        searchBox.addView(UiKit.text(context, "☷", 25f, AppColors.green, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 8), 0, 0, 0)
        })
        page.addView(searchBox)
        UiKit.addGap(page, 10)

        val filters = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        listOf("সব", "সরকারি", "ব্যাংক", "বেসরকারি").forEachIndexed { index, label ->
            val chip = filterChip(label)
            val params = LinearLayout.LayoutParams(0, UiKit.dp(context, 48), 1f)
            if (index > 0) params.leftMargin = UiKit.dp(context, 6)
            filters.addView(chip, params)
        }
        page.addView(filters)
        if (selectedDeadlineFilter != null) {
            val filterNames = mapOf(DeadlineQuickFilter.TODAY to "আজ শেষ", DeadlineQuickFilter.THREE_DAYS to "৩ দিনের মধ্যে শেষ", DeadlineQuickFilter.ONGOING to "চলমান সার্কুলার")
            val activeFilter = UiKit.horizontal(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(UiKit.dp(context, 12), UiKit.dp(context, 8), UiKit.dp(context, 10), UiKit.dp(context, 8))
                background = UiKit.rounded(AppColors.greenLight, UiKit.dp(context, 10), AppColors.greenLight)
            }
            deadlineFilterBanner = activeFilter
            activeFilter.addView(UiKit.text(context, "ফিল্টার: " + (filterNames[selectedDeadlineFilter] ?: ""), 12f, AppColors.green, true), LinearLayout.LayoutParams(0, -2, 1f))
            activeFilter.addView(UiKit.text(context, "সব দেখুন ✕", 11f, AppColors.green, true).apply {
                setOnClickListener { selectedDeadlineFilter = null; updateResults(); deadlineFilterBanner?.visibility = View.GONE }
            })
            page.addView(activeFilter)
            UiKit.addGap(page, 8)
        }
        UiKit.addGap(page, 16)

        val countRow = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        countRow.addView(View(context).apply {
            background = UiKit.rounded(AppColors.green, UiKit.dp(context, 3), AppColors.green)
        }, LinearLayout.LayoutParams(UiKit.dp(context, 5), UiKit.dp(context, 34)))
        countRow.addView(UiKit.text(context, "চাকরির সার্কুলার", 20f, AppColors.ink, true).apply {
            setPadding(UiKit.dp(context, 12), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        countLabel = UiKit.text(context, "খোঁজা হচ্ছে…", 13f, AppColors.muted)
        countRow.addView(countLabel)
        page.addView(countRow)
        UiKit.addGap(page, 10)

        results = UiKit.vertical(context)
        page.addView(results)
        val cached = LiveJobRepository.getCached(context)
        jobs = cached.first
        sourceErrors = cached.second
        loading = jobs.isEmpty()
        updateResults()
        refreshJobs()
        return UiKit.scroll(context, page)
    }

    private fun filterChip(value: String): TextView = UiKit.text(
        context, value, 15f,
        if (selectedFilter == value) AppColors.white else AppColors.ink,
        true
    ).apply {
        gravity = Gravity.CENTER
        setPadding(UiKit.dp(context, 4), UiKit.dp(context, 8), UiKit.dp(context, 4), UiKit.dp(context, 8))
        minimumHeight = UiKit.dp(context, 48)
        background = UiKit.rounded(
            if (selectedFilter == value) AppColors.green else AppColors.white,
            UiKit.dp(context, 28),
            if (selectedFilter == value) AppColors.green else AppColors.border
        )
        setOnClickListener {
            selectedFilter = value
            (parent as? LinearLayout)?.let { row ->
                for (i in 0 until row.childCount) {
                    val child = row.getChildAt(i) as? TextView ?: continue
                    val active = child.text.toString() == selectedFilter
                    child.setTextColor(if (active) AppColors.white else AppColors.ink)
                    child.background = UiKit.rounded(
                        if (active) AppColors.green else AppColors.white,
                        UiKit.dp(context, 28),
                        if (active) AppColors.green else AppColors.border
                    )
                }
            }
            updateResults()
        }
    }

    private fun visibleJobs(): List<LiveJob> {
        val filtered = jobs.filter { job ->
            val groupMatch = when (selectedFilter) {
                "সরকারি" -> job.group == JobGroup.GOVERNMENT
                "ব্যাংক" -> job.group == JobGroup.BANK
                "বেসরকারি" -> job.group == JobGroup.PRIVATE || job.group == JobGroup.OTHER
                else -> true
            }
            val queryMatch = query.isBlank() || job.title.contains(query, true) ||
                job.organization.contains(query, true)
            val now = System.currentTimeMillis()
            val startToday = java.util.Calendar.getInstance().apply {
                timeInMillis = now
                set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endToday = startToday + 24L * 60 * 60 * 1000 - 1
            val endThreeDays = startToday + 3L * 24 * 60 * 60 * 1000 - 1
            val deadlineMatch = when (selectedDeadlineFilter) {
                DeadlineQuickFilter.TODAY -> job.verifiedDates && job.endDate != null && job.endDate in now..endToday
                DeadlineQuickFilter.THREE_DAYS -> job.verifiedDates && job.endDate != null && job.endDate > endToday && job.endDate <= endThreeDays
                DeadlineQuickFilter.ONGOING -> job.verifiedDates && job.isLive && job.endDate != null && job.endDate >= now && (job.startDate == null || job.startDate <= now)
                else -> true
            }
            groupMatch && queryMatch && deadlineMatch
        }
        return filtered.sortedWith(compareBy<LiveJob> { job ->
            when {
                job.source.contains("teletalk", true) -> 0
                job.group == JobGroup.GOVERNMENT -> 1
                job.group == JobGroup.BANK -> 2
                else -> 3
            }
        })
    }

    private fun visibleCirculars(): List<List<LiveJob>> {
        val grouped = visibleJobs().groupBy { job ->
            if (job.source.contains("teletalk", true)) {
                "teletalk|${job.organization.trim().lowercase()}|${job.startDate ?: 0L}|${job.endDate ?: 0L}"
            } else "url|${job.url.trim().lowercase()}"
        }
        return grouped.values.map { group ->
            group.distinctBy { it.title.trim().lowercase() }.sortedBy { it.title.lowercase() }
        }.sortedWith(compareBy<List<LiveJob>> { group ->
            when {
                group.any { it.source.contains("teletalk", true) } -> 0
                group.first().group == JobGroup.GOVERNMENT -> 1
                group.first().group == JobGroup.BANK -> 2
                else -> 3
            }
        }.thenBy { it.first().endDate ?: Long.MAX_VALUE })
    }

    private fun updateResults() {
        if (!::results.isInitialized) return
        results.removeAllViews()
        val visible = visibleCirculars()
        countLabel.text = if (loading && jobs.isEmpty()) "খোঁজা হচ্ছে…" else "${visible.size} টি সার্কুলার"
        if (visible.isEmpty()) {
            val empty = UiKit.card(context, 14).apply { setPadding(UiKit.dp(context, 14), UiKit.dp(context, 16), UiKit.dp(context, 14), UiKit.dp(context, 16)) }
            empty.addView(UiKit.text(context,
                if (loading) "চাকরির সার্কুলার লোড হচ্ছে…" else "এই ফিল্টারে কোনো সার্কুলার পাওয়া যায়নি",
                13f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
            val detail = when {
                loading -> "Alljobs/Teletalk থেকে প্রকাশিত চাকরির তথ্য সংগ্রহ করা হচ্ছে।"
                sourceErrors.isNotEmpty() -> "কিছু ওয়েবসাইটে সংযোগ হয়নি। পরে আবার চেষ্টা করুন।"
                query.isNotBlank() -> "“$query” নামে কোনো ফলাফল নেই।"
                else -> "নতুন সার্কুলার প্রকাশিত হলে এখানে দেখানো হবে।"
            }
            empty.addView(UiKit.text(context, detail, 11f, AppColors.muted).apply {
                gravity = Gravity.CENTER
                setPadding(4, UiKit.dp(context, 6), 4, 0)
            })
            results.addView(empty)
        } else {
            visible.forEach { circular ->
                results.addView(circularCard(circular))
                UiKit.addGap(results, 9)
            }
        }
        if (!loading && sourceErrors.isNotEmpty()) {
            results.addView(UiKit.text(context,
                "সংযোগ হয়নি: ${sourceErrors.distinct().joinToString(" • ")}",
                9f, AppColors.orange).apply { setPadding(3, 5, 3, 0) })
        }
    }

    private fun sourceBadge(job: LiveJob): View {
        val label = when {
            job.source.contains("bpsc", true) -> "BPSC"
            job.source.contains("bank", true) || job.group == JobGroup.BANK -> "BANK"
            job.source.contains("teletalk", true) -> "BD"
            job.group == JobGroup.PRIVATE -> "JOB"
            else -> "GOVT"
        }
        val tile = UiKit.vertical(context, AppColors.white).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 4), UiKit.dp(context, 4), UiKit.dp(context, 4), UiKit.dp(context, 4))
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 14), AppColors.border)
        }
        tile.addView(UiKit.text(context, if (label == "BD") "TELE" else label, if (label == "GOVT") 11f else 13f,
            if (label == "BANK") Color.rgb(32, 91, 145) else AppColors.green, true).apply {
            gravity = Gravity.CENTER
        })
        tile.addView(UiKit.text(context, when (label) {
            "BPSC" -> "কর্ম কমিশন"
            "BANK" -> "ব্যাংক"
            "JOB" -> "চাকরি"
            "BD" -> "JOBS"
            else -> "সরকারি"
        }, 8f, AppColors.muted).apply { gravity = Gravity.CENTER })
        return tile
    }

    private fun circularCard(posts: List<LiveJob>): View {
        val first = posts.first()
        val card = UiKit.horizontal(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 10), UiKit.dp(context, 10), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 18), AppColors.border)
            elevation = UiKit.dp(context, 2).toFloat()
            minimumHeight = UiKit.dp(context, 96)
        }
        val details = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 4), 0, UiKit.dp(context, 6), 0) }
        val heading = if (posts.size > 1) "${first.organization} — নিয়োগ বিজ্ঞপ্তি" else first.title
        details.addView(UiKit.text(context, heading, 14f, AppColors.ink, true).apply { maxLines = 2 })
        UiKit.addGap(details, 3)
        details.addView(UiKit.text(context, first.organization, 10.5f, AppColors.muted).apply { maxLines = 1 })
        UiKit.addGap(details, 4)
        details.addView(UiKit.text(context, "মোট ${posts.size}টি পদ/পোস্ট", 10.5f, AppColors.green, true))
        val vacancies = posts.mapNotNull { it.vacancy?.toLongOrNull() }.sum().takeIf { it > 0L }
        if (vacancies != null) details.addView(UiKit.text(context, "সর্বমোট শূন্যপদ: $vacancies টি", 10f, AppColors.green))
        if (posts.size > 1) details.addView(UiKit.text(context, posts.take(3).joinToString(" • ") { it.title } + if (posts.size > 3) " • আরও ${posts.size - 3}টি" else "", 9.5f, AppColors.muted).apply { maxLines = 2 })
        val deadline = if (first.endDate != null) "▦  শেষ তারিখ: ${LiveJobRepository.formatDate(first.endDate)}" else "▦  শেষ তারিখ: যাচাই হয়নি"
        details.addView(UiKit.text(context, deadline, 10f, AppColors.muted))
        card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
        val saved = BookmarkIconView(context, posts.any { SavedJobStore.isSaved(context, it.url) }).apply {
            contentDescription = "সার্কুলার সংরক্ষণ"
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val nowSaved = SavedJobStore.toggle(context, first)
                isSaved = nowSaved
                invalidate()
                Toast.makeText(context, if (nowSaved) "সার্কুলার সংরক্ষিত হয়েছে" else "সংরক্ষণ থেকে সরানো হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
        card.addView(saved, LinearLayout.LayoutParams(UiKit.dp(context, 48), UiKit.dp(context, 60)))
        val apply = UiKit.text(context, "Details &\\nApply ➜", 12f, AppColors.white, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 5), UiKit.dp(context, 8), UiKit.dp(context, 5), UiKit.dp(context, 8))
            background = UiKit.rounded(AppColors.green, UiKit.dp(context, 12), AppColors.green)
            minWidth = UiKit.dp(context, 84)
            minHeight = UiKit.dp(context, 58)
            setOnClickListener { openJob(first) }
        }
        card.addView(apply, LinearLayout.LayoutParams(UiKit.dp(context, 84), UiKit.dp(context, 58)))
        card.setOnClickListener { openJob(first) }
        return card
    }

    private fun jobCard(job: LiveJob): View {
        val card = UiKit.horizontal(context).apply {
            setBackgroundColor(AppColors.white)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 10), UiKit.dp(context, 10), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 18), AppColors.border)
            elevation = UiKit.dp(context, 2).toFloat()
            minimumHeight = UiKit.dp(context, 96)
        }
        val details = UiKit.vertical(context).apply {
            setPadding(UiKit.dp(context, 4), 0, UiKit.dp(context, 6), 0)
        }
        details.addView(UiKit.text(context, job.title, 14f, AppColors.ink, true).apply {
            maxLines = 2
        })
        UiKit.addGap(details, 2)
        details.addView(UiKit.text(context, job.organization, 10.5f, AppColors.muted).apply {
            maxLines = 2
        })
        val vacancy = job.vacancy?.let { "মোট পদ: $it টি" }
        if (vacancy != null) {
            UiKit.addGap(details, 4)
            details.addView(UiKit.text(context, vacancy, 10f, AppColors.green, true))
        }
        UiKit.addGap(details, 4)
        val deadline = if (job.endDate != null) {
            "▦  শেষ তারিখ: ${LiveJobRepository.formatDate(job.endDate)}"
        } else {
            "▦  শেষ তারিখ: যাচাই হয়নি"
        }
        details.addView(UiKit.text(context, deadline, 10f, AppColors.muted))
        card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))

        val saved = BookmarkIconView(context, SavedJobStore.isSaved(context, job.url)).apply {
            contentDescription = "চাকরি সংরক্ষণ"
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val nowSaved = SavedJobStore.toggle(context, job)
                isSaved = nowSaved
                invalidate()
                Toast.makeText(context, if (nowSaved) "চাকরি সংরক্ষিত হয়েছে" else "সংরক্ষণ থেকে সরানো হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
        card.addView(saved, LinearLayout.LayoutParams(UiKit.dp(context, 56), UiKit.dp(context, 64)))
        val apply = UiKit.text(context, "Details &\nApply ➜", 12f, AppColors.white, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 5), UiKit.dp(context, 8), UiKit.dp(context, 5), UiKit.dp(context, 8))
            background = UiKit.rounded(AppColors.green, UiKit.dp(context, 12), AppColors.green)
            minWidth = UiKit.dp(context, 88)
            minHeight = UiKit.dp(context, 58)
            setOnClickListener { openJob(job) }
        }
        card.addView(apply, LinearLayout.LayoutParams(UiKit.dp(context, 88), UiKit.dp(context, 58)))
        card.setOnClickListener { openJob(job) }
        return card
    }


    private inner class BookmarkIconView(context: Context, initialSaved: Boolean) : View(context) {
        var isSaved = initialSaved
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (2.4f * context.resources.displayMetrics.density)
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = UiKit.dp(context, 29).toFloat()
            val h = UiKit.dp(context, 36).toFloat()
            val left = (width - w) / 2f
            val top = (height - h) / 2f
            val path = Path().apply {
                moveTo(left + w * 0.18f, top + h * 0.06f)
                lineTo(left + w * 0.82f, top + h * 0.06f)
                lineTo(left + w * 0.82f, top + h * 0.94f)
                lineTo(left + w * 0.5f, top + h * 0.70f)
                lineTo(left + w * 0.18f, top + h * 0.94f)
                close()
            }
            paint.color = if (isSaved) AppColors.green else AppColors.muted
            paint.style = if (isSaved) Paint.Style.FILL else Paint.Style.STROKE
            canvas.drawPath(path, paint)
        }
    }

    private fun openJob(job: LiveJob) {
        try {
            val target = job.applyUrl.takeIf { it.startsWith("http") } ?: job.url
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
        } catch (_: Exception) {
            Toast.makeText(context, "লিংক খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshJobs() {
        // Cached circulars render immediately; the repository refreshes in background
        // only when the shared cache is stale and never starts a duplicate fetch.
        if (jobs.isEmpty()) {
            loading = true
            updateResults()
        }
        LiveJobRepository.refreshCached(context) { result ->
            if (!::results.isInitialized || !results.isAttachedToWindow) return@refreshCached
            jobs = result.first
            sourceErrors = result.second
            loading = false
            updateResults()
        }
    }
}
