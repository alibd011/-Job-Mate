package com.alibd.jobmate

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class SidebarScreen(private val context: Context, private val nav: AppNavigator) {
    private val english get() = AppPreferences.isEnglish(context)

    fun show() {
        val dialog = Dialog(context)
        val page = UiKit.vertical(context, AppColors.background).apply { setPadding(20, 22, 20, 18) }
        val scroll = ScrollView(context).apply { isFillViewport = true; addView(page) }
        val topBar = UiKit.horizontal(context)
        val brand = UiKit.vertical(context)
        brand.addView(UiKit.text(context, "JobMate", 22f, AppColors.primary, true))
        brand.addView(UiKit.text(context, if (english) "Your career companion" else "আপনার ক্যারিয়ারের সহযাত্রী", 11f, AppColors.muted))
        topBar.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val close = UiKit.text(context, "×", 30f, AppColors.ink).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            isClickable = true
            setOnClickListener { dialog.dismiss() }
        }
        topBar.addView(close, LinearLayout.LayoutParams(46, 46))
        page.addView(topBar)
        UiKit.addGap(page, 22)

        val profileCard = UiKit.vertical(context, AppColors.primary).apply {
            setPadding(18, 18, 18, 18)
            background = UiKit.rounded(AppColors.primary, 20)
        }
        val profileTop = UiKit.horizontal(context)
        val avatar = UiKit.text(context, "J", 24f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 28)
        }
        profileTop.addView(avatar, LinearLayout.LayoutParams(56, 56))
        val profileInfo = UiKit.vertical(context).apply { setPadding(13, 2, 0, 0) }
        profileInfo.addView(UiKit.text(context, if (english) "JobMate user" else "JobMate ব্যবহারকারী", 16f, AppColors.white, true))
        profileInfo.addView(UiKit.text(context, if (english) "Set up your profile" else "প্রোফাইল সেটআপ করুন", 11f, 0xFFE8E3FF.toInt()))
        profileTop.addView(profileInfo, LinearLayout.LayoutParams(0, -2, 1f))
        profileCard.addView(profileTop)
        UiKit.addGap(profileCard, 15)
        val completion = UiKit.horizontal(context)
        completion.addView(UiKit.text(context, if (english) "Profile completed" else "প্রোফাইল সম্পন্ন", 11f, AppColors.white, true), LinearLayout.LayoutParams(0, -2, 1f))
        completion.addView(UiKit.text(context, "0%", 12f, AppColors.white, true))
        profileCard.addView(completion)
        UiKit.addGap(profileCard, 7)
        profileCard.addView(View(context).apply { background = UiKit.rounded(0x66FFFFFF.toInt(), 8) }, LinearLayout.LayoutParams(-1, 6))
        page.addView(profileCard)
        UiKit.addGap(page, 24)

        page.addView(sectionLabel(if (english) "MAIN MENU" else "প্রধান মেনু"))
        UiKit.addGap(page, 10)
        AppTab.values().forEach { tab ->
            val row = menuRow(tab.icon, tab.displayLabel(context),
                if (english) "Open " + tab.englishLabel.lowercase() else "আপনার " + tab.label + " অংশ খুলুন")
            row.setOnClickListener { dialog.dismiss(); nav.openTab(tab) }
            page.addView(row)
            UiKit.addGap(page, 8)
        }
        UiKit.addGap(page, 16)
        page.addView(sectionLabel(if (english) "TOOLS & SETTINGS" else "টুলস ও সেটিংস"))
        UiKit.addGap(page, 10)
        val reminders = menuRow("◷", if (english) "Reminders" else "রিমাইন্ডার",
            if (english) "Application, fee and exam dates" else "আবেদন, ফি, প্রবেশপত্র ও পরীক্ষার তারিখ")
        reminders.setOnClickListener { dialog.dismiss(); nav.openReminders() }
        page.addView(reminders)
        UiKit.addGap(page, 8)
        val settings = menuRow("⚙", if (english) "Settings" else "সেটিংস",
            if (english) "Language and notification preferences" else "ভাষা ও নোটিফিকেশন সেটিংস")
        settings.setOnClickListener { dialog.dismiss(); nav.openSettings() }
        page.addView(settings)

        UiKit.addGap(page, 16)
        page.addView(sectionLabel(if (english) "PROFILE INFORMATION" else "প্রোফাইলের তথ্য"))
        UiKit.addGap(page, 10)
        ProfileSection.values().forEach { section ->
            val row = menuRow("›", section.title, section.subtitle)
            row.setOnClickListener {
                dialog.dismiss()
                nav.openTab(AppTab.PROFILE)
                nav.openProfileSection(section)
            }
            page.addView(row)
            UiKit.addGap(page, 8)
        }
        UiKit.addGap(page, 18)
        val footer = UiKit.vertical(context, AppColors.white).apply {
            setPadding(15, 14, 15, 14)
            background = UiKit.rounded(AppColors.white, 16, AppColors.border)
        }
        footer.addView(UiKit.text(context, "JobMate", 13f, AppColors.ink, true))
        footer.addView(UiKit.text(context, if (english) "Independent UI prototype • Version 1.0" else "স্বতন্ত্র UI প্রোটোটাইপ • ভার্সন ১.০", 10f, AppColors.muted))
        page.addView(footer)
        dialog.setContentView(scroll)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun sectionLabel(value: String): TextView =
        UiKit.text(context, value, 12f, AppColors.muted, true)

    private fun menuRow(icon: String, title: String, subtitle: String): LinearLayout {
        val row = UiKit.horizontal(context).apply {
            setPadding(13, 12, 13, 12)
            background = UiKit.rounded(AppColors.white, 15, AppColors.border)
            isClickable = true
            isFocusable = true
        }
        val iconView = UiKit.text(context, icon, 19f, AppColors.muted, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.background, 12)
        }
        row.addView(iconView, LinearLayout.LayoutParams(40, 40))
        val labels = UiKit.vertical(context).apply { setPadding(12, 0, 4, 0) }
        labels.addView(UiKit.text(context, title, 13f, AppColors.ink, true))
        labels.addView(UiKit.text(context, subtitle, 10f, AppColors.muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, "›", 23f, AppColors.muted))
        return row
    }
}
