package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

class AboutAliJobmateScreen(
    private val context: Context,
    private val onClose: () -> Unit,
    private val onPrivacy: () -> Unit,
    private val onHelp: () -> Unit
) {
    private val english get() = AppPreferences.isEnglish(context)

    fun create(): View {
        val page = UiKit.vertical(context, AppColors.background).apply { setPadding(UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18)) }
        val scroll = ScrollView(context).apply { isFillViewport = true; addView(page) }
        val header = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(UiKit.text(context, if (english) "About Job Mate" else "Job Mate সম্পর্কে",
            19f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setOnClickListener { onClose() }
        }, LinearLayout.LayoutParams(42, 42))
        page.addView(header)
        UiKit.addGap(page, 18)

        val hero = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 20), UiKit.dp(context, 22), UiKit.dp(context, 20), UiKit.dp(context, 22))
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 20, AppColors.border)
        }
        hero.addView(UiKit.text(context, "JM", 25f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 22)
        }, LinearLayout.LayoutParams(72, 72))
        UiKit.addGap(hero, 12)
        hero.addView(UiKit.text(context, "Job Mate", 22f, AppColors.ink, true))
        hero.addView(UiKit.text(context, if (english) "Version 1.0" else "ভার্সন ১.০",
            11f, AppColors.muted))
        UiKit.addGap(hero, 10)
        hero.addView(UiKit.text(context,
            if (english) "Your companion for job circulars, applications, CV creation and job preparation."
            else "চাকরির সার্কুলার, আবেদন ব্যবস্থাপনা, CV তৈরি ও চাকরির প্রস্তুতির জন্য আপনার সহযাত্রী।",
            12f, AppColors.muted).apply { gravity = Gravity.CENTER; setLineSpacing(3f, 1f) })
        page.addView(hero)
        UiKit.addGap(page, 16)

        val info = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 5), UiKit.dp(context, 14), UiKit.dp(context, 5))
            background = UiKit.rounded(AppColors.white, 16, AppColors.border)
        }
        info.addView(infoRow(if (english) "App Version" else "অ্যাপ ভার্সন", "1.0"))
        addDivider(info)
        info.addView(infoRow(if (english) "Developer" else "ডেভেলপার", "Job Mate Team"))
        page.addView(info)
        UiKit.addGap(page, 12)

        val links = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 4), UiKit.dp(context, 14), UiKit.dp(context, 4))
            background = UiKit.rounded(AppColors.white, 16, AppColors.border)
        }
        links.addView(actionRow(if (english) "Privacy Policy" else "গোপনীয়তা নীতি",
            if (english) "How your information is handled" else "আপনার তথ্য কীভাবে ব্যবহৃত হয়", onPrivacy))
        addDivider(links)
        links.addView(actionRow(if (english) "Help & Feedback" else "সহায়তা ও মতামত",
            if (english) "Get help or send feedback" else "সহায়তা নিন বা মতামত জানান", onHelp))
        page.addView(links)
        UiKit.addGap(page, 18)
        page.addView(UiKit.text(context, if (english) "Made for job seekers" else "চাকরিপ্রার্থীদের জন্য তৈরি",
            11f, AppColors.muted).apply { gravity = Gravity.CENTER })
        UiKit.addGap(page, 12)
        page.addView(UiKit.text(context, if (english) "Close" else "বন্ধ করুন",
            13f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 13), UiKit.dp(context, 12), UiKit.dp(context, 13))
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            setOnClickListener { onClose() }
        })
        return scroll
    }

    private fun addDivider(parent: LinearLayout) {
        parent.addView(View(context).apply { setBackgroundColor(AppColors.border) },
            LinearLayout.LayoutParams(-1, 1))
    }

    private fun infoRow(label: String, value: String): View {
        val row = UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 13), UiKit.dp(context, 2), UiKit.dp(context, 13))
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(UiKit.text(context, label, 11f, AppColors.muted),
            LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, value, 12f, AppColors.ink, true))
        return row
    }

    private fun actionRow(title: String, subtitle: String, action: () -> Unit): View {
        return UiKit.horizontal(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 12), UiKit.dp(context, 2), UiKit.dp(context, 12))
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            val labels = UiKit.vertical(context)
            labels.addView(UiKit.text(context, title, 12f, AppColors.ink, true))
            labels.addView(UiKit.text(context, subtitle, 10f, AppColors.muted))
            addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
            addView(UiKit.text(context, "›", 22f, AppColors.muted))
        }
    }
}
