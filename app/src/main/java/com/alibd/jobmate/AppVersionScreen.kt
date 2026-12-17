package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

class AppVersionScreen(private val context: Context, private val onClose: () -> Unit) {
    private val english get() = AppPreferences.isEnglish(context)

    fun create(): View {
        val page = UiKit.vertical(context, AppColors.background).apply {
            setPadding(18, 18, 18, 18)
        }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context,
            if (english) "App Version" else "অ্যাপ ভার্সন",
            19f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setOnClickListener { onClose() }
        }, LinearLayout.LayoutParams(42, 42))
        page.addView(header)
        UiKit.addGap(page, 20)

        val hero = UiKit.card(context, 18)
        hero.gravity = Gravity.CENTER
        hero.addView(UiKit.text(context, "A", 34f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 22)
        }, LinearLayout.LayoutParams(64, 64))
        UiKit.addGap(hero, 12)
        hero.addView(UiKit.text(context, "Ali Jobmate", 21f, AppColors.ink, true))
        val version = try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) { "1.0" }
        hero.addView(UiKit.text(context, "Version $version", 12f, AppColors.primary, true))
        UiKit.addGap(hero, 8)
        hero.addView(UiKit.text(context,
            if (english) "App Information" else "অ্যাপের পরিচিতি",
            11f, AppColors.muted))
        page.addView(hero)
        UiKit.addGap(page, 14)

        val info = UiKit.card(context, 16)
        addInfoRow(info, if (english) "App Name" else "অ্যাপের নাম", "Ali Jobmate")
        addDivider(info)
        addInfoRow(info, if (english) "Version" else "ভার্সন", version)
        addDivider(info)
        addInfoRow(info, if (english) "Package" else "প্যাকেজ", context.packageName)
        addDivider(info)
        addInfoRow(info, if (english) "Developer" else "ডেভেলপার", "Ali Jobmate Team")
        page.addView(info)
        UiKit.addGap(page, 14)
        page.addView(UiKit.text(context,
            if (english) "App version and identification details." else "অ্যাপের ভার্সন ও পরিচিতির তথ্য।",
            10f, AppColors.muted))
        UiKit.addGap(page, 18)
        page.addView(UiKit.text(context,
            if (english) "Close" else "বন্ধ করুন",
            13f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setPadding(12, 13, 12, 13)
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            setOnClickListener { onClose() }
        })
        return UiKit.scroll(context, page)
    }

    private fun addInfoRow(parent: LinearLayout, label: String, value: String) {
        val row = UiKit.horizontal(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(2, 13, 2, 13)
        }
        row.addView(UiKit.text(context, label, 11f, AppColors.muted),
            LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, value, 11f, AppColors.ink, true))
        parent.addView(row)
    }

    private fun addDivider(parent: LinearLayout) {
        parent.addView(View(context).apply { setBackgroundColor(AppColors.border) },
            LinearLayout.LayoutParams(-1, 1))
    }
}