package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout

class BottomNavigationBar(
    context: Context,
    selected: AppTab,
    private val onSelect: (AppTab) -> Unit
) : LinearLayout(context) {
    private var current = selected

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(UiKit.dp(context, 4), UiKit.dp(context, 7), UiKit.dp(context, 4), UiKit.dp(context, 7))
        minimumHeight = UiKit.dp(context, 64)
        setBackgroundColor(AppColors.white)
        renderItems()
    }

    fun setSelected(tab: AppTab) {
        current = tab
        renderItems()
    }

    private fun renderItems() {
        removeAllViews()
        AppTab.values().forEach { tab ->
            val active = tab == current
            val item = UiKit.vertical(context, AppColors.white).apply {
                gravity = Gravity.CENTER
                setPadding(UiKit.dp(context, 3), UiKit.dp(context, 5), UiKit.dp(context, 3), UiKit.dp(context, 5))
                minimumHeight = UiKit.dp(context, 52)
                isClickable = true
                isFocusable = true
                setOnClickListener { onSelect(tab) }
            }
            item.addView(UiKit.text(context, tab.icon, 23f,
                if (active) AppColors.primary else AppColors.muted, true).apply { gravity = Gravity.CENTER })
            item.addView(UiKit.text(context, tab.displayLabel(context), 12f,
                if (active) AppColors.primary else AppColors.muted, active).apply { gravity = Gravity.CENTER })
            addView(item, LayoutParams(0, -2, 1f))
        }
    }
}
