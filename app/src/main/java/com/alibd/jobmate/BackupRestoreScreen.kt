package com.alibd.jobmate

import android.content.Context
import android.view.View
import android.widget.LinearLayout

class BackupRestoreScreen(
    private val context: Context,
    private val onClose: () -> Unit,
    private val onBackup: () -> Unit,
    private val onRestore: () -> Unit,
    private val onAutoSetup: () -> Unit
) {
    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Backup & Restore" else "ব্যাকআপ ও রিস্টোর",
            if (english) "Save and recover your Job Mate data" else "Job Mate-এর তথ্য ব্যাকআপ ও ফিরিয়ে আনুন"
        ))
        UiKit.addGap(page, 12)

        val status = UiKit.card(context, 14)
        status.addView(UiKit.text(context,
            if (english) "Google Drive backup" else "Google Drive ব্যাকআপ",
            14f, AppColors.ink, true))
        UiKit.addGap(status, 6)
        status.addView(UiKit.text(context,
            if (english) "ZIP backup and daily scheduled backup are available after selecting a Drive folder. Supported profile, education, saved jobs and applications also sync with Firebase."
            else "Drive Folder নির্বাচন করলে ZIP Backup ও দৈনিক Scheduled Backup চালু হবে। Profile, Education, Saved Jobs ও Applications-এর সমর্থিত তথ্য Firebase-এও Sync হয়।",
            11f, AppColors.muted))
        UiKit.addGap(status, 8)
        val backupPrefs = context.getSharedPreferences(BackupScheduler.PREFS, Context.MODE_PRIVATE)
        val backupState = backupPrefs.getString("backup_status", "not_started") ?: "not_started"
        val lastBackupAt = backupPrefs.getLong("last_auto_backup_at", 0L)
        val statusText = when (backupState) {
            "running" -> if (english) "Backup status: In progress…" else "ব্যাকআপ অবস্থা: চলছে…"
            "success" -> if (english) "Backup status: Successful" else "ব্যাকআপ অবস্থা: সফল"
            "failed" -> if (english) "Backup status: Failed — " + (backupPrefs.getString("backup_last_error", "Please try again") ?: "Please try again")
                else "ব্যাকআপ ব্যর্থ — " + (backupPrefs.getString("backup_last_error", "আবার চেষ্টা করুন") ?: "আবার চেষ্টা করুন")
            "waiting_for_folder" -> if (english) "Select a Drive folder to start automatic backup" else "স্বয়ংক্রিয় ব্যাকআপ চালু করতে Drive Folder নির্বাচন করুন"
            else -> if (english) "No automatic backup completed yet" else "এখনো কোনো স্বয়ংক্রিয় ব্যাকআপ সম্পন্ন হয়নি"
        }
        status.addView(UiKit.text(context, statusText, 11f,
            if (backupState == "failed") AppColors.orange else if (backupState == "success") AppColors.green else AppColors.primary, true))
        if (lastBackupAt > 0L) {
            val date = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
                .format(java.util.Date(lastBackupAt))
            status.addView(UiKit.text(context,
                if (english) "Last successful backup: $date" else "সর্বশেষ সফল ব্যাকআপ: $date",
                10f, AppColors.muted))
        }
        status.addView(UiKit.text(context,
            if (english) "Keeps the latest 7 automatic ZIP backups in the selected folder." else "নির্বাচিত Folder-এ সর্বশেষ ৭টি Automatic ZIP Backup রাখা হবে।",
            10f, AppColors.muted))
        page.addView(status)
        UiKit.addGap(page, 12)

        val destinations = UiKit.card(context, 14)
        destinations.addView(UiKit.text(context,
            if (english) "Backup contents" else "ব্যাকআপে যা থাকবে",
            14f, AppColors.ink, true))
        UiKit.addGap(destinations, 8)
        addLocation(destinations, "▣",
            if (english) "App files and databases" else "অ্যাপ ফাইল ও Database",
            if (english) "Private files, preferences, local databases and app documents" else "Private Files, Preferences, Local Database ও অ্যাপের Documents",
            english)
        UiKit.addGap(destinations, 10)
        addLocation(destinations, "☁",
            if (english) "Google Drive" else "Google Drive",
            if (english) "ZIP archive saved to a folder you choose in Drive or device storage" else "আপনার নির্বাচিত Drive Folder অথবা ফোনের Storage-এ ZIP Backup",
            english)
        page.addView(destinations)
        UiKit.addGap(page, 12)

        val actions = UiKit.card(context, 14)
        actions.addView(UiKit.text(context,
            if (english) "Backup actions" else "ব্যাকআপের কাজ",
            14f, AppColors.ink, true))
        UiKit.addGap(actions, 6)
        actions.addView(UiKit.actionRow(context,
            if (english) "Backup Now" else "এখনই ব্যাকআপ",
            if (english) "Create a ZIP backup in Drive or device storage" else "Drive অথবা ফোনে ZIP Backup তৈরি করুন",
            "↑", onBackup))
        UiKit.addGap(actions, 8)
        actions.addView(UiKit.actionRow(context,
            if (english) "Restore Backup" else "ব্যাকআপ রিস্টোর",
            if (english) "Restore from a Job Mate ZIP archive" else "Job Mate ZIP Backup থেকে তথ্য ফিরিয়ে আনুন",
            "↻", onRestore))
        UiKit.addGap(actions, 8)
        actions.addView(UiKit.actionRow(context,
            if (english) "Set up Daily Automatic Backup" else "দৈনিক স্বয়ংক্রিয় ব্যাকআপ চালু করুন",
            if (english) "Choose a Google Drive folder; backup runs daily" else "Google Drive Folder নির্বাচন করুন; প্রতিদিন Backup হবে",
            "⟳", onAutoSetup))
        page.addView(actions)
        UiKit.addGap(page, 12)

        val note = UiKit.card(context, 12)
        note.addView(UiKit.text(context,
            if (english) "Privacy and restore note" else "গোপনীয়তা ও রিস্টোর তথ্য",
            12f, AppColors.ink, true))
        UiKit.addGap(note, 4)
        note.addView(UiKit.text(context,
            if (english) "Passwords and Teletalk secrets are not intentionally exported as readable credentials. Android Keystore keys are device-bound; encrypted secrets may only restore on the original device. Close and reopen the app after restoring."
            else "পাসওয়ার্ড ও Teletalk-এর গোপন তথ্য পড়ার উপযোগী Credential হিসেবে Export করা হয় না। Android Keystore Key ডিভাইস-নির্ভর; এনক্রিপ্ট করা তথ্য মূল ডিভাইসেই Restore হতে পারে। Restore-এর পর অ্যাপ বন্ধ করে আবার খুলুন।",
            10f, AppColors.muted))
        page.addView(note)
        UiKit.addGap(page, 14)
        page.addView(UiKit.actionRow(context,
            if (english) "Done" else "সম্পন্ন", "", "✓", onClose))
        return UiKit.scroll(context, page)
    }

    private fun addLocation(parent: LinearLayout, icon: String, title: String, detail: String, english: Boolean) {
        val row = UiKit.horizontal(context)
        row.addView(UiKit.text(context, icon, 19f, AppColors.primary, true))
        val labels = UiKit.vertical(context)
        labels.addView(UiKit.text(context, title, 12f, AppColors.ink, true))
        labels.addView(UiKit.text(context, detail, 10f, AppColors.muted))
        labels.setPadding(UiKit.dp(context, 9), UiKit.dp(context, 0), UiKit.dp(context, 0), UiKit.dp(context, 0))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        parent.addView(row)
    }
}
