package com.schedule.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

data class WidgetVisualTheme(
    val backgroundBitmap: Bitmap,
    val primaryTextColor: Int,
    val secondaryTextColor: Int,
    val dividerColor: Int
)

object GlassBackgroundRenderer {

    @Suppress("UNUSED_PARAMETER")
    fun render(context: Context, prefs: WidgetPrefs): WidgetVisualTheme {
        val width = 680
        val height = 340
        val radius = 52f

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, radius, radius, fillPaint)

        return WidgetVisualTheme(
            backgroundBitmap = bitmap,
            primaryTextColor = Color.WHITE,
            secondaryTextColor = Color.argb(215, 225, 228, 235),
            dividerColor = Color.argb(70, 255, 255, 255)
        )
    }
}
