package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.graphics.Color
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
    private var query = ""
    private var jobs: List<LiveJob> = emptyList()
    private var sourceErrors: List<String> = emptyList()
    private var loading = false
    private lateinit var results: LinearLayout
    private lateinit var countLabel: TextView
    private lateinit var refreshLabel: TextView
    private val main = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 12), UiKit.dp(context, 16), UiKit.dp(context, 16)) }
        val heading = UiKit.horizontal(context)
        heading.addView(UiKit.text(context, "চাকরি খুঁজুন", 22f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        refreshLabel = UiKit.text(context, "↻ রিফ্রেশ", 13f, AppColors.green, true).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 10), UiKit.dp(context, 14), UiKit.dp(context, 10))
            minimumHeight = UiKit.dp(context, 44)
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.greenLight, UiKit.dp(context, 12), AppColors.greenLight)
            setOnClickListener { refreshJobs() }
        }
        heading.addView(refreshLabel)
        page.addView(heading)
        UiKit.addGap(page, 8)

        val searchBox = UiKit.horizontal(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 12), 0, UiKit.dp(context, 12), 0)
            minimumHeight = UiKit.dp(context, 54)
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 12), AppColors.border)
        }
        searchBox.addView(UiKit.text(context, "⌕", 23f, AppColors.muted, true))
        val search = EditText(context).apply {
            hint = "পদ বা প্রতিষ্ঠানের নাম লিখুন"
            textSize = 15f
            minHeight = UiKit.dp(context, 50)
            setSingleLine(true)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(UiKit.dp(context, 8), UiKit.dp(context, 10), UiKit.dp(context, 4), UiKit.dp(context, 10))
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
        page.addView(searchBox)
        UiKit.addGap(page, 8)

        val filters = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        listOf("সব", "সরকারি", "ব্যাংক", "বেসরকারি").forEach { filters.addView(filterChip(it)) }
        page.addView(filters)
        UiKit.addGap(page, 9)

        val priority = UiKit.text(context,
            "অগ্রাধিকার: Teletalk ও সরকারি  •  ব্যাংক  •  Bdjobs ও অন্যান্য",
            11f, AppColors.muted).apply { setPadding(2, 0, 2, 0) }
        page.addView(priority)
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(
            context,
            "Teletalk-এর সব Live আবেদন দেখুন",
            "তালিকার কোনো তথ্য না এলে অফিসিয়াল Alljobs পোর্টাল খুলুন",
            "↗"
        ) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://alljobs.teletalk.com.bd/bn/")))
            } catch (_: Exception) {
                Toast.makeText(context, "Teletalk পোর্টাল খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show()
            }
        })
        UiKit.addGap(page, 8)

        val countRow = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        countRow.addView(UiKit.text(context, "চাকরির সার্কুলার", 17f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        countLabel = UiKit.text(context, "খোঁজা হচ্ছে…", 12f, AppColors.muted)
        countRow.addView(countLabel)
        page.addView(countRow)
        UiKit.addGap(page, 7)

        results = UiKit.vertical(context)
        page.addView(results)
        updateResults()
        UiKit.addGap(page, 9)
        page.addView(UiKit.actionRow(context, "সংরক্ষিত চাকরি", "পছন্দের সার্কুলারগুলো দেখুন", "♡") {
            nav.openTab(AppTab.SAVED)
        })
        refreshJobs()
        return UiKit.scroll(context, page)
    }

    private fun filterChip(value: String): TextView = UiKit.text(
        context, value, 12f,
        if (selectedFilter == value) AppColors.white else AppColors.muted,
        selectedFilter == value
    ).apply {
        gravity = Gravity.CENTER
        setPadding(UiKit.dp(context, 14), UiKit.dp(context, 9), UiKit.dp(context, 14), UiKit.dp(context, 9))
        minimumHeight = UiKit.dp(context, 44)
        background = UiKit.rounded(
            if (selectedFilter == value) AppColors.green else AppColors.white,
            16,
            if (selectedFilter == value) AppColors.green else AppColors.border
        )
        setOnClickListener {
            selectedFilter = value
            (parent as? LinearLayout)?.let { row ->
                for (i in 0 until row.childCount) {
                    val child = row.getChildAt(i) as? TextView ?: continue
                    val active = child.text.toString() == selectedFilter
                    child.setTextColor(if (active) AppColors.white else AppColors.muted)
                    child.background = UiKit.rounded(
                        if (active) AppColors.green else AppColors.white,
                        16,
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
                job.organization.contains(query, true) || job.source.contains(query, true)
            groupMatch && queryMatch
        }
        return filtered
    }

    private fun updateResults() {
        if (!::results.isInitialized) return
        results.removeAllViews()
        val visible = visibleJobs()
        countLabel.text = if (loading && jobs.isEmpty()) "খোঁজা হচ্ছে…" else "${visible.size} টি"
        if (visible.isEmpty()) {
            val empty = UiKit.card(context, 12).apply { setPadding(12, 12, 12, 12) }
            empty.addView(UiKit.text(context,
                if (loading) "সরকারি ও চাকরির ওয়েবসাইট থেকে তথ্য আনা হচ্ছে…" else "এই ফিল্টারে কোনো সার্কুলার পাওয়া যায়নি",
                12f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
            val detail = when {
                loading -> "Teletalk, ব্যাংক e-Recruitment এবং Bdjobs যাচাই করা হচ্ছে।"
                sourceErrors.isNotEmpty() -> "কিছু ওয়েবসাইটে সংযোগ হয়নি। রিফ্রেশ করে আবার চেষ্টা করুন।"
                query.isNotBlank() -> "“$query” নামে কোনো ফলাফল নেই।"
                else -> "নতুন সার্কুলার প্রকাশিত হলে রিফ্রেশ করে দেখুন।"
            }
            empty.addView(UiKit.text(context, detail, 10f, AppColors.muted).apply {
                gravity = Gravity.CENTER
                setPadding(4, 5, 4, 0)
            })
            results.addView(empty)
        } else {
            visible.forEach { job -> results.addView(jobCard(job)); UiKit.addGap(results, 7) }
        }
        if (!loading && sourceErrors.isNotEmpty()) {
            results.addView(UiKit.text(context,
                "সংযোগ হয়নি: ${sourceErrors.distinct().joinToString(" • ")}",
                9f, AppColors.orange).apply { setPadding(3, 5, 3, 0) })
        }
        if (!loading && jobs.isNotEmpty()) {
            results.addView(UiKit.text(context,
                "যেসব সাইট তারিখ দেয়নি, সেগুলোতে “যাচাই হয়নি” দেখানো হয়েছে। আবেদন করার আগে মূল বিজ্ঞপ্তি পড়ুন।",
                9f, AppColors.muted).apply { setPadding(2, 7, 2, 0) })
        }
    }

    private fun jobCard(job: LiveJob): View {
        val card = UiKit.card(context, 11).apply { setPadding(11, 10, 11, 10) }
        card.addView(UiKit.text(context, job.title, 12f, AppColors.ink, true))
        UiKit.addGap(card, 4)
        card.addView(UiKit.text(context, job.organization, 10f, AppColors.muted))
        UiKit.addGap(card, 6)
        val meta = UiKit.horizontal(context)
        val status = job.status()
        val statusColor = when (status) {
            "চলমান" -> AppColors.green
            "আবেদন আসন্ন" -> AppColors.orange
            else -> AppColors.muted
        }
        meta.addView(UiKit.text(context, status, 9f, statusColor, true).apply {
            setPadding(7, 4, 7, 4)
            background = UiKit.rounded(if (status == "চলমান") AppColors.greenLight else AppColors.orangeLight, 9,
                if (status == "চলমান") AppColors.greenLight else AppColors.orangeLight)
        })
        meta.addView(UiKit.text(context, job.source, 9f, AppColors.muted).apply {
            setPadding(7, 0, 0, 0)
        })
        card.addView(meta)
        UiKit.addGap(card, 5)
        val dates = when {
            job.startDate != null && job.endDate != null ->
                "আবেদন: ${LiveJobRepository.formatDate(job.startDate)} — ${LiveJobRepository.formatDate(job.endDate)}"
            job.endDate != null -> "শেষ তারিখ: ${LiveJobRepository.formatDate(job.endDate)}"
            else -> "আবেদনের তারিখ: তথ্য পাওয়া যায়নি"
        }
        card.addView(UiKit.text(context, dates, 9.5f, AppColors.ink))
        card.addView(UiKit.text(context, "মূল বিজ্ঞপ্তি / আবেদন  ↗", 10f, AppColors.green, true).apply {
            gravity = Gravity.END
            setPadding(0, 7, 0, 0)
            setOnClickListener {
                try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.applyUrl))) }
                catch (_: Exception) { Toast.makeText(context, "লিংক খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show() }
            }
        })
        return card
    }

    private fun refreshJobs() {
        if (loading) return
        loading = true
        if (::refreshLabel.isInitialized) refreshLabel.text = "লোড হচ্ছে…"
        updateResults()
        executor.execute {
            val result = try { LiveJobRepository.fetchAll() }
            catch (_: Exception) { emptyList<LiveJob>() to listOf("সব উৎস") }
            main.post {
                jobs = result.first
                sourceErrors = result.second
                loading = false
                if (::refreshLabel.isInitialized) refreshLabel.text = "↻ রিফ্রেশ"
                updateResults()
            }
        }
    }
}
