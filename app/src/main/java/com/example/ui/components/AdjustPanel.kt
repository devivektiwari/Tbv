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
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Adjustments
import com.example.ui.AdjustParam
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceVariant
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import kotlin.math.roundToInt

@Composable
fun AdjustPanel(
    adjustments: Adjustments,
    activeParam: AdjustParam,
    onSelectParam: (AdjustParam) -> Unit,
    onValueChange: (AdjustParam, Float) -> Unit,
    onSliderRelease: () -> Unit,
    onResetCurrent: () -> Unit,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentValue = when (activeParam) {
        AdjustParam.BRIGHTNESS -> adjustments.brightness
        AdjustParam.CONTRAST -> adjustments.contrast
        AdjustParam.SATURATION -> adjustments.saturation
        AdjustParam.WARMTH -> adjustments.warmth
        AdjustParam.TINT -> adjustments.tint
        AdjustParam.EXPOSURE -> adjustments.exposure
        AdjustParam.VIGNETTE -> adjustments.vignette
        AdjustParam.HUE -> adjustments.hue
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SleekSurface)
            .padding(vertical = 8.dp)
    ) {
        // Active slider value indicator + quick reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = activeParam.label,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextPrimary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SleekPrimaryContainer)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    val sign = if (currentValue > 0) "+" else ""
                    Text(
                        text = "$sign${currentValue.roundToInt()}${activeParam.unit}",
                        color = SleekPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentValue != 0f) {
                    Text(
                        text = "Reset Param",
                        fontSize = 12.sp,
                        color = SleekPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onResetCurrent() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                IconButton(
                    onClick = onResetAll,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SleekSurfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Reset All Sliders",
                        tint = SleekTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // The adjustment Slider
        Slider(
            value = currentValue,
            onValueChange = { onValueChange(activeParam, it) },
            onValueChangeFinished = onSliderRelease,
            valueRange = activeParam.min..activeParam.max,
            colors = SliderDefaults.colors(
                thumbColor = SleekPrimary,
                activeTrackColor = SleekPrimary,
                inactiveTrackColor = SleekBorder
            ),
            modifier = Modifier
                .testTag("adjust_slider")
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp)
        )

        // Parameter Selector Chips (Horizontal Scroll)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdjustParam.values().forEach { param ->
                val isSelected = param == activeParam
                val paramVal = when (param) {
                    AdjustParam.BRIGHTNESS -> adjustments.brightness
                    AdjustParam.CONTRAST -> adjustments.contrast
                    AdjustParam.SATURATION -> adjustments.saturation
                    AdjustParam.WARMTH -> adjustments.warmth
                    AdjustParam.TINT -> adjustments.tint
                    AdjustParam.EXPOSURE -> adjustments.exposure
                    AdjustParam.VIGNETTE -> adjustments.vignette
                    AdjustParam.HUE -> adjustments.hue
                }
                val isModified = paramVal != 0f

                val icon: ImageVector = when (param) {
                    AdjustParam.BRIGHTNESS -> Icons.Default.Brightness6
                    AdjustParam.CONTRAST -> Icons.Default.Contrast
                    AdjustParam.SATURATION -> Icons.Default.InvertColors
                    AdjustParam.WARMTH -> Icons.Default.WbSunny
                    AdjustParam.TINT -> Icons.Default.WbTwilight
                    AdjustParam.EXPOSURE -> Icons.Default.Exposure
                    AdjustParam.VIGNETTE -> Icons.Default.Gradient
                    AdjustParam.HUE -> Icons.Default.InvertColors
                }

                Row(
                    modifier = Modifier
                        .testTag("param_${param.name.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) SleekPrimaryContainer
                            else SleekSurfaceVariant
                        )
                        .border(
                            1.dp,
                            if (isSelected) SleekPrimary else SleekBorder.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectParam(param) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = param.label,
                        tint = if (isSelected) SleekPrimary else SleekTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = param.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) SleekPrimary else SleekTextPrimary
                    )
                    if (isModified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(SleekPrimary)
                        )
                    }
                }
            }
        }
    }
}

