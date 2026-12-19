package com.schedule.widget

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader

data class WidgetVisualTheme(
    val backgroundBitmap: Bitmap,
    val primaryTextColor: Int,
    val secondaryTextColor: Int,
    val dividerColor: Int
)

object GlassBackgroundRenderer {

    fun render(context: Context, prefs: WidgetPrefs): WidgetVisualTheme {
        val wallpaperColors = try {
            WallpaperManager.getInstance(context)
                .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        } catch (_: Exception) {
            null
        }

        val isLightWallpaper = if (wallpaperColors != null) {
            (wallpaperColors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
        } else {
            val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            nightMode != Configuration.UI_MODE_NIGHT_YES
        }

        val wallPrimaryRgb = wallpaperColors?.primaryColor?.toArgb()
            ?: if (isLightWallpaper) Color.rgb(235, 238, 244) else Color.rgb(28, 32, 42)

        val useDarkText = when (prefs.textColorMode) {
            TextColorMode.BLACK -> true
            TextColorMode.WHITE -> false
            TextColorMode.ADAPTIVE -> isLightWallpaper
        }

        val primaryText = if (useDarkText) {
            Color.argb(242, 18, 20, 24)
        } else {
            Color.argb(245, 250, 252, 255)
        }

        val secondaryText = if (useDarkText) {
            Color.argb(175, 32, 36, 44)
        } else {
            Color.argb(185, 230, 236, 245)
        }

        val dividerColor = if (useDarkText) {
            Color.argb(48, 20, 24, 30)
        } else {
            Color.argb(65, 255, 255, 255)
        }

        val bitmap = drawGlassCard(
            style = prefs.glassStyle,
            opacityPercent = prefs.opacityPercent,
            isLightWallpaper = isLightWallpaper,
            wallColor = wallPrimaryRgb
        )

        return WidgetVisualTheme(
            backgroundBitmap = bitmap,
            primaryTextColor = primaryText,
            secondaryTextColor = secondaryText,
            dividerColor = dividerColor
        )
    }

    private fun blendColors(base: Int, tint: Int, tintRatio: Float): Int {
        val inv = 1f - tintRatio
        val r = (Color.red(base) * inv + Color.red(tint) * tintRatio).toInt().coerceIn(0, 255)
        val g = (Color.green(base) * inv + Color.green(tint) * tintRatio).toInt().coerceIn(0, 255)
        val b = (Color.blue(base) * inv + Color.blue(tint) * tintRatio).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun withAlpha(rgb: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(rgb), Color.green(rgb), Color.blue(rgb))
    }

    private fun drawGlassCard(
        style: GlassStyle,
        opacityPercent: Int,
        isLightWallpaper: Boolean,
        wallColor: Int
    ): Bitmap {
        val width = 680
        val height = 340
        val radius = 52f

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rect = RectF(2f, 2f, width - 2f, height - 2f)

        val neutralBase = if (isLightWallpaper) {
            Color.rgb(245, 247, 250)
        } else {
            Color.rgb(22, 26, 34)
        }
        val tintedBase = blendColors(neutralBase, wallColor, 0.25f)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
        }

        when (style) {
            GlassStyle.FROSTED -> {
                // Матовое стекло: равномерный мягкий полупрозрачный слой + тонкая матовая рамка
                val topAlpha = (opacityPercent * 2.15f).toInt().coerceIn(15, 225)
                val bottomAlpha = (opacityPercent * 1.85f).toInt().coerceIn(10, 205)

                fillPaint.shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    withAlpha(tintedBase, topAlpha),
                    withAlpha(tintedBase, bottomAlpha),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, fillPaint)

                // Легкая верхняя дымка
                val frostOverlay = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    val overlayAlpha = if (isLightWallpaper) 32 else 20
                    color = Color.argb(overlayAlpha, 255, 255, 255)
                }
                canvas.drawRoundRect(rect, radius, radius, frostOverlay)

                borderPaint.strokeWidth = 2.5f
                borderPaint.color = if (isLightWallpaper) {
                    Color.argb(95, 255, 255, 255)
                } else {
                    Color.argb(70, 255, 255, 255)
                }
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }

            GlassStyle.LIQUID -> {
                // Жидкое стекло: высокая прозрачность + диагональные блики + световой контур
                val centerAlpha = (opacityPercent * 1.15f).toInt().coerceIn(8, 155)
                val cornerAlpha = (opacityPercent * 1.65f).toInt().coerceIn(16, 195)

                val highlightTint = blendColors(Color.WHITE, wallColor, 0.15f)

                fillPaint.shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(
                        withAlpha(highlightTint, cornerAlpha),
                        withAlpha(tintedBase, centerAlpha),
                        withAlpha(highlightTint, (cornerAlpha * 0.8f).toInt())
                    ),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, fillPaint)

                // Глянцевый диагональный блик в верхней половине
                val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, width * 0.65f, height * 0.7f,
                        intArrayOf(
                            Color.argb(72, 255, 255, 255),
                            Color.argb(14, 255, 255, 255),
                            Color.argb(0, 255, 255, 255)
                        ),
                        floatArrayOf(0f, 0.45f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(rect, radius, radius, sheenPaint)

                // Световая окантовка с ярким верхним левым краем
                borderPaint.strokeWidth = 3.5f
                borderPaint.shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(
                        Color.argb(175, 255, 255, 255),
                        Color.argb(55, 255, 255, 255),
                        Color.argb(125, 255, 255, 255)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }
        }

        return bitmap
    }
}