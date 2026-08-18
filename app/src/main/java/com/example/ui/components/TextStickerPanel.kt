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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.model.StickerOverlayItem
import com.example.model.TextOverlayItem
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekSecondary
import com.example.ui.theme.SleekSecondaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceVariant
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary

@Composable
fun TextStickerPanel(
    textOverlays: List<TextOverlayItem>,
    stickers: List<StickerOverlayItem>,
    onOpenAddText: () -> Unit,
    onEditExistingText: (TextOverlayItem) -> Unit,
    onRemoveText: (String) -> Unit,
    onOpenAddSticker: () -> Unit,
    onRemoveSticker: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SleekSurface)
            .padding(vertical = 8.dp)
    ) {
        // Add Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenAddText,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SleekPrimaryContainer,
                    contentColor = SleekPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .testTag("add_text_button")
                    .weight(1f)
                    .height(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TextFields,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = SleekPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Text", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Button(
                onClick = onOpenAddSticker,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SleekSecondaryContainer,
                    contentColor = SleekSecondary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .testTag("add_sticker_button")
                    .weight(1f)
                    .height(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEmotions,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = SleekSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Sticker", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Active Layer Chips
        if (textOverlays.isNotEmpty() || stickers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                textOverlays.forEach { item ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SleekSurfaceVariant)
                            .border(1.dp, SleekBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "\"${item.text.take(14)}\"",
                            fontSize = 11.sp,
                            color = SleekTextPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { onEditExistingText(item) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete Text",
                            tint = SleekTextMuted,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onRemoveText(item.id) }
                        )
                    }
                }

                stickers.forEach { sticker ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SleekSurfaceVariant)
                            .border(1.dp, SleekBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sticker.symbol,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete Sticker",
                            tint = SleekTextMuted,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onRemoveSticker(sticker.id) }
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tip: Tap & drag text or stickers on canvas to reposition",
                fontSize = 11.sp,
                color = SleekTextMuted,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

