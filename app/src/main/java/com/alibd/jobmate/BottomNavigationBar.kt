package com.alibd.jobmate

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.Gravity
import android.view.View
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
        setPadding(UiKit.dp(context, 4), UiKit.dp(context, 5), UiKit.dp(context, 4), UiKit.dp(context, 5))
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
                setPadding(UiKit.dp(context, 2), UiKit.dp(context, 4), UiKit.dp(context, 2), UiKit.dp(context, 3))
                minimumHeight = UiKit.dp(context, 54)
                isClickable = true
                isFocusable = true
                contentDescription = tab.displayLabel(context)
                setOnClickListener { onSelect(tab) }
            }
            item.addView(NavIconView(context, tab, active), LinearLayout.LayoutParams(UiKit.dp(context, 25), UiKit.dp(context, 25)))
            item.addView(UiKit.text(context, tab.displayLabel(context), 11f,
                if (active) AppColors.primary else AppColors.muted, active).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(0, UiKit.dp(context, 2), 0, 0)
            })
            addView(item, LayoutParams(0, -2, 1f))
        }
    }
}

private class NavIconView(context: Context, private val tab: AppTab, private val active: Boolean) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.9f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val color = if (active) AppColors.primary else AppColors.muted
        paint.color = color
        val save = canvas.save()
        val scale = minOf(width, height) / 24f
        canvas.translate((width - 24f * scale) / 2f, (height - 24f * scale) / 2f)
        canvas.scale(scale, scale)
        val path = Path()
        when (tab) {
            AppTab.HOME -> {
                path.moveTo(3f, 10.5f); path.lineTo(12f, 3f); path.lineTo(21f, 10.5f)
                path.moveTo(5.5f, 9.5f); path.lineTo(5.5f, 21f); path.lineTo(18.5f, 21f); path.lineTo(18.5f, 9.5f)
                path.moveTo(10f, 21f); path.lineTo(10f, 14f); path.lineTo(14f, 14f); path.lineTo(14f, 21f)
            }
            AppTab.JOBS -> {
                path.moveTo(3f, 8f); path.lineTo(21f, 8f); path.lineTo(21f, 20f); path.lineTo(3f, 20f); path.close()
                path.moveTo(9f, 8f); path.lineTo(9f, 5f); path.lineTo(15f, 5f); path.lineTo(15f, 8f)
                path.moveTo(3f, 12f); path.lineTo(21f, 12f)
                path.moveTo(10f, 12f); path.lineTo(10f, 14f); path.lineTo(14f, 14f); path.lineTo(14f, 12f)
            }
            AppTab.SAVED -> {
                path.moveTo(6f, 3f); path.lineTo(18f, 3f); path.lineTo(18f, 21f); path.lineTo(12f, 17f); path.lineTo(6f, 21f); path.close()
            }
            AppTab.NOTICE -> {
                path.moveTo(5f, 17f); path.lineTo(7f, 14f); path.lineTo(7f, 10f)
                path.cubicTo(7f, 3f, 17f, 3f, 17f, 10f); path.lineTo(17f, 14f); path.lineTo(19f, 17f); path.close()
                path.moveTo(10f, 20f); path.quadTo(12f, 22f, 14f, 20f)
            }
            AppTab.PROFILE -> {
                canvas.drawCircle(12f, 8f, 4f, paint)
                path.moveTo(4f, 21f); path.cubicTo(4f, 14f, 20f, 14f, 20f, 21f)
            }
        }
        canvas.drawPath(path, paint)
        canvas.restoreToCount(save)
    }
}
