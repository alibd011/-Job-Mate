package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class BottomNavigationBar(
    context: Context,
    selected: AppTab,
    private val onSelect: (AppTab) -> Unit
) : LinearLayout(context) {
    private var current = selected

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(4, 7, 4, 7)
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
                setPadding(2, 3, 2, 3)
                isClickable = true
                isFocusable = true
                setOnClickListener { onSelect(tab) }
            }
            item.addView(UiKit.text(context, tab.icon, 20f,
                if (active) AppColors.primary else AppColors.muted, true).apply { gravity = Gravity.CENTER })
            item.addView(UiKit.text(context, tab.label, 10f,
                if (active) AppColors.primary else AppColors.muted, active).apply { gravity = Gravity.CENTER })
            addView(item, LayoutParams(0, -2, 1f))
        }
    }
}
