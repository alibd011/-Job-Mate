package com.alibd.jobmate

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class SidebarScreen(private val context: Context, private val nav: AppNavigator) {
    private val english get() = AppPreferences.isEnglish(context)

    fun show() {
        val dialog = Dialog(context)
        val page = UiKit.vertical(context, AppColors.background).apply {
            setPadding(UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18))
        }
        val scroll = ScrollView(context).apply {
            isFillViewport = true
            addView(page)
        }

        val top = UiKit.horizontal(context)
        val brand = UiKit.vertical(context)
        brand.addView(UiKit.text(context, "Job Mate", 21f, AppColors.ink, true))
        brand.addView(UiKit.text(context,
            if (english) "Your career companion" else "আপনার ক্যারিয়ারের সহযাত্রী",
            11f, AppColors.muted))
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val close = UiKit.text(context, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            isClickable = true
            setOnClickListener { dialog.dismiss() }
        }
        top.addView(close, LinearLayout.LayoutParams(UiKit.dp(context, 42), UiKit.dp(context, 42)))
        page.addView(top)
        UiKit.addGap(page, 16)

        val profile = UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14))
            background = UiKit.rounded(AppColors.white, 17, AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { dialog.dismiss(); nav.openTab(AppTab.PROFILE) }
        }
        val avatar = UiKit.text(context, "A", 23f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 28)
        }
        profile.addView(avatar, LinearLayout.LayoutParams(UiKit.dp(context, 50), UiKit.dp(context, 50)))
        val profileText = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 12), UiKit.dp(context, 0), UiKit.dp(context, 0), UiKit.dp(context, 0)) }
        profileText.addView(UiKit.text(context,
            if (english) "Your Profile" else "আপনার প্রোফাইল",
            15f, AppColors.ink, true))
        profileText.addView(UiKit.text(context,
            if (english) "View and update personal details" else "ব্যক্তিগত তথ্য দেখুন ও আপডেট করুন",
            10f, AppColors.muted))
        profile.addView(profileText, LinearLayout.LayoutParams(0, -2, 1f))
        profile.addView(UiKit.text(context, "›", 23f, AppColors.muted))
        page.addView(profile)
        UiKit.addGap(page, 18)

        page.addView(sectionLabel(if (english) "OVERVIEW" else "এক নজরে"))
        UiKit.addGap(page, 9)
        val grid = UiKit.vertical(context)
        val rowOne = UiKit.horizontal(context)
        rowOne.addView(overviewCard(
            if (english) "Data Sync" else "ডেটা Sync",
            if (english) "Backup & restore" else "ব্যাকআপ ও রিস্টোর",
            android.R.drawable.stat_notify_sync
        ) { showInfo(if (english) "Cloud sync is not connected yet." else "ক্লাউড Sync এখনো সংযুক্ত করা হয়নি।") },
            LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 6 })
        rowOne.addView(overviewCard(
            if (english) "Storage" else "স্টোরেজ",
            if (english) "Manage app storage" else "অ্যাপের স্টোরেজ",
            android.R.drawable.ic_menu_manage
        ) { openStorageSettings() }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = 6 })
        grid.addView(rowOne)
        UiKit.addGap(grid, 9)
        val rowTwo = UiKit.horizontal(context)
        rowTwo.addView(overviewCard(
            if (english) "Notifications" else "নোটিফিকেশন",
            if (english) "Sound & vibration" else "শব্দ ও ভাইব্রেশন",
            android.R.drawable.ic_lock_idle_alarm
        ) { openNotificationSettings() },
            LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 6 })
        rowTwo.addView(overviewCard(
            if (english) "Appearance" else "অ্যাপের রূপ",
            if (english) "Theme & language" else "থিম ও ভাষা",
            android.R.drawable.ic_menu_preferences
        ) { dialog.dismiss(); nav.openSettings() },
            LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = 6 })
        grid.addView(rowTwo)
        page.addView(grid)
        UiKit.addGap(page, 18)

        page.addView(sectionLabel(if (english) "RECENT NOTIFICATIONS" else "সাম্প্রতিক নোটিফিকেশন"))
        UiKit.addGap(page, 9)
        val notifications = UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context, 13), UiKit.dp(context, 14), UiKit.dp(context, 13), UiKit.dp(context, 14))
            background = UiKit.rounded(AppColors.white, 15, AppColors.border)
        }
        val bell = iconView(android.R.drawable.ic_lock_idle_alarm, AppColors.muted, 22)
        bell.background = UiKit.rounded(AppColors.background, 12)
        notifications.addView(bell, LinearLayout.LayoutParams(40, 40))
        val emptyText = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 11), UiKit.dp(context, 0), UiKit.dp(context, 0), UiKit.dp(context, 0)) }
        emptyText.addView(UiKit.text(context,
            if (english) "No recent notifications" else "নতুন কোনো নোটিফিকেশন নেই",
            12f, AppColors.ink, true))
        emptyText.addView(UiKit.text(context,
            if (english) "New updates will appear here." else "নতুন আপডেট এখানে দেখা যাবে।",
            10f, AppColors.muted))
        notifications.addView(emptyText, LinearLayout.LayoutParams(0, -2, 1f))
        page.addView(notifications)
        UiKit.addGap(page, 18)

        page.addView(sectionLabel(if (english) "MORE" else "অন্যান্য"))
        UiKit.addGap(page, 9)
        page.addView(actionRow(
            if (english) "Share Job Mate" else "Job Mate শেয়ার করুন",
            if (english) "Invite friends to use the app" else "বন্ধুদের অ্যাপটি ব্যবহারের আমন্ত্রণ জানান",
            android.R.drawable.ic_menu_share
        ) { shareApp() })
        UiKit.addGap(page, 7)
        page.addView(actionRow(
            if (english) "Apps Update Now" else "অ্যাপ আপডেট",
            if (english) "Check the latest app version" else "সর্বশেষ ভার্সন যাচাই করুন",
            android.R.drawable.ic_menu_save
        ) { nav.openAppUpdate() })
        UiKit.addGap(page, 7)
        UiKit.addGap(page, 7)
        page.addView(actionRow(
            if (english) "App Version" else "অ্যাপ ভার্সন",
            if (english) "App name and version details" else "অ্যাপের নাম ও ভার্সনের তথ্য",
            android.R.drawable.ic_menu_info_details
        ) { nav.openAppVersionInfo() })
        page.addView(actionRow(
            if (english) "Privacy & Security" else "গোপনীয়তা ও নিরাপত্তা",
            if (english) "App permissions and privacy" else "অ্যাপের অনুমতি ও গোপনীয়তা",
            android.R.drawable.ic_lock_lock
        ) { nav.openPrivacySecurity() })
        UiKit.addGap(page, 7)
        page.addView(actionRow(
            if (english) "Help & Feedback" else "সাহায্য ও মতামত",
            if (english) "Contact and support" else "সহায়তা ও মতামত জানান",
            android.R.drawable.ic_menu_help
        ) { nav.openHelpFeedback() })
        UiKit.addGap(page, 7)
        page.addView(actionRow(
            if (english) "Rate App" else "অ্যাপ রেটিং দিন",
            if (english) "Share your feedback" else "আপনার মতামত জানান",
            android.R.drawable.btn_star_big_off
        ) { nav.openRateApp() })
        UiKit.addGap(page, 7)
        page.addView(actionRow(
            if (english) "About Job Mate" else "Job Mate সম্পর্কে",
            if (english) "App information" else "অ্যাপের তথ্য",
            android.R.drawable.ic_menu_info_details
        ) { nav.openAbout() })
        UiKit.addGap(page, 7)
        page.addView(actionRow(
            if (english) "Logout" else "লগআউট",
            if (english) "Sign out of your account" else "আপনার অ্যাকাউন্ট থেকে বের হন",
            android.R.drawable.ic_lock_power_off
        ) {
            showLogoutConfirmation()
        })
        UiKit.addGap(page, 14)
        page.addView(UiKit.text(context, "Job Mate", 11f, AppColors.muted, true).apply {
            gravity = Gravity.CENTER
        })

        // Admin entry is shown only when this signed-in UID has an admin record.
        com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid?.let { currentUid ->
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("admins").document(currentUid).get()
                .addOnSuccessListener { adminDoc ->
                    if (adminDoc.exists()) {
                        UiKit.addGap(page, 7)
                        page.addView(actionRow(
                            if (english) "Admin Panel" else "Admin প্যানেল",
                            if (english) "Manage Job Mate" else "অ্যাপ পরিচালনা করুন",
                            android.R.drawable.ic_menu_manage
                        ) { dialog.dismiss(); nav.openAdminPanel() })
                    }
                }
                 .addOnFailureListener { error ->
                    Toast.makeText(context,
                        "Admin যাচাই ব্যর্থ: ${error.message ?: error.javaClass.simpleName}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        dialog.setContentView(scroll)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun sectionLabel(value: String): TextView =
        UiKit.text(context, value, 11f, AppColors.muted, true)

    private fun overviewCard(title: String, subtitle: String, icon: Int, click: () -> Unit): LinearLayout {
        val card = UiKit.vertical(context, AppColors.white).apply {
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.white, 15, AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        val top = UiKit.horizontal(context)
        val symbol = iconView(icon, AppColors.primary, 21).apply {
            background = UiKit.rounded(AppColors.primaryLight, 10)
        }
        top.addView(symbol, LinearLayout.LayoutParams(34, 34))
        card.addView(top)
        UiKit.addGap(card, 8)
        card.addView(UiKit.text(context, title, 12f, AppColors.ink, true))
        card.addView(UiKit.text(context, subtitle, 9f, AppColors.muted))
        return card
    }

    private fun actionRow(title: String, subtitle: String, icon: Int, click: () -> Unit): LinearLayout {
        val row = UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.white, 14, AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        val mark = iconView(icon, AppColors.primary, 20).apply {
            background = UiKit.rounded(AppColors.background, 10)
        }
        row.addView(mark, LinearLayout.LayoutParams(36, 36))
        val labels = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 10), UiKit.dp(context, 0), UiKit.dp(context, 4), UiKit.dp(context, 0)) }
        labels.addView(UiKit.text(context, title, 12f, AppColors.ink, true))
        labels.addView(UiKit.text(context, subtitle, 9f, AppColors.muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, "›", 21f, AppColors.muted))
        return row
    }

    private fun iconView(resourceId: Int, tint: Int, sizeDp: Int): ImageView =
        ImageView(context).apply {
            setImageResource(resourceId)
            setColorFilter(tint)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(UiKit.dp(context, 7), UiKit.dp(context, 7), UiKit.dp(context, 7), UiKit.dp(context, 7))
            contentDescription = "Menu icon"
        }

    private fun shareApp() {
        val message = if (english) {
            "Try Job Mate — your career companion for job circulars, CV building and job preparation."
        } else {
            "Job Mate ব্যবহার করে দেখুন — চাকরির সার্কুলার, CV তৈরি ও চাকরির প্রস্তুতির জন্য আপনার ক্যারিয়ার সহযাত্রী।"
        }
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(
                intent,
                if (english) "Share Job Mate" else "Job Mate শেয়ার করুন"
            ))
        } catch (_: Exception) {
            showInfo(if (english) "Unable to open the share menu." else "শেয়ার মেনু খোলা যায়নি।")
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(context)
            .setTitle(if (english) "Logout" else "লগআউট")
            .setMessage(
                if (english) "Do you want to log out of Job Mate?" 
                else "আপনি কি Job Mate থেকে লগআউট করতে চান?"
            )
            .setNegativeButton(if (english) "Cancel" else "বাতিল", null)
            .setPositiveButton(if (english) "Logout" else "লগআউট") { _, _ ->
                val auth = (context as? android.app.Activity)?.let { JobMateAuth.auth(it) }
                if (auth == null) {
                    showInfo(if (english) "Firebase authentication is unavailable. Please check the app configuration."
                        else "Firebase লগইন সেবা পাওয়া যাচ্ছে না। অ্যাপের Firebase সেটআপ যাচাই করুন।")
                } else if (auth.currentUser == null) {
                    showInfo(if (english) "No account is currently signed in."
                        else "এখন কোনো অ্যাকাউন্ট লগইন করা নেই।")
                } else {
                    auth.signOut()
                    nav.logoutAccount()
                }
            }
            .show()
    }

    private fun showInfo(message: String) {
        AlertDialog.Builder(context)
            .setMessage(message)
            .setPositiveButton(if (english) "OK" else "ঠিক আছে", null)
            .show()
    }

    private fun openNotificationSettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
        } catch (_: Exception) { openAppSettings() }
    }

    private fun openStorageSettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:" + context.packageName)))
        } catch (_: Exception) { showInfo(if (english) "Could not open storage settings." else "স্টোরেজ সেটিংস খোলা যায়নি।") }
    }

    private fun openAppSettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:" + context.packageName)))
        } catch (_: Exception) { showInfo(if (english) "Could not open app settings." else "অ্যাপ সেটিংস খোলা যায়নি।") }
    }
}
