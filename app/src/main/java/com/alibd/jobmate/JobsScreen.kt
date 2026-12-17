package com.alibd.jobmate

import android.content.Context
import android.view.View
import android.widget.LinearLayout

class JobsScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "চাকরির সার্কুলার", "সরকারি, ব্যাংক ও অন্যান্য নিয়োগ"))
        UiKit.addGap(page, 14)
        val search = UiKit.card(context, 12)
        search.addView(UiKit.text(context, "⌕   পদ বা প্রতিষ্ঠানের নাম লিখে খুঁজুন", 13f, AppColors.muted))
        page.addView(search)
        UiKit.addGap(page, 12)
        val info = UiKit.card(context)
        info.addView(UiKit.text(context, "সার্কুলার যুক্ত করার প্রস্তুতি চলছে", 15f, AppColors.ink, true))
        info.addView(UiKit.text(context, "এই সংস্করণে UI তৈরি করা হচ্ছে। Firebase বা ওয়েবসাইট থেকে চাকরি সংগ্রহ এখনো সংযুক্ত করা হয়নি।", 12f, AppColors.muted))
        page.addView(info)
        UiKit.addGap(page, 12)
        page.addView(UiKit.actionRow(context, "সংরক্ষিত চাকরি", "পরে দেখার জন্য রাখা চাকরি", "♡") { nav.openTab(AppTab.SAVED) })
        return UiKit.scroll(context, page)
    }
}
