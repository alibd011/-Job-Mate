package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import android.os.Handler
import android.os.Looper
import java.util.Calendar
import java.util.concurrent.Executors

internal object DeadlineQuickFilter {
    const val TODAY = "today"
    const val THREE_DAYS = "three_days"
    const val ONGOING = "ongoing"
    @Volatile private var pending: String? = null
    fun select(value: String) { pending = value }
    fun consume(): String? = pending.also { pending = null }
}

private data class QuickAccessItem(val title: String, val subtitle: String, val icon: String, val action: () -> Unit)

class HomeScreen(private val context: Context, private val nav: AppNavigator) {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var loadingNotices = false
    private var notices: List<JobNotice> = emptyList()
    private var liveJobs: List<LiveJob> = emptyList()
    private var jobErrors: List<String> = emptyList()
    private var loadingJobs = false
    private var noticeErrors: List<String> = emptyList()
    private lateinit var pageContent: LinearLayout
    private lateinit var swipe: SwipeRefreshLayout
    private var greetingTitle: TextView? = null
    private val autoRefresh = object : Runnable {
        override fun run() {
            if (!loadingNotices) refreshNotices()
            main.postDelayed(this, 30 * 60 * 1000L)
        }
    }

    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 12), UiKit.dp(context, 7), UiKit.dp(context, 12), UiKit.dp(context, 7)) }
        pageContent = page

        val welcome = UiKit.vertical(context).apply {
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 5), UiKit.dp(context, 2), UiKit.dp(context, 7))
        }
        greetingTitle = UiKit.text(context, greeting(english), 20f, AppColors.green, true).apply {
            includeFontPadding = false
            setPadding(0, UiKit.dp(context, 2), 0, UiKit.dp(context, 2))
        }
        welcome.addView(greetingTitle)
        welcome.addView(UiKit.text(
            context,
            if (english) "Welcome to your job preparation companion" else "আপনার চাকরির প্রস্তুতির সঙ্গী Job Mate-এ স্বাগতম",
            10.5f, AppColors.muted
        ))
        page.addView(welcome)
        UiKit.addGap(page, 9)

        page.addView(UiKit.text(context, if (english) "Quick Access" else "দ্রুত সেবা", 16f, AppColors.ink, true))
        UiKit.addGap(page, 7)

        val tiles = UiKit.vertical(context)
        val items = listOf(
            QuickAccessItem(if (english) "Image, PDF & Text Tools" else "ছবি, PDF ও টেক্সট টুলস", if (english) "Resize · Convert · Compress · Edit" else "সাইজ · কনভার্ট · কমপ্রেস · এডিট", "▧") { nav.openTools() },
            QuickAccessItem(if (english) "CV / Resume" else "CV / রিজিউম", if (english) "Create · Edit · Download" else "তৈরি · সম্পাদনা · ডাউনলোড", "▤") { nav.openCvResume() },
            QuickAccessItem(if (english) "Job Preparation" else "চাকরির প্রস্তুতি", if (english) "MCQ · Model Test · Questions" else "MCQ · মডেল টেস্ট · প্রশ্ন", "✓") { nav.openJobPreparation() },
            QuickAccessItem(if (english) "Job Reminders" else "চাকরির রিমাইন্ডার", if (english) "Deadline · Fee · Admit · Exam" else "শেষ তারিখ · ফি · প্রবেশপত্র · পরীক্ষা", "◷") { nav.openReminders() },
            QuickAccessItem(if (english) "Language Tools" else "ভাষার টুলস", if (english) "Dictionary · Translate · Grammar" else "অভিধান · অনুবাদ · ব্যাকরণ", "文") { nav.openLanguageTools() },
            QuickAccessItem(if (english) "Study & Learning" else "পড়াশোনা ও শেখা", if (english) "Books · Notes · GK · Learning" else "বই · নোট · সাধারণ জ্ঞান · শেখা", "▥") { nav.openStudyLearning() }
        )
        items.chunked(2).forEach { pair ->
            val row = UiKit.horizontal(context)
            pair.forEachIndexed { index, item ->
                row.addView(quickTile(item.title, item.subtitle, item.icon, item.action),
                    LinearLayout.LayoutParams(0, -2, 1f))
                if (index == 0) row.addView(View(context), LinearLayout.LayoutParams(UiKit.dp(context, 8), 1))
            }
            if (pair.size == 1) row.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
            tiles.addView(row)
            UiKit.addGap(tiles, 4)
        }
        page.addView(tiles)
        UiKit.addGap(page, 9)

        page.addView(UiKit.text(context, if (english) "Deadline Tracker" else "আবেদনের শেষ সময়", 14f, AppColors.ink, true))
        UiKit.addGap(page, 6)
        val deadlineSummary = UiKit.horizontal(context).apply { tag = "home_deadline_summary" }
        page.addView(deadlineSummary)
        renderDeadlineSummary()
        UiKit.addGap(page, 9)

        val jobsHeading = UiKit.horizontal(context)
        jobsHeading.addView(UiKit.text(context,
            if (english) "Latest Job Circulars" else "সর্বশেষ চাকরির সার্কুলার",
            15f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        jobsHeading.addView(UiKit.text(context, if (english) "See all  →" else "সব দেখুন  →", 10.5f, AppColors.green, true).apply {
            setOnClickListener { nav.openTab(AppTab.JOBS) }
        })
        page.addView(jobsHeading)
        UiKit.addGap(page, 7)

        val jobsBlock = UiKit.vertical(context).apply { tag = "home_live_jobs" }
        page.addView(jobsBlock)
        renderHomeJobs()
        UiKit.addGap(page, 5)

        val noticeRow = UiKit.horizontal(context)
        noticeRow.addView(UiKit.text(context, if (english) "Latest Matching Notices" else "সর্বশেষ মিলে যাওয়া নোটিশ", 14f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        noticeRow.addView(UiKit.text(context, if (english) "See all  →" else "সব দেখুন  →", 10.5f, AppColors.green, true).apply {
            setOnClickListener { nav.openTab(AppTab.NOTICE) }
        })
        page.addView(noticeRow)
        UiKit.addGap(page, 4)
        renderNotices()

        swipe = SwipeRefreshLayout(context).apply {
            setColorSchemeColors(AppColors.green)
            setOnRefreshListener {
                greetingTitle?.text = greeting(AppPreferences.isEnglish(context))
                refreshNotices()
                refreshHomeJobs(force = true)
            }
            val homeScroll = UiKit.scroll(context, page).apply {
                isFocusable = false
                isFocusableInTouchMode = false
            }
            addView(homeScroll)
            post { homeScroll.scrollTo(0, 0) }
            // Check the actual ScrollView position. The LinearLayout page itself
            // cannot report vertical scroll offset, which caused refresh gestures
            // to trigger while the greeting/header was already scrolled away.
            setOnChildScrollUpCallback { _, _ -> homeScroll.canScrollVertically(-1) }
            addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {
                    main.removeCallbacks(autoRefresh)
                    main.postDelayed(autoRefresh, 30 * 60 * 1000L)
                }
                override fun onViewDetachedFromWindow(v: View) {
                    main.removeCallbacks(autoRefresh)
                    executor.shutdownNow()
                }
            })
        }
        refreshNotices()
        refreshHomeJobs()
        return swipe
    }

    private fun renderHomeJobs() {
        if (!::pageContent.isInitialized) return
        val english = AppPreferences.isEnglish(context)
        val block = pageContent.findViewWithTag<LinearLayout>("home_live_jobs") ?: return
        block.removeAllViews()
        renderDeadlineSummary()
        val now = System.currentTimeMillis()
        val activePosts = liveJobs.filter { job ->
            val applicationStarted = job.startDate == null || job.startDate <= now
            val deadlineNotPassed = job.endDate == null || job.endDate >= now
            applicationStarted && deadlineNotPassed && (job.isLive || !job.verifiedDates)
        }
        val active = activePosts.groupBy { job ->
            if (job.source.contains("teletalk", true)) {
                "teletalk|${job.organization.trim().lowercase()}|${job.startDate ?: 0L}|${job.endDate ?: 0L}"
            } else "url|${job.url.trim().lowercase()}"
        }.values.map { group -> group.distinctBy { it.title.trim().lowercase() } }
            .sortedBy { group -> group.firstOrNull()?.endDate ?: Long.MAX_VALUE }.take(2)
        if (active.isEmpty()) {
            val empty = UiKit.card(context, 12)
            empty.addView(UiKit.text(context,
                if (loadingJobs) { if (english) "Loading current job circulars…" else "চলমান চাকরির সার্কুলার লোড হচ্ছে…" }
                else { if (english) "No confirmed ongoing circulars found" else "এখন নিশ্চিতভাবে চলমান কোনো সার্কুলার পাওয়া যায়নি" },
                11.5f, AppColors.ink, true))
            empty.addView(UiKit.text(context,
                if (english) "Open Jobs to see all available listings." else "সব পাওয়া সার্কুলার দেখতে চাকরি পেজে যান।",
                9.5f, AppColors.muted))
            block.addView(empty)
            return
        }
        active.forEach { posts ->
            val job = posts.first()
            val card = UiKit.card(context, 12).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(UiKit.dp(context, 11), UiKit.dp(context, 10), UiKit.dp(context, 9), UiKit.dp(context, 10))
            }
            val info = UiKit.vertical(context)
            val heading = if (posts.size > 1) "${job.organization} — নিয়োগ বিজ্ঞপ্তি" else job.title
            info.addView(UiKit.text(context, heading, 11.5f, AppColors.ink, true).apply { maxLines = 2 })
            UiKit.addGap(info, 3)
            info.addView(UiKit.text(context, job.organization, 9.5f, AppColors.muted))
            UiKit.addGap(info, 3)
            info.addView(UiKit.text(context, "মোট ${posts.size}টি পদ/পোস্ট", 9f, AppColors.green, true))
            UiKit.addGap(info, 4)
            info.addView(UiKit.text(context,
                if (job.endDate != null) (if (english) "Deadline: " else "শেষ তারিখ: ") + LiveJobRepository.formatDate(job.endDate)
                else if (english) "Deadline not available" else "শেষ তারিখ: তথ্য পাওয়া যায়নি",
                9f, AppColors.muted))
            card.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            val apply = UiKit.text(context, "Details &\\nApply ➜", 9.5f, AppColors.white, true).apply {
                gravity = Gravity.CENTER
                minimumHeight = UiKit.dp(context, 48)
                minWidth = UiKit.dp(context, 88)
                setPadding(UiKit.dp(context, 5), UiKit.dp(context, 7), UiKit.dp(context, 5), UiKit.dp(context, 7))
                background = UiKit.rounded(AppColors.green, UiKit.dp(context, 10), AppColors.green)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val target = job.applyUrl.takeIf { it.startsWith("http") } ?: job.url
                    try { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(target))) } catch (_: Exception) { }
                }
            }
            card.addView(apply, LinearLayout.LayoutParams(UiKit.dp(context, 92), -2).apply { leftMargin = UiKit.dp(context, 8) })
            block.addView(card)
            UiKit.addGap(block, 6)
        }
    }

    private fun renderDeadlineSummary() {
        if (!::pageContent.isInitialized) return
        val english = AppPreferences.isEnglish(context)
        val row = pageContent.findViewWithTag<LinearLayout>("home_deadline_summary") ?: return
        row.removeAllViews()
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply { timeInMillis = now }
        val startToday = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endToday = startToday + 24L * 60 * 60 * 1000 - 1
        val endThreeDays = startToday + 3L * 24 * 60 * 60 * 1000 - 1
        val valid = liveJobs.distinctBy { it.url }
        val today = valid.count { it.verifiedDates && it.endDate != null && it.endDate in now..endToday }
        val soon = valid.count { it.verifiedDates && it.endDate != null && it.endDate > endToday && it.endDate <= endThreeDays }
        val ongoing = valid.count { it.verifiedDates && it.isLive && it.endDate != null && it.endDate >= now && (it.startDate == null || it.startDate <= now) }
        val values = listOf(
            Triple(if (english) "Ends today" else "আজ শেষ", today, AppColors.orange),
            Triple(if (english) "Within 3 days" else "৩ দিনের মধ্যে", soon, AppColors.green),
            Triple(if (english) "Ongoing" else "চলমান", ongoing, AppColors.ink)
        )
        values.forEachIndexed { index, item ->
            val tile = UiKit.vertical(context, AppColors.white).apply {
                setPadding(UiKit.dp(context, 9), UiKit.dp(context, 9), UiKit.dp(context, 7), UiKit.dp(context, 9))
                background = UiKit.rounded(AppColors.white, UiKit.dp(context, 12), AppColors.border)
                elevation = UiKit.dp(context, 1).toFloat()
            }
            tile.addView(UiKit.text(context, item.first, 9.5f, AppColors.muted, true).apply { maxLines = 1 })
            tile.addView(UiKit.text(context, item.second.toString(), 21f, item.third, true))
            tile.isClickable = true
            tile.isFocusable = true
            tile.setOnClickListener {
                DeadlineQuickFilter.select(when (index) {
                    0 -> DeadlineQuickFilter.TODAY
                    1 -> DeadlineQuickFilter.THREE_DAYS
                    else -> DeadlineQuickFilter.ONGOING
                })
                nav.openTab(AppTab.JOBS)
            }
            row.addView(tile, LinearLayout.LayoutParams(0, -2, 1f).apply {
                if (index > 0) leftMargin = UiKit.dp(context, 6)
            })
        }
    }

    private fun refreshHomeJobs(force: Boolean = false) {
        val cached = LiveJobRepository.getCached(context)
        liveJobs = cached.first
        jobErrors = cached.second
        loadingJobs = liveJobs.isEmpty()
        renderHomeJobs()

        // Home and Jobs share one persistent cache and one in-flight refresh.
        LiveJobRepository.refreshCached(context, force = force) { result ->
            if (!::pageContent.isInitialized || !pageContent.isAttachedToWindow) return@refreshCached
            liveJobs = result.first
            jobErrors = result.second
            loadingJobs = false
            renderHomeJobs()
        }
    }

    private fun greeting(english: Boolean): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 5 -> if (english) "Good night!" else "শুভ রাত্রি!"
            hour < 12 -> if (english) "Good morning!" else "শুভ সকাল!"
            hour < 17 -> if (english) "Good afternoon!" else "শুভ দুপুর!"
            hour < 20 -> if (english) "Good evening!" else "শুভ সন্ধ্যা!"
            else -> if (english) "Good night!" else "শুভ রাত্রি!"
        }
    }

    private fun renderNotices() {
        if (!::pageContent.isInitialized) return
        val english = AppPreferences.isEnglish(context)
        val old = pageContent.findViewWithTag<LinearLayout>("home_notice_content")
        val oldIndex = old?.let { pageContent.indexOfChild(it) } ?: pageContent.childCount
        if (old != null) pageContent.removeView(old)
        val block = UiKit.vertical(context).apply { tag = "home_notice_content" }
        val saved = SavedPostStore.all(context)
        val matched = NoticeRepository.matching(notices, saved).take(1)
        if (matched.isEmpty()) {
            val empty = UiKit.card(context, 11)
            val title = when {
                loadingNotices -> if (english) "Checking official notice boards…" else "সরকারি নোটিশ বোর্ড দেখা হচ্ছে…"
                saved.isEmpty() -> if (english) "Save a job designation to track notices" else "নোটিশ পেতে আগে একটি পদ সংরক্ষণ করুন"
                noticeErrors.size >= 3 -> if (english) "Official sources could not be reached" else "সরকারি নোটিশ সাইটে সংযোগ করা যায়নি"
                else -> if (english) "No matching notice found yet" else "এখনো কোনো মিলে যাওয়া নোটিশ পাওয়া যায়নি"
            }
            empty.addView(UiKit.text(context, title, 11f, AppColors.ink, true))
            empty.addView(UiKit.text(context,
                if (english) "Only exact saved-designation matches are displayed. Pull down to refresh." else "শুধু সংরক্ষিত পদের হুবহু মিল দেখানো হয়। নতুন করে খুঁজতে নিচে টানুন।",
                9.5f, AppColors.muted))
            block.addView(empty)
        } else {
            matched.forEach { notice ->
                val card = UiKit.card(context, 11).apply { setPadding(UiKit.dp(context, 11), UiKit.dp(context, 10), UiKit.dp(context, 11), UiKit.dp(context, 10)) }
                card.addView(UiKit.text(context, notice.title, 10.5f, AppColors.ink, true))
                UiKit.addGap(card, 4)
                val meta = UiKit.horizontal(context)
                meta.addView(UiKit.text(context, notice.category, 9f, AppColors.green, true),
                    LinearLayout.LayoutParams(0, -2, 1f))
                meta.addView(UiKit.text(context, notice.date.ifBlank { notice.source }, 8.5f, AppColors.muted))
                card.addView(meta)
                card.addView(UiKit.text(context, if (english) "View notice  ›" else "নোটিশ দেখুন  ›", 9.5f, AppColors.green, true).apply {
                    gravity = Gravity.END
                    setPadding(0, UiKit.dp(context, 5), 0, 0)
                    setOnClickListener {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(notice.url))) } catch (_: Exception) { }
                    }
                })
                block.addView(card)
                UiKit.addGap(block, 6)
            }
        }
        pageContent.addView(block, oldIndex.coerceIn(0, pageContent.childCount))
    }

    private fun refreshNotices() {
        if (loadingNotices) return
        loadingNotices = true
        if (::swipe.isInitialized) swipe.isRefreshing = true
        renderNotices()
        executor.execute {
            val result = try { NoticeRepository.fetchAll() } catch (_: Exception) { emptyList<JobNotice>() to listOf("all") }
            main.post {
                if (executor.isShutdown) return@post
                notices = result.first
                noticeErrors = result.second
                loadingNotices = false
                if (::swipe.isInitialized) swipe.isRefreshing = false
                renderNotices()
            }
        }
    }

    private fun quickTile(title: String, subtitle: String, icon: String, click: () -> Unit): LinearLayout =
        UiKit.vertical(context, AppColors.white).apply {
            orientation = LinearLayout.VERTICAL
            minimumHeight = UiKit.dp(context, 74)
            setPadding(UiKit.dp(context, 9), UiKit.dp(context, 8), UiKit.dp(context, 8), UiKit.dp(context, 8))
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 15), AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
            val top = UiKit.horizontal(context)
            top.addView(UiKit.text(context, icon, 18f, AppColors.green, true).apply {
                gravity = Gravity.CENTER
                background = UiKit.rounded(AppColors.greenLight, UiKit.dp(context, 8), AppColors.greenLight)
            }, LinearLayout.LayoutParams(UiKit.dp(context, 30), UiKit.dp(context, 30)))
            top.addView(UiKit.text(context, title, 12f, AppColors.ink, true).apply {
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(6, 0, 0, 0)
            }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(top)
            addView(UiKit.text(context, subtitle, 8.5f, AppColors.muted).apply {
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(0, 3, 0, 0)
            })
        }
}