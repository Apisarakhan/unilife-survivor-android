package com.unilife.survivor.ui.screens.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unilife.survivor.ui.theme.AccentGold
import com.unilife.survivor.ui.theme.PrimaryGreen

/**
 * Interactive MindTree Card featuring the living Bonsai companion.
 * Directly replaces the static Condition & Status card in DashboardScreen.
 */
@Composable
fun MindTreeCard(
    energy: Int,
    sanity: Int,
    money: Int,
    gpa: Double,
    maxEnergy: Int = 100,
    maxSanity: Int = 100,
    onResetGame: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state = calculateBonsaiState(energy, sanity, maxEnergy, maxSanity)
    var showDetails by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PrimaryGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "MindTree Survivor",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        Text(
                            text = "ต้นไม้สู้ชีวิต • MindTree Bonsai",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // State Badge Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(state.badgeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${state.title} (${state.subtitle})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = state.badgeColor
                        )
                    }
                }
            }

            // Living Animated Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showDetails = !showDetails }
            ) {
                BonsaiTreeCanvas(
                    energy = energy,
                    sanity = sanity,
                    money = money,
                    gpa = gpa,
                    maxEnergy = maxEnergy,
                    maxSanity = maxSanity
                )
            }

            // Narrative & Status Mapping Footnote
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = state.narrative,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 4-Dimensional Visual Mapping Indicator Chips
                val energyPct = (energy.toFloat() / (if (maxEnergy > 0) maxEnergy else 100).toFloat()) * 100f
                val sanityPct = (sanity.toFloat() / (if (maxSanity > 0) maxSanity else 100).toFloat()) * 100f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusChip(
                        label = "ลำต้น",
                        value = if (energyPct >= 70f) "แข็งแรง" else if (energyPct >= 40f) "เริ่มล้า" else "เหี่ยวเฉา",
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(
                        label = "บรรยากาศ",
                        value = if (sanityPct >= 70f) "สดใส" else if (sanityPct >= 40f) "ครึ้มฟ้าฝน" else "มรสุมเข้า",
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(
                        label = "ใบเหรียญ",
                        value = if (money >= 3000) "ดกทองอร่าม" else if (money >= 1000) "ปานกลาง" else "ร่วงโรย",
                        color = Color(0xFFD4AF37),
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(
                        label = "ผลสัมฤทธิ์",
                        value = if (gpa >= 3.5) "ผลิดอกผลดก" else if (gpa >= 2.5) "เริ่มผลิดอก" else "ยังไม่มีดอก",
                        color = Color(0xFF2D6A4F),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = color
            )
        }
    }
}
