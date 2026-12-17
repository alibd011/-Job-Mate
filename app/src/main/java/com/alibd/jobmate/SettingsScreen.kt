package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.Gravity
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast

class SettingsScreen(
    private val context: Context,
    private val onLanguageChanged: () -> Unit
) {
    fun create(): android.view.View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "সেটিংস", "অ্যাপের পছন্দ ও নোটিফিকেশন নিয়ন্ত্রণ করুন"))
        UiKit.addGap(page, 18)

        val languageCard = UiKit.card(context)
        languageCard.addView(UiKit.text(context, "ভাষা / Language", 15f, AppColors.ink, true))
        languageCard.addView(UiKit.text(context, "অ্যাপের মেনু ও নেভিগেশনের ভাষা নির্বাচন করুন", 11f, AppColors.muted))
        UiKit.addGap(languageCard, 10)
        val languageGroup = RadioGroup(context).apply { orientation = RadioGroup.VERTICAL }
        languageGroup.addView(RadioButton(context).apply { text = "বাংলা"; textSize = 14f; id = 101 })
        languageGroup.addView(RadioButton(context).apply { text = "English"; textSize = 14f; id = 102 })
        languageGroup.check(if (AppPreferences.isEnglish(context)) 102 else 101)
        languageCard.addView(languageGroup)
        UiKit.addGap(languageCard, 10)
        languageCard.addView(UiKit.text(context, "ভাষা পরিবর্তনের পর মেনু ও নেভিগেশন আপডেট হবে। অন্যান্য পেজের অনুবাদ ধাপে ধাপে যুক্ত হবে।", 10f, AppColors.muted))
        UiKit.addGap(languageCard, 12)
        languageCard.addView(UiKit.text(context, "ভাষা প্রয়োগ করুন  →", 13f, AppColors.primary, true).apply {
            setPadding(12, 11, 12, 11)
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 12)
            setOnClickListener {
                AppPreferences.setLanguage(context, if (languageGroup.checkedRadioButtonId == 102) "en" else "bn")
                Toast.makeText(context, "ভাষার পছন্দ সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show()
                onLanguageChanged()
            }
        })
        page.addView(languageCard)
        UiKit.addGap(page, 12)

        page.addView(UiKit.actionRow(context, "Sound & vibration", "নোটিফিকেশনের শব্দ ও ভাইব্রেশন নিয়ন্ত্রণ করুন", "♫") {
            try {
                context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            } catch (_: Exception) {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(android.net.Uri.parse("package:" + context.packageName)))
            }
        })
        UiKit.addGap(page, 12)
        val about = UiKit.card(context)
        about.addView(UiKit.text(context, "অ্যাপ সম্পর্কে", 14f, AppColors.ink, true))
        about.addView(UiKit.text(context, "JobMate • Version 1.0", 11f, AppColors.muted))
        about.addView(UiKit.text(context, "চাকরির প্রস্তুতি, আবেদন ও গুরুত্বপূর্ণ তারিখ এক জায়গায় গুছিয়ে রাখুন।", 11f, AppColors.muted))
        page.addView(about)
        return UiKit.scroll(context, page)
    }
}
