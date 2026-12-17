package com.alibd.jobmate

import android.content.Context
import android.view.View

class ProfileScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "আমার প্রোফাইল", "Teletalk আবেদন উপযোগী তথ্য সাজিয়ে রাখুন"))
        UiKit.addGap(page, 14)
        val summary = UiKit.card(context)
        summary.addView(UiKit.text(context, "প্রোফাইল সম্পন্ন হয়নি", 16f, AppColors.ink, true))
        summary.addView(UiKit.text(context, "আপনার তথ্য যোগ করে প্রোফাইল সম্পূর্ণ করুন।", 12f, AppColors.muted))
        UiKit.addGap(summary, 8)
        summary.addView(UiKit.text(context, "প্রোফাইল সম্পন্ন  •  ০%", 12f, AppColors.primary, true))
        page.addView(summary)
        UiKit.addGap(page, 14)
        ProfileSection.values().forEachIndexed { index, section ->
            page.addView(UiKit.actionRow(context, section.title, section.subtitle, listOf("◎", "☎", "⌖", "▤")[index]) {
                nav.openProfileSection(section)
            })
            UiKit.addGap(page, 9)
        }
        return UiKit.scroll(context, page)
    }
}
