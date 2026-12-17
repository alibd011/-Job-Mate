package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.View
import android.widget.Toast

class AppPermissionsScreen(
    private val context: Context,
    private val onClose: () -> Unit
) {
    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "App Permissions" else "অ্যাপের অনুমতি",
            if (english) "Understand the access Job Mate may use" else "Job Mate কোন কাজে অনুমতি ব্যবহার করতে পারে তা জানুন"
        ))
        UiKit.addGap(page, 12)

        val card = UiKit.card(context)
        card.addView(UiKit.text(context, if (english) "Photos, images and files" else "ছবি, ইমেজ ও ফাইল", 14f, AppColors.ink, true))
        UiKit.addGap(card, 4)
        card.addView(UiKit.text(context,
            if (english) "Used when you choose a profile photo, signature, PDF or document. The Android file/photo picker may grant access only to the item you select; broad storage access is not requested by this screen."
            else "প্রোফাইল ছবি, স্বাক্ষর, PDF বা ডকুমেন্ট নির্বাচন করার সময় ব্যবহৃত হয়। Android-এর file/photo picker সাধারণত আপনার নির্বাচিত ফাইলেই প্রবেশাধিকার দেয়; এই পেজ থেকে পুরো স্টোরেজের অনুমতি চাওয়া হয় না।",
            10f, AppColors.muted))
        UiKit.addGap(card, 12)
        card.addView(UiKit.text(context, if (english) "Notifications" else "নোটিফিকেশন", 14f, AppColors.ink, true))
        UiKit.addGap(card, 4)
        card.addView(UiKit.text(context,
            if (english) "Android notification permission is declared for job, notice and reminder alerts. You can allow or deny it in system settings."
            else "চাকরি, নোটিশ ও রিমাইন্ডারের সতর্কতার জন্য Android notification permission ব্যবহৃত হয়। System Settings থেকে অনুমতি দিতে বা বন্ধ করতে পারবেন।",
            10f, AppColors.muted))
        UiKit.addGap(card, 12)
        card.addView(UiKit.text(context, if (english) "Camera" else "ক্যামেরা", 14f, AppColors.ink, true))
        UiKit.addGap(card, 4)
        card.addView(UiKit.text(context,
            if (english) "Camera access is not declared as a runtime permission in the current app manifest. If you choose an image, the Android picker handles the selection."
            else "বর্তমান অ্যাপের Manifest-এ Camera runtime permission ঘোষণা করা নেই। ছবি নির্বাচন করলে Android picker দিয়ে নির্বাচন হবে।",
            10f, AppColors.muted))
        page.addView(card)
        UiKit.addGap(page, 12)

        val manage = UiKit.card(context)
        manage.addView(UiKit.actionRow(context,
            if (english) "Manage Android Permissions" else "Android অনুমতি পরিচালনা করুন",
            if (english) "View the actual permissions and app access on this device" else "এই ডিভাইসে Job Mate-এর প্রকৃত অনুমতি ও অ্যাক্সেস দেখুন",
            "⚙") {
            try {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:" + context.packageName)))
            } catch (_: Exception) {
                Toast.makeText(context, if (english) "Could not open Android settings" else "Android Settings খোলা যায়নি", Toast.LENGTH_SHORT).show()
            }
        })
        page.addView(manage)
        UiKit.addGap(page, 10)
        page.addView(UiKit.text(context,
            if (english) "Permission availability and status are controlled by Android and may vary by device and OS version. Denying access can limit the related feature."
            else "অনুমতির অবস্থা Android নিয়ন্ত্রণ করে এবং ডিভাইস/OS অনুযায়ী ভিন্ন হতে পারে। অনুমতি না দিলে সংশ্লিষ্ট ফিচার সীমিত হতে পারে।",
            10f, AppColors.muted))
        UiKit.addGap(page, 12)
        page.addView(UiKit.actionRow(context, if (english) "Done" else "সম্পন্ন", "", "✓", onClose))
        return UiKit.scroll(context, page)
    }
}
