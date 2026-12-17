package com.alibd.jobmate

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.max
import kotlin.math.min

class ImageCropEditorView(
    context: Context,
    private val source: Bitmap,
    private val signature: Boolean
) : View(context) {
    private val imageMatrix = Matrix()
    private val imageBounds = RectF()
    private val cropBounds = RectF()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
    }
    private var initialized = false
    private var minScale = 1f
    private var lastX = 0f
    private var lastY = 0f
    private var dragging = false
    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val values = FloatArray(9)
                imageMatrix.getValues(values)
                val current = values[Matrix.MSCALE_X]
                val next = (current * detector.scaleFactor).coerceIn(minScale, minScale * 5f)
                imageMatrix.postScale(next / current, next / current, detector.focusX, detector.focusY)
                constrainImage()
                invalidate()
                return true
            }
        })

    private fun dp(value: Float) = value * resources.displayMetrics.density

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val availableW = w - dp(28f)
        val availableH = h - dp(28f)
        val ratio = if (signature) 300f / 80f else 1f
        var cropW = availableW
        var cropH = cropW / ratio
        if (cropH > availableH) {
            cropH = availableH
            cropW = cropH * ratio
        }
        val left = (w - cropW) / 2f
        val top = (h - cropH) / 2f
        cropBounds.set(left, top, left + cropW, top + cropH)
        val scale = max(cropW / source.width, cropH / source.height)
        minScale = scale
        imageMatrix.setScale(scale, scale)
        val dx = cropBounds.centerX() - source.width * scale / 2f
        val dy = cropBounds.centerY() - source.height * scale / 2f
        imageMatrix.postTranslate(dx, dy)
        initialized = true
        constrainImage()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.rgb(28, 30, 34))
        if (!initialized) return
        canvas.save()
        canvas.clipRect(cropBounds)
        canvas.drawBitmap(source, imageMatrix, paint)
        canvas.restore()
        canvas.drawRect(cropBounds, borderPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
                dragging = true
            }
            MotionEvent.ACTION_POINTER_DOWN -> dragging = false
            MotionEvent.ACTION_MOVE -> {
                if (dragging && !scaleDetector.isInProgress) {
                    imageMatrix.postTranslate(event.x - lastX, event.y - lastY)
                    constrainImage()
                    invalidate()
                }
                lastX = event.x
                lastY = event.y
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val index = if (event.actionIndex == 0) 1 else 0
                if (index < event.pointerCount) {
                    lastX = event.getX(index)
                    lastY = event.getY(index)
                }
                dragging = true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> dragging = false
        }
        return true
    }

    private fun constrainImage() {
        imageMatrix.mapRect(imageBounds, RectF(0f, 0f, source.width.toFloat(), source.height.toFloat()))
        var dx = 0f
        var dy = 0f
        if (imageBounds.left > cropBounds.left) dx = cropBounds.left - imageBounds.left
        if (imageBounds.right < cropBounds.right) dx = cropBounds.right - imageBounds.right
        if (imageBounds.top > cropBounds.top) dy = cropBounds.top - imageBounds.top
        if (imageBounds.bottom < cropBounds.bottom) dy = cropBounds.bottom - imageBounds.bottom
        if (dx != 0f || dy != 0f) imageMatrix.postTranslate(dx, dy)
    }

    fun croppedBitmap(): Bitmap {
        val outWidth = if (signature) 300 else 300
        val outHeight = if (signature) 80 else 300
        val result = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        canvas.scale(outWidth / cropBounds.width(), outHeight / cropBounds.height())
        canvas.translate(-cropBounds.left, -cropBounds.top)
        canvas.concat(imageMatrix)
        canvas.drawBitmap(source, 0f, 0f, paint)
        return result
    }
}
