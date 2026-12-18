package com.alibd.jobmate

import android.content.Context
import android.content.res.ColorStateList
import android.widget.ProgressBar
import android.view.Gravity
import android.view.View
import android.graphics.BitmapFactory
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast

class ProfileScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 16)) }
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "My Profile" else "আমার প্রোফাইল",
            if (english) "Keep your job application information in one place" else "আবেদনের প্রয়োজনীয় তথ্য এক জায়গায় রাখুন"
        ))
        UiKit.addGap(page, 10)

        val summary = UiKit.card(context, 13)
        val top = UiKit.horizontal(context)
        val avatarPath = ProfileMediaStore.path(context, "photo")
        val avatar = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = UiKit.rounded(AppColors.primaryLight, 25)
            clipToOutline = true
            if (avatarPath != null) {
                setImageBitmap(BitmapFactory.decodeFile(avatarPath))
            } else {
                setImageDrawable(null)
                background = UiKit.rounded(AppColors.primaryLight, 25)
            }
            contentDescription = if (english) "Profile picture" else "প্রোফাইল ছবি"
            isClickable = true
            isFocusable = true
            setOnClickListener { nav.openProfileMedia() }
        }
        if (avatarPath == null) {
            // Keep the initial placeholder when no profile photo has been uploaded.
            val placeholder = UiKit.text(context, "J", 22f, AppColors.primary, true).apply {
                gravity = Gravity.CENTER
                background = UiKit.rounded(AppColors.primaryLight, 25)
                isClickable = true
                setOnClickListener { nav.openProfileMedia() }
            }
            top.addView(placeholder, LinearLayout.LayoutParams(UiKit.dp(context, 66), UiKit.dp(context, 66)))
        } else {
            top.addView(avatar, LinearLayout.LayoutParams(UiKit.dp(context, 50), UiKit.dp(context, 50)))
        }
        val identity = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 10), 0, 0, 0) }
        identity.addView(UiKit.text(context,
            PersonalInformationStore.get(context).fullNameBangla.ifBlank { PersonalInformationStore.get(context).fullNameEnglish }.ifBlank { if (english) "Your name" else "আপনার নাম" }, 14f, AppColors.ink, true))
        identity.addView(UiKit.text(context,
            ContactInformationStore.get(context).emailAddress.ifBlank { ContactInformationStore.get(context).mobileNumber }.ifBlank { if (english) "Add email or phone" else "ইমেইল বা ফোন যোগ করুন" }, 10.5f, AppColors.muted))
        top.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(UiKit.text(context, "✎", 17f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 8), UiKit.dp(context, 8), UiKit.dp(context, 8), UiKit.dp(context, 8))
            background = UiKit.rounded(AppColors.primaryLight, 10)
            setOnClickListener { nav.openProfileSection(ProfileSection.PERSONAL) }
        }, LinearLayout.LayoutParams(UiKit.dp(context, 38), UiKit.dp(context, 38)))
        summary.addView(top)
        UiKit.addGap(summary, 12)
        val progressRow = UiKit.horizontal(context)
        progressRow.addView(UiKit.text(context,
            if (english) "Signature" else "স্বাক্ষর", 10.5f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val completion = ProfileCompletionCalculator.calculate(context)
        val completionText = if (english) "$completion%" else completion.toString().map { "০১২৩৪৫৬৭৮৯"[it.digitToInt()] }.joinToString("") + "%"
        val signaturePath = ProfileMediaStore.path(context, "signature")
        if (signaturePath != null) {
            progressRow.addView(ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(BitmapFactory.decodeFile(signaturePath))
                contentDescription = if (english) "Saved signature" else "সংরক্ষিত স্বাক্ষর"
            }, LinearLayout.LayoutParams(UiKit.dp(context, 92), UiKit.dp(context, 28)))
        }
        progressRow.addView(UiKit.text(context, completionText, 11f, AppColors.primary, true))
        summary.addView(progressRow)
        UiKit.addGap(summary, 6)
        summary.addView(ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = completion
            progressTintList = ColorStateList.valueOf(AppColors.green)
            progressBackgroundTintList = ColorStateList.valueOf(AppColors.primaryLight)
            isIndeterminate = false
            contentDescription = if (english) "Profile completion ${completion} percent" else "প্রোফাইল ${completion}% সম্পন্ন"
        }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 12)))
         page.addView(summary)
        UiKit.addGap(page, 14)

        page.addView(UiKit.sectionTitle(context,
            if (english) "Profile Information" else "প্রোফাইলের তথ্য"))
        UiKit.addGap(page, 8)
        val sections = ProfileSection.values()
        val icons = listOf(android.R.drawable.ic_menu_myplaces, android.R.drawable.ic_menu_call, android.R.drawable.ic_menu_mylocation, android.R.drawable.ic_menu_agenda)
        sections.forEachIndexed { index, section ->
            val title = if (english) listOf("Personal Information", "Contact Information", "Address Information", "Education & Experience")[index] else section.title
            page.addView(compactRow(title, "", icons[index]) { nav.openProfileSection(section) })
            UiKit.addGap(page, 7)
        }

        page.addView(compactRow(
            if (english) "Photo & Signature" else "ছবি ও স্বাক্ষর",
            "",
            android.R.drawable.ic_menu_gallery
        ) { nav.openProfileMedia() })
        UiKit.addGap(page, 7)

         return UiKit.scroll(context, page)
    }

    private fun compactRow(title: String, subtitle: String, icon: Int, click: () -> Unit): LinearLayout {
        val row = UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 13), UiKit.dp(context, 12), UiKit.dp(context, 13))
            minimumHeight = UiKit.dp(context, 76)
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 14), AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        row.addView(ImageView(context).apply {
            setImageResource(icon)
            imageTintList = ColorStateList.valueOf(AppColors.primary)
            scaleType = ImageView.ScaleType.CENTER
            setPadding(UiKit.dp(context, 9), UiKit.dp(context, 9), UiKit.dp(context, 9), UiKit.dp(context, 9))
            background = UiKit.rounded(AppColors.primaryLight, 10)
            contentDescription = title
        }, LinearLayout.LayoutParams(UiKit.dp(context, 38), UiKit.dp(context, 38)))
        val labels = UiKit.vertical(context).apply { setPadding(9, 0, 3, 0) }
        labels.addView(UiKit.text(context, title, 14f, AppColors.ink, true))
        if (subtitle.isNotBlank()) labels.addView(UiKit.text(context, subtitle, 11f, AppColors.muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, "›", 20f, AppColors.muted))
        return row
    }
}
