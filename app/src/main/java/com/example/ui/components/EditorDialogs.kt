package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ImageCompressor
import com.example.model.CompressionConfig
import com.example.model.TextOverlayItem
import com.example.ui.theme.SleekAccentEmerald
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceVariant
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import kotlin.math.roundToInt

private val TextColors = listOf(
    Color(0xFF1A1C1E),
    Color(0xFF0061A4),
    Color(0xFF006C50),
    Color(0xFFBA1A1A),
    Color(0xFF7B5800),
    Color(0xFF6750A4),
    Color(0xFF006877),
    Color(0xFFFFFFFF)
)

private val StickerSymbols = listOf(
    "✨", "🔥", "📸", "⭐", "❤️", "🎨", "🌟", "🕶️",
    "⚡", "🌈", "🚀", "💎", "🎯", "🌴", "👑", "🌸",
    "🏖️", "🍕", "🎸", "🏆", "🎉", "💯", "☕", "🌊"
)

@Composable
fun AddTextDialog(
    initialItem: TextOverlayItem?,
    onDismiss: () -> Unit,
    onSaveText: (text: String, colorArgb: Int, bgArgb: Int?, fontSize: Float, isBold: Boolean) -> Unit
) {
    var text by remember { mutableStateOf(initialItem?.text ?: "") }
    var selectedColor by remember { mutableStateOf(Color(initialItem?.colorArgb ?: 0xFF1A1C1E.toInt())) }
    var fontSize by remember { mutableFloatStateOf(initialItem?.fontSizeSp ?: 24f) }
    var isBold by remember { mutableStateOf(initialItem?.isBold ?: true) }
    var hasBackground by remember { mutableStateOf(initialItem?.bgArgb != null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SleekSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                if (initialItem != null) "Edit Text Overlay" else "Add Text Overlay",
                color = SleekTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Enter text...", color = SleekTextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SleekTextPrimary,
                        unfocusedTextColor = SleekTextPrimary,
                        focusedBorderColor = SleekPrimary,
                        unfocusedBorderColor = SleekBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .testTag("text_input_field")
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Text Size & Bold Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Size: ${fontSize.roundToInt()}sp",
                        color = SleekTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isBold) SleekPrimaryContainer else SleekSurfaceVariant)
                            .border(1.dp, if (isBold) SleekPrimary else SleekBorder.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .clickable { isBold = !isBold }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatBold,
                            contentDescription = "Bold",
                            tint = if (isBold) SleekPrimary else SleekTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Bold",
                            color = if (isBold) SleekPrimary else SleekTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (hasBackground) SleekPrimaryContainer else SleekSurfaceVariant)
                            .border(1.dp, if (hasBackground) SleekPrimary else SleekBorder.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .clickable { hasBackground = !hasBackground }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Pill BG",
                            color = if (hasBackground) SleekPrimary else SleekTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Slider(
                    value = fontSize,
                    onValueChange = { fontSize = it },
                    valueRange = 14f..48f,
                    colors = SliderDefaults.colors(
                        thumbColor = SleekPrimary,
                        activeTrackColor = SleekPrimary,
                        inactiveTrackColor = SleekBorder
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Text Color:", color = SleekTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextColors.forEach { c ->
                        val isSelected = c == selectedColor
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c)
                                .then(
                                    if (isSelected) Modifier.border(2.5.dp, SleekPrimary, CircleShape)
                                    else Modifier.border(1.dp, SleekBorder, CircleShape)
                                )
                                .clickable { selectedColor = c }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        val bg = if (hasBackground) 0xCCFFFFFF.toInt() else null
                        onSaveText(text, selectedColor.toArgb(), bg, fontSize, isBold)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SleekPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = text.isNotBlank()
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SleekTextSecondary)
            }
        }
    )
}

@Composable
fun AddStickerDialog(
    onDismiss: () -> Unit,
    onSelectSticker: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SleekSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text("Choose Sticker & Stamp", color = SleekTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StickerSymbols) { symbol ->
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SleekSurfaceVariant)
                            .border(1.dp, SleekBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { onSelectSticker(symbol) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = symbol, fontSize = 22.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = SleekTextSecondary)
            }
        }
    )
}

@Composable
fun ExportSaveDialog(
    config: CompressionConfig,
    payload: ImageCompressor.CompressedPayload?,
    onDismiss: () -> Unit,
    onConfirmSave: () -> Unit,
    onShare: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SleekSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Export & Compress Photo",
                color = SleekTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                val origBytes = payload?.info?.originalSizeBytes ?: 0L
                val compBytes = payload?.info?.compressedSizeBytes ?: 0L
                val savings = payload?.info?.savingsPercent ?: 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SleekSurfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SleekBorder.copy(alpha = 0.8f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Output Format:", fontSize = 12.sp, color = SleekTextMuted)
                            Text(config.format.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekPrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Original Size:", fontSize = 12.sp, color = SleekTextMuted)
                            Text(ImageCompressor.formatFileSize(origBytes), fontSize = 12.sp, color = SleekTextSecondary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Compressed Size:", fontSize = 12.sp, color = SleekTextMuted)
                            Text(
                                ImageCompressor.formatFileSize(compBytes),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = SleekPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SleekAccentEmerald.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                "Total Size Reduction: -$savings% saved",
                                color = SleekAccentEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "The optimized image will be saved directly into your device's Pictures/PhotoForge gallery.",
                    fontSize = 11.sp,
                    color = SleekTextMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SleekPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save to Gallery", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SleekTextSecondary)
            }
        }
    )
}

