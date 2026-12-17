package com.alibd.jobmate

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

object UiKit {
    fun vertical(context: Context, color: Int = AppColors.background): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(color)
        }
    fun horizontal(context: Context): LinearLayout =
        LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    fun scroll(context: Context, child: View): ScrollView =
        ScrollView(context).apply { isFillViewport = true; addView(child) }
    fun text(context: Context, value: String, size: Float = 14f, color: Int = AppColors.ink, bold: Boolean = false): TextView =
        TextView(context).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }
    fun card(context: Context, padding: Int = 16): LinearLayout =
        vertical(context, AppColors.white).apply {
            setPadding(padding, padding, padding, padding)
            background = rounded(AppColors.white, 18, AppColors.border)
            elevation = 1.5f
        }
    fun rounded(color: Int, radius: Int, stroke: Int = color): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            setStroke(1, stroke)
        }
    fun weightedParams(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
    fun params(width: Int = -1, height: Int = -2, top: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(width, height).apply { topMargin = top }
    fun addGap(parent: LinearLayout, height: Int = 12) {
        parent.addView(View(parent.context), params(-1, height))
    }
    fun sectionTitle(context: Context, title: String, subtitle: String = ""): LinearLayout {
        val box = vertical(context)
        box.addView(text(context, title, 21f, AppColors.ink, true))
        if (subtitle.isNotBlank()) {
            box.addView(text(context, subtitle, 12f, AppColors.muted).apply {
                setPadding(0, 4, 0, 0)
            })
        }
        return box
    }
    fun actionRow(context: Context, title: String, subtitle: String, icon: String, click: () -> Unit): LinearLayout {
        val row = horizontal(context).apply {
            setPadding(14, 13, 14, 13)
            background = rounded(AppColors.white, 14, AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        val mark = text(context, icon, 20f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = rounded(AppColors.primaryLight, 12)
        }
        row.addView(mark, LinearLayout.LayoutParams(42, 42))
        val labels = vertical(context).apply { setPadding(12, 0, 4, 0) }
        labels.addView(text(context, title, 14f, AppColors.ink, true))
        labels.addView(text(context, subtitle, 11f, AppColors.muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(text(context, "›", 24f, AppColors.muted))
        return row
    }
    fun page(context: Context): LinearLayout =
        vertical(context).apply { setPadding(18, 16, 18, 20) }
}
