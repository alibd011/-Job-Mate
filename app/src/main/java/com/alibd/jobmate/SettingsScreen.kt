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
    private val onLanguageChanged: () -> Unit,
    private val onOpenPrivacy: () -> Unit,
    private val onOpenNotifications: () -> Unit,
    private val onOpenStorage: () -> Unit,
    private val onOpenBackup: () -> Unit
) {
    fun create(): android.view.View {
        val page = UiKit.page(context)
        val english = AppPreferences.isEnglish(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Settings" else "সেটিংস",
            if (english) "Personalize your Job Mate experience" else "Job Mate নিজের পছন্দমতো সাজান"
        ))
        UiKit.addGap(page, 14)

        val appearance = UiKit.card(context)
        appearance.addView(UiKit.text(context, if (english) "Appearance" else "অ্যাপের চেহারা", 15f, AppColors.ink, true))
        UiKit.addGap(appearance, 8)
        appearance.addView(UiKit.actionRow(context,
            if (english) "Dark Mode" else "ডার্ক মোড",
            if (english) "Coming in a future update" else "পরবর্তী আপডেটে চালু হবে",
            "☾") {
            Toast.makeText(context, if (english) "Dark Mode is not available yet" else "ডার্ক মোড এখনো চালু হয়নি", Toast.LENGTH_SHORT).show()
        })
        UiKit.addGap(appearance, 8)
        appearance.addView(UiKit.text(context, if (english) "App Language" else "অ্যাপের ভাষা", 13f, AppColors.ink, true))
        appearance.addView(UiKit.text(context,
            if (english) "Choose Bangla or English" else "বাংলা অথবা English নির্বাচন করুন",
            10f, AppColors.muted))
        val languageGroup = RadioGroup(context).apply { orientation = RadioGroup.HORIZONTAL }
        languageGroup.addView(RadioButton(context).apply { text = "বাংলা"; textSize = 13f; id = 101 })
        languageGroup.addView(RadioButton(context).apply { text = "English"; textSize = 13f; id = 102 })
        languageGroup.check(if (english) 102 else 101)
        appearance.addView(languageGroup)
        appearance.addView(UiKit.text(context,
            if (english) "Apply language  →" else "ভাষা প্রয়োগ করুন  →",
            13f, AppColors.primary, true).apply {
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 11), UiKit.dp(context, 12), UiKit.dp(context, 11))
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 12)
            setOnClickListener {
                AppPreferences.setLanguage(context, if (languageGroup.checkedRadioButtonId == 102) "en" else "bn")
                Toast.makeText(context,
                    if (languageGroup.checkedRadioButtonId == 102) "Language preference saved" else "ভাষার পছন্দ সংরক্ষণ হয়েছে",
                    Toast.LENGTH_SHORT).show()
                onLanguageChanged()
            }
        })
        page.addView(appearance)
        UiKit.addGap(page, 12)

        val notifications = UiKit.card(context)
        notifications.addView(UiKit.text(context, if (english) "Notifications" else "নোটিফিকেশন", 15f, AppColors.ink, true))
        notifications.addView(UiKit.text(context,
            if (english) "Alerts for jobs, notices and reminders" else "চাকরি, নোটিশ ও রিমাইন্ডারের সতর্কতা",
            10f, AppColors.muted))
        UiKit.addGap(notifications, 6)
        notifications.addView(UiKit.actionRow(context,
            if (english) "Notification Settings" else "নোটিফিকেশন সেটিংস",
            if (english) "Jobs, notices, reminders, sound and vibration" else "চাকরি, নোটিশ, রিমাইন্ডার, শব্দ ও ভাইব্রেশন",
            "♫", onOpenNotifications))
        page.addView(notifications)
        UiKit.addGap(page, 12)

        val storage = UiKit.card(context)
        storage.addView(UiKit.text(context, if (english) "Storage" else "স্টোরেজ", 15f, AppColors.ink, true))
        UiKit.addGap(storage, 6)
        storage.addView(UiKit.actionRow(context,
            if (english) "Storage & Cache" else "স্টোরেজ ও ক্যাশ",
            if (english) "View app storage and clear temporary files" else "অ্যাপের স্টোরেজ দেখুন ও অস্থায়ী ফাইল পরিষ্কার করুন",
            "▤", onOpenStorage))
        storage.addView(UiKit.actionRow(context,
            if (english) "Backup & Restore" else "ব্যাকআপ ও রিস্টোর",
            if (english) "Firebase and Google Drive backup settings" else "Firebase ও Google Drive ব্যাকআপ সেটিংস",
            "☁", onOpenBackup))
        page.addView(storage)
        UiKit.addGap(page, 12)

        val security = UiKit.card(context)
        security.addView(UiKit.text(context, if (english) "Security" else "নিরাপত্তা", 15f, AppColors.ink, true))
        UiKit.addGap(security, 6)
        security.addView(UiKit.actionRow(context,
            if (english) "App Lock" else "অ্যাপ লক",
            if (english) "Not enabled yet" else "এখনো চালু করা হয়নি",
            "▣") {
            Toast.makeText(context, if (english) "App Lock is not available yet" else "অ্যাপ লক এখনো চালু হয়নি", Toast.LENGTH_SHORT).show()
        })
        UiKit.addGap(security, 8)
        security.addView(UiKit.actionRow(context,
            if (english) "Privacy & Security" else "গোপনীয়তা ও নিরাপত্তা",
            if (english) "Your data and protection" else "আপনার তথ্য ও নিরাপত্তা",
            "✓", onOpenPrivacy))
        page.addView(security)
        UiKit.addGap(page, 12)

        val about = UiKit.card(context)
        about.addView(UiKit.text(context, if (english) "About Job Mate" else "Job Mate সম্পর্কে", 14f, AppColors.ink, true))
        about.addView(UiKit.text(context, "Version 1.0", 11f, AppColors.muted))
        about.addView(UiKit.text(context,
            if (english) "Keep job preparation, applications and important dates organized in one place."
            else "চাকরির প্রস্তুতি, আবেদন ও গুরুত্বপূর্ণ তারিখ এক জায়গায় গুছিয়ে রাখুন।",
            11f, AppColors.muted))
        page.addView(about)
        UiKit.addGap(page, 16)
        return UiKit.scroll(context, page)
    }
}
