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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FilterType
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceVariant
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary

@Composable
fun FiltersPanel(
    selectedFilter: FilterType,
    onSelectFilter: (FilterType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SleekSurface)
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Preset Filter: ${selectedFilter.displayName}",
                fontWeight = FontWeight.Bold,
                color = SleekTextPrimary,
                fontSize = 14.sp
            )
            Text(
                text = selectedFilter.description,
                fontSize = 11.sp,
                color = SleekTextMuted
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterType.values().forEach { filter ->
                val isSelected = filter == selectedFilter
                val filterColors = getFilterGradient(filter)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .testTag("filter_${filter.name.lowercase()}")
                        .width(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectFilter(filter) }
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(filterColors))
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.5.dp, SleekPrimary, RoundedCornerShape(16.dp))
                                } else {
                                    Modifier.border(1.dp, SleekBorder, RoundedCornerShape(16.dp))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(SleekPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = filter.displayName,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) SleekPrimary else SleekTextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun getFilterGradient(filter: FilterType): List<Color> {
    return when (filter) {
        FilterType.ORIGINAL -> listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFFEC4899))
        FilterType.VIVID -> listOf(Color(0xFFFF007A), Color(0xFFFFB800), Color(0xFF00F0FF))
        FilterType.NOIR -> listOf(Color(0xFF1E293B), Color(0xFF64748B), Color(0xFFF1F5F9))
        FilterType.VINTAGE -> listOf(Color(0xFF78350F), Color(0xFFD97706), Color(0xFFFEF3C7))
        FilterType.SEPIA -> listOf(Color(0xFF451A03), Color(0xFFB45309), Color(0xFFFDE68A))
        FilterType.CYBER_NEON -> listOf(Color(0xFF00E5FF), Color(0xFF8B5CF6), Color(0xFFFF007A))
        FilterType.SUNSET_GLOW -> listOf(Color(0xFFBE185D), Color(0xFFF97316), Color(0xFFFDE047))
        FilterType.COOL_ARCTIC -> listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFE0F2FE))
        FilterType.MOODY_EMERALD -> listOf(Color(0xFF064E3B), Color(0xFF059669), Color(0xFF10B981))
        FilterType.PASTEL_DREAM -> listOf(Color(0xFFF472B6), Color(0xFFC084FC), Color(0xFF93C5FD))
        FilterType.DRAMATIC_HDR -> listOf(Color(0xFF0F172A), Color(0xFFF59E0B), Color(0xFF06B6D4))
        FilterType.DUOTONE -> listOf(Color(0xFF1E1B4B), Color(0xFFFF70A6), Color(0xFFFFD166))
    }
}

