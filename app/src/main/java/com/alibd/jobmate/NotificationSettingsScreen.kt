package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.View
import android.widget.Toast
import android.widget.Switch

class NotificationSettingsScreen(
    private val context: Context,
    private val onClose: () -> Unit
) {
    private fun openAndroidSettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(android.net.Uri.parse("package:" + context.packageName)))
            } catch (_: Exception) {
                Toast.makeText(context, "Notification settings unavailable", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Notification Settings" else "নোটিফিকেশন সেটিংস",
            if (english) "Control Job Mate alerts from Android settings" else "Android সেটিংস থেকে Job Mate-এর সতর্কতা নিয়ন্ত্রণ করুন"
        ))
        UiKit.addGap(page, 12)

        val master = UiKit.card(context)
        master.addView(UiKit.actionRow(context,
            if (english) "All notifications" else "সব নোটিফিকেশন",
            if (english) "Open app notification controls" else "অ্যাপের নোটিফিকেশন নিয়ন্ত্রণ খুলুন",
            "♧", ::openAndroidSettings))
        page.addView(master)
        UiKit.addGap(page, 12)

        val categories = UiKit.card(context)
        categories.addView(UiKit.text(context, if (english) "Alert categories" else "নোটিফিকেশনের ধরন", 15f, AppColors.ink, true))
        UiKit.addGap(categories, 6)
        val jobAlerts = Switch(context).apply {
            text = if (english) "New job circular alerts" else "নতুন চাকরির সার্কুলার নোটিফিকেশন"
            textSize = 13f
            isChecked = context.getSharedPreferences(JobCircularNotificationWorker.PREFS, Context.MODE_PRIVATE)
                .getBoolean(JobCircularNotificationWorker.KEY_ENABLED, true)
            setOnCheckedChangeListener { _, enabled ->
                context.getSharedPreferences(JobCircularNotificationWorker.PREFS, Context.MODE_PRIVATE)
                    .edit().putBoolean(JobCircularNotificationWorker.KEY_ENABLED, enabled).apply()
                Toast.makeText(
                    context,
                    if (enabled) {
                        if (english) "New job alerts enabled" else "নতুন চাকরির নোটিফিকেশন চালু হয়েছে"
                    } else {
                        if (english) "New job alerts disabled" else "নতুন চাকরির নোটিফিকেশন বন্ধ হয়েছে"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        categories.addView(jobAlerts)
        UiKit.addGap(categories, 6)
        categories.addView(UiKit.actionRow(context,
            if (english) "New job circulars" else "নতুন চাকরির সার্কুলার",
            if (english) "Manage app alerts in Android settings" else "Android সেটিংসে অ্যাপের সতর্কতা নিয়ন্ত্রণ করুন",
            "▤", ::openAndroidSettings))
        UiKit.addGap(categories, 6)
        categories.addView(UiKit.actionRow(context,
            if (english) "Exam notices" else "পরীক্ষার নোটিশ",
            if (english) "MCQ, written, viva and result alerts" else "MCQ, লিখিত, ভাইভা ও ফলাফলের সতর্কতা",
            "▣", ::openAndroidSettings))
        UiKit.addGap(categories, 6)
        categories.addView(UiKit.actionRow(context,
            if (english) "Reminders" else "রিমাইন্ডার",
            if (english) "Application deadlines and exam dates" else "আবেদনের শেষ তারিখ ও পরীক্ষার সময়",
            "◷", ::openAndroidSettings))
        page.addView(categories)
        UiKit.addGap(page, 12)

        val sound = UiKit.card(context)
        sound.addView(UiKit.text(context, if (english) "Sound & Vibration" else "শব্দ ও ভাইব্রেশন", 15f, AppColors.ink, true))
        UiKit.addGap(sound, 6)
        sound.addView(UiKit.actionRow(context,
            if (english) "Notification sound" else "নোটিফিকেশন সাউন্ড",
            if (english) "Use your phone's notification sound" else "ফোনের ডিফল্ট নোটিফিকেশন সাউন্ড ব্যবহার হবে",
            "♫", ::openAndroidSettings))
        UiKit.addGap(sound, 6)
        sound.addView(UiKit.actionRow(context,
            if (english) "Vibration" else "ভাইব্রেশন",
            if (english) "Follows your phone's notification settings" else "ফোনের নোটিফিকেশন সেটিংস অনুসরণ করবে",
            "▥", ::openAndroidSettings))
        page.addView(sound)
        UiKit.addGap(page, 10)
        page.addView(UiKit.text(context,
            if (english) "Separate on/off controls for each alert category are not available yet. Android notification settings control the app's current notification channel."
            else "প্রতিটি নোটিফিকেশনের জন্য আলাদা On/Off নিয়ন্ত্রণ এখনো যুক্ত হয়নি। Android notification settings থেকে অ্যাপের বর্তমান notification channel নিয়ন্ত্রণ করুন।",
            10f, AppColors.muted))
        UiKit.addGap(page, 12)
        page.addView(UiKit.actionRow(context,
            if (english) "Open Android Notification Settings" else "Android Notification Settings খুলুন",
            if (english) "Manage sound, vibration and permission" else "সাউন্ড, ভাইব্রেশন ও অনুমতি নিয়ন্ত্রণ করুন",
            "⚙", ::openAndroidSettings))
        UiKit.addGap(page, 16)
        return UiKit.scroll(context, page)
    }
}
