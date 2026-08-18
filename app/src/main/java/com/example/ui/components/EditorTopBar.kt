package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.SampleImageGenerator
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
fun EditorTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onReset: () -> Unit,
    onPickImage: () -> Unit,
    onSelectSample: (SampleImageGenerator.SampleType) -> Unit,
    onHoldCompare: (Boolean) -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSamplesMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = SleekSurface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // App Branding & Sample Picker
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(SleekPrimary, SleekSecondary))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "PF",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box {
                    IconButton(
                        onClick = { showSamplesMenu = true },
                        modifier = Modifier
                            .testTag("pick_image_button")
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SleekPrimaryContainer.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Pick Image or Sample",
                            tint = SleekPrimary
                        )
                    }

                    DropdownMenu(
                        expanded = showSamplesMenu,
                        onDismissRequest = { showSamplesMenu = false },
                        modifier = Modifier
                            .background(SleekSurface)
                            .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "📂 Pick from Gallery",
                                    color = SleekPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            onClick = {
                                showSamplesMenu = false
                                onPickImage()
                            }
                        )
                        SampleImageGenerator.SampleType.values().forEach { sample ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "🎨 ${sample.label}",
                                        color = SleekTextPrimary
                                    )
                                },
                                onClick = {
                                    showSamplesMenu = false
                                    onSelectSample(sample)
                                }
                            )
                        }
                    }
                }
            }

            // Middle Action Controls (Undo, Redo, Compare, Reset)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier
                        .testTag("undo_button")
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (canUndo) SleekSurfaceVariant else Color.Transparent)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) SleekTextPrimary else SleekTextMuted
                    )
                }

                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier
                        .testTag("redo_button")
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (canRedo) SleekSurfaceVariant else Color.Transparent)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) SleekTextPrimary else SleekTextMuted
                    )
                }

                // Hold to Compare Button
                Box(
                    modifier = Modifier
                        .testTag("compare_button")
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SleekPrimaryContainer.copy(alpha = 0.6f))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    onHoldCompare(true)
                                    tryAwaitRelease()
                                    onHoldCompare(false)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Compare,
                        contentDescription = "Hold to Compare with Original",
                        tint = SleekPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .testTag("reset_button")
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SleekSurfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Reset All Edits",
                        tint = SleekTextSecondary
                    )
                }
            }

            // Export & Compress CTA
            Button(
                onClick = onExport,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SleekPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .testTag("export_button")
                    .height(36.dp)
                    .shadow(3.dp, RoundedCornerShape(20.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Save",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

