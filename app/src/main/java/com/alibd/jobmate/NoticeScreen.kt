package com.alibd.jobmate

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import java.util.concurrent.Executors

class NoticeScreen(private val context: Context, private val nav: AppNavigator) {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var notices: List<JobNotice> = emptyList()
    private var sourceErrors: List<String> = emptyList()
    private var loading = false
    private lateinit var content: LinearLayout
    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var noticeCountView: TextView
    private lateinit var sourceCountView: TextView

    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 16)) }
        page.addView(UiKit.sectionTitle(context,
            if (english) "Notices" else "নোটিশ",
            if (english) "Official exam and recruitment updates" else "সরকারি পরীক্ষার ও নিয়োগের আপডেট"))
        UiKit.addGap(page, 10)

        val summary = UiKit.horizontal(context)
        summary.addView(summaryCard(if (english) "0" else "০",
            if (english) "Matching notices" else "মিলে যাওয়া নোটিশ", AppColors.primary, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        summary.addView(View(context), LinearLayout.LayoutParams(UiKit.dp(context, 8), 1))
        summary.addView(summaryCard(if (english) "0" else "০",
            if (english) "Sources online" else "সক্রিয় উৎস", AppColors.green, false),
            LinearLayout.LayoutParams(0, -2, 1f))
        page.addView(summary)
        UiKit.addGap(page, 12)

        val trackedHeader = UiKit.horizontal(context)
        trackedHeader.addView(UiKit.text(context,
            if (english) "Tracked designations" else "সংরক্ষিত পদ", 13f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        trackedHeader.addView(smallAction(if (english) "+ Add" else "+ পদ যোগ") { addDesignation() })
        page.addView(trackedHeader)
        UiKit.addGap(page, 6)
        content = UiKit.vertical(context)
        page.addView(content)
        renderContent()

        val scroll = UiKit.scroll(context, page)
        swipe = SwipeRefreshLayout(context).apply {
            setColorSchemeColors(AppColors.green)
            setOnRefreshListener { refreshNotices() }
            addView(scroll)
        }
        refreshNotices()
        return swipe
    }

    private fun renderContent() {
        if (!::content.isInitialized) return
        content.removeAllViews()
        val english = AppPreferences.isEnglish(context)
        val saved = SavedPostStore.all(context)
        val matchedNotices = NoticeRepository.matching(notices, saved)
        if (::noticeCountView.isInitialized) noticeCountView.text = matchedNotices.size.toString()
        if (::sourceCountView.isInitialized) sourceCountView.text = (3 - sourceErrors.size).coerceAtLeast(0).toString()

        if (saved.isEmpty()) {
            val empty = UiKit.card(context, 12)
            empty.addView(UiKit.text(context,
                if (english) "Add a designation to track notices" else "নোটিশ পেতে আগে পদ সংরক্ষণ করুন",
                11f, AppColors.muted).apply { gravity = Gravity.CENTER })
            content.addView(empty)
        } else {
            saved.forEach { post ->
                val chip = UiKit.horizontal(context).apply {
                    setPadding(UiKit.dp(context, 10), UiKit.dp(context, 8), UiKit.dp(context, 8), UiKit.dp(context, 8))
                    background = UiKit.rounded(AppColors.greenLight, 9, AppColors.greenLight)
                }
                chip.addView(UiKit.text(context, "✓  $post", 10.5f, AppColors.green, true),
                    LinearLayout.LayoutParams(0, -2, 1f))
                chip.addView(UiKit.text(context, "×", 16f, AppColors.muted, true).apply {
                    setOnClickListener {
                        SavedPostStore.remove(context, post)
                        renderContent()
                    }
                })
                content.addView(chip)
                UiKit.addGap(content, 5)
            }
        }
        UiKit.addGap(content, 8)
        content.addView(UiKit.sectionTitle(context,
            if (english) "Matching notices" else "মিলে যাওয়া নোটিশ",
            if (english) "Only exact post-name matches are listed" else "শুধু সংরক্ষিত পদের হুবহু মিল দেখানো হবে"))
        UiKit.addGap(content, 7)

        val matched = matchedNotices
        if (matched.isEmpty()) {
            val empty = UiKit.card(context, 13).apply { setPadding(UiKit.dp(context, 13), UiKit.dp(context, 13), UiKit.dp(context, 13), UiKit.dp(context, 13)) }
            empty.addView(UiKit.text(context, if (loading) "নোটিশ খোঁজা হচ্ছে…" else "এখনো কোনো মিলে যাওয়া নোটিশ পাওয়া যায়নি",
                12f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
            val detail = when {
                saved.isEmpty() -> "পদ সংরক্ষণ করলে সেই পদের নোটিশ খোঁজা হবে।"
                loading -> "BPSC, DPP ও DMLC-এর সরকারি নোটিশ বোর্ড পরীক্ষা করা হচ্ছে।"
                sourceErrors.size == 3 -> "এই মুহূর্তে সরকারি ওয়েবসাইটে সংযোগ করা যায়নি। পরে আবার চেষ্টা করুন।"
                else -> "নতুন নোটিশ পাওয়া গেলে এবং পদবির সঙ্গে হুবহু মিললে এখানে দেখাবে। নিচে টেনে রিফ্রেশ করুন।"
            }
            empty.addView(UiKit.text(context, detail, 10f, AppColors.muted).apply {
                gravity = Gravity.CENTER
                setPadding(4, 6, 4, 0)
            })
            content.addView(empty)
        } else {
            matched.forEach { notice ->
                val card = UiKit.card(context, 12).apply { setPadding(UiKit.dp(context, 11), UiKit.dp(context, 10), UiKit.dp(context, 11), UiKit.dp(context, 10)) }
                card.addView(UiKit.text(context, notice.title, 11.5f, AppColors.ink, true))
                UiKit.addGap(card, 5)
                val meta = UiKit.horizontal(context)
                meta.addView(UiKit.text(context, notice.category, 9.5f, AppColors.green, true),
                    LinearLayout.LayoutParams(0, -2, 1f))
                meta.addView(UiKit.text(context, notice.date.ifBlank { notice.source }, 9f, AppColors.muted))
                card.addView(meta)
                UiKit.addGap(card, 7)
                card.addView(UiKit.text(context, "বিস্তারিত দেখুন  ›", 10.5f, AppColors.primary, true).apply {
                    gravity = Gravity.END
                    setOnClickListener {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(notice.url)))
                        } catch (_: Exception) { }
                    }
                })
                content.addView(card)
                UiKit.addGap(content, 7)
            }
        }
    }

    private fun refreshNotices() {
        if (loading) return
        loading = true
        if (::swipe.isInitialized) swipe.isRefreshing = true
        renderContent()
        executor.execute {
            val result = NoticeRepository.fetchAll()
            main.post {
                notices = result.first
                sourceErrors = result.second
                loading = false
                if (::swipe.isInitialized) swipe.isRefreshing = false
                renderContent()
            }
        }
    }

    private fun addDesignation() {
        val input = EditText(context).apply {
            hint = "যেমন: সহকারী শিক্ষক"
            textSize = 14f
            setSingleLine(true)
        }
        AlertDialog.Builder(context)
            .setTitle("নোটিশ ট্র্যাক করার পদ লিখুন")
            .setMessage("পদের নাম হুবহু লিখুন। যেমন, সহকারী শিক্ষক ও সহকারী শিক্ষক (প্রি-স্কুল) আলাদা হিসেবে গণ্য হবে।")
            .setView(input)
            .setPositiveButton("সংরক্ষণ") { _, _ ->
                val added = SavedPostStore.add(context, input.text.toString())
                android.widget.Toast.makeText(context,
                    if (added) "পদ সংরক্ষণ হয়েছে" else "পদটি খালি বা আগে থেকেই সংরক্ষিত",
                    android.widget.Toast.LENGTH_SHORT).show()
                renderContent()
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun smallAction(label: String, action: () -> Unit): TextView =
        UiKit.text(context, label, 10f, AppColors.primary, true).apply {
            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 8), UiKit.dp(context, 10), UiKit.dp(context, 8))
            background = UiKit.rounded(AppColors.primaryLight, 9)
            setOnClickListener { action() }
        }

    private fun summaryCard(number: String, label: String, color: Int, noticeCount: Boolean): LinearLayout =
        UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 9), UiKit.dp(context, 10), UiKit.dp(context, 9))
            background = UiKit.rounded(AppColors.white, 13, AppColors.border)
            val count = UiKit.text(context, number, 18f, color, true)
            if (noticeCount) noticeCountView = count else sourceCountView = count
            addView(count)
            addView(UiKit.text(context, label, 9f, AppColors.muted))
        }
}
