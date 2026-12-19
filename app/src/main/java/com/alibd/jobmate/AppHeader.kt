package com.alibd.jobmate

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout

class AppHeader(
    context: Context,
    openMenu: () -> Unit,
    openNotifications: () -> Unit
) : LinearLayout(context) {
    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val inset = UiKit.dp(context, 14)
        setPadding(inset, UiKit.dp(context, 7), inset, UiKit.dp(context, 7))
        setBackgroundColor(AppColors.white)
        minimumHeight = UiKit.dp(context, 64)
        elevation = UiKit.dp(context, 2).toFloat()

        val brand = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        brand.addView(ImageView(context).apply {
            setImageResource(R.drawable.job_mate_logo)
            contentDescription = if (AppPreferences.isEnglish(context)) "Job Mate logo" else "Job Mate লোগো"
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LayoutParams(UiKit.dp(context, 44), UiKit.dp(context, 44)))
        brand.addView(UiKit.text(context, "Job Mate", 18f, AppColors.ink, true).apply {
            maxLines = 1
            setPadding(UiKit.dp(context, 8), 0, 0, 0)
        })
        addView(brand, LayoutParams(0, UiKit.dp(context, 48), 1f))

        addView(HeaderAction(context, false).apply {
            contentDescription = if (AppPreferences.isEnglish(context)) "Notifications" else "নোটিফিকেশন"
            setOnClickListener { openNotifications() }
        }, LayoutParams(UiKit.dp(context, 44), UiKit.dp(context, 44)))

        addView(View(context), LayoutParams(UiKit.dp(context, 8), 1))

        addView(HeaderAction(context, true).apply {
            contentDescription = if (AppPreferences.isEnglish(context)) "Open menu" else "মেনু খুলুন"
            setOnClickListener { openMenu() }
        }, LayoutParams(UiKit.dp(context, 44), UiKit.dp(context, 44)))
    }
}

private class HeaderAction(context: Context, private val menu: Boolean) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * resources.displayMetrics.density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val d = resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        paint.style = Paint.Style.FILL
        paint.color = AppColors.greenLight
        canvas.drawRoundRect(RectF(1f*d, 1f*d, width-1f*d, height-1f*d), 12f*d, 12f*d, paint)
        paint.style = Paint.Style.STROKE
        paint.color = AppColors.green
        if (menu) {
            for (offset in listOf(-6f, 0f, 6f)) {
                canvas.drawLine(cx-8f*d, cy+offset*d, cx+8f*d, cy+offset*d, paint)
            }
        } else {
            val bell = Path().apply {
                moveTo(cx-8f*d, cy+6f*d)
                lineTo(cx-6f*d, cy+3f*d)
                lineTo(cx-6f*d, cy-3f*d)
                cubicTo(cx-6f*d, cy-12f*d, cx+6f*d, cy-12f*d, cx+6f*d, cy-3f*d)
                lineTo(cx+6f*d, cy+3f*d)
                lineTo(cx+8f*d, cy+6f*d)
            }
            canvas.drawPath(bell, paint)
            canvas.drawLine(cx-8f*d, cy+6f*d, cx+8f*d, cy+6f*d, paint)
            canvas.drawArc(RectF(cx-2.5f*d, cy+6f*d, cx+2.5f*d, cy+11f*d), 0f, 180f, false, paint)
        }
    }
}
