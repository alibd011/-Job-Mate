package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

class AppHeader(context: Context, openMenu: () -> Unit) : LinearLayout(context) {
    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val horizontalInset = UiKit.dp(context, 16)
        setPadding(horizontalInset, UiKit.dp(context, 10), horizontalInset, UiKit.dp(context, 10))
        setBackgroundColor(AppColors.white)
        minimumHeight = UiKit.dp(context, 68)

        val brand = UiKit.vertical(context, AppColors.white).apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        brand.addView(
            UiKit.text(context, "Job Mate", 22f, AppColors.primary, true).apply {
                includeFontPadding = true
                maxLines = 1
            }
        )
        brand.addView(
            UiKit.text(
                context,
                if (AppPreferences.isEnglish(context)) "Your career companion" else "আপনার চাকরির প্রস্তুতির সঙ্গী",
                11f,
                AppColors.muted
            ).apply {
                maxLines = 1
            }
        )
        addView(brand, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))

        val menu = UiKit.text(context, "☰", 25f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            contentDescription = if (AppPreferences.isEnglish(context)) "Open menu" else "মেনু খুলুন"
            background = UiKit.rounded(
                AppColors.primaryLight,
                UiKit.dp(context, 12)
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { openMenu() }
        }
        addView(
            menu,
            LayoutParams(UiKit.dp(context, 46), UiKit.dp(context, 46))
        )
    }
}
