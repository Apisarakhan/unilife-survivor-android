package com.unilife.survivor.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unilife.survivor.data.model.ActivityLog
import com.unilife.survivor.data.model.StudentProfile
import com.unilife.survivor.ui.theme.DangerCrimson
import com.unilife.survivor.ui.theme.PrimaryGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen 4: History Log Screen - Strictly for the current logged-in student account (บัญชีของฉันเท่านั้น).
 * Features per-account isolation, tag categorization, and clean emerald styling.
 */
@Composable
fun HistoryLogScreen(
    currentStudent: StudentProfile?,
    logs: List<ActivityLog>,
    onClearMyLogs: () -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val thaiLocale = Locale("th", "TH")
    val dateFormat = remember { SimpleDateFormat("dd MMM, HH:mm 'น.'", thaiLocale) }

    // Normalize category helper
    fun normalizeCategory(raw: String): String {
        return when (raw.trim()) {
            "Study", "การเรียน" -> "การเรียน"
            "Food", "อาหาร" -> "อาหาร"
            "Relax", "พักผ่อน" -> "พักผ่อน"
            "Social", "สังคม" -> "สังคม"
            "Work", "ทำงาน" -> "ทำงาน"
            "Expense", "ค่าใช้จ่าย" -> "ค่าใช้จ่าย"
            else -> raw.ifEmpty { "ทั่วไป" }
        }
    }

    // Smart Tag Categorization Resolver: resolves missing/general tags by inspecting activity title
    fun resolveCategory(log: ActivityLog): String {
        val norm = normalizeCategory(log.category)
        if (norm != "ทั่วไป") {
            return norm
        }
        val t = log.activityTitle.lowercase(Locale.ROOT)
        return when {
            t.contains("ชาบู") || t.contains("shabu") || t.contains("buffet") ||
            t.contains("บุฟเฟต์") || t.contains("ข้าว") || t.contains("อาหาร") ||
            t.contains("กิน") || t.contains("food") || t.contains("กาแฟ") ||
            t.contains("coffee") || t.contains("ขนม") || t.contains("น้ำ") ||
            t.contains("มื้อ") -> "อาหาร"

            t.contains("เรียน") || t.contains("lecture") || t.contains("quiz") ||
            t.contains("ควิซ") || t.contains("project") || t.contains("โปรเจกต์") ||
            t.contains("สอบ") || t.contains("exam") || t.contains("ติว") ||
            t.contains("อ่านหนังสือ") || t.contains("study") || t.contains("การบ้าน") ||
            t.contains("lab") || t.contains("แล็บ") || t.contains("เลกเชอร์") -> "การเรียน"

            t.contains("home") || t.contains("บ้าน") || t.contains("นอน") ||
            t.contains("ซีรีส์") || t.contains("งีบ") || t.contains("เตียง") ||
            t.contains("พัก") || t.contains("relax") || t.contains("nap") ||
            t.contains("เกม") || t.contains("game") -> "พักผ่อน"

            t.contains("เพื่อน") || t.contains("แก๊ง") || t.contains("ตลาด") ||
            t.contains("social") || t.contains("ปาร์ตี้") || t.contains("เที่ยว") ||
            t.contains("สังสรรค์") || t.contains("hangout") -> "สังคม"

            t.contains("พาร์ทไทม์") || t.contains("ทำงาน") || t.contains("part-time") ||
            t.contains("work") || t.contains("จ้าง") || t.contains("สอนพิเศษ") -> "ทำงาน"

            t.contains("บาท") || t.contains("ซื้อ") || t.contains("จ่าย") ||
            t.contains("expense") || t.contains("เงิน") || t.contains("ค่าหอ") -> "ค่าใช้จ่าย"

            else -> "ทั่วไป"
        }
    }

    // Logs belong strictly to the current student
    val myLogs = logs

    var selectedTag by remember { mutableStateOf("ทั้งหมด") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    // Filter by selected tag category
    val filteredLogs = if (selectedTag == "ทั้งหมด") {
        myLogs
    } else {
        myLogs.filter { resolveCategory(it) == selectedTag }
    }

    val availableTags = listOf("ทั้งหมด", "การเรียน", "อาหาร", "พักผ่อน", "สังคม", "ทำงาน", "ค่าใช้จ่าย", "ทั่วไป")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Luxury Green Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryGreen)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "ย้อนกลับ",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ประวัติกิจกรรมของฉัน (${myLogs.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "บันทึกเฉพาะบัญชีของคุณ • ระบบคลาวด์",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Active Account Banner
        if (currentStudent != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryGreen.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "นิสิต: ${currentStudent.nickname} (รหัส: ${currentStudent.studentId})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        Text(
                            text = "แสดงเฉพาะประวัติที่บันทึกโดยบัญชีนี้เท่านั้น",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Tag Categorization Filter Bar (จัดหมวดหมู่ตาม Tag)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            availableTags.forEach { tag ->
                val count = if (tag == "ทั้งหมด") {
                    myLogs.size
                } else {
                    myLogs.count { resolveCategory(it) == tag }
                }

                // Show tag chip if it has items or if it's "ทั้งหมด"
                if (count > 0 || tag == "ทั้งหมด") {
                    val isSelected = selectedTag == tag
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTag = tag },
                        label = {
                            Text(
                                text = "$tag ($count)",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryGreen,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) PrimaryGreen else PrimaryGreen.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }

        // Empty States
        if (myLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(PrimaryGreen.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "ยังไม่มีประวัติกิจกรรมสำหรับบัญชีนี้",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ทำกิจกรรมหรือบันทึกการใช้ชีวิตประจำวันเพื่อเริ่มเก็บประวัติของคุณ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (filteredLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "ไม่พบประวัติในหมวดหมู่ '$selectedTag'",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Logs List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredLogs, key = { it.logId }) { log ->
                    val resolvedCat = resolveCategory(log)
                    val (tagColor, tagIcon) = getTagStyle(resolvedCat)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(tagColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tagIcon,
                                    contentDescription = null,
                                    tint = tagColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                // Title and Tag Badge
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = log.activityTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    )

                                    // Category Tag Badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(tagColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = resolvedCat,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = tagColor,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Timestamp Row
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "เวลา",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = dateFormat.format(Date(log.timestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                // Impact / Consequence Summary
                                Text(
                                    text = log.resultSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog for Clearing Personal Logs
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(
                    text = "ล้างประวัติกิจกรรมของคุณ?",
                    fontWeight = FontWeight.Bold,
                    color = DangerCrimson
                )
            },
            text = {
                Text(
                    text = "การกระทำนี้จะลบประวัติกิจกรรมทั้งหมดของบัญชี '${currentStudent?.nickname}' (${currentStudent?.studentId}) ออกจากระบบคลาวด์อย่างถาวร ต้องการดำเนินการต่อหรือไม่?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirmDialog = false
                        onClearMyLogs()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerCrimson)
                ) {
                    Text("ล้างประวัติ", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearConfirmDialog = false }) {
                    Text("ยกเลิก")
                }
            }
        )
    }
}

/**
 * Helper to get distinctive color and icon for each tag category
 */
private fun getTagStyle(category: String): Pair<Color, ImageVector> {
    return when (category) {
        "การเรียน" -> Pair(Color(0xFF2563EB), Icons.Default.School)              // Blue
        "อาหาร" -> Pair(Color(0xFFEA580C), Icons.Default.Fastfood)              // Orange
        "พักผ่อน" -> Pair(Color(0xFF16A34A), Icons.Default.Spa)                  // Green
        "สังคม" -> Pair(Color(0xFF9333EA), Icons.Default.People)                // Purple
        "ทำงาน" -> Pair(Color(0xFF0D9488), Icons.Default.Work)                  // Teal
        "ค่าใช้จ่าย" -> Pair(Color(0xFFE11D48), Icons.Default.MonetizationOn)   // Crimson
        else -> Pair(Color(0xFF64748B), Icons.Default.Bookmark)                 // Slate
    }
}
