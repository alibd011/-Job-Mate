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
    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density + 0.5f).toInt()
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
            includeFontPadding = true
            setLineSpacing(dp(context, 1).toFloat(), 1.04f)
            minimumHeight = dp(context, 24)
        }
    fun card(context: Context, padding: Int = 16): LinearLayout =
        vertical(context, AppColors.white).apply {
            val inset = dp(context, padding)
            setPadding(inset, inset, inset, inset)
            background = rounded(AppColors.white, dp(context, 16), AppColors.border)
            elevation = dp(context, 2).toFloat()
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
        parent.addView(View(parent.context), params(-1, dp(parent.context, height)))
    }
    fun sectionTitle(context: Context, title: String, subtitle: String = ""): LinearLayout {
        val box = vertical(context)
        box.addView(text(context, title, 21f, AppColors.ink, true))
        if (subtitle.isNotBlank()) {
            box.addView(text(context, subtitle, 12f, AppColors.muted).apply {
                setPadding(0, dp(context, 4), 0, 0)
            })
        }
        return box
    }
    fun actionRow(context: Context, title: String, subtitle: String, icon: String, click: () -> Unit): LinearLayout {
        val row = horizontal(context).apply {
            val insetH = dp(context, 16)
            val insetV = dp(context, 15)
            setPadding(insetH, insetV, insetH, insetV)
            minimumHeight = dp(context, 84)
            background = rounded(AppColors.white, dp(context, 14), AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        val mark = text(context, icon, 20f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = rounded(AppColors.primaryLight, dp(context, 12))
        }
        row.addView(mark, LinearLayout.LayoutParams(dp(context, 50), dp(context, 50)))
        val labels = vertical(context).apply { setPadding(dp(context, 12), 0, dp(context, 4), 0) }
        labels.addView(text(context, title, 15.5f, AppColors.ink, true))
        labels.addView(text(context, subtitle, 12.5f, AppColors.muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(text(context, "›", 24f, AppColors.muted))
        return row
    }
    fun page(context: Context): LinearLayout =
        vertical(context).apply { setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 20)) }
}
