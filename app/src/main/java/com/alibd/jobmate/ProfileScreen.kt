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
            top.addView(placeholder, LinearLayout.LayoutParams(UiKit.dp(context, 50), UiKit.dp(context, 50)))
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
            if (english) "Profile completion" else "প্রোফাইল সম্পন্ন", 10.5f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val completion = profileCompletion()
        val completionText = if (english) "$completion%" else completion.toString().map { "০১২৩৪৫৬৭৮৯"[it.digitToInt()] }.joinToString("") + "%"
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
        summary.addView(UiKit.text(context,
            if (english) "Complete each section to build your profile." else "প্রতিটি অংশের তথ্য যোগ করলে প্রোফাইল সম্পূর্ণ হবে।",
            9.5f, AppColors.muted).apply { setPadding(0, 6, 0, 0) })
        page.addView(summary)
        UiKit.addGap(page, 14)

        page.addView(UiKit.sectionTitle(context,
            if (english) "Profile Information" else "প্রোফাইলের তথ্য",
            if (english) "Edit each section separately" else "প্রতিটি অংশ আলাদাভাবে সম্পাদনা করুন"))
        UiKit.addGap(page, 8)
        val sections = ProfileSection.values()
        val icons = listOf("◎", "☎", "⌖", "▤")
        sections.forEachIndexed { index, section ->
            val title = if (english) listOf("Personal Information", "Contact Information", "Address Information", "Education & Experience")[index] else section.title
            val subtitle = if (english) listOf("Name, date of birth and identity", "Mobile number and email", "Present and permanent address", "Education and work experience")[index] else section.subtitle
            page.addView(compactRow(title, subtitle, icons[index]) { nav.openProfileSection(section) })
            UiKit.addGap(page, 7)
        }

        page.addView(compactRow(
            if (english) "Photo & Signature" else "ছবি ও স্বাক্ষর",
            if (english) "300×300 photo under 100 KB • 300×80 signature under 50 KB" else "ছবি 100 KB-এর কম • স্বাক্ষর 50 KB-এর কম",
            "▧"
        ) { nav.openProfileMedia() })
        UiKit.addGap(page, 7)

        page.addView(compactRow(
            if (english) "CV / Resume Builder" else "CV / Resume তৈরি",
            if (english) "Choose from 8 job-ready templates" else "চাকরির উপযোগী ৮টি Template",
            "▣"
        ) { nav.openCvResume() })
        UiKit.addGap(page, 7)

        val language = UiKit.horizontal(context).apply {
            setPadding(11, 9, 10, 9)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                AppPreferences.setLanguage(context, if (english) "bn" else "en")
                Toast.makeText(context, if (english) "বাংলা ভাষা চালু হয়েছে" else "English language enabled", Toast.LENGTH_SHORT).show()
                nav.refreshApp()
            }
        }
        language.addView(UiKit.text(context, "文", 17f, AppColors.primary, true))
        language.addView(UiKit.text(context,
            if (english) "Language / ভাষা" else "ভাষা / Language", 12f, AppColors.ink, true).apply {
            setPadding(UiKit.dp(context, 10), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        language.addView(UiKit.text(context, if (english) "বাংলা" else "English", 10.5f, AppColors.primary, true))
        page.addView(language)
        UiKit.addGap(page, 10)

        page.addView(UiKit.text(context,
            if (english) "Review spelling and dates before using your details in an application." else "আবেদনে ব্যবহারের আগে সব বানান ও তারিখ যাচাই করুন।",
            10f, AppColors.muted).apply { setPadding(3, 2, 3, 4) })
        return UiKit.scroll(context, page)
    }

    private fun profileCompletion(): Int {
        val personal = PersonalInformationStore.get(context)
        val contact = ContactInformationStore.get(context)
        val address = AddressInformationStore.get(context)
        val education = EducationStore.get(context)
        val checks = listOf(
            personal.fullNameEnglish.isNotBlank() || personal.fullNameBangla.isNotBlank(),
            personal.fatherName.isNotBlank(),
            personal.motherName.isNotBlank(),
            personal.dateOfBirth.isNotBlank(),
            personal.gender.isNotBlank(),
            contact.mobileNumber.isNotBlank() || contact.emailAddress.isNotBlank(),
            address.present.division.isNotBlank(),
            address.present.district.isNotBlank(),
            address.present.upazila.isNotBlank(),
            address.present.postOffice.isNotBlank(),
            address.present.postCode.isNotBlank(),
            address.present.villageRoadHouse.isNotBlank(),
            education.any { it.degree.isNotBlank() && it.institute.isNotBlank() && it.passingYear.isNotBlank() }
        )
        return (checks.count { it }.toFloat() / checks.size * 100).toInt()
    }

    private fun compactRow(title: String, subtitle: String, icon: String, click: () -> Unit): LinearLayout {
        val row = UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 13), UiKit.dp(context, 12), UiKit.dp(context, 13))
            minimumHeight = UiKit.dp(context, 76)
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 14), AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        row.addView(UiKit.text(context, icon, 17f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 10)
        }, LinearLayout.LayoutParams(UiKit.dp(context, 38), UiKit.dp(context, 38)))
        val labels = UiKit.vertical(context).apply { setPadding(9, 0, 3, 0) }
        labels.addView(UiKit.text(context, title, 14f, AppColors.ink, true))
        labels.addView(UiKit.text(context, subtitle, 11f, AppColors.muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, "›", 20f, AppColors.muted))
        return row
    }
}
