package com.unilife.survivor.ui.screens.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.unilife.survivor.data.model.StudentProfile
import com.unilife.survivor.ui.theme.AccentGold
import com.unilife.survivor.ui.theme.PrimaryGreen

/**
 * โครงสร้างข้อมูลสายการเล่นนิสิต (Archetype)
 * ใช้กำหนดค่าพลังงานและสุขภาพจิตเริ่มต้นตอนเริ่มเกมใหม่
 */
private enum class ResetArchetype(
    val title: String,
    val description: String,
    val energy: Int,
    val sanity: Int,
    val icon: ImageVector,
    val color: Color
) {
    ACTIVE(
        title = "นิสิตไฟแรง",
        description = "พลังงาน 120 / จิตใจ 80 (เน้นลุยกิจกรรม)",
        energy = 120,
        sanity = 80,
        icon = Icons.Default.Bolt,
        color = Color(0xFFF59E0B)
    ),
    NORMAL(
        title = "นิสิตสายกลาง",
        description = "พลังงาน 100 / จิตใจ 100 (สมดุลทุกด้าน)",
        energy = 100,
        sanity = 100,
        icon = Icons.Default.Spa,
        color = Color(0xFF10B981)
    ),
    CHILL(
        title = "นิสิตสายชิล",
        description = "พลังงาน 80 / จิตใจ 120 (สุขภาพจิตดีเยี่ยม)",
        energy = 80,
        sanity = 120,
        icon = Icons.Default.Weekend,
        color = Color(0xFF3B82F6)
    )
}

/**
 * หน้าต่าง Dialog สำหรับการเริ่มต้นใหม่ (Reset Game Dialog)
 * รองรับ 2 โหมดตามที่ผู้ใช้ต้องการ:
 * 1. "ใช้ค่าเดิม": นำค่าเดิมตอนลงทะเบียนครั้งแรกมารีเซ็ตกลับวันที่ 1 ทันที
 * 2. "เปลี่ยนค่าใหม่": ปรับแต่งเงินเริ่มต้น, GPA เริ่มต้น และเลือกสายการเล่นใหม่ได้ตามใจชอบ
 */
@Composable
fun ResetGameDialog(
    currentStudent: StudentProfile,
    onDismiss: () -> Unit,
    onConfirmReset: (useOriginal: Boolean, newMoney: Int, newGpa: Double, newMaxEnergy: Int, newMaxSanity: Int) -> Unit
) {
    // แท็บที่เลือก: 0 = ใช้ค่าเดิม, 1 = เปลี่ยนค่าใหม่
    var selectedTab by remember { mutableIntStateOf(0) }

    // สถานะสำหรับโหมด "เปลี่ยนค่าใหม่"
    var selectedArchetype by remember {
        val initialArch = when {
            currentStudent.maxEnergy > 100 -> ResetArchetype.ACTIVE
            currentStudent.maxSanity > 100 -> ResetArchetype.CHILL
            else -> ResetArchetype.NORMAL
        }
        mutableStateOf(initialArch)
    }

    var customMoneyText by remember {
        mutableStateOf((if (currentStudent.startingMoney > 0) currentStudent.startingMoney else 3000).toString())
    }
    var customGpaText by remember {
        mutableStateOf(String.format(java.util.Locale.US, "%.2f", if (currentStudent.startingGpa > 0.0) currentStudent.startingGpa else 3.00))
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // ส่วนหัว Dialog พร้อมปุ่มปิด
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PrimaryGreen.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "เริ่มต้นใหม่ (Reset)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                            Text(
                                text = "เริ่มภาคการศึกษาใหม่ตั้งแต่วันที่ 1",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "ปิด", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // แท็บตัวเลือกระหว่าง "ใช้ค่าเดิม" กับ "เปลี่ยนค่าใหม่"
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    contentColor = PrimaryGreen,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ใช้ค่าเดิม", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("เปลี่ยนค่าใหม่", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedTab == 0) {
                    // =========================
                    // ตัวเลือกที่ 1: ใช้ค่าเดิม
                    // =========================
                    val origMoney = if (currentStudent.startingMoney > 0) currentStudent.startingMoney else 3000
                    val origGpa = if (currentStudent.startingGpa > 0.0) currentStudent.startingGpa else 3.00

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PrimaryGreen.copy(alpha = 0.06f))
                            .border(1.dp, PrimaryGreen.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "สรุปค่าเริ่มต้นเดิมของคุณ:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("• พลังงานเริ่มต้น: ${currentStudent.maxEnergy} หน่วย", style = MaterialTheme.typography.bodySmall)
                            Text("• สุขภาพจิตเริ่มต้น: ${currentStudent.maxSanity} หน่วย", style = MaterialTheme.typography.bodySmall)
                            Text("• เงินทุนเริ่มต้น: $origMoney บาท", style = MaterialTheme.typography.bodySmall)
                            Text("• เกรดเริ่มต้น (GPA): ${String.format(java.util.Locale.US, "%.2f", origGpa)}", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ระบบจะรีเซ็ตกลับเป็นวันที่ 1 และล้างประวัติกิจกรรมของเทอมที่ผ่านมา",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("ยกเลิก")
                        }
                        Button(
                            onClick = {
                                onConfirmReset(true, origMoney, origGpa, currentStudent.maxEnergy, currentStudent.maxSanity)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text("ยืนยันใช้ค่าเดิม", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                } else {
                    // =========================
                    // ตัวเลือกที่ 2: เปลี่ยนค่าใหม่
                    // =========================
                    Text(
                        text = "1. เลือกสายการเล่น (สไตล์ชีวิตนิสิต):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ResetArchetype.values().forEach { arch ->
                            val isSelected = selectedArchetype == arch
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) arch.color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) arch.color else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedArchetype = arch }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = arch.icon, contentDescription = null, tint = arch.color, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = arch.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = if (isSelected) arch.color else MaterialTheme.colorScheme.onSurface)
                                            Text(text = arch.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = arch.color, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "2. เงินทุนเริ่มต้น (บาท):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // ปุ่มลัดเลือกเงิน
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1000, 3000, 5000, 10000).forEach { amount ->
                            val isChosen = customMoneyText == amount.toString()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isChosen) AccentGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { customMoneyText = amount.toString() }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$amount",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isChosen) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customMoneyText,
                        onValueChange = { customMoneyText = it.filter { ch -> ch.isDigit() } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("ระบุจำนวนเงินเริ่มต้นเอง (บาท)") },
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "3. เกรดเฉลี่ยสะสมเริ่มต้น (GPA):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // ปุ่มลัดเลือก GPA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(2.00, 2.75, 3.25, 4.00).forEach { gpaVal ->
                            val gpaStr = String.format(java.util.Locale.US, "%.2f", gpaVal)
                            val isChosen = customGpaText == gpaStr
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isChosen) PrimaryGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { customGpaText = gpaStr }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = gpaStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isChosen) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customGpaText,
                        onValueChange = { customGpaText = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        label = { Text("ระบุเกรดเริ่มต้น (0.00 - 4.00)") },
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("ยกเลิก")
                        }
                        Button(
                            onClick = {
                                val parsedMoney = customMoneyText.toIntOrNull()?.coerceIn(0, 100000) ?: 3000
                                val parsedGpa = customGpaText.toDoubleOrNull()?.coerceIn(0.00, 4.00) ?: 3.00
                                onConfirmReset(
                                    false,
                                    parsedMoney,
                                    parsedGpa,
                                    selectedArchetype.energy,
                                    selectedArchetype.sanity
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text("ยืนยันค่าใหม่", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
