package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

private data class QuickAccessItem(val title: String, val subtitle: String, val icon: String, val action: () -> Unit)

class HomeScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(14, 12, 14, 14) }

        val welcome = UiKit.card(context, 14).apply {
            background = UiKit.rounded(AppColors.greenLight, 16, AppColors.greenLight)
        }
        welcome.addView(UiKit.text(context, "স্বাগতম JobMate-এ", 18f, AppColors.ink, true))
        welcome.addView(UiKit.text(context, "আপনার চাকরি ও শেখার যাত্রা শুরু করুন", 10.5f, AppColors.muted))
        page.addView(welcome)
        UiKit.addGap(page, 12)

        page.addView(UiKit.text(context, "Quick Access", 16f, AppColors.ink, true))
        UiKit.addGap(page, 7)

        val tiles = UiKit.vertical(context)
        val items = listOf(
            QuickAccessItem("Image, PDF & Text Tools", "Resize · Convert · Compress · Edit", "▧") { nav.openTools() },
            QuickAccessItem("CV / Resume", "Create · Edit · Download", "▤") { nav.openCvResume() },
            QuickAccessItem("Job Preparation", "MCQ · Model Test · Previous Questions", "✓") { nav.openJobPreparation() },
            QuickAccessItem("Job Reminders", "Deadline · Fee · Admit · Exam", "◷") { nav.openReminders() },
            QuickAccessItem("Language Tools", "Dictionary · Translate · Grammar", "文") { nav.openLanguageTools() },
            QuickAccessItem("Study & Learning", "Books · Notes · GK · Daily Learning", "▥") { nav.openStudyLearning() },
            QuickAccessItem("আয়-ব্যয়ের হিসাব", "দৈনিক খরচ · আয় · আবেদন ফি", "৳") { nav.openFinance() }
        )
        items.chunked(2).forEach { pair ->
            val row = UiKit.horizontal(context)
            pair.forEachIndexed { index, item ->
                row.addView(quickTile(item.title, item.subtitle, item.icon, item.action),
                    LinearLayout.LayoutParams(0, 68, 1f))
                if (index == 0) row.addView(View(context), LinearLayout.LayoutParams(8, 1))
            }
            if (pair.size == 1) row.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
            tiles.addView(row)
            UiKit.addGap(tiles, 7)
        }
        page.addView(tiles)
        UiKit.addGap(page, 8)

        val jobsHeading = UiKit.horizontal(context)
        jobsHeading.addView(UiKit.text(context, "সর্বশেষ চাকরির সার্কুলার", 15f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        jobsHeading.addView(UiKit.text(context, "সব দেখুন  →", 10.5f, AppColors.green, true).apply {
            setOnClickListener { nav.openTab(AppTab.JOBS) }
        })
        page.addView(jobsHeading)
        UiKit.addGap(page, 7)

        val emptyJobs = UiKit.card(context, 12)
        emptyJobs.addView(UiKit.text(context, "নতুন সার্কুলার এখানে দেখা যাবে", 12f, AppColors.ink, true))
        emptyJobs.addView(UiKit.text(context, "চাকরির তালিকা দেখতে সব চাকরি খুলুন।", 10f, AppColors.muted))
        emptyJobs.addView(UiKit.text(context, "সব চাকরি দেখুন  →", 10.5f, AppColors.green, true).apply {
            setPadding(0, 6, 0, 0)
            setOnClickListener { nav.openTab(AppTab.JOBS) }
        })
        page.addView(emptyJobs)
        UiKit.addGap(page, 10)

        val noticeRow = UiKit.horizontal(context)
        noticeRow.addView(UiKit.text(context, "সর্বশেষ নোটিশ", 14f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        noticeRow.addView(UiKit.text(context, "সব দেখুন  →", 10.5f, AppColors.green, true).apply {
            setOnClickListener { nav.openTab(AppTab.NOTICE) }
        })
        page.addView(noticeRow)
        UiKit.addGap(page, 6)
        val notice = UiKit.card(context, 11)
        notice.addView(UiKit.text(context, "আপনার চাকরির নোটিশ আপডেট এখানে দেখাবে।", 10.5f, AppColors.muted))
        page.addView(notice)

        return UiKit.scroll(context, page)
    }

    private fun quickTile(title: String, subtitle: String, icon: String, click: () -> Unit): LinearLayout =
        UiKit.vertical(context, AppColors.white).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(9, 7, 7, 6)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
            val top = UiKit.horizontal(context)
            top.addView(UiKit.text(context, icon, 15f, AppColors.green, true).apply {
                gravity = Gravity.CENTER
                background = UiKit.rounded(AppColors.greenLight, 8, AppColors.greenLight)
            }, LinearLayout.LayoutParams(25, 25))
            top.addView(UiKit.text(context, title, 10.5f, AppColors.ink, true).apply {
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(6, 0, 0, 0)
            }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(top)
            addView(UiKit.text(context, subtitle, 8.5f, AppColors.muted).apply {
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(0, 4, 0, 0)
            })
        }
}
