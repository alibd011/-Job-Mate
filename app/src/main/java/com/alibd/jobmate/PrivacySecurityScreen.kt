package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast

class PrivacySecurityScreen(
    private val context: Context,
    private val onClose: () -> Unit,
    private val onOpenPermissions: () -> Unit
) {
    private val english get() = AppPreferences.isEnglish(context)

    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Privacy & Security" else "গোপনীয়তা ও নিরাপত্তা",
            if (english) "Review app permissions and how your information is stored." else "অ্যাপের অনুমতি এবং আপনার তথ্য কীভাবে সংরক্ষিত হয় তা দেখুন।"
        ))
        UiKit.addGap(page, 16)

        page.addView(infoCard(
            "▣",
            if (english) "App Lock" else "অ্যাপ লক",
            if (english) "Status: Off. PIN or biometric app locking is not enabled in this build." else "অবস্থা: বন্ধ। এই Build-এ PIN বা Biometric App Lock চালু নেই।",
            if (english) "App Lock Status" else "অ্যাপ লকের অবস্থা"
        ) {
            Toast.makeText(
                context,
                if (english) "App Lock is currently off." else "অ্যাপ লক বর্তমানে বন্ধ আছে।",
                Toast.LENGTH_SHORT
            ).show()
        })
        UiKit.addGap(page, 10)

        page.addView(infoCard(
            "◈",
            if (english) "App Permissions" else "অ্যাপের অনুমতি",
            if (english) "Review what access the app uses and manage permissions." else "অ্যাপের অনুমতি সম্পর্কে জানুন এবং নিয়ন্ত্রণ করুন।",
            if (english) "Manage Permissions" else "অনুমতি পরিচালনা করুন"
        ) { onOpenPermissions() })
        UiKit.addGap(page, 10)

        page.addView(infoCard(
            "◆",
            if (english) "Data Protection" else "তথ্যের সুরক্ষা",
            if (english) "Personal identity details such as NID and passport are encrypted on this device. Do not share your device unlock code." else "NID ও Passport-এর মতো ব্যক্তিগত পরিচয়-তথ্য এই ডিভাইসে এনক্রিপ্ট করে রাখা হয়। ডিভাইসের Unlock Code অন্যকে দেবেন না।",
            if (english) "Learn About Protection" else "সুরক্ষা সম্পর্কে জানুন"
        ) {
            Toast.makeText(
                context,
                if (english) "Sensitive identity fields are stored encrypted on this device. Other profile sections may use local app storage." else "সংবেদনশীল পরিচয়-তথ্য এই ডিভাইসে এনক্রিপ্ট করা থাকে। প্রোফাইলের অন্যান্য অংশ অ্যাপের স্থানীয় স্টোরেজ ব্যবহার করতে পারে।",
                Toast.LENGTH_LONG
            ).show()
        })
        UiKit.addGap(page, 10)

        page.addView(infoCard(
            "▣",
            if (english) "Local Data & Storage" else "স্থানীয় তথ্য ও স্টোরেজ",
            if (english) "Open Android app settings to review storage usage or clear app data. Clearing data may permanently remove locally saved information." else "স্টোরেজ ব্যবহার দেখতে বা অ্যাপের ডেটা মুছতে Android App Settings খুলুন। ডেটা মুছলে স্থানীয়ভাবে সংরক্ষিত তথ্য স্থায়ীভাবে হারাতে পারেন।",
            if (english) "Open Storage Settings" else "স্টোরেজ সেটিংস খুলুন"
        ) { openStorageSettings() })
        UiKit.addGap(page, 10)

        page.addView(infoCard(
            "☁",
            if (english) "Cloud Sync" else "ক্লাউড সিঙ্ক",
            if (english) "Cloud backup and account sync are not connected in this build. Your local data is not automatically backed up to a cloud account." else "এই Build-এ Cloud Backup ও Account Sync সংযুক্ত নেই। স্থানীয় তথ্য স্বয়ংক্রিয়ভাবে Cloud-এ ব্যাকআপ হয় না।",
            if (english) "Cloud Sync Status" else "সিঙ্কের অবস্থা"
        ) {
            Toast.makeText(
                context,
                if (english) "Cloud sync is not connected yet." else "ক্লাউড সিঙ্ক এখনো সংযুক্ত করা হয়নি।",
                Toast.LENGTH_SHORT
            ).show()
        })
        UiKit.addGap(page, 16)

        val note = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 13), UiKit.dp(context, 12), UiKit.dp(context, 13), UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
        }
        note.addView(UiKit.text(
            context,
            if (english) "Your control matters" else "আপনার নিয়ন্ত্রণই গুরুত্বপূর্ণ",
            12f, AppColors.ink, true
        ))
        UiKit.addGap(note, 4)
        note.addView(UiKit.text(
            context,
            if (english) "You can review permissions at any time from Android Settings. This page does not upload, delete, or change your personal data." else "আপনি যেকোনো সময় Android Settings থেকে অনুমতি পর্যালোচনা করতে পারবেন। এই পেজ আপনার ব্যক্তিগত তথ্য Upload, Delete বা পরিবর্তন করে না।",
            10f, AppColors.muted
        ))
        page.addView(note)
        UiKit.addGap(page, 14)

        val close = UiKit.text(
            context,
            if (english) "Done" else "সম্পন্ন",
            14f, AppColors.white, true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 13), UiKit.dp(context, 12), UiKit.dp(context, 13))
            background = UiKit.rounded(AppColors.primary, 13)
            isClickable = true
            isFocusable = true
            setOnClickListener { onClose() }
        }
        page.addView(close, UiKit.params())
        return UiKit.scroll(context, page)
    }

    private fun infoCard(icon: String, title: String, description: String, action: String, click: () -> Unit): LinearLayout {
        val card = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 13), UiKit.dp(context, 12), UiKit.dp(context, 13), UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.white, 15, AppColors.border)
        }
        val top = UiKit.horizontal(context)
        val mark = UiKit.text(context, icon, 18f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 11)
        }
        top.addView(mark, LinearLayout.LayoutParams(36, 36))
        val heading = UiKit.text(context, title, 13f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 0), UiKit.dp(context, 0), UiKit.dp(context, 0))
        }
        top.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(top)
        UiKit.addGap(card, 7)
        card.addView(UiKit.text(context, description, 10f, AppColors.muted))
        UiKit.addGap(card, 9)
        val button = UiKit.text(context, action + "  ›", 11f, AppColors.primary, true).apply {
            isClickable = true
            isFocusable = true
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 4), UiKit.dp(context, 2), UiKit.dp(context, 4))
            setOnClickListener { click() }
        }
        card.addView(button)
        return card
    }

    private fun openAppDetails() {
        try {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:" + context.packageName)))
        } catch (_: Exception) {
            Toast.makeText(context, if (english) "Could not open Android settings." else "Android Settings খোলা যায়নি।", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openStorageSettings() = openAppDetails()
}
