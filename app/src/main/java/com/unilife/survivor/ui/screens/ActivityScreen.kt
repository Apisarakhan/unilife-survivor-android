package com.unilife.survivor.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unilife.survivor.data.model.LifeActivity
import com.unilife.survivor.data.model.StudentProfile
import com.unilife.survivor.ui.theme.AccentGold
import com.unilife.survivor.ui.theme.DangerCrimson
import com.unilife.survivor.ui.theme.EnergyColor
import com.unilife.survivor.ui.theme.GpaColor
import com.unilife.survivor.ui.theme.MoneyColor
import com.unilife.survivor.ui.theme.PrimaryGreen
import com.unilife.survivor.ui.theme.SanityColor
import com.unilife.survivor.ui.theme.SecondarySage
import java.util.Locale

/**
 * Data holder for pending confirmation dialog.
 */
data class PendingConfirmation(
    val title: String,
    val category: String,
    val moneyChangeText: String,
    val energyChangeText: String,
    val sanityChangeText: String,
    val gpaChangeText: String,
    val onConfirmAction: () -> Unit
)

/**
 * Screen 3: Activity Screen allowing custom activity logging and preset selection.
 * Fully translated to Thai with confirmation popups for actions.
 */
@Composable
fun ActivityScreen(
    student: StudentProfile?,
    activities: List<LifeActivity>,
    feedbackMessage: String?,
    onPerformActivity: (LifeActivity) -> Unit,
    onPerformCustomActivity: (title: String, category: String, amount: Int, isIncome: Boolean) -> Unit,
    onDismissFeedback: () -> Unit,
    onNavigateBack: () -> Unit
) {
    // Custom Activity Input States
    var customTitle by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("อาหาร") }
    var customAmountText by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf<String?>(null) }

    // Confirmation Dialog State
    var pendingConfirmation by remember { mutableStateOf<PendingConfirmation?>(null) }

    // Helper to map category names
    fun normalizeCategory(cat: String): String {
        return when (cat.trim()) {
            "Study", "การเรียน" -> "การเรียน"
            "Food", "อาหาร" -> "อาหาร"
            "Relax", "พักผ่อน" -> "พักผ่อน"
            "Social", "สังคม" -> "สังคม"
            "Work", "ทำงาน" -> "ทำงาน"
            "Expense", "ค่าใช้จ่าย" -> "ค่าใช้จ่าย"
            else -> cat
        }
    }

    // Helper to localize any legacy English activities to Thai
    fun localizeActivity(raw: LifeActivity): LifeActivity {
        val t = raw.title.trim()
        val d = raw.description.trim()
        val cat = normalizeCategory(raw.category)

        val (thTitle, thDesc, thCat) = when {
            t.contains("8 AM", ignoreCase = true) || t.contains("Morning 8 AM", ignoreCase = true) || t.contains("Lecture (Surprise", ignoreCase = true) ->
                Triple("เข้าเรียนเลกเชอร์ 8 โมงเช้า (ควิซเซอร์ไพรส์)", "วิ่งติดสปีดข้ามตึกมาเข้าเรียนทันควิซเก็บคะแนนต้นชั่วโมงพอดี", "การเรียน")

            t.contains("Power Nap", ignoreCase = true) || t.contains("Nap in Study Lounge", ignoreCase = true) || t.contains("Study Lounge", ignoreCase = true) ->
                Triple("งีบหลับสั้นๆ ที่เลานจ์อ่านหนังสือ", "พักสายตา 20 นาทีบนโซฟานุ่มๆ ในห้องอ่านหนังสือก่อนเข้าเรียนต่อ", "พักผ่อน")

            t.contains("All-Nighter", ignoreCase = true) || t.contains("Project Rush", ignoreCase = true) || t.contains("Project Crunch", ignoreCase = true) ->
                Triple("ปั่นโปรเจกต์โต้รุ่ง (ตี 3)", "อดนอนนั่งแก้บั๊กโค้ดข้ามคืนก่อนกำหนดส่งโปรเจกต์ไฟนอล", "การเรียน")

            t.contains("Shabu", ignoreCase = true) || t.contains("Buffet", ignoreCase = true) ->
                Triple("กินบุฟเฟต์ชาบูกับแก๊งเพื่อน", "ชาบูหม้อไฟร้อนๆ เติมพลังฮีลใจและเม้าท์มอยคลายเครียดกับเพื่อน", "สังคม")

            t.contains("Bed Rot", ignoreCase = true) || t.contains("Netflix", ignoreCase = true) || t.contains("Series in Bed", ignoreCase = true) ->
                Triple("นอนเปื่อยดูซีรีส์บนเตียง", "ปิดการแจ้งเตือน นอนพักผ่อนซุกตัวใต้ผ้าห่มดูซีรีส์ยาวๆ ทั้งวัน", "พักผ่อน")

            t.contains("Exam Cramming", ignoreCase = true) || t.contains("Study for Exams", ignoreCase = true) || t.contains("Exam", ignoreCase = true) ->
                Triple("อ่านหนังสือเตรียมสอบเข้มข้น", "อ่านชีทสรุปและทบทวนบทเรียนหนักหน่วงก่อนถึงวันสอบจริง", "การเรียน")

            t.contains("Tutoring", ignoreCase = true) || t.contains("Tutor", ignoreCase = true) ->
                Triple("ติววิชายากกับรุ่นพี่ติวเตอร์", "นัดติววิชาปราบเซียน ได้เทคนิคทำข้อสอบและเข้าใจเนื้อหาลึกซึ้ง", "การเรียน")

            t.contains("Barista", ignoreCase = true) || t.contains("Cafe", ignoreCase = true) || t.contains("Coffee Shop", ignoreCase = true) ->
                Triple("ทำงานพาร์ทไทม์ร้านกาแฟใน ม.", "ชงเครื่องดื่มบริการลูกค้า ได้เงินค่าจ้างมาใช้จ่ายในชีวิตประจำวัน", "ทำงาน")

            t.contains("Night Market", ignoreCase = true) || t.contains("Market", ignoreCase = true) ->
                Triple("เดินตลาดนัดหน้า ม. หาของกิน", "เดินเล่นหาของอร่อยกินตอนเย็นหน้ามหาวิทยาลัย สบายใจผ่อนคลาย", "สังคม")

            t.contains("Coffee", ignoreCase = true) || t.contains("Canned Coffee", ignoreCase = true) ->
                Triple("ดื่มกาแฟกระป๋องโด๊ปพลัง", "ดื่มกาแฟกระป๋องเย็นเฉียบจากร้านสะดวกซื้อ ช่วยให้ตื่นในคาบบ่าย", "พักผ่อน")

            else -> Triple(t, d, cat)
        }

        return raw.copy(
            title = thTitle,
            description = thDesc,
            category = thCat
        )
    }

    // Preset filter state
    var selectedFilterCategory by remember { mutableStateOf("ทั้งหมด") }
    val presetCategories = listOf("ทั้งหมด", "การเรียน", "พักผ่อน", "สังคม", "ทำงาน")
    val localizedActivities = activities.map { localizeActivity(it) }
    val filteredActivities = if (selectedFilterCategory == "ทั้งหมด") {
        localizedActivities
    } else {
        localizedActivities.filter { normalizeCategory(it.category) == selectedFilterCategory }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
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
                Text(
                    text = "กิจกรรมและบันทึกชีวิต",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Feedback banner
            if (feedbackMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = feedbackMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryGreen,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissFeedback) {
                            Text("ปิด", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: User Custom Activity Logging Form
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "บันทึกกิจกรรมเอง",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Title Field
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = {
                                    customTitle = it
                                    if (titleError != null) titleError = null
                                },
                                label = { Text("ชื่อหรือรายละเอียดกิจกรรม") },
                                placeholder = { Text("เช่น กินข้าวเที่ยงโรงอาหาร, ชาบูกับเพื่อน, ทำงานพิเศษ") },
                                isError = titleError != null,
                                supportingText = {
                                    if (titleError != null) {
                                        Text(titleError!!, color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Category Tag Selection
                            Text(
                                text = "เลือกหมวดหมู่กิจกรรม:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Row 1 of Category Tags
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val tagsRow1 = listOf(
                                    "อาหาร" to "อาหารและการกิน",
                                    "การเรียน" to "การเรียน/อ่านหนังสือ",
                                    "พักผ่อน" to "พักผ่อนหย่อนใจ"
                                )
                                tagsRow1.forEach { (tagKey, tagLabel) ->
                                    val isSelected = customCategory == tagKey
                                    if (isSelected) {
                                        Button(
                                            onClick = {
                                                customCategory = tagKey
                                                isIncome = (tagKey == "ทำงาน")
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(tagLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = {
                                                customCategory = tagKey
                                                isIncome = (tagKey == "ทำงาน")
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(0.5.dp, PrimaryGreen.copy(alpha = 0.35f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(tagLabel, fontSize = 11.sp, color = PrimaryGreen)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Row 2 of Category Tags
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val tagsRow2 = listOf(
                                    "ทำงาน" to "ทำงานพิเศษ/รายรับ",
                                    "สังคม" to "สังสรรค์กับเพื่อน",
                                    "ค่าใช้จ่าย" to "ค่าใช้จ่ายทั่วไป"
                                )
                                tagsRow2.forEach { (tagKey, tagLabel) ->
                                    val isSelected = customCategory == tagKey
                                    if (isSelected) {
                                        Button(
                                            onClick = {
                                                customCategory = tagKey
                                                isIncome = (tagKey == "ทำงาน")
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(tagLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = {
                                                customCategory = tagKey
                                                isIncome = (tagKey == "ทำงาน")
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(0.5.dp, PrimaryGreen.copy(alpha = 0.35f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(tagLabel, fontSize = 11.sp, color = PrimaryGreen)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Amount & Income/Expense toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customAmountText,
                                    onValueChange = {
                                        customAmountText = it.filter { ch -> ch.isDigit() }
                                    },
                                    label = { Text("จำนวนเงิน (บาท)") },
                                    placeholder = { Text("เช่น 50 หรือ 1000") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                // Income / Expense toggle
                                Column(modifier = Modifier.weight(1.1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (!isIncome) {
                                            Button(
                                                onClick = { isIncome = false },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = DangerCrimson),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("รายจ่าย", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = { isIncome = false },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("รายจ่าย", fontSize = 11.sp)
                                            }
                                        }

                                        if (isIncome) {
                                            Button(
                                                onClick = { isIncome = true },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySage),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("รายรับ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = { isIncome = true },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("รายรับ", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Category Effect Preview
                            val effectPreview = when (customCategory) {
                                "การเรียน" -> "ผลลัพธ์ที่คาดการณ์: GPA +0.05 | พลังงาน -15 | สภาพจิตใจ -10"
                                "อาหาร" -> "ผลลัพธ์ที่คาดการณ์: พลังงาน +20 | สภาพจิตใจ +15 (ฟื้นฟูพลัง)"
                                "พักผ่อน" -> "ผลลัพธ์ที่คาดการณ์: พลังงาน +30 | สภาพจิตใจ +20 (พักผ่อนเต็มที่)"
                                "ทำงาน" -> "ผลลัพธ์ที่คาดการณ์: เพิ่มเงินในกระเป๋า | พลังงาน -20"
                                "สังคม" -> "ผลลัพธ์ที่คาดการณ์: สภาพจิตใจ +25 | พลังงาน -10"
                                "ค่าใช้จ่าย" -> "ผลลัพธ์ที่คาดการณ์: หักออกจากเงินคงเหลือ | สภาพจิตใจ +5"
                                else -> ""
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = effectPreview,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Button opens confirmation dialog
                            Button(
                                onClick = {
                                    if (customTitle.trim().isEmpty()) {
                                        titleError = "กรุณาระบุชื่อหรือรายละเอียดกิจกรรม"
                                        return@Button
                                    }
                                    val amount = customAmountText.toIntOrNull() ?: 0
                                    val (energyEffect, sanityEffect, gpaBonus) = when (customCategory) {
                                        "การเรียน" -> Triple(-15, -10, 0.05)
                                        "อาหาร" -> Triple(20, 15, 0.00)
                                        "พักผ่อน" -> Triple(30, 20, -0.02)
                                        "ทำงาน" -> Triple(-20, -10, 0.00)
                                        "สังคม" -> Triple(-10, 25, 0.00)
                                        "ค่าใช้จ่าย" -> Triple(0, 5, 0.00)
                                        else -> Triple(0, 0, 0.00)
                                    }
                                    val moneyText = if (amount > 0) {
                                        if (isIncome) "+$amount บาท" else "-$amount บาท"
                                    } else "0 บาท"
                                    val energyText = if (energyEffect >= 0) "+$energyEffect พลังงาน" else "$energyEffect พลังงาน"
                                    val sanityText = if (sanityEffect >= 0) "+$sanityEffect สภาพจิตใจ" else "$sanityEffect สภาพจิตใจ"
                                    val gpaText = if (gpaBonus != 0.0) {
                                        if (gpaBonus > 0) "+${String.format(Locale.US, "%.2f", gpaBonus)} GPA" else "${String.format(Locale.US, "%.2f", gpaBonus)} GPA"
                                    } else "GPA ไม่เปลี่ยนแปลง"

                                    pendingConfirmation = PendingConfirmation(
                                        title = customTitle.trim(),
                                        category = customCategory,
                                        moneyChangeText = moneyText,
                                        energyChangeText = energyText,
                                        sanityChangeText = sanityText,
                                        gpaChangeText = gpaText,
                                        onConfirmAction = {
                                            onPerformCustomActivity(
                                                customTitle.trim(),
                                                customCategory,
                                                amount,
                                                isIncome
                                            )
                                            customTitle = ""
                                            customAmountText = ""
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = AccentGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("บันทึกกิจกรรม", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                // Section 2: Preset Activities
                item {
                    Text(
                        text = "กิจกรรมแนะนำในมหาวิทยาลัย",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Filter Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presetCategories.forEach { category ->
                            val isSelected = selectedFilterCategory == category
                            if (isSelected) {
                                Button(
                                    onClick = { selectedFilterCategory = category },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                ) {
                                    Text(category, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { selectedFilterCategory = category },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.5.dp, PrimaryGreen.copy(alpha = 0.35f))
                                ) {
                                    Text(category, style = MaterialTheme.typography.bodySmall, color = PrimaryGreen)
                                }
                            }
                        }
                    }
                }

                // Preset items
                items(filteredActivities, key = { it.id }) { activity ->
                    val normCat = normalizeCategory(activity.category)
                    ActivityCard(
                        activity = activity,
                        student = student,
                        onPerformRequest = {
                            val energyText = if (activity.energyCost > 0) "-${activity.energyCost} พลังงาน" else "+${-activity.energyCost} พลังงาน"
                            val sanityText = if (activity.sanityEffect >= 0) "+${activity.sanityEffect} สภาพจิตใจ" else "${activity.sanityEffect} สภาพจิตใจ"
                            val moneyText = if (activity.moneyCost > 0) "-${activity.moneyCost} บาท" else if (activity.moneyCost < 0) "+${-activity.moneyCost} บาท" else "0 บาท"
                            val gpaText = if (activity.gpaBonus != 0.0) {
                                if (activity.gpaBonus > 0) "+${String.format(Locale.US, "%.2f", activity.gpaBonus)} GPA" else "${String.format(Locale.US, "%.2f", activity.gpaBonus)} GPA"
                            } else "GPA ไม่เปลี่ยนแปลง"

                            pendingConfirmation = PendingConfirmation(
                                title = activity.title,
                                category = normCat,
                                moneyChangeText = moneyText,
                                energyChangeText = energyText,
                                sanityChangeText = sanityText,
                                gpaChangeText = gpaText,
                                onConfirmAction = {
                                    onPerformActivity(activity)
                                }
                            )
                        }
                    )
                }
            }
        }

        // Confirmation Popup Dialog using Box overlay
        pendingConfirmation?.let { confirmData ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F1E17).copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        Text(
                            text = "ยืนยันการทำกิจกรรม",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "คุณแน่ใจหรือไม่ว่าต้องการบันทึก/ทำกิจกรรมนี้?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Activity Summary Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = confirmData.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "หมวดหมู่: ${confirmData.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "• เงิน: ${confirmData.moneyChangeText}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "• พลังงาน: ${confirmData.energyChangeText}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "• สภาพจิตใจ: ${confirmData.sanityChangeText}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "• เกรดเฉลี่ย: ${confirmData.gpaChangeText}", style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { pendingConfirmation = null },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("ยกเลิก")
                            }

                            Button(
                                onClick = {
                                    val action = confirmData.onConfirmAction
                                    pendingConfirmation = null
                                    action()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                            ) {
                                Text("ยืนยัน", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityCard(
    activity: LifeActivity,
    student: StudentProfile?,
    onPerformRequest: () -> Unit
) {
    val hasEnoughEnergy = student == null || activity.energyCost <= 0 || student.energy >= activity.energyCost

    val normCategory = when (activity.category.trim()) {
        "Study", "การเรียน" -> "การเรียน"
        "Relax", "พักผ่อน" -> "พักผ่อน"
        "Social", "สังคม" -> "สังคม"
        "Work", "ทำงาน" -> "ทำงาน"
        "Food", "อาหาร" -> "อาหาร"
        "Expense", "ค่าใช้จ่าย" -> "ค่าใช้จ่าย"
        else -> activity.category
    }

    val categoryColor = when (normCategory) {
        "การเรียน" -> PrimaryGreen
        "พักผ่อน" -> SecondarySage
        "สังคม" -> Color(0xFFE07A5F)
        "ทำงาน" -> MoneyColor
        else -> PrimaryGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Title & Category Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(categoryColor.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = normCategory,
                        style = MaterialTheme.typography.labelSmall,
                        color = categoryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Description
            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Stat Impact Badges using Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatChip(
                    text = if (activity.energyCost > 0) "-${activity.energyCost} พลังงาน" else "+${-activity.energyCost} พลังงาน",
                    color = EnergyColor
                )

                StatChip(
                    text = if (activity.sanityEffect >= 0) "+${activity.sanityEffect} สภาพจิตใจ" else "${activity.sanityEffect} สภาพจิตใจ",
                    color = SanityColor
                )

                StatChip(
                    text = if (activity.moneyCost > 0) "-${activity.moneyCost} บาท" else if (activity.moneyCost < 0) "+${-activity.moneyCost} บาท" else "0 บาท",
                    color = MoneyColor
                )

                if (activity.gpaBonus != 0.0) {
                    StatChip(
                        text = if (activity.gpaBonus > 0) "+${String.format(Locale.US, "%.2f", activity.gpaBonus)} GPA"
                        else "${String.format(Locale.US, "%.2f", activity.gpaBonus)} GPA",
                        color = GpaColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Trigger Button with Confirmation Request
            Button(
                onClick = onPerformRequest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = categoryColor)
            ) {
                if (!hasEnoughEnergy) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = DangerCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ทำกิจกรรม (พลังงานเหลือน้อย!)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ทำกิจกรรม",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun StatChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
