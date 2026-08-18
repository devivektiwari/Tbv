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
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AspectRatioOption
import com.example.model.CropRect
import com.example.model.TransformState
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
fun CropRotatePanel(
    activeRatio: AspectRatioOption,
    transformState: TransformState,
    cropRect: CropRect,
    onSelectRatio: (AspectRatioOption) -> Unit,
    onRotate90: (Boolean) -> Unit,
    onFlipHorizontal: () -> Unit,
    onFlipVertical: () -> Unit,
    onFineAngleChange: (Float) -> Unit,
    onResetCrop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SleekSurface)
            .padding(vertical = 8.dp)
    ) {
        // Quick Transform Action Buttons (Rotate CW/CCW, Flip H/V, Reset)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Rotate CCW
                Row(
                    modifier = Modifier
                        .testTag("rotate_ccw_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(SleekSurfaceVariant)
                        .border(1.dp, SleekBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .clickable { onRotate90(false) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.RotateLeft,
                        contentDescription = "Rotate Left 90°",
                        tint = SleekPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("-90°", fontSize = 11.sp, color = SleekTextPrimary, fontWeight = FontWeight.Medium)
                }

                // Rotate CW
                Row(
                    modifier = Modifier
                        .testTag("rotate_cw_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(SleekSurfaceVariant)
                        .border(1.dp, SleekBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .clickable { onRotate90(true) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.RotateRight,
                        contentDescription = "Rotate Right 90°",
                        tint = SleekPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+90°", fontSize = 11.sp, color = SleekTextPrimary, fontWeight = FontWeight.Medium)
                }

                // Flip Horizontal
                Row(
                    modifier = Modifier
                        .testTag("flip_h_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (transformState.flipHorizontal) SleekPrimaryContainer else SleekSurfaceVariant)
                        .border(
                            1.dp,
                            if (transformState.flipHorizontal) SleekPrimary else SleekBorder.copy(alpha = 0.5f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onFlipHorizontal() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Flip,
                        contentDescription = "Flip Horizontal",
                        tint = if (transformState.flipHorizontal) SleekPrimary else SleekTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Flip X",
                        fontSize = 11.sp,
                        color = if (transformState.flipHorizontal) SleekPrimary else SleekTextPrimary,
                        fontWeight = if (transformState.flipHorizontal) FontWeight.Bold else FontWeight.Medium
                    )
                }

                // Flip Vertical
                Row(
                    modifier = Modifier
                        .testTag("flip_v_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (transformState.flipVertical) SleekPrimaryContainer else SleekSurfaceVariant)
                        .border(
                            1.dp,
                            if (transformState.flipVertical) SleekPrimary else SleekBorder.copy(alpha = 0.5f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onFlipVertical() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⇅ Flip Y",
                        fontSize = 11.sp,
                        fontWeight = if (transformState.flipVertical) FontWeight.Bold else FontWeight.Medium,
                        color = if (transformState.flipVertical) SleekPrimary else SleekTextPrimary
                    )
                }
            }

            IconButton(
                onClick = onResetCrop,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(SleekSurfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = "Reset Crop & Transform",
                    tint = SleekTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Fine Angle Straightening Slider
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Angle: ${transformState.fineAngle.roundToInt()}°",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (transformState.fineAngle != 0f) SleekPrimary else SleekTextSecondary,
                modifier = Modifier.width(64.dp)
            )
            Slider(
                value = transformState.fineAngle,
                onValueChange = onFineAngleChange,
                valueRange = -45f..45f,
                colors = SliderDefaults.colors(
                    thumbColor = SleekPrimary,
                    activeTrackColor = SleekPrimary,
                    inactiveTrackColor = SleekBorder
                ),
                modifier = Modifier
                    .testTag("straighten_slider")
                    .weight(1f)
            )
            if (transformState.fineAngle != 0f) {
                Text(
                    text = "0°",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekPrimary,
                    modifier = Modifier
                        .clickable { onFineAngleChange(0f) }
                        .padding(horizontal = 6.dp)
                )
            }
        }

        // Aspect Ratio presets (Horizontal Scroll)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AspectRatioOption.values().forEach { option ->
                val isSelected = option == activeRatio
                Box(
                    modifier = Modifier
                        .testTag("ratio_${option.name.lowercase()}")
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) SleekPrimary else SleekSurfaceVariant)
                        .border(
                            1.dp,
                            if (isSelected) SleekPrimary else SleekBorder.copy(alpha = 0.5f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectRatio(option) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = option.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else SleekTextPrimary
                    )
                }
            }
        }
    }
}

