package com.alibd.jobmate

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class AboutAliJobmateScreen(
    private val context: Context,
    private val onClose: () -> Unit
) {
    private val english get() = AppPreferences.isEnglish(context)

    fun create(): View {
        val page = UiKit.vertical(context, AppColors.background).apply {
            setPadding(18, 18, 18, 18)
        }
        val scroll = ScrollView(context).apply {
            isFillViewport = true
            addView(page)
        }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context,
            if (english) "About Ali Jobmate" else "Ali Jobmate সম্পর্কে",
            19f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setOnClickListener { onClose() }
        }, LinearLayout.LayoutParams(42, 42))
        page.addView(header)
        UiKit.addGap(page, 22)

        val hero = UiKit.vertical(context, AppColors.white).apply {
            setPadding(20, 22, 20, 22)
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 20, AppColors.border)
        }
        hero.addView(UiKit.text(context, "A", 34f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 24)
        }, LinearLayout.LayoutParams(70, 70))
        UiKit.addGap(hero, 12)
        hero.addView(UiKit.text(context, "Ali Jobmate", 22f, AppColors.ink, true))
        hero.addView(UiKit.text(context, "Version 1.0", 11f, AppColors.muted))
        UiKit.addGap(hero, 9)
        hero.addView(UiKit.text(context,
            if (english) "Your companion for job search and career preparation."
            else "আপনার চাকরি খোঁজা ও ক্যারিয়ার প্রস্তুতির সহযাত্রী।",
            12f, AppColors.muted).apply { gravity = Gravity.CENTER })
        page.addView(hero)
        UiKit.addGap(page, 20)

        page.addView(UiKit.text(context,
            if (english) "APP FEATURES" else "অ্যাপের সুবিধাসমূহ",
            11f, AppColors.muted, true))
        UiKit.addGap(page, 8)
        val features = if (english) listOf(
            "Job Circulars", "CV / Resume Builder", "Job Preparation",
            "Job Reminders", "Notice Updates", "Profile Management"
        ) else listOf(
            "চাকরির সার্কুলার", "CV / Resume Builder", "চাকরির প্রস্তুতি",
            "চাকরির রিমাইন্ডার", "নোটিশ আপডেট", "প্রোফাইল ব্যবস্থাপনা"
        )
        val card = UiKit.vertical(context, AppColors.white).apply {
            setPadding(14, 6, 14, 6)
            background = UiKit.rounded(AppColors.white, 16, AppColors.border)
        }
        features.forEachIndexed { index, item ->
            val line = UiKit.horizontal(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(2, 10, 2, 10)
            }
            line.addView(UiKit.text(context, "✓", 14f, AppColors.primary, true))
            line.addView(UiKit.text(context, item, 12f, AppColors.ink).apply {
                setPadding(10, 0, 0, 0)
            })
            card.addView(line)
            if (index != features.lastIndex) {
                val divider = View(context).apply { setBackgroundColor(AppColors.border) }
                card.addView(divider, LinearLayout.LayoutParams(-1, 1))
            }
        }
        page.addView(card)
        UiKit.addGap(page, 16)

        val info = UiKit.vertical(context, AppColors.white).apply {
            setPadding(14, 13, 14, 13)
            background = UiKit.rounded(AppColors.white, 16, AppColors.border)
        }
        info.addView(infoRow(if (english) "Developer" else "ডেভেলপার",
            "Ali Jobmate Team"))
        val divider = View(context).apply { setBackgroundColor(AppColors.border) }
        info.addView(divider, LinearLayout.LayoutParams(-1, 1))
        info.addView(infoRow(if (english) "Version" else "ভার্সন", "1.0"))
        page.addView(info)
        UiKit.addGap(page, 18)
        page.addView(UiKit.text(context, "Ali Jobmate", 10f, AppColors.muted).apply {
            gravity = Gravity.CENTER
        })
        UiKit.addGap(page, 10)
        val close = UiKit.text(context,
            if (english) "Close" else "বন্ধ করুন",
            13f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setPadding(12, 13, 12, 13)
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            setOnClickListener { onClose() }
        }
        page.addView(close)
        return scroll
    }

    private fun infoRow(label: String, value: String): View {
        val row = UiKit.horizontal(context).apply {
            setPadding(2, 12, 2, 12)
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(UiKit.text(context, label, 11f, AppColors.muted),
            LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, value, 12f, AppColors.ink, true))
        return row
    }
}
