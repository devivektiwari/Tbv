package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixNormal
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceVariant
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import kotlin.math.roundToInt

private val DoodleColors = listOf(
    Color(0xFF0061A4),
    Color(0xFF0284C7),
    Color(0xFF059669),
    Color(0xFFD97706),
    Color(0xFFE11D48),
    Color(0xFF7C3AED),
    Color(0xFF0F172A),
    Color(0xFFFFFFFF),
    Color(0xFF64748B),
    Color(0xFFEC4899)
)

@Composable
fun DoodlePanel(
    currentColorArgb: Int,
    currentStrokeWidth: Float,
    isEraser: Boolean,
    onColorSelected: (Int) -> Unit,
    onStrokeWidthChange: (Float) -> Unit,
    onToggleEraser: (Boolean) -> Unit,
    onClearDoodles: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SleekSurface)
            .padding(vertical = 8.dp)
    ) {
        // Controls Row: Brush Size slider + Eraser toggle + Clear
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Stroke size indicator & slider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Size: ${currentStrokeWidth.roundToInt()}px",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SleekTextPrimary,
                    modifier = Modifier.width(62.dp)
                )
                Slider(
                    value = currentStrokeWidth,
                    onStrokeWidthChange,
                    valueRange = 4f..48f,
                    colors = SliderDefaults.colors(
                        thumbColor = SleekPrimary,
                        activeTrackColor = SleekPrimary,
                        inactiveTrackColor = SleekBorder
                    ),
                    modifier = Modifier
                        .testTag("brush_size_slider")
                        .weight(1f)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Eraser mode
            Row(
                modifier = Modifier
                    .testTag("eraser_button")
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isEraser) SleekPrimaryContainer else SleekSurfaceVariant)
                    .border(
                        1.dp,
                        if (isEraser) SleekPrimary else SleekBorder.copy(alpha = 0.5f),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onToggleEraser(!isEraser) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoFixNormal,
                    contentDescription = "Eraser Mode",
                    tint = if (isEraser) SleekPrimary else SleekTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Eraser",
                    fontSize = 11.sp,
                    fontWeight = if (isEraser) FontWeight.Bold else FontWeight.Medium,
                    color = if (isEraser) SleekPrimary else SleekTextPrimary
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Clear All
            Row(
                modifier = Modifier
                    .testTag("clear_doodle_button")
                    .clip(RoundedCornerShape(10.dp))
                    .background(SleekSurfaceVariant)
                    .border(1.dp, SleekBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onClearDoodles() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear All Strokes",
                    tint = SleekTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Color Swatches Palette (Horizontal Scroll)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DoodleColors.forEach { color ->
                val isSelected = !isEraser && color.toArgb() == currentColorArgb

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(color)
                        .then(
                            if (isSelected) {
                                Modifier.border(3.dp, SleekPrimary, CircleShape)
                            } else {
                                Modifier.border(1.dp, SleekBorder, CircleShape)
                            }
                        )
                        .clickable { onColorSelected(color.toArgb()) }
                )
            }
        }
    }
}

