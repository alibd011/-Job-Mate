package com.alibd.jobmate

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast

class BackupRestoreScreen(
    private val context: Context,
    private val onClose: () -> Unit,
    private val onBackup: () -> Unit,
    private val onRestore: () -> Unit,\n    private val onAutoSetup: () -> Unit\n) {
    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Backup & Restore" else "ব্যাকআপ ও রিস্টোর",
            if (english) "Keep your Job Mate data safe and recoverable" else "আপনার Job Mate-এর তথ্য নিরাপদে ব্যাকআপ রাখুন"
        ))
        UiKit.addGap(page, 12)

        val status = UiKit.card(context, 14)
        status.addView(UiKit.text(context, if (english) "Backup status" else "ব্যাকআপের অবস্থা", 14f, AppColors.ink, true))
        UiKit.addGap(status, 8)
        val statusRow = UiKit.horizontal(context)
        statusRow.addView(UiKit.text(context, "●", 13f, 0xFFE0A23B.toInt(), true))
        statusRow.addView(UiKit.text(context,
            if (english) "Manual Drive backup is available" else "ম্যানুয়াল Drive ব্যাকআপ ব্যবহার করা যাবে",
            12f, AppColors.ink, true).apply { setPadding(8, 0, 0, 0) })
        status.addView(statusRow)
        UiKit.addGap(status, 6)
        status.addView(UiKit.text(context,
            if (english) "Connect Firebase and Google Drive to enable automatic backup and restore."
            else "স্বয়ংক্রিয় ব্যাকআপ ও রিস্টোর চালু করতে Firebase এবং Google Drive সংযোগ প্রয়োজন।",
            10f, AppColors.muted))
        page.addView(status)
        UiKit.addGap(page, 12)

        val destinations = UiKit.card(context, 14)
        destinations.addView(UiKit.text(context, if (english) "Backup locations" else "ব্যাকআপের স্থান", 14f, AppColors.ink, true))
        UiKit.addGap(destinations, 8)
        addLocation(destinations, "☁", "Firebase",
            if (english) "Profile, photo/signature, education & experience, saved jobs and applications"
            else "প্রোফাইল, ছবি/স্বাক্ষর, শিক্ষা ও অভিজ্ঞতা, সংরক্ষিত চাকরি ও আবেদন",
            english)
        UiKit.addGap(destinations, 10)
        addLocation(destinations, "◉", "Google Drive",
            if (english) "Full app backup, including Firebase data, notices, reminders, fee records, CVs, settings and local app data"
            else "Firebase-এর তথ্যসহ সম্পূর্ণ অ্যাপ ব্যাকআপ—নোটিশ, রিমাইন্ডার, ফি, CV, সেটিংস ও স্থানীয় অ্যাপ ডেটা",
            english)
        page.addView(destinations)
        UiKit.addGap(page, 12)

        val actions = UiKit.card(context, 14)
        actions.addView(UiKit.text(context, if (english) "Backup actions" else "ব্যাকআপের কাজ", 14f, AppColors.ink, true))
        UiKit.addGap(actions, 6)
        actions.addView(UiKit.actionRow(context,
            if (english) "Backup Now" else "এখনই ব্যাকআপ",
            if (english) "Create a fresh backup when cloud services are connected" else "ক্লাউড সংযোগ হলে নতুন ব্যাকআপ তৈরি করুন",
            "↑") { unavailable(english) })
        UiKit.addGap(actions, 8)
        actions.addView(UiKit.actionRow(context,
            if (english) "Restore Backup" else "ব্যাকআপ রিস্টোর",
            if (english) "Recover your data from Google Drive" else "Google Drive থেকে আপনার তথ্য ফিরিয়ে আনুন",
            "↻") { unavailable(english) })
        UiKit.addGap(actions, 8)
        actions.addView(UiKit.actionRow(context,
            if (english) "Automatic Backup" else "স্বয়ংক্রিয় ব্যাকআপ",
            if (english) "Waiting for Firebase and Google Drive setup" else "Firebase ও Google Drive সেটআপের অপেক্ষায়",
            "⟳") { unavailable(english) })
        page.addView(actions)
        UiKit.addGap(page, 12)

        val note = UiKit.card(context, 12)
        note.addView(UiKit.text(context,
            if (english) "Privacy note" else "গোপনীয়তার তথ্য",
            12f, AppColors.ink, true))
        UiKit.addGap(note, 4)
        note.addView(UiKit.text(context,
            if (english) "Passwords, sign-in tokens and Teletalk credentials must remain encrypted on this device and will not be uploaded as readable data."
            else "পাসওয়ার্ড, সাইন-ইন টোকেন ও Teletalk-এর গোপন তথ্য এই ডিভাইসে এনক্রিপ্ট করা থাকবে; পড়ার উপযোগী অবস্থায় ক্লাউডে পাঠানো হবে না।",
            10f, AppColors.muted))
        page.addView(note)
        UiKit.addGap(page, 14)
        page.addView(UiKit.actionRow(context, if (english) "Done" else "সম্পন্ন", "", "✓", onClose))
        return UiKit.scroll(context, page)
    }

    private fun addLocation(parent: LinearLayout, icon: String, title: String, detail: String, english: Boolean) {
        val row = UiKit.horizontal(context)
        row.addView(UiKit.text(context, icon, 19f, AppColors.primary, true))
        val labels = UiKit.vertical(context)
        labels.addView(UiKit.text(context, title, 12f, AppColors.ink, true))
        labels.addView(UiKit.text(context, detail, 10f, AppColors.muted))
        labels.setPadding(9, 0, 0, 0)
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        parent.addView(row)
    }

    private fun unavailable(english: Boolean) {
        Toast.makeText(context,
            if (english) "Cloud backup is not connected yet" else "ক্লাউড ব্যাকআপ এখনো সংযুক্ত হয়নি",
            Toast.LENGTH_SHORT).show()
    }
}
