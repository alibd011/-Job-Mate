package com.alibd.jobmate

import android.content.Context
import android.view.View
import android.widget.LinearLayout

class HomeScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.text(context, "স্বাগতম JobMate-এ", 23f, AppColors.ink, true))
        page.addView(UiKit.text(context, "আপনার পছন্দের চাকরি খুঁজে নিন সহজেই", 13f, AppColors.muted))
        UiKit.addGap(page, 18)
        val hero = UiKit.card(context, 20).apply { background = UiKit.rounded(AppColors.primary, 20) }
        hero.addView(UiKit.text(context, "আপনার পরবর্তী ক্যারিয়ার
শুরু হোক এখান থেকেই", 22f, AppColors.white, true))
        hero.addView(UiKit.text(context, "চাকরির প্রস্তুতি, আবেদন ও নোটিশ—সব এক জায়গায়।", 12f, 0xFFE9E4FF.toInt()))
        UiKit.addGap(hero, 14)
        hero.addView(UiKit.text(context, "চাকরি দেখুন  →", 14f, AppColors.white, true).apply {
            setPadding(12, 10, 12, 10)
            background = UiKit.rounded(0x334FFFFFF, 12)
            setOnClickListener { nav.openTab(AppTab.JOBS) }
        })
        page.addView(hero)
        UiKit.addGap(page, 18)
        page.addView(UiKit.sectionTitle(context, "দ্রুত প্রবেশ", "প্রয়োজনীয় অংশে এক ট্যাপে যান"))
        UiKit.addGap(page, 10)
        page.addView(UiKit.actionRow(context, "চাকরির সার্কুলার", "নতুন নিয়োগ বিজ্ঞপ্তি দেখুন", "▤") { nav.openTab(AppTab.JOBS) })
        UiKit.addGap(page, 9)
        page.addView(UiKit.actionRow(context, "সংরক্ষিত চাকরি", "আপনার পছন্দের চাকরি", "♡") { nav.openTab(AppTab.SAVED) })
        UiKit.addGap(page, 9)
        page.addView(UiKit.actionRow(context, "নোটিশ", "পরীক্ষা ও নিয়োগের আপডেট", "♧") { nav.openTab(AppTab.NOTICE) })
        UiKit.addGap(page, 18)
        page.addView(UiKit.sectionTitle(context, "আপনার প্রস্তুতি", "প্রোফাইল সম্পূর্ণ রাখুন"))
        UiKit.addGap(page, 10)
        val profile = UiKit.card(context)
        profile.addView(UiKit.text(context, "প্রোফাইল সম্পন্ন করুন", 15f, AppColors.ink, true))
        profile.addView(UiKit.text(context, "ব্যক্তিগত তথ্য ও শিক্ষাগত যোগ্যতা যোগ করলে আবেদন করা সহজ হবে।", 12f, AppColors.muted))
        UiKit.addGap(profile, 10)
        profile.addView(UiKit.text(context, "প্রোফাইল খুলুন  →", 13f, AppColors.primary, true).apply {
            setOnClickListener { nav.openTab(AppTab.PROFILE) }
        })
        page.addView(profile)
        return UiKit.scroll(context, page)
    }
}
