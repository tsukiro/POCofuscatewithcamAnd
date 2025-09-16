package com.example.pocfisgoneo

import android.content.Context
import android.graphics.*
import android.os.Build
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import android.graphics.RenderEffect

class SecretBubbleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatTextView(context, attrs) {

    private var blurred = false

    fun setBlurred(blur: Boolean) {
        if (blurred == blur) return
        blurred = blur
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (!blurred) {
            super.onDraw(canvas)
            return
        }

        val bitmap = getBitmapFromView()
        if (bitmap == null) {
            super.onDraw(canvas)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // RenderEffect blur para API 31+
            val effect = RenderEffect.createBlurEffect(16f, 16f, Shader.TileMode.CLAMP)
            val saveCount = canvas.save()
            // Solo llamar a setRenderEffect si está disponible (API 31+)
            try {
                canvas.javaClass.getMethod("setRenderEffect", RenderEffect::class.java)
                    .invoke(canvas, effect)
            } catch (_: Exception) { }
            canvas.drawBitmap(bitmap, 0f, 0f, null)
            try {
                canvas.javaClass.getMethod("setRenderEffect", RenderEffect::class.java)
                    .invoke(canvas, null)
            } catch (_: Exception) { }
            canvas.restoreToCount(saveCount)
        } else {
            // Pixelado para API 24-30
            val pixelSize = 16
            val scaled = Bitmap.createScaledBitmap(
                bitmap,
                width / pixelSize,
                height / pixelSize,
                false
            )
            val pixelated = Bitmap.createScaledBitmap(
                scaled,
                width,
                height,
                false
            )
            canvas.drawBitmap(pixelated, 0f, 0f, null)
        }
    }

    private fun getBitmapFromView(): Bitmap? {
        if (width == 0 || height == 0) return null
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap)
        super.onDraw(c)
        return bitmap
    }
}
