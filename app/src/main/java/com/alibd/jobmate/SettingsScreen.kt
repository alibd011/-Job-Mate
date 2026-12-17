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
        page.addView(UiKit.sectionTitle(context, "সেটিংস", "Ali Jobmate নিজের পছন্দমতো সাজান"))
        UiKit.addGap(page, 14)

        val appearance = UiKit.card(context)
        appearance.addView(UiKit.text(context, "Appearance", 15f, AppColors.ink, true))
        UiKit.addGap(appearance, 8)
        appearance.addView(UiKit.actionRow(context, "Dark Mode", "ডার্ক থিম সুবিধা শিগগিরই যুক্ত হবে", "☾") {
            Toast.makeText(context, "Dark Mode পরবর্তী আপডেটে যুক্ত হবে", Toast.LENGTH_SHORT).show()
        })
        UiKit.addGap(appearance, 8)
        appearance.addView(UiKit.text(context, "App Language", 13f, AppColors.ink, true))
        appearance.addView(UiKit.text(context, "বাংলা অথবা English নির্বাচন করুন", 10f, AppColors.muted))
        val languageGroup = RadioGroup(context).apply { orientation = RadioGroup.HORIZONTAL }
        languageGroup.addView(RadioButton(context).apply { text = "বাংলা"; textSize = 13f; id = 101 })
        languageGroup.addView(RadioButton(context).apply { text = "English"; textSize = 13f; id = 102 })
        languageGroup.check(if (AppPreferences.isEnglish(context)) 102 else 101)
        appearance.addView(languageGroup)
        appearance.addView(UiKit.text(context, "ভাষা প্রয়োগ করুন  →", 13f, AppColors.primary, true).apply {
            setPadding(12, 11, 12, 11)
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 12)
            setOnClickListener {
                AppPreferences.setLanguage(context, if (languageGroup.checkedRadioButtonId == 102) "en" else "bn")
                Toast.makeText(context, "ভাষার পছন্দ সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show()
                onLanguageChanged()
            }
        })
        page.addView(appearance)
        UiKit.addGap(page, 12)

        val notifications = UiKit.card(context)
        notifications.addView(UiKit.text(context, "Notifications", 15f, AppColors.ink, true))
        notifications.addView(UiKit.text(context, "চাকরি, নোটিশ ও রিমাইন্ডারের সতর্কতা", 10f, AppColors.muted))
        UiKit.addGap(notifications, 6)
        notifications.addView(UiKit.actionRow(context, "Sound & Vibration", "ফোনের notification settings থেকে নিয়ন্ত্রণ করুন", "♫") {
            try {
                context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            } catch (_: Exception) {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(android.net.Uri.parse("package:" + context.packageName)))
            }
        })
        page.addView(notifications)
        UiKit.addGap(page, 12)

        val security = UiKit.card(context)
        security.addView(UiKit.text(context, "Security", 15f, AppColors.ink, true))
        UiKit.addGap(security, 6)
        security.addView(UiKit.actionRow(context, "App Lock", "PIN / biometric lock এখনো চালু হয়নি", "▣") {
            Toast.makeText(context, "App Lock এখনো প্রস্তুত নয়", Toast.LENGTH_SHORT).show()
        })
        UiKit.addGap(security, 8)
        security.addView(UiKit.actionRow(context, "Privacy & Security", "আপনার তথ্য ও নিরাপত্তা", "✓") {
            Toast.makeText(context, "Privacy details শিগগিরই যুক্ত হবে", Toast.LENGTH_SHORT).show()
        })
        page.addView(security)
        UiKit.addGap(page, 12)

        val about = UiKit.card(context)
        about.addView(UiKit.text(context, "About Ali Jobmate", 14f, AppColors.ink, true))
        about.addView(UiKit.text(context, "Version 1.0", 11f, AppColors.muted))
        about.addView(UiKit.text(context, "চাকরির প্রস্তুতি, আবেদন ও গুরুত্বপূর্ণ তারিখ এক জায়গায় গুছিয়ে রাখুন।", 11f, AppColors.muted))
        page.addView(about)
        UiKit.addGap(page, 16)
        return UiKit.scroll(context, page)
    }
}
