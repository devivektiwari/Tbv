package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.sin

object SampleImageGenerator {

    enum class SampleType(val label: String, val description: String) {
        SUNSET_PEAKS("Golden Mountain", "Warm sunset mountain vista with lake"),
        CYBER_CITY("Cyber Metropolis", "Neon high-contrast urban skyline"),
        EMERALD_LAKE("Emerald Alpine", "Deep green forest lake reflection"),
        VIVID_ABSTRACT("Prism Studio", "Vibrant colors & sharp geometric gradients")
    }

    fun generateSampleBitmap(type: SampleType, width: Int = 1200, height: Int = 900): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        when (type) {
            SampleType.SUNSET_PEAKS -> drawSunsetPeaks(canvas, width, height, paint)
            SampleType.CYBER_CITY -> drawCyberCity(canvas, width, height, paint)
            SampleType.EMERALD_LAKE -> drawEmeraldLake(canvas, width, height, paint)
            SampleType.VIVID_ABSTRACT -> drawVividAbstract(canvas, width, height, paint)
        }

        return bitmap
    }

    private fun drawSunsetPeaks(canvas: Canvas, w: Int, h: Int, paint: Paint) {
        // Sky Gradient: Deep Violet -> Fiery Coral -> Amber Gold
        paint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.65f,
            intArrayOf(
                Color.rgb(30, 27, 75),
                Color.rgb(190, 24, 93),
                Color.rgb(249, 115, 22),
                Color.rgb(254, 240, 138)
            ),
            floatArrayOf(0f, 0.4f, 0.75f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Glowing Sun
        paint.shader = RadialGradient(
            w * 0.65f, h * 0.42f, h * 0.28f,
            intArrayOf(Color.argb(255, 255, 255, 220), Color.argb(180, 251, 146, 60), Color.TRANSPARENT),
            floatArrayOf(0f, 0.3f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.65f, h * 0.42f, h * 0.28f, paint)
        paint.shader = null

        // Distant Mountains
        paint.color = Color.rgb(124, 45, 120)
        val path1 = Path().apply {
            moveTo(0f, h * 0.55f)
            lineTo(w * 0.25f, h * 0.32f)
            lineTo(w * 0.5f, h * 0.48f)
            lineTo(w * 0.75f, h * 0.28f)
            lineTo(w.toFloat(), h * 0.52f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(path1, paint)

        // Midground Mountains
        paint.color = Color.rgb(76, 29, 110)
        val path2 = Path().apply {
            moveTo(0f, h * 0.62f)
            lineTo(w * 0.35f, h * 0.44f)
            lineTo(w * 0.65f, h * 0.58f)
            lineTo(w * 0.88f, h * 0.40f)
            lineTo(w.toFloat(), h * 0.60f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(path2, paint)

        // Lake Water Surface
        paint.shader = LinearGradient(
            0f, h * 0.62f, 0f, h.toFloat(),
            intArrayOf(Color.rgb(139, 92, 246), Color.rgb(236, 72, 153), Color.rgb(15, 23, 42)),
            floatArrayOf(0f, 0.4f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.62f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Water Ripples
        paint.color = Color.argb(40, 255, 255, 255)
        paint.strokeWidth = 3f
        paint.style = Paint.Style.STROKE
        for (i in 0..12) {
            val y = h * (0.65f + (i * 0.028f))
            canvas.drawLine(w * 0.2f, y, w * 0.8f, y, paint)
        }
        paint.style = Paint.Style.FILL

        // Foreground Pine Silhouette
        paint.color = Color.rgb(15, 23, 42)
        val path3 = Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.15f, h * 0.60f)
            lineTo(w * 0.28f, h * 0.75f)
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(path3, paint)
    }

    private fun drawCyberCity(canvas: Canvas, w: Int, h: Int, paint: Paint) {
        // Dark Night Cyberpunk Sky
        paint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(Color.rgb(8, 10, 26), Color.rgb(20, 10, 45), Color.rgb(35, 10, 60)),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Neon Grid Lines in background
        paint.color = Color.argb(60, 0, 229, 255)
        paint.strokeWidth = 2f
        paint.style = Paint.Style.STROKE
        for (x in 0..w step 80) {
            canvas.drawLine(x.toFloat(), h * 0.6f, x.toFloat(), 0f, paint)
        }
        for (y in 0..(h * 0.6f).toInt() step 60) {
            canvas.drawLine(0f, y.toFloat(), w.toFloat(), y.toFloat(), paint)
        }
        paint.style = Paint.Style.FILL

        // Glowing Cyber Moon
        paint.shader = RadialGradient(
            w * 0.75f, h * 0.22f, 100f,
            intArrayOf(Color.rgb(244, 63, 94), Color.rgb(168, 85, 247), Color.TRANSPARENT),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.75f, h * 0.22f, 100f, paint)
        paint.shader = null

        // Skyscrapers Silhouette with Neon Windows
        val buildingPaints = arrayOf(
            Color.rgb(13, 17, 38),
            Color.rgb(18, 24, 52),
            Color.rgb(26, 33, 68)
        )
        val buildingWidth = w / 10f
        for (i in 0..10) {
            val bHeight = h * (0.35f + (sin((i * 1.7).toDouble()).toFloat() * 0.2f).coerceIn(0.1f, 0.45f))
            val bLeft = i * buildingWidth
            val bTop = h - bHeight

            paint.color = buildingPaints[i % buildingPaints.size]
            canvas.drawRect(bLeft, bTop, bLeft + buildingWidth, h.toFloat(), paint)

            // Neon Spire & Windows
            paint.color = if (i % 2 == 0) Color.rgb(0, 229, 255) else Color.rgb(236, 72, 153)
            canvas.drawLine(bLeft + (buildingWidth / 2), bTop, bLeft + (buildingWidth / 2), bTop - 40f, paint)

            paint.color = Color.argb(160, 255, 240, 100)
            for (wy in (bTop + 20).toInt()..h step 35) {
                for (wx in (bLeft + 15).toInt()..(bLeft + buildingWidth - 15).toInt() step 25) {
                    if ((wx + wy) % 3 == 0) {
                        canvas.drawRect(wx.toFloat(), wy.toFloat(), (wx + 10).toFloat(), (wy + 16).toFloat(), paint)
                    }
                }
            }
        }
    }

    private fun drawEmeraldLake(canvas: Canvas, w: Int, h: Int, paint: Paint) {
        // Morning Mist Sky
        paint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(Color.rgb(203, 213, 225), Color.rgb(148, 163, 184), Color.rgb(6, 78, 59)),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Emerald Water
        paint.shader = LinearGradient(
            0f, h * 0.5f, 0f, h.toFloat(),
            intArrayOf(Color.rgb(5, 150, 105), Color.rgb(6, 95, 70), Color.rgb(4, 47, 46)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.5f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Pine Ridge Layers
        paint.color = Color.rgb(4, 120, 87)
        for (i in 0..w step 40) {
            val treeHeight = 90f + (sin(i.toDouble() * 0.05).toFloat() * 30f)
            val path = Path().apply {
                moveTo(i.toFloat(), h * 0.5f)
                lineTo((i + 20).toFloat(), h * 0.5f - treeHeight)
                lineTo((i + 40).toFloat(), h * 0.5f)
                close()
            }
            canvas.drawPath(path, paint)
        }
    }

    private fun drawVividAbstract(canvas: Canvas, w: Int, h: Int, paint: Paint) {
        // Multi-directional gradient
        paint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(Color.rgb(99, 102, 241), Color.rgb(236, 72, 153), Color.rgb(245, 158, 11), Color.rgb(16, 185, 129)),
            floatArrayOf(0f, 0.33f, 0.66f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Overlay glowing glass circles
        paint.shader = RadialGradient(
            w * 0.35f, h * 0.4f, w * 0.35f,
            intArrayOf(Color.argb(190, 255, 255, 255), Color.argb(60, 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.35f, h * 0.4f, w * 0.35f, paint)
        paint.shader = null

        paint.shader = RadialGradient(
            w * 0.7f, h * 0.65f, w * 0.3f,
            intArrayOf(Color.argb(160, 0, 229, 255), Color.argb(40, 168, 85, 247), Color.TRANSPARENT),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.7f, h * 0.65f, w * 0.3f, paint)
        paint.shader = null
    }
}
