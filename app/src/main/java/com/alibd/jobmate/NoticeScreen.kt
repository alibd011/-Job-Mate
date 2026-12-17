package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class NoticeScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context).apply { setPadding(14, 12, 14, 16) }
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Notices" else "নোটিশ",
            if (english) "Exam and recruitment updates for your saved posts" else "সংরক্ষিত পদের পরীক্ষার ও নিয়োগের আপডেট"
        ))
        UiKit.addGap(page, 10)

        val summary = UiKit.horizontal(context)
        summary.addView(summaryCard(if (english) "0" else "০",
            if (english) "New notices" else "নতুন নোটিশ", AppColors.primary), LinearLayout.LayoutParams(0, 70, 1f))
        summary.addView(View(context), LinearLayout.LayoutParams(8, 1))
        summary.addView(summaryCard(if (english) "0" else "০",
            if (english) "Exam updates" else "পরীক্ষার আপডেট", AppColors.green), LinearLayout.LayoutParams(0, 70, 1f))
        page.addView(summary)
        UiKit.addGap(page, 14)

        page.addView(UiKit.sectionTitle(context,
            if (english) "Recent notices" else "সাম্প্রতিক নোটিশ",
            if (english) "Only exact designation matches are shown" else "শুধু হুবহু পদবির মিল থাকা নোটিশ দেখানো হবে"))
        UiKit.addGap(page, 8)

        val empty = UiKit.card(context, 14).apply { setPadding(14, 14, 14, 14) }
        empty.addView(UiKit.text(context, "♧", 27f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 15)
        }, LinearLayout.LayoutParams(48, 48).apply { gravity = Gravity.CENTER_HORIZONTAL })
        UiKit.addGap(empty, 8)
        empty.addView(UiKit.text(context,
            if (english) "No matching notices yet" else "এখনো কোনো মিলে যাওয়া নোটিশ নেই",
            13f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
        empty.addView(UiKit.text(context,
            if (english) "Notices will appear here when a verified notice source is connected and its post title exactly matches one of your saved jobs."
            else "যাচাইকৃত নোটিশের উৎস যুক্ত হলে এবং নোটিশের পদবির সঙ্গে আপনার সংরক্ষিত চাকরির পদ হুবহু মিললে এখানে দেখাবে।",
            10.5f, AppColors.muted).apply {
            gravity = Gravity.CENTER
            setPadding(4, 6, 4, 0)
        })
        page.addView(empty)
        UiKit.addGap(page, 12)

        val matchInfo = UiKit.horizontal(context).apply {
            setPadding(11, 10, 11, 10)
            background = UiKit.rounded(AppColors.greenLight, 12, AppColors.greenLight)
        }
        matchInfo.addView(UiKit.text(context, "✓", 16f, AppColors.green, true))
        matchInfo.addView(UiKit.text(context,
            if (english) "Strict matching: Assistant Teacher ≠ Assistant Teacher (Pre-school)"
            else "কঠোর মিল: সহকারী শিক্ষক ≠ সহকারী শিক্ষক (প্রি-স্কুল)",
            10f, AppColors.ink).apply { setPadding(8, 0, 0, 0) })
        page.addView(matchInfo)
        UiKit.addGap(page, 12)

        page.addView(UiKit.sectionTitle(context,
            if (english) "Notice types tracked" else "যেসব নোটিশের আপডেট দেখা হবে"))
        UiKit.addGap(page, 7)
        val types = if (english)
            listOf("MCQ / Preliminary", "Written exam", "Practical / Demo", "Viva schedule", "Final result", "Admit card")
        else
            listOf("MCQ / প্রিলিমিনারি", "লিখিত পরীক্ষা", "ব্যবহারিক / ডেমো ক্লাস", "ভাইভার সময়সূচি", "চূড়ান্ত ফলাফল", "প্রবেশপত্র")
        val typeRows = UiKit.vertical(context)
        types.chunked(2).forEach { pair ->
            val row = UiKit.horizontal(context)
            pair.forEach { label ->
                val chip = UiKit.text(context, "•  $label", 10f, AppColors.ink).apply {
                    setPadding(8, 7, 8, 7)
                    background = UiKit.rounded(AppColors.white, 9, AppColors.border)
                }
                row.addView(chip, LinearLayout.LayoutParams(0, -2, 1f))
                if (pair.last() != label) row.addView(View(context), LinearLayout.LayoutParams(6, 1))
            }
            typeRows.addView(row)
            UiKit.addGap(typeRows, 6)
        }
        page.addView(typeRows)
        UiKit.addGap(page, 8)
        page.addView(UiKit.actionRow(context,
            if (english) "Save a job first" else "আগে চাকরি সংরক্ষণ করুন",
            if (english) "Choose the exact designation you want to track" else "যে পদের নোটিশ দেখতে চান সেটি সংরক্ষণ করুন",
            "♡") { nav.openTab(AppTab.JOBS) })

        return UiKit.scroll(context, page)
    }

    private fun summaryCard(number: String, label: String, color: Int): LinearLayout =
        UiKit.vertical(context, AppColors.white).apply {
            setPadding(11, 8, 11, 8)
            background = UiKit.rounded(AppColors.white, 13, AppColors.border)
            addView(UiKit.text(context, number, 19f, color, true))
            addView(UiKit.text(context, label, 9.5f, AppColors.muted))
        }
}
