package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout

class AppHeader(context: Context, openMenu: () -> Unit) : LinearLayout(context) {
    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(18, 12, 18, 12)
        setBackgroundColor(AppColors.white)
        val brand = UiKit.vertical(context, AppColors.white)
        brand.addView(UiKit.text(context, "JobMate", 20f, AppColors.primary, true))
        brand.addView(UiKit.text(context,
            if (AppPreferences.isEnglish(context)) "Your career companion" else "আপনার চাকরির প্রস্তুতির সঙ্গী",
            10f, AppColors.muted))
        addView(brand, LayoutParams(0, -2, 1f))
        val menu = UiKit.text(context, "☰", 25f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 13)
            setOnClickListener { openMenu() }
        }
        addView(menu, LayoutParams(44, 44))
    }
}
