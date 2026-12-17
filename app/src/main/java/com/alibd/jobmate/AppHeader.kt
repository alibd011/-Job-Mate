package com.alibd.jobmate

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

class AppHeader(
    context: Context,
    openMenu: () -> Unit,
    openNotifications: () -> Unit
) : LinearLayout(context) {
    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val inset = UiKit.dp(context, 16)
        setPadding(inset, UiKit.dp(context, 8), inset, UiKit.dp(context, 8))
        setBackgroundColor(AppColors.white)
        minimumHeight = UiKit.dp(context, 64)
        elevation = UiKit.dp(context, 2).toFloat()

        addView(android.widget.ImageView(context).apply {
            setImageResource(R.drawable.job_mate_logo)
            contentDescription = "Job Mate logo"
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
        }, LayoutParams(UiKit.dp(context, 42), UiKit.dp(context, 42)))

        val brand = UiKit.vertical(context, AppColors.white).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 10), 0, 0, 0)
        }
        brand.addView(UiKit.text(context, "Job Mate", 20f, AppColors.ink, true).apply {
            includeFontPadding = false
            maxLines = 1
        })
        addView(brand, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))

        addView(HeaderAction(context, false).apply {
            contentDescription = if (AppPreferences.isEnglish(context)) "Notifications" else "নোটিফিকেশন"
            setOnClickListener { openNotifications() }
        }, LayoutParams(UiKit.dp(context, 44), UiKit.dp(context, 44)))

        addView(View(context), LayoutParams(UiKit.dp(context, 6), 1))

        addView(HeaderAction(context, true).apply {
            contentDescription = if (AppPreferences.isEnglish(context)) "Open menu" else "মেনু খুলুন"
            setOnClickListener { openMenu() }
        }, LayoutParams(UiKit.dp(context, 44), UiKit.dp(context, 44)))
    }
}

private class JobMateLogo(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val d = density
        paint.style = Paint.Style.FILL
        paint.color = AppColors.green
        canvas.drawRoundRect(RectF(0f, 0f, w, h), 12f*d, 12f*d, paint)

        // A clean white briefcase mark with a green check.
        paint.color = android.graphics.Color.WHITE
        canvas.drawRoundRect(RectF(9f*d, 15f*d, 33f*d, 33f*d), 3f*d, 3f*d, paint)
        paint.color = AppColors.green
        canvas.drawRect(9f*d, 20f*d, 33f*d, 23f*d, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f*d
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = android.graphics.Color.WHITE
        val handle = Path().apply {
            moveTo(16f*d, 15f*d); lineTo(16f*d, 11f*d)
            lineTo(26f*d, 11f*d); lineTo(26f*d, 15f*d)
        }
        canvas.drawPath(handle, paint)
        paint.color = AppColors.green
        paint.strokeWidth = 2.4f*d
        val check = Path().apply {
            moveTo(16f*d, 27f*d); lineTo(19f*d, 30f*d); lineTo(26f*d, 24f*d)
        }
        canvas.drawPath(check, paint)
    }
}

private class HeaderAction(context: Context, private val menu: Boolean) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AppColors.primary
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
        paint.color = AppColors.primaryLight
        canvas.drawRoundRect(RectF(1f*d, 1f*d, width-1f*d, height-1f*d), 12f*d, 12f*d, paint)
        paint.style = Paint.Style.STROKE
        paint.color = AppColors.primary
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
