package com.example.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.util.UUID

enum class EditorTab(val label: String, val iconName: String) {
    ADJUST("Tune", "tune"),
    FILTERS("Filters", "filter"),
    CROP_TRANSFORM("Crop & Rotate", "crop"),
    DOODLE("Doodle", "draw"),
    TEXT_STICKER("Text & Stickers", "text"),
    COMPRESS("Compress & Size", "compress")
}

data class Adjustments(
    val brightness: Float = 0f,    // -100 to 100
    val contrast: Float = 0f,      // -100 to 100
    val saturation: Float = 0f,    // -100 to 100
    val warmth: Float = 0f,        // -100 to 100 (Cool -> Warm)
    val tint: Float = 0f,          // -100 to 100 (Green -> Magenta)
    val exposure: Float = 0f,      // -100 to 100
    val vignette: Float = 0f,      // 0 to 100
    val sharpen: Float = 0f,       // 0 to 100
    val highlights: Float = 0f,    // -100 to 100
    val shadows: Float = 0f,       // -100 to 100
    val hue: Float = 0f            // -180 to 180
) {
    val isDefault: Boolean
        get() = brightness == 0f && contrast == 0f && saturation == 0f &&
                warmth == 0f && tint == 0f && exposure == 0f &&
                vignette == 0f && sharpen == 0f && highlights == 0f &&
                shadows == 0f && hue == 0f
}

enum class FilterType(val displayName: String, val description: String) {
    ORIGINAL("Original", "Natural untouched colors"),
    VIVID("Vivid Pop", "Punchy contrast & vibrant saturations"),
    NOIR("Noir B&W", "Deep moody cinematic black & white"),
    VINTAGE("Vintage '70s", "Warm nostalgic retro film tones"),
    SEPIA("Sepia Tale", "Classic warm golden monochrome"),
    CYBER_NEON("Cyberpunk", "Futuristic cyan & electric magenta"),
    SUNSET_GLOW("Golden Hour", "Radiant warm amber sunset light"),
    COOL_ARCTIC("Cool Arctic", "Crisp icy blue clean atmosphere"),
    MOODY_EMERALD("Emerald", "Deep cinematic forest green tones"),
    PASTEL_DREAM("Pastel Dream", "Soft low-contrast dreamy glow"),
    DRAMATIC_HDR("Dramatic HDR", "Punchy clarity and high dynamic range"),
    DUOTONE("Duotone Pop", "Stylized dual-tone poster grade")
}

enum class AspectRatioOption(val label: String, val ratio: Float?) {
    FREE("Free", null),
    ORIGINAL("Original", -1f),
    SQUARE_1_1("1:1 Square", 1f),
    PORTRAIT_4_5("4:5 IG Post", 4f / 5f),
    STORY_9_16("9:16 Story", 9f / 16f),
    LANDSCAPE_16_9("16:9 Cinema", 16f / 9f),
    PHOTO_4_3("4:3 Classic", 4f / 3f),
    PHOTO_3_2("3:2 DSLR", 3f / 2f)
}

data class CropRect(
    val left: Float = 0f,   // 0.0 to 1.0 normalized
    val top: Float = 0f,
    val right: Float = 1f,
    val bottom: Float = 1f
) {
    val isFull: Boolean
        get() = left <= 0.001f && top <= 0.001f && right >= 0.999f && bottom >= 0.999f
}

data class TransformState(
    val rotationDegrees: Int = 0,    // 0, 90, 180, 270
    val fineAngle: Float = 0f,       // -45 to 45 degrees
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false
) {
    val isDefault: Boolean
        get() = rotationDegrees == 0 && fineAngle == 0f && !flipHorizontal && !flipVertical
}

data class DoodleStroke(
    val points: List<Offset>,        // Normalized 0..1 coordinates relative to image
    val colorArgb: Int,
    val strokeWidthPx: Float,
    val isEraser: Boolean = false
)

data class TextOverlayItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val normalizedX: Float = 0.5f,  // 0.0 to 1.0
    val normalizedY: Float = 0.5f,
    val colorArgb: Int = 0xFFFFFFFF.toInt(),
    val bgArgb: Int? = 0xCC0F172A.toInt(),
    val fontSizeSp: Float = 22f,
    val isBold: Boolean = true
)

data class StickerOverlayItem(
    val id: String = UUID.randomUUID().toString(),
    val symbol: String, // Emoji or symbol
    val normalizedX: Float = 0.5f,
    val normalizedY: Float = 0.5f,
    val sizeDp: Float = 48f
)

enum class ExportFormat(val extension: String, val mimeType: String) {
    JPEG("jpg", "image/jpeg"),
    WEBP("webp", "image/webp"),
    PNG("png", "image/png")
}

enum class ReductionPreset(val title: String, val subtitle: String, val scalePercent: Int, val quality: Int) {
    WEB_OPTIMIZED("Web Optimized", "~65% reduction (High crispness)", 85, 80),
    SOCIAL_POST("Social Media", "~80% reduction (Fast loading)", 70, 75),
    EMAIL_COMPACT("Email Ready", "~90% reduction (< 500 KB)", 50, 65),
    ULTRA_TINY("Ultra Small", "~95% reduction (< 150 KB)", 35, 50)
}

data class CompressionConfig(
    val format: ExportFormat = ExportFormat.JPEG,
    val quality: Int = 85,            // 1 to 100
    val scalePercent: Int = 100,      // 10 to 100%
    val targetKb: Int? = null,        // e.g. 200 for 200KB max
    val customWidth: Int? = null,
    val customHeight: Int? = null,
    val maintainAspectRatio: Boolean = true
)

data class PhotoEditSnapshot(
    val adjustments: Adjustments = Adjustments(),
    val filter: FilterType = FilterType.ORIGINAL,
    val cropRect: CropRect = CropRect(),
    val transform: TransformState = TransformState(),
    val strokes: List<DoodleStroke> = emptyList(),
    val textOverlays: List<TextOverlayItem> = emptyList(),
    val stickers: List<StickerOverlayItem> = emptyList()
)

data class CompressionResultInfo(
    val originalSizeBytes: Long,
    val compressedSizeBytes: Long,
    val originalWidth: Int,
    val originalHeight: Int,
    val outputWidth: Int,
    val outputHeight: Int,
    val format: ExportFormat,
    val quality: Int
) {
    val savingsPercent: Int
        get() = if (originalSizeBytes > 0) {
            val saved = (originalSizeBytes - compressedSizeBytes).coerceAtLeast(0)
            ((saved.toDouble() / originalSizeBytes.toDouble()) * 100).toInt()
        } else 0
}
