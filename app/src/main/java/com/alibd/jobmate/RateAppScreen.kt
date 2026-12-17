package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast

class RateAppScreen(
    private val context: Context,
    private val onClose: () -> Unit
) {
    private val english get() = AppPreferences.isEnglish(context)
    private var selectedRating = 0
    private val stars = mutableListOf<android.widget.TextView>()

    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(
            context,
            if (english) "Rate Ali Jobmate" else "Ali Jobmate-কে রেটিং দিন",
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
            if (english) "Enjoying Ali Jobmate?" else "Ali Jobmate কি ভালো লাগছে?",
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
                setPadding(5, 0, 5, 0)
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

        val rateNow = UiKit.text(
            context,
            if (english) "Rate Now" else "এখনই রেটিং দিন",
            14f, AppColors.white, true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(14, 13, 14, 13)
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
            setPadding(12, 11, 12, 11)
            isClickable = true
            isFocusable = true
            setOnClickListener { onClose() }
        }
        page.addView(later, UiKit.params())
        UiKit.addGap(page, 12)
        page.addView(UiKit.text(
            context,
            if (english) "Ali Jobmate • Version 1.0" else "Ali Jobmate • Version 1.0",
            10f, AppColors.muted
        ).apply { gravity = Gravity.CENTER })
        return UiKit.scroll(context, page)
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
