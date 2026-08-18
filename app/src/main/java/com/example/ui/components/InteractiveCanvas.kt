package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CropRect
import com.example.model.EditorTab
import com.example.model.StickerOverlayItem
import com.example.model.TextOverlayItem
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekCanvasBg
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekSecondary
import kotlin.math.roundToInt

@Composable
fun InteractiveCanvas(
    originalBitmap: Bitmap?,
    previewBitmap: Bitmap?,
    compressedBitmap: Bitmap?,
    activeTab: EditorTab,
    cropRect: CropRect,
    isComparingOriginal: Boolean,
    inProgressStroke: List<Offset>,
    currentDoodleColor: Int,
    currentDoodleWidth: Float,
    textOverlays: List<TextOverlayItem>,
    stickers: List<StickerOverlayItem>,
    onAddDoodlePoint: (Offset) -> Unit,
    onFinishDoodleStroke: () -> Unit,
    onUpdateTextPosition: (String, Float, Float) -> Unit,
    onRemoveText: (String) -> Unit,
    onUpdateStickerPosition: (String, Float, Float) -> Unit,
    onRemoveSticker: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current.density

    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.7f, 5f)
        offset += offsetChange
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(SleekCanvasBg)
            .testTag("interactive_canvas"),
        contentAlignment = Alignment.Center
    ) {
        val displayBitmap = when {
            isComparingOriginal -> originalBitmap
            activeTab == EditorTab.COMPRESS && compressedBitmap != null -> compressedBitmap
            else -> previewBitmap ?: originalBitmap
        }

        if (displayBitmap != null) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (activeTab != EditorTab.DOODLE) {
                            Modifier.transformable(state = transformState)
                        } else {
                            Modifier
                        }
                    )
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    ),
                contentAlignment = Alignment.Center
            ) {
                val containerWidth = constraints.maxWidth.toFloat()
                val containerHeight = constraints.maxHeight.toFloat()

                // Calculate aspect-fit dimensions of image inside canvas
                val imgWidth = displayBitmap.width.toFloat()
                val imgHeight = displayBitmap.height.toFloat()
                val scaleRatio = (containerWidth / imgWidth).coerceAtMost(containerHeight / imgHeight)
                val renderW = imgWidth * scaleRatio
                val renderH = imgHeight * scaleRatio

                Box(
                    modifier = Modifier
                        .size(
                            width = (renderW / density).dp,
                            height = (renderH / density).dp
                        )
                        .clipToBounds()
                ) {
                    // 1. Render Main Image
                    Image(
                        bitmap = displayBitmap.asImageBitmap(),
                        contentDescription = "Editing Canvas",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    // 2. Interactive Doodle Gesture Layer
                    if (activeTab == EditorTab.DOODLE) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { startOffset ->
                                            val normX = (startOffset.x / size.width).coerceIn(0f, 1f)
                                            val normY = (startOffset.y / size.height).coerceIn(0f, 1f)
                                            onAddDoodlePoint(Offset(normX, normY))
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val normX = (change.position.x / size.width).coerceIn(0f, 1f)
                                            val normY = (change.position.y / size.height).coerceIn(0f, 1f)
                                            onAddDoodlePoint(Offset(normX, normY))
                                        },
                                        onDragEnd = { onFinishDoodleStroke() },
                                        onDragCancel = { onFinishDoodleStroke() }
                                    )
                                }
                        ) {
                            if (inProgressStroke.size >= 2) {
                                val path = Path()
                                val first = inProgressStroke.first()
                                path.moveTo(first.x * size.width, first.y * size.height)
                                for (i in 1 until inProgressStroke.size) {
                                    val pt = inProgressStroke[i]
                                    path.lineTo(pt.x * size.width, pt.y * size.height)
                                }
                                drawPath(
                                    path = path,
                                    color = Color(currentDoodleColor),
                                    style = Stroke(
                                        width = currentDoodleWidth,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }

                    // 3. Rule of Thirds Crop Overlay Grid
                    if (activeTab == EditorTab.CROP_TRANSFORM) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cropL = cropRect.left * size.width
                            val cropT = cropRect.top * size.height
                            val cropR = cropRect.right * size.width
                            val cropB = cropRect.bottom * size.height
                            val cropW = cropR - cropL
                            val cropH = cropB - cropT

                            // Dim outside crop
                            drawRect(
                                color = Color.Black.copy(alpha = 0.45f),
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                            // Clear crop area (visual punch hole)
                            drawRect(
                                color = Color.Transparent,
                                topLeft = Offset(cropL, cropT),
                                size = Size(cropW, cropH)
                            )
                            // White crop boundary
                            drawRect(
                                color = Color.White.copy(alpha = 0.85f),
                                topLeft = Offset(cropL, cropT),
                                size = Size(cropW, cropH),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            // 3x3 Grid Lines
                            val thirdW = cropW / 3f
                            val thirdH = cropH / 3f
                            drawLine(
                                color = Color.White.copy(alpha = 0.4f),
                                start = Offset(cropL + thirdW, cropT),
                                end = Offset(cropL + thirdW, cropB),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.4f),
                                start = Offset(cropL + (thirdW * 2), cropT),
                                end = Offset(cropL + (thirdW * 2), cropB),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.4f),
                                start = Offset(cropL, cropT + thirdH),
                                end = Offset(cropR, cropT + thirdH),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.4f),
                                start = Offset(cropL, cropT + (thirdH * 2)),
                                end = Offset(cropR, cropT + (thirdH * 2)),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }

                    // 4. Draggable Text Overlay Handles (Active in TEXT_STICKER tab)
                    if (activeTab == EditorTab.TEXT_STICKER) {
                        textOverlays.forEach { textItem ->
                            var itemX by remember(textItem.normalizedX) { mutableFloatStateOf(textItem.normalizedX) }
                            var itemY by remember(textItem.normalizedY) { mutableFloatStateOf(textItem.normalizedY) }

                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (itemX * renderW).roundToInt() - 60,
                                            (itemY * renderH).roundToInt() - 20
                                        )
                                    }
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(textItem.bgArgb ?: 0xCC0F172A.toInt()))
                                    .border(1.dp, SleekPrimary, RoundedCornerShape(8.dp))
                                    .pointerInput(textItem.id) {
                                        detectDragGestures(
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                itemX += dragAmount.x / renderW
                                                itemY += dragAmount.y / renderH
                                                onUpdateTextPosition(textItem.id, itemX, itemY)
                                            }
                                        )
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = textItem.text,
                                    color = Color(textItem.colorArgb),
                                    fontWeight = if (textItem.isBold) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Draggable Sticker Handles
                        stickers.forEach { sticker ->
                            var stX by remember(sticker.normalizedX) { mutableFloatStateOf(sticker.normalizedX) }
                            var stY by remember(sticker.normalizedY) { mutableFloatStateOf(sticker.normalizedY) }

                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (stX * renderW).roundToInt() - 24,
                                            (stY * renderH).roundToInt() - 24
                                        )
                                    }
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.3f))
                                    .border(1.dp, SleekSecondary, CircleShape)
                                    .pointerInput(sticker.id) {
                                        detectDragGestures(
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                stX += dragAmount.x / renderW
                                                stY += dragAmount.y / renderH
                                                onUpdateStickerPosition(sticker.id, stX, stY)
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = sticker.symbol, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }
        }

        // Overlay Badge indicating "ORIGINAL" when comparing
        if (isComparingOriginal) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .border(1.dp, SleekPrimary, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Original Image",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

