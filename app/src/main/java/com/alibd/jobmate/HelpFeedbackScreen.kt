package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast

class HelpFeedbackScreen(private val context: Context) {
    private val english get() = AppPreferences.isEnglish(context)

    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Help & Feedback" else "সাহায্য ও মতামত",
            if (english) "Guidance and ways to share your feedback" else "ব্যবহার নির্দেশনা ও মতামত জানানোর উপায়"
        ))
        UiKit.addGap(page, 14)

        page.addView(UiKit.actionRow(
            context,
            if (english) "How to use Job Mate" else "Job Mate ব্যবহারবিধি",
            if (english) "Learn about the main app features" else "অ্যাপের প্রধান ফিচারগুলো সম্পর্কে জানুন",
            "?"
        ) { showHowTo() })
        UiKit.addGap(page, 8)
        page.addView(UiKit.actionRow(
            context,
            if (english) "Email Support" else "ইমেইল সাপোর্ট",
            if (english) "Support email is not configured yet" else "সাপোর্ট ইমেইল ঠিকানা এখনো যুক্ত করা হয়নি",
            "@"
        ) {
            Toast.makeText(
                context,
                if (english) "Support email address is not available yet." else "সাপোর্ট ইমেইল ঠিকানা এখনো দেওয়া হয়নি।",
                Toast.LENGTH_LONG
            ).show()
        })
        UiKit.addGap(page, 14)

        val feedback = UiKit.card(context, 14)
        feedback.addView(UiKit.text(
            context, if (english) "Send Feedback / Report a Bug" else "মতামত জানান / সমস্যা রিপোর্ট করুন",
            15f, AppColors.ink, true
        ))
        UiKit.addGap(feedback, 10)

        val subject = EditText(context).apply {
            hint = if (english) "Subject" else "বিষয়"
            textSize = 13f
            setSingleLine(true)
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.background, 12, AppColors.border)
        }
        feedback.addView(subject, UiKit.params())
        UiKit.addGap(feedback, 8)

        val category = Spinner(context)
        val categories = if (english) {
            listOf("Feedback", "Bug Report", "Feature Request", "Other")
        } else {
            listOf("মতামত", "সমস্যা রিপোর্ট", "নতুন ফিচারের অনুরোধ", "অন্যান্য")
        }
        category.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, categories)
        feedback.addView(category, UiKit.params())
        UiKit.addGap(feedback, 8)

        val message = EditText(context).apply {
            hint = if (english) "Write your message..." else "আপনার বার্তা লিখুন..."
            textSize = 13f
            minLines = 4
            gravity = android.view.Gravity.TOP
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.background, 12, AppColors.border)
        }
        feedback.addView(message, UiKit.params(-1, 112))
        UiKit.addGap(feedback, 10)

        val submit = UiKit.text(
            context,
            if (english) "Share Feedback" else "মতামত শেয়ার করুন",
            13f, AppColors.white, true
        ).apply {
            gravity = android.view.Gravity.CENTER
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.primary, 12)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val body = message.text.toString().trim()
                if (body.isBlank()) {
                    message.error = if (english) "Please write a message" else "বার্তা লিখুন"
                    return@setOnClickListener
                }
                val content = buildString {
                    append(if (english) "Subject: " else "বিষয়: ")
                    append(subject.text.toString().trim().ifBlank { if (english) "Feedback" else "মতামত" })
                    append("\n")
                    append(if (english) "Category: " else "ধরন: ")
                    append(categories[category.selectedItemPosition])
                    append("\n\n")
                    append(body)
                }
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, subject.text.toString().trim().ifBlank {
                        if (english) "Job Mate Feedback" else "Job Mate মতামত"
                    })
                    putExtra(Intent.EXTRA_TEXT, content)
                }
                context.startActivity(Intent.createChooser(
                    share, if (english) "Share feedback" else "মতামত শেয়ার করুন"
                ))
            }
        }
        feedback.addView(submit, UiKit.params())
        page.addView(feedback)

        UiKit.addGap(page, 14)
        page.addView(UiKit.text(context, "Job Mate • Version 1.0", 11f, AppColors.muted).apply {
            gravity = android.view.Gravity.CENTER
        })
        return UiKit.scroll(context, page)
    }

    private fun showHowTo() {
        val message = if (english) {
            "Home: see job circulars and quick tools.\nJobs: search available jobs.\nSaved: review saved jobs and your application list.\nNotice: follow notices for saved posts.\nProfile: manage your personal, contact, address and education details.\nReminders: keep important dates in one place."
        } else {
            "হোম: চাকরির সার্কুলার ও প্রয়োজনীয় টুল দেখুন।\nচাকরি: প্রকাশিত চাকরি খুঁজুন।\nসংরক্ষিত: পছন্দের চাকরি ও আবেদনের তালিকা দেখুন।\nনোটিশ: সংরক্ষিত পদের নোটিশ অনুসরণ করুন।\nপ্রোফাইল: ব্যক্তিগত, যোগাযোগ, ঠিকানা ও শিক্ষার তথ্য রাখুন।\nরিমাইন্ডার: গুরুত্বপূর্ণ তারিখ মনে রাখুন।"
        }
        android.app.AlertDialog.Builder(context)
            .setTitle(if (english) "How to use Job Mate" else "Job Mate ব্যবহারবিধি")
            .setMessage(message)
            .setPositiveButton(if (english) "OK" else "ঠিক আছে", null)
            .show()
    }
}
