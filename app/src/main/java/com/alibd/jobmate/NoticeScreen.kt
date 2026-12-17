package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

class NoticeScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "নোটিশ", "আপনার পরীক্ষার ও নিয়োগের গুরুত্বপূর্ণ আপডেট"))
        UiKit.addGap(page, 14)

        val summary = UiKit.horizontal(context)
        summary.addView(summaryCard("০", "নতুন নোটিশ", AppColors.primaryLight, AppColors.primary), LinearLayout.LayoutParams(0, 86, 1f))
        summary.addView(View(context), LinearLayout.LayoutParams(9, 1))
        summary.addView(summaryCard("০", "পরীক্ষার আপডেট", AppColors.greenLight, AppColors.green), LinearLayout.LayoutParams(0, 86, 1f))
        page.addView(summary)
        UiKit.addGap(page, 18)

        page.addView(UiKit.sectionTitle(context, "সাম্প্রতিক নোটিশ", "সংরক্ষিত চাকরির সঙ্গে মিল থাকা নোটিশ"))
        UiKit.addGap(page, 10)
        val empty = UiKit.card(context, 20)
        empty.addView(UiKit.text(context, "♧", 32f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 18)
        }, LinearLayout.LayoutParams(60, 60).apply { gravity = Gravity.CENTER_HORIZONTAL })
        UiKit.addGap(empty, 12)
        empty.addView(UiKit.text(context, "এখনো কোনো নতুন নোটিশ নেই", 15f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
        empty.addView(UiKit.text(context, "আপনার সংরক্ষিত পদের পরীক্ষার সময়সূচি, প্রবেশপত্র, ফলাফল ও ভাইভার আপডেট এখানে দেখা যাবে।",
            11f, AppColors.muted).apply { gravity = Gravity.CENTER; setPadding(3, 7, 3, 0) })
        page.addView(empty)
        UiKit.addGap(page, 16)

        val tip = UiKit.horizontal(context).apply {
            setPadding(13, 12, 13, 12)
            background = UiKit.rounded(AppColors.orangeLight, 14, AppColors.orangeLight)
        }
        tip.addView(UiKit.text(context, "ⓘ", 20f, AppColors.orange, true))
        tip.addView(UiKit.text(context, "নোটিশের সঠিক মিল পেতে আগে চাকরি সংরক্ষণ করুন।", 11f, AppColors.ink).apply {
            setPadding(9, 0, 0, 0)
        })
        page.addView(tip)
        UiKit.addGap(page, 12)
        page.addView(UiKit.actionRow(context, "চাকরি সংরক্ষণ করুন", "আপনার পছন্দের পদ নির্বাচন করুন", "♡") { nav.openTab(AppTab.JOBS) })
        return UiKit.scroll(context, page)
    }

    private fun summaryCard(number: String, label: String, bg: Int, fg: Int): LinearLayout =
        UiKit.vertical(context, AppColors.white).apply {
            setPadding(12, 10, 12, 10)
            background = UiKit.rounded(AppColors.white, 15, AppColors.border)
            addView(UiKit.text(context, number, 21f, fg, true))
            addView(UiKit.text(context, label, 10f, AppColors.muted))
        }
}
