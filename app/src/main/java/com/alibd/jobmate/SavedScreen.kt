package com.alibd.jobmate

import android.content.Context
import android.view.View

class SavedScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "সংরক্ষিত", "আপনার সংরক্ষিত চাকরি ও আবেদন"))
        UiKit.addGap(page, 14)
        val saved = UiKit.card(context)
        saved.addView(UiKit.text(context, "♡   সংরক্ষিত চাকরি", 16f, AppColors.ink, true))
        saved.addView(UiKit.text(context, "আপনার সংরক্ষিত সার্কুলার এখানে দেখা যাবে।", 12f, AppColors.muted))
        page.addView(saved)
        UiKit.addGap(page, 10)
        val apps = UiKit.card(context)
        apps.addView(UiKit.text(context, "▣   আমার আবেদন", 16f, AppColors.ink, true))
        apps.addView(UiKit.text(context, "আপনার জমা দেওয়া আবেদনগুলোর তালিকা এখানে থাকবে।", 12f, AppColors.muted))
        page.addView(apps)
        return UiKit.scroll(context, page)
    }
}
