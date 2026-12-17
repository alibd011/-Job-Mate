package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

class ProfileScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "আমার প্রোফাইল", "আবেদনের জন্য প্রয়োজনীয় তথ্য এক জায়গায় রাখুন"))
        UiKit.addGap(page, 14)

        val summary = UiKit.card(context, 17)
        val top = UiKit.horizontal(context)
        val avatar = UiKit.text(context, "J", 24f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 30)
        }
        top.addView(avatar, LinearLayout.LayoutParams(54, 54))
        val identity = UiKit.vertical(context).apply { setPadding(12, 0, 0, 0) }
        identity.addView(UiKit.text(context, "আপনার নাম", 16f, AppColors.ink, true))
        identity.addView(UiKit.text(context, "ইমেইল বা ফোন যোগ করুন", 11f, AppColors.muted))
        top.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))
        summary.addView(top)
        UiKit.addGap(summary, 15)
        val progressRow = UiKit.horizontal(context)
        progressRow.addView(UiKit.text(context, "প্রোফাইল সম্পন্ন", 11f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        progressRow.addView(UiKit.text(context, "০%", 12f, AppColors.primary, true))
        summary.addView(progressRow)
        UiKit.addGap(summary, 8)
        summary.addView(View(context).apply { background = UiKit.rounded(AppColors.primaryLight, 8) },
            LinearLayout.LayoutParams(-1, 7))
        summary.addView(UiKit.text(context, "তথ্য যোগ করলে প্রোফাইলের অগ্রগতি এখানে দেখা যাবে।", 10f, AppColors.muted).apply {
            setPadding(0, 8, 0, 0)
        })
        page.addView(summary)
        UiKit.addGap(page, 18)

        page.addView(UiKit.sectionTitle(context, "ব্যক্তিগত তথ্য", "প্রতিটি অংশ আলাদাভাবে সম্পাদনা করুন"))
        UiKit.addGap(page, 10)
        ProfileSection.values().forEachIndexed { index, section ->
            val icon = listOf("◎", "☎", "⌖", "▤")[index]
            page.addView(UiKit.actionRow(context, section.title, section.subtitle, icon) {
                nav.openProfileSection(section)
            })
            UiKit.addGap(page, 9)
        }

        val note = UiKit.horizontal(context).apply {
            setPadding(13, 12, 13, 12)
            background = UiKit.rounded(AppColors.greenLight, 14, AppColors.greenLight)
        }
        note.addView(UiKit.text(context, "✓", 18f, AppColors.green, true))
        note.addView(UiKit.text(context, "তথ্য জমা দেওয়ার আগে সব বানান ও তারিখ যাচাই করুন।", 11f, AppColors.ink).apply {
            setPadding(9, 0, 0, 0)
        })
        UiKit.addGap(page, 8)
        page.addView(note)
        return UiKit.scroll(context, page)
    }
}
