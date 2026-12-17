package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

class HomeScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.text(context, "স্বাগতম JobMate-এ", 23f, AppColors.ink, true))
        page.addView(UiKit.text(context, "আপনার ক্যারিয়ারের পরবর্তী ধাপ শুরু করুন", 12f, AppColors.muted))
        UiKit.addGap(page, 16)

        val hero = UiKit.card(context, 20).apply {
            background = UiKit.rounded(AppColors.primary, 20)
        }
        hero.addView(UiKit.text(context, "আপনার পরবর্তী ক্যারিয়ার\nশুরু হোক এখান থেকেই", 22f, AppColors.white, true))
        hero.addView(UiKit.text(context, "চাকরির প্রস্তুতি, আবেদন ও নোটিশ—সব এক জায়গায়।", 11f, 0xFFE9E4FF.toInt()))
        UiKit.addGap(hero, 14)
        hero.addView(UiKit.text(context, "চাকরি খুঁজুন  →", 13f, AppColors.white, true).apply {
            setPadding(13, 10, 13, 10)
            background = UiKit.rounded(0x334F39B3, 12)
            setOnClickListener { nav.openTab(AppTab.JOBS) }
        })
        page.addView(hero)
        UiKit.addGap(page, 16)

        val stats = UiKit.horizontal(context)
        stats.addView(statCard("০", "সংরক্ষিত চাকরি", AppColors.primaryLight, AppColors.primary), LinearLayout.LayoutParams(0, 84, 1f))
        stats.addView(View(context), LinearLayout.LayoutParams(8, 1))
        stats.addView(statCard("০", "নতুন নোটিশ", AppColors.greenLight, AppColors.green), LinearLayout.LayoutParams(0, 84, 1f))
        stats.addView(View(context), LinearLayout.LayoutParams(8, 1))
        stats.addView(statCard("০", "রিমাইন্ডার", AppColors.orangeLight, AppColors.orange), LinearLayout.LayoutParams(0, 84, 1f))
        page.addView(stats)
        UiKit.addGap(page, 18)

        page.addView(UiKit.sectionTitle(context, "দ্রুত প্রবেশ", "প্রয়োজনীয় অংশে এক ট্যাপে যান"))
        UiKit.addGap(page, 10)
        page.addView(UiKit.actionRow(context, "চাকরির সার্কুলার", "নতুন নিয়োগ বিজ্ঞপ্তি খুঁজুন", "▤") { nav.openTab(AppTab.JOBS) })
        UiKit.addGap(page, 9)
        page.addView(UiKit.actionRow(context, "সংরক্ষিত চাকরি ও আবেদন", "আপনার পছন্দের চাকরি গুছিয়ে রাখুন", "♡") { nav.openTab(AppTab.SAVED) })
        UiKit.addGap(page, 9)
        page.addView(UiKit.actionRow(context, "রিমাইন্ডার", "আবেদন, ফি ও পরীক্ষার তারিখ মনে রাখুন", "◷") { nav.openReminders() })
        UiKit.addGap(page, 9)
        page.addView(UiKit.actionRow(context, "নোটিশ", "পরীক্ষা ও নিয়োগের আপডেট দেখুন", "♧") { nav.openTab(AppTab.NOTICE) })
        UiKit.addGap(page, 18)

        page.addView(UiKit.sectionTitle(context, "সর্বশেষ আপডেট", "আপনার চাকরির গুরুত্বপূর্ণ খবর"))
        UiKit.addGap(page, 10)
        val notice = UiKit.card(context, 15)
        val noticeRow = UiKit.horizontal(context)
        noticeRow.addView(UiKit.text(context, "♧", 22f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 12)
        }, LinearLayout.LayoutParams(42, 42))
        val noticeText = UiKit.vertical(context).apply { setPadding(10, 0, 0, 0) }
        noticeText.addView(UiKit.text(context, "নতুন নোটিশ", 13f, AppColors.ink, true))
        noticeText.addView(UiKit.text(context, "এখনো কোনো নোটিশ পাওয়া যায়নি", 10f, AppColors.muted))
        noticeRow.addView(noticeText, LinearLayout.LayoutParams(0, -2, 1f))
        notice.addView(noticeRow)
        UiKit.addGap(notice, 10)
        notice.addView(UiKit.text(context, "সব নোটিশ দেখুন  →", 11f, AppColors.primary, true).apply {
            setOnClickListener { nav.openTab(AppTab.NOTICE) }
        })
        page.addView(notice)
        UiKit.addGap(page, 18)

        page.addView(UiKit.sectionTitle(context, "আপনার প্রস্তুতি", "প্রোফাইল সম্পূর্ণ রাখুন"))
        UiKit.addGap(page, 10)
        val profile = UiKit.card(context)
        profile.addView(UiKit.text(context, "প্রোফাইল সম্পন্ন করুন", 15f, AppColors.ink, true))
        profile.addView(UiKit.text(context, "ব্যক্তিগত তথ্য ও শিক্ষাগত যোগ্যতা যোগ করলে আবেদন করা সহজ হবে।", 11f, AppColors.muted))
        UiKit.addGap(profile, 10)
        profile.addView(UiKit.text(context, "প্রোফাইল খুলুন  →", 12f, AppColors.primary, true).apply {
            setOnClickListener { nav.openTab(AppTab.PROFILE) }
        })
        page.addView(profile)
        return UiKit.scroll(context, page)
    }

    private fun statCard(number: String, label: String, background: Int, foreground: Int): LinearLayout =
        UiKit.vertical(context, AppColors.white).apply {
            setPadding(11, 9, 8, 8)
            this.background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            addView(UiKit.text(context, number, 20f, foreground, true))
            addView(UiKit.text(context, label, 9f, AppColors.muted))
        }
}
