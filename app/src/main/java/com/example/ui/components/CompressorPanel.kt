package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ImageCompressor
import com.example.model.CompressionConfig
import com.example.model.ExportFormat
import com.example.model.ReductionPreset
import com.example.ui.theme.SleekAccentEmerald
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekSecondary
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceVariant
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary

@Composable
fun CompressorPanel(
    config: CompressionConfig,
    compressedPayload: ImageCompressor.CompressedPayload?,
    onConfigChange: (CompressionConfig) -> Unit,
    onApplyPreset: (ReductionPreset) -> Unit,
    onSetTargetKb: (Int?) -> Unit,
    onSetFormat: (ExportFormat) -> Unit,
    onSetQuality: (Int) -> Unit,
    onSetScalePercent: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SleekSurface)
            .padding(vertical = 6.dp)
    ) {
        // 1. Live Compression Comparison Stats Banner
        val origBytes = compressedPayload?.info?.originalSizeBytes ?: 0L
        val compBytes = compressedPayload?.info?.compressedSizeBytes ?: 0L
        val savings = compressedPayload?.info?.savingsPercent ?: 0
        val origDim = "${compressedPayload?.info?.originalWidth ?: 0}×${compressedPayload?.info?.originalHeight ?: 0}"
        val outDim = "${compressedPayload?.info?.outputWidth ?: 0}×${compressedPayload?.info?.outputHeight ?: 0}"

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = SleekSurfaceVariant),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SleekBorder.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Original Size Column
                Column {
                    Text("Original", fontSize = 10.sp, color = SleekTextMuted, fontWeight = FontWeight.Medium)
                    Text(
                        text = ImageCompressor.formatFileSize(origBytes),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextSecondary
                    )
                    Text(origDim, fontSize = 10.sp, color = SleekTextMuted)
                }

                // Center Arrow & Savings Badge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (savings > 50) Brush.horizontalGradient(listOf(SleekAccentEmerald, SleekPrimary))
                                else Brush.horizontalGradient(listOf(SleekPrimary, SleekSecondary))
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "-$savings% Saved",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Format: ${config.format.name}", fontSize = 10.sp, color = SleekPrimary, fontWeight = FontWeight.SemiBold)
                }

                // Compressed Size Column
                Column(horizontalAlignment = Alignment.End) {
                    Text("Compressed", fontSize = 10.sp, color = SleekTextMuted, fontWeight = FontWeight.Medium)
                    Text(
                        text = ImageCompressor.formatFileSize(compBytes),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = SleekPrimary
                    )
                    Text(outDim, fontSize = 10.sp, color = SleekPrimary.copy(alpha = 0.8f))
                }
            }
        }

        // 2. Quick Reduction Presets (Horizontal Scroll)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReductionPreset.values().forEach { preset ->
                val isSelected = config.scalePercent == preset.scalePercent && config.quality == preset.quality && config.targetKb == null
                Box(
                    modifier = Modifier
                        .testTag("preset_${preset.name.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) SleekPrimaryContainer else SleekSurfaceVariant)
                        .border(
                            1.dp,
                            if (isSelected) SleekPrimary else SleekBorder.copy(alpha = 0.6f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onApplyPreset(preset) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Column {
                        Text(
                            text = preset.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) SleekPrimary else SleekTextPrimary
                        )
                        Text(
                            text = preset.subtitle,
                            fontSize = 9.sp,
                            color = SleekTextMuted
                        )
                    }
                }
            }
        }

        // 3. Target Max File Size Chips (100KB, 250KB, 500KB, 1MB, Custom/None)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Target Limit:", fontSize = 11.sp, color = SleekTextMuted, fontWeight = FontWeight.SemiBold)

            val targets = listOf(
                null to "Off",
                100 to "100 KB",
                250 to "250 KB",
                500 to "500 KB",
                1024 to "1 MB",
                2048 to "2 MB"
            )

            targets.forEach { (kb, label) ->
                val isSelected = config.targetKb == kb
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) SleekPrimary else SleekSurfaceVariant)
                        .border(
                            1.dp,
                            if (isSelected) SleekPrimary else SleekBorder.copy(alpha = 0.5f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSetTargetKb(kb) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else SleekTextPrimary
                    )
                }
            }
        }

        // 4. Format Selection + Quality Slider + Resolution Scale Slider
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Format buttons
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ExportFormat.values().forEach { fmt ->
                    val isSelected = config.format == fmt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) SleekPrimary else SleekSurfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) SleekPrimary else SleekBorder.copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onSetFormat(fmt) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = fmt.name,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else SleekTextPrimary
                        )
                    }
                }
            }

            // Quality readout
            if (config.targetKb == null && config.format != ExportFormat.PNG) {
                Text(
                    text = "Quality: ${config.quality}%",
                    fontSize = 11.sp,
                    color = SleekPrimary,
                    fontWeight = FontWeight.Bold
                )
            } else if (config.targetKb != null) {
                Text(
                    text = "Smart Target: < ${config.targetKb} KB",
                    fontSize = 11.sp,
                    color = SleekAccentEmerald,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Sliders for Quality and Resolution scale
        if (config.targetKb == null && config.format != ExportFormat.PNG) {
            Slider(
                value = config.quality.toFloat(),
                onValueChange = { onSetQuality(it.toInt()) },
                valueRange = 1f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = SleekPrimary,
                    activeTrackColor = SleekPrimary,
                    inactiveTrackColor = SleekBorder
                ),
                modifier = Modifier
                    .testTag("quality_slider")
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            )
        }

        // Resolution Scale Slider
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Scale: ${config.scalePercent}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SleekTextPrimary,
                modifier = Modifier.width(72.dp)
            )
            Slider(
                value = config.scalePercent.toFloat(),
                onValueChange = { onSetScalePercent(it.toInt()) },
                valueRange = 15f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = SleekPrimary,
                    activeTrackColor = SleekPrimary,
                    inactiveTrackColor = SleekBorder
                ),
                modifier = Modifier
                    .testTag("scale_slider")
                    .weight(1f)
            )
        }
    }
}

