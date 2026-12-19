package com.alibd.jobmate

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

class NotificationScreen(
    private val context: Context,
    private val openSettings: () -> Unit
) {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var jobs: List<LiveJob> = emptyList()
    private var notices: List<JobNotice> = emptyList()
    private var errors = false
    private var loading = true
    private lateinit var list: LinearLayout

    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 16))
        }
        val header = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(UiKit.text(context, if (english) "Notifications" else "নোটিফিকেশন", 18f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val settings = TextView(context).apply {
            text = "⚙"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(AppColors.green)
            background = UiKit.rounded(AppColors.greenLight, 10)
            contentDescription = if (english) "Notification settings" else "নোটিফিকেশন সেটিংস"
            setOnClickListener { openSettings() }
        }
        header.addView(settings, LinearLayout.LayoutParams(UiKit.dp(context, 42), UiKit.dp(context, 42)))
        page.addView(header)
        UiKit.addGap(page, 10)
        page.addView(UiKit.text(context,
            if (english) "New job circulars and notices matching your saved posts" else "নতুন চাকরির সার্কুলার ও সংরক্ষিত পদের সঙ্গে মেলা নোটিশ",
            10.5f, AppColors.muted))
        UiKit.addGap(page, 12)
        list = UiKit.vertical(context)
        page.addView(list)
        render()
        load()
        return UiKit.scroll(context, page)
    }

    private fun load() {
        executor.execute {
            try {
                val jobResult = LiveJobRepository.fetchAll()
                val noticeResult = NoticeRepository.fetchAll()
                main.post {
                    jobs = jobResult.first
                    notices = NoticeRepository.matching(noticeResult.first, SavedPostStore.all(context))
                    errors = jobResult.second.isNotEmpty() && noticeResult.second.isNotEmpty()
                    loading = false
                    render()
                }
            } catch (_: Exception) {
                main.post { errors = true; loading = false; render() }
            }
        }
    }

    private fun render() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val english = AppPreferences.isEnglish(context)
        val activeJobs = jobs.filter { it.endDate?.let { date -> date >= System.currentTimeMillis() } != false }
            .distinctBy { it.url }.take(20)
        val matchedNotices = notices
        if (activeJobs.isNotEmpty()) {
            list.addView(UiKit.text(context, if (english) "New job circulars" else "চাকরির সার্কুলার", 14f, AppColors.ink, true))
            UiKit.addGap(list, 7)
            activeJobs.forEach { job ->
                val card = UiKit.card(context, 11)
                card.addView(UiKit.text(context, job.title, 12f, AppColors.ink, true))
                UiKit.addGap(card, 4)
                card.addView(UiKit.text(context, job.organization, 10f, AppColors.muted))
                card.addView(UiKit.text(context, if (english) "Open details  ›" else "বিস্তারিত দেখুন  ›", 10f, AppColors.green, true).apply {
                    gravity = Gravity.END
                    setOnClickListener { openUrl(job.applyUrl.ifBlank { job.url }) }
                })
                list.addView(card)
                UiKit.addGap(list, 7)
            }
        }
        if (matchedNotices.isNotEmpty()) {
            UiKit.addGap(list, 8)
            list.addView(UiKit.text(context, if (english) "Matching exam notices" else "মিলে যাওয়া পরীক্ষার নোটিশ", 14f, AppColors.ink, true))
            UiKit.addGap(list, 7)
            matchedNotices.forEach { notice ->
                val card = UiKit.card(context, 11)
                card.addView(UiKit.text(context, notice.title, 12f, AppColors.ink, true))
                UiKit.addGap(card, 4)
                card.addView(UiKit.text(context, notice.category + " • " + notice.date.ifBlank { notice.source }, 10f, AppColors.muted))
                card.addView(UiKit.text(context, if (english) "Open notice  ›" else "নোটিশ খুলুন  ›", 10f, AppColors.green, true).apply {
                    gravity = Gravity.END
                    setOnClickListener { openUrl(notice.url) }
                })
                list.addView(card)
                UiKit.addGap(list, 7)
            }
        }
        if (activeJobs.isEmpty() && matchedNotices.isEmpty()) {
            val card = UiKit.card(context, 12)
            card.addView(UiKit.text(context,
                when {
                    loading -> if (english) "Checking for notifications…" else "নোটিফিকেশন খোঁজা হচ্ছে…"
                    errors -> if (english) "Could not load updates. Try again later." else "আপডেট আনা যায়নি। পরে আবার চেষ্টা করুন।"
                    else -> if (english) "No new notifications right now." else "এই মুহূর্তে নতুন কোনো নোটিফিকেশন নেই।"
                }, 12f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
            list.addView(card)
        }
    }

    private fun openUrl(url: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { }
    }
}
