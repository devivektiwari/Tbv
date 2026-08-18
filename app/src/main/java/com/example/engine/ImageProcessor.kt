package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.model.Adjustments
import com.example.model.CropRect
import com.example.model.DoodleStroke
import com.example.model.FilterType
import com.example.model.PhotoEditSnapshot
import com.example.model.StickerOverlayItem
import com.example.model.TextOverlayItem
import com.example.model.TransformState
import kotlin.math.cos
import kotlin.math.sin

object ImageProcessor {

    /**
     * Builds a comprehensive ColorMatrix combining brightness, contrast, saturation,
     * warmth/temperature, tint, exposure, hue, and selected preset filter.
     */
    fun createCombinedColorMatrix(adjustments: Adjustments, filter: FilterType): ColorMatrix {
        val matrix = ColorMatrix()

        // 1. Base Filter Matrix
        val filterMatrix = getFilterColorMatrix(filter)
        matrix.set(filterMatrix)

        // 2. Brightness (-100..100) -> added to RGB channels
        if (adjustments.brightness != 0f) {
            val b = adjustments.brightness * 1.28f // scale to -128..128
            val bMatrix = ColorMatrix(
                floatArrayOf(
                    1f, 0f, 0f, 0f, b,
                    0f, 1f, 0f, 0f, b,
                    0f, 0f, 1f, 0f, b,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(bMatrix)
        }

        // 3. Contrast (-100..100) -> scale factor around midpoint 128
        if (adjustments.contrast != 0f) {
            val scale = (adjustments.contrast + 100f) / 100f // 0.0 to 2.0
            val translate = (-0.5f * scale + 0.5f) * 255f
            val cMatrix = ColorMatrix(
                floatArrayOf(
                    scale, 0f, 0f, 0f, translate,
                    0f, scale, 0f, 0f, translate,
                    0f, 0f, scale, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(cMatrix)
        }

        // 4. Saturation (-100..100) -> 0.0 (B&W) to 2.0 (Double sat)
        if (adjustments.saturation != 0f) {
            val satVal = (adjustments.saturation + 100f) / 100f
            val sMatrix = ColorMatrix()
            sMatrix.setSaturation(satVal.coerceAtLeast(0f))
            matrix.postConcat(sMatrix)
        }

        // 5. Warmth (Cool <-> Warm)
        // Warm increases Red and lowers Blue; Cool increases Blue and lowers Red
        if (adjustments.warmth != 0f) {
            val w = adjustments.warmth / 100f // -1.0 to 1.0
            val rScale = 1f + (w * 0.25f)
            val bScale = 1f - (w * 0.25f)
            val wMatrix = ColorMatrix(
                floatArrayOf(
                    rScale, 0f, 0f, 0f, w * 15f,
                    0f, 1f, 0f, 0f, 0f,
                    0f, 0f, bScale, 0f, -w * 15f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(wMatrix)
        }

        // 6. Tint (Green <-> Magenta)
        if (adjustments.tint != 0f) {
            val t = adjustments.tint / 100f
            val gScale = 1f - (t * 0.2f)
            val rScale = 1f + (t * 0.15f)
            val bScale = 1f + (t * 0.15f)
            val tMatrix = ColorMatrix(
                floatArrayOf(
                    rScale, 0f, 0f, 0f, t * 10f,
                    0f, gScale, 0f, 0f, -t * 15f,
                    0f, 0f, bScale, 0f, t * 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(tMatrix)
        }

        // 7. Exposure (-100..100) -> Exponential scaling
        if (adjustments.exposure != 0f) {
            val exp = (adjustments.exposure + 100f) / 100f
            val eMatrix = ColorMatrix(
                floatArrayOf(
                    exp, 0f, 0f, 0f, 0f,
                    0f, exp, 0f, 0f, 0f,
                    0f, 0f, exp, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(eMatrix)
        }

        // 8. Hue Shift (-180..180)
        if (adjustments.hue != 0f) {
            val angleRad = Math.toRadians(adjustments.hue.toDouble())
            val cosVal = cos(angleRad).toFloat()
            val sinVal = sin(angleRad).toFloat()
            val lumR = 0.213f
            val lumG = 0.715f
            val lumB = 0.072f

            val hMatrix = ColorMatrix(
                floatArrayOf(
                    lumR + cosVal * (1 - lumR) + sinVal * (-lumR),
                    lumG + cosVal * (-lumG) + sinVal * (-lumG),
                    lumB + cosVal * (-lumB) + sinVal * (1 - lumB),
                    0f, 0f,

                    lumR + cosVal * (-lumR) + sinVal * (0.143f),
                    lumG + cosVal * (1 - lumG) + sinVal * (0.140f),
                    lumB + cosVal * (-lumB) + sinVal * (-0.283f),
                    0f, 0f,

                    lumR + cosVal * (-lumR) + sinVal * (-(1 - lumR)),
                    lumG + cosVal * (-lumG) + sinVal * (lumG),
                    lumB + cosVal * (1 - lumB) + sinVal * (lumB),
                    0f, 0f,

                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(hMatrix)
        }

        return matrix
    }

    fun getFilterColorMatrix(filter: FilterType): ColorMatrix {
        val matrix = ColorMatrix()
        when (filter) {
            FilterType.ORIGINAL -> {
                // Identity
            }
            FilterType.VIVID -> {
                // High contrast + punchy saturation
                matrix.set(
                    floatArrayOf(
                        1.25f, 0f, 0f, 0f, -12f,
                        0f, 1.25f, 0f, 0f, -12f,
                        0f, 0f, 1.25f, 0f, -12f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                val sat = ColorMatrix()
                sat.setSaturation(1.4f)
                matrix.postConcat(sat)
            }
            FilterType.NOIR -> {
                // High contrast Black and White
                matrix.setSaturation(0f)
                val cMatrix = ColorMatrix(
                    floatArrayOf(
                        1.45f, 0f, 0f, 0f, -38f,
                        0f, 1.45f, 0f, 0f, -38f,
                        0f, 0f, 1.45f, 0f, -38f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                matrix.postConcat(cMatrix)
            }
            FilterType.VINTAGE -> {
                // 70s warm retro film
                matrix.set(
                    floatArrayOf(
                        0.9f, 0.5f, 0.1f, 0f, 25f,
                        0.3f, 0.8f, 0.1f, 0f, 10f,
                        0.2f, 0.3f, 0.5f, 0f, -15f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            FilterType.SEPIA -> {
                // Classic Warm Sepia
                matrix.set(
                    floatArrayOf(
                        0.393f, 0.769f, 0.189f, 0f, 0f,
                        0.349f, 0.686f, 0.168f, 0f, 0f,
                        0.272f, 0.534f, 0.131f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            FilterType.CYBER_NEON -> {
                // Cyan highlights & Magenta shadows
                matrix.set(
                    floatArrayOf(
                        1.2f, 0.1f, 0.4f, 0f, 15f,
                        0f, 1.1f, 0.5f, 0f, 5f,
                        0.3f, 0.2f, 1.5f, 0f, 30f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            FilterType.SUNSET_GLOW -> {
                // Golden hour warmth and amber
                matrix.set(
                    floatArrayOf(
                        1.35f, 0.1f, 0f, 0f, 30f,
                        0.1f, 1.1f, 0f, 0f, 12f,
                        0f, 0.1f, 0.75f, 0f, -20f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            FilterType.COOL_ARCTIC -> {
                // Cool clean icy blue
                matrix.set(
                    floatArrayOf(
                        0.8f, 0.1f, 0.1f, 0f, -10f,
                        0.1f, 0.95f, 0.1f, 0f, 0f,
                        0.2f, 0.2f, 1.4f, 0f, 25f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            FilterType.MOODY_EMERALD -> {
                // Deep forest greens & teal shadows
                matrix.set(
                    floatArrayOf(
                        0.85f, 0f, 0f, 0f, -15f,
                        0f, 1.25f, 0.1f, 0f, 10f,
                        0f, 0.1f, 1.1f, 0f, 15f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            FilterType.PASTEL_DREAM -> {
                // Soft low-contrast muted tones
                matrix.set(
                    floatArrayOf(
                        0.85f, 0.1f, 0.1f, 0f, 30f,
                        0.1f, 0.85f, 0.1f, 0f, 30f,
                        0.1f, 0.1f, 0.85f, 0f, 35f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            FilterType.DRAMATIC_HDR -> {
                // Sharp high dynamic range
                matrix.set(
                    floatArrayOf(
                        1.4f, -0.1f, -0.1f, 0f, -20f,
                        -0.1f, 1.4f, -0.1f, 0f, -20f,
                        -0.1f, -0.1f, 1.4f, 0f, -20f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                val sat = ColorMatrix()
                sat.setSaturation(1.3f)
                matrix.postConcat(sat)
            }
            FilterType.DUOTONE -> {
                // Stylized Navy & Peach Duotone
                matrix.set(
                    floatArrayOf(
                        0.8f, 0.4f, 0.1f, 0f, 40f,
                        0.1f, 0.3f, 0.5f, 0f, 10f,
                        0.3f, 0.1f, 0.8f, 0f, 60f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
        }
        return matrix
    }

    /**
     * Applies full pipeline processing to produce final bitmap for display or export:
     * 1. Transform (Rotation, Flip, Fine Angle)
     * 2. Crop
     * 3. Color Adjustments & Filters
     * 4. Vignette
     * 5. Doodles / Brush strokes
     * 6. Text & Stickers
     */
    fun processFullBitmap(
        source: Bitmap,
        snapshot: PhotoEditSnapshot,
        targetScalePercent: Int = 100,
        customWidth: Int? = null,
        customHeight: Int? = null
    ): Bitmap {
        // Step 1: Geometry Transform (Rotate & Flip)
        var transformed = applyTransform(source, snapshot.transform)

        // Step 2: Crop
        if (!snapshot.cropRect.isFull) {
            transformed = applyCrop(transformed, snapshot.cropRect)
        }

        // Step 3: Resize if requested for compression/export
        var finalW = transformed.width
        var finalH = transformed.height

        if (customWidth != null && customHeight != null) {
            finalW = customWidth.coerceAtLeast(10)
            finalH = customHeight.coerceAtLeast(10)
        } else if (targetScalePercent < 100) {
            finalW = ((finalW * targetScalePercent) / 100).coerceAtLeast(10)
            finalH = ((finalH * targetScalePercent) / 100).coerceAtLeast(10)
        }

        val outputBitmap = Bitmap.createBitmap(finalW, finalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outputBitmap)

        // Step 4: Draw color filtered image onto canvas
        val colorMatrix = createCombinedColorMatrix(snapshot.adjustments, snapshot.filter)
        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(colorMatrix)
        }

        val srcRect = Rect(0, 0, transformed.width, transformed.height)
        val dstRect = Rect(0, 0, finalW, finalH)
        canvas.drawBitmap(transformed, srcRect, dstRect, imagePaint)

        // Step 5: Draw Vignette if adjusted
        if (snapshot.adjustments.vignette > 0f) {
            drawVignette(canvas, finalW, finalH, snapshot.adjustments.vignette)
        }

        // Step 6: Draw Doodle strokes
        if (snapshot.strokes.isNotEmpty()) {
            drawDoodles(canvas, snapshot.strokes, finalW, finalH)
        }

        // Step 7: Draw Text Overlays
        for (item in snapshot.textOverlays) {
            drawTextOverlay(canvas, item, finalW, finalH)
        }

        // Step 8: Draw Stickers
        for (sticker in snapshot.stickers) {
            drawSticker(canvas, sticker, finalW, finalH)
        }

        return outputBitmap
    }

    private fun applyTransform(source: Bitmap, transform: TransformState): Bitmap {
        if (transform.isDefault) return source

        val matrix = Matrix()
        // Horizontal / Vertical Flip
        val sx = if (transform.flipHorizontal) -1f else 1f
        val sy = if (transform.flipVertical) -1f else 1f
        matrix.postScale(sx, sy, source.width / 2f, source.height / 2f)

        // Total rotation = step rotation (0,90,180,270) + fine angle (-45..45)
        val totalRotation = (transform.rotationDegrees + transform.fineAngle)
        if (totalRotation != 0f) {
            matrix.postRotate(totalRotation, source.width / 2f, source.height / 2f)
        }

        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    private fun applyCrop(source: Bitmap, cropRect: CropRect): Bitmap {
        val w = source.width
        val h = source.height

        val l = (cropRect.left * w).toInt().coerceIn(0, w - 1)
        val t = (cropRect.top * h).toInt().coerceIn(0, h - 1)
        val r = (cropRect.right * w).toInt().coerceIn(l + 1, w)
        val b = (cropRect.bottom * h).toInt().coerceIn(t + 1, h)

        val cropW = (r - l).coerceAtLeast(1)
        val cropH = (b - t).coerceAtLeast(1)

        return Bitmap.createBitmap(source, l, t, cropW, cropH)
    }

    private fun drawVignette(canvas: Canvas, w: Int, h: Int, vignetteAmount: Float) {
        val radius = (w.coerceAtLeast(h) * 0.75f)
        val alpha = ((vignetteAmount / 100f) * 230).toInt().coerceIn(0, 255)

        val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w / 2f, h / 2f, radius,
                intArrayOf(Color.TRANSPARENT, Color.argb((alpha * 0.4f).toInt(), 0, 0, 0), Color.argb(alpha, 0, 0, 0)),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), vignettePaint)
    }

    private fun drawDoodles(canvas: Canvas, strokes: List<DoodleStroke>, w: Int, h: Int) {
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        for (stroke in strokes) {
            if (stroke.points.size < 2) continue

            strokePaint.color = stroke.colorArgb
            strokePaint.strokeWidth = stroke.strokeWidthPx

            if (stroke.isEraser) {
                strokePaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            } else {
                strokePaint.xfermode = null
            }

            val path = Path()
            val first = stroke.points.first()
            path.moveTo(first.x * w, first.y * h)

            for (i in 1 until stroke.points.size) {
                val pt = stroke.points[i]
                path.lineTo(pt.x * w, pt.y * h)
            }
            canvas.drawPath(path, strokePaint)
        }
    }

    private fun drawTextOverlay(canvas: Canvas, item: TextOverlayItem, w: Int, h: Int) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = item.colorArgb
            textSize = item.fontSizeSp * (w / 400f).coerceIn(1f, 3f)
            typeface = if (item.isBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }

        val posX = item.normalizedX * w
        val posY = item.normalizedY * h

        val bounds = Rect()
        textPaint.getTextBounds(item.text, 0, item.text.length, bounds)

        // Draw pill background if defined
        item.bgArgb?.let { bgColor ->
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bgColor
            }
            val paddingH = textPaint.textSize * 0.45f
            val paddingV = textPaint.textSize * 0.25f
            val pillRect = RectF(
                posX - (bounds.width() / 2f) - paddingH,
                posY - bounds.height() - paddingV,
                posX + (bounds.width() / 2f) + paddingH,
                posY + paddingV
            )
            val cornerRadius = textPaint.textSize * 0.35f
            canvas.drawRoundRect(pillRect, cornerRadius, cornerRadius, bgPaint)
        }

        // Draw text
        canvas.drawText(item.text, posX, posY, textPaint)
    }

    private fun drawSticker(canvas: Canvas, sticker: StickerOverlayItem, w: Int, h: Int) {
        val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = sticker.sizeDp * (w / 400f).coerceIn(1f, 3f)
            textAlign = Paint.Align.CENTER
        }
        val posX = sticker.normalizedX * w
        val posY = sticker.normalizedY * h
        canvas.drawText(sticker.symbol, posX, posY, stickerPaint)
    }
}
