package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

class AppVersionScreen(private val context: Context, private val onClose: () -> Unit) {
    private val english get() = AppPreferences.isEnglish(context)

    fun create(): View {
        val page = UiKit.vertical(context, AppColors.background).apply { setPadding(UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18)) }
        val scroll = ScrollView(context).apply { isFillViewport = true; addView(page) }
        val header = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(UiKit.text(context, if (english) "App Version" else "অ্যাপ ভার্সন",
            19f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setOnClickListener { onClose() }
        }, LinearLayout.LayoutParams(42, 42))
        page.addView(header)
        UiKit.addGap(page, 18)

        val version = try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) { "1.0" }

        val hero = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 20), UiKit.dp(context, 22), UiKit.dp(context, 20), UiKit.dp(context, 22))
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 20, AppColors.border)
        }
        hero.addView(UiKit.text(context, "JM", 25f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 22)
        }, LinearLayout.LayoutParams(68, 68))
        UiKit.addGap(hero, 12)
        hero.addView(UiKit.text(context, "Job Mate", 22f, AppColors.ink, true))
        hero.addView(UiKit.text(context, "Version $version", 12f, AppColors.primary, true))
        UiKit.addGap(hero, 8)
        hero.addView(UiKit.text(context,
            if (english) "Installed app version" else "ইনস্টল করা অ্যাপের বর্তমান ভার্সন",
            11f, AppColors.muted))
        page.addView(hero)
        UiKit.addGap(page, 16)

        val info = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 5), UiKit.dp(context, 14), UiKit.dp(context, 5))
            background = UiKit.rounded(AppColors.white, 16, AppColors.border)
        }
        addInfoRow(info, if (english) "App Name" else "অ্যাপের নাম", "Job Mate")
        addDivider(info)
        addInfoRow(info, if (english) "Version Name" else "ভার্সন নাম", version)
        addDivider(info)
        addInfoRow(info, if (english) "Package" else "প্যাকেজ", context.packageName, true)
        addDivider(info)
        addInfoRow(info, if (english) "Developer" else "ডেভেলপার", "Job Mate Team")
        page.addView(info)
        UiKit.addGap(page, 16)
        page.addView(UiKit.text(context,
            if (english) "This page shows the version currently installed on your device."
            else "এই পেজে আপনার ডিভাইসে ইনস্টল করা অ্যাপের ভার্সন ও পরিচিতির তথ্য দেখানো হয়।",
            10f, AppColors.muted))
        UiKit.addGap(page, 18)
        page.addView(UiKit.text(context, if (english) "Close" else "বন্ধ করুন",
            13f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 13), UiKit.dp(context, 12), UiKit.dp(context, 13))
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            setOnClickListener { onClose() }
        })
        return scroll
    }

    private fun addInfoRow(parent: LinearLayout, label: String, value: String, smallValue: Boolean = false) {
        val row = UiKit.horizontal(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 13), UiKit.dp(context, 2), UiKit.dp(context, 13))
        }
        row.addView(UiKit.text(context, label, 11f, AppColors.muted),
            LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, value, if (smallValue) 9f else 11f,
            AppColors.ink, true).apply { gravity = Gravity.END })
        parent.addView(row)
    }

    private fun addDivider(parent: LinearLayout) {
        parent.addView(View(context).apply { setBackgroundColor(AppColors.border) },
            LinearLayout.LayoutParams(-1, 1))
    }
}
