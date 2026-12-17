package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast

class RateAppScreen(
    private val context: Context,
    private val onClose: () -> Unit
) {
    private val english get() = AppPreferences.isEnglish(context)
    private var selectedRating = 0
    private val stars = mutableListOf<android.widget.TextView>()
    private var feedbackInput: EditText? = null

    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Rate Job Mate" else "Job Mate-কে রেটিং দিন",
            if (english) "Your feedback helps us improve the app." else "আপনার মতামত অ্যাপটিকে আরও ভালো করতে সাহায্য করবে।"
        ))
        UiKit.addGap(page, 20)

        val card = UiKit.card(context, 18).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val icon = UiKit.text(context, "★", 28f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 18)
        }
        card.addView(icon, LinearLayout.LayoutParams(58, 58))
        UiKit.addGap(card, 12)
        card.addView(UiKit.text(
            context,
            if (english) "Enjoying Job Mate?" else "Job Mate কি ভালো লাগছে?",
            17f, AppColors.ink, true
        ).apply { gravity = Gravity.CENTER })
        UiKit.addGap(card, 5)
        card.addView(UiKit.text(
            context,
            if (english) "Select a star rating to continue" else "এগিয়ে যেতে একটি রেটিং নির্বাচন করুন",
            11f, AppColors.muted
        ).apply { gravity = Gravity.CENTER })
        UiKit.addGap(card, 14)

        val starRow = UiKit.horizontal(context).apply { gravity = Gravity.CENTER }
        for (rating in 1..5) {
            val star = UiKit.text(context, "☆", 34f, AppColors.muted, true).apply {
                gravity = Gravity.CENTER
                setPadding(UiKit.dp(context, 5), UiKit.dp(context, 0), UiKit.dp(context, 5), UiKit.dp(context, 0))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    selectedRating = rating
                    updateStars()
                }
            }
            stars.add(star)
            starRow.addView(star, LinearLayout.LayoutParams(42, 48))
        }
        card.addView(starRow)
        page.addView(card)
        UiKit.addGap(page, 14)

        val feedbackCard = UiKit.card(context, 16)
        feedbackCard.addView(UiKit.text(
            context,
            if (english) "Your feedback (optional)" else "আপনার মতামত (ঐচ্ছিক)",
            13f, AppColors.ink, true
        ))
        UiKit.addGap(feedbackCard, 8)
        feedbackInput = EditText(context).apply {
            hint = if (english) "Tell us about your experience..." else "আপনার অভিজ্ঞতা সম্পর্কে লিখুন..."
            textSize = 13f
            minLines = 3
            gravity = android.view.Gravity.TOP
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.background, 12, AppColors.border)
        }
        feedbackCard.addView(feedbackInput, UiKit.params(-1, 104))
        UiKit.addGap(feedbackCard, 8)
        val sendFeedback = UiKit.text(
            context,
            if (english) "Send Feedback" else "মতামত পাঠান",
            13f, AppColors.primary, true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 11), UiKit.dp(context, 12), UiKit.dp(context, 11))
            background = UiKit.rounded(AppColors.primaryLight, 12)
            isClickable = true
            isFocusable = true
            setOnClickListener { shareFeedback() }
        }
        feedbackCard.addView(sendFeedback, UiKit.params())
        page.addView(feedbackCard)
        UiKit.addGap(page, 14)

        val rateNow = UiKit.text(
            context,
            if (english) "Rate Now" else "এখনই রেটিং দিন",
            14f, AppColors.white, true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 13), UiKit.dp(context, 14), UiKit.dp(context, 13))
            background = UiKit.rounded(AppColors.primary, 13)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (selectedRating == 0) {
                    Toast.makeText(
                        context,
                        if (english) "Please select a star rating first." else "আগে একটি স্টার রেটিং নির্বাচন করুন।",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                openPlayStore()
            }
        }
        page.addView(rateNow, UiKit.params())
        UiKit.addGap(page, 8)

        val later = UiKit.text(
            context,
            if (english) "Maybe Later" else "পরে করবেন",
            13f, AppColors.muted, true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 11), UiKit.dp(context, 12), UiKit.dp(context, 11))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClose() }
        }
        page.addView(later, UiKit.params())
        UiKit.addGap(page, 12)
        page.addView(UiKit.text(
            context,
            if (english) "Job Mate • Version 1.0" else "Job Mate • Version 1.0",
            10f, AppColors.muted
        ).apply { gravity = Gravity.CENTER })
        return UiKit.scroll(context, page)
    }

    private fun shareFeedback() {
        val message = feedbackInput?.text?.toString()?.trim().orEmpty()
        if (message.isBlank()) {
            Toast.makeText(
                context,
                if (english) "Please write your feedback first." else "আগে আপনার মতামত লিখুন।",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val ratingText = if (selectedRating > 0) {
            if (english) "Rating: $selectedRating/5" else "রেটিং: $selectedRating/৫"
        } else ""
        val shareText = "Job Mate feedback" +
            (if (ratingText.isNotBlank()) "\n" + ratingText else "") +
            "\n\n" + message
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, if (english) "Job Mate Feedback" else "Job Mate মতামত")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(
            intent, if (english) "Send feedback" else "মতামত পাঠান"
        ))
    }

    private fun updateStars() {
        stars.forEachIndexed { index, view ->
            val active = index < selectedRating
            view.text = if (active) "★" else "☆"
            view.setTextColor(if (active) 0xFFFFB300.toInt() else AppColors.muted)
        }
    }

    private fun openPlayStore() {
        val marketUri = Uri.parse("market://details?id=" + context.packageName)
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, marketUri))
        } catch (_: Exception) {
            try {
                val webUri = Uri.parse("https://play.google.com/store/apps/details?id=" + context.packageName)
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    if (english) "Play Store listing is not available yet." else "Play Store listing এখনো পাওয়া যাচ্ছে না।",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
