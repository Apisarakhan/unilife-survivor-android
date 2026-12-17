package com.unilife.survivor.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.unilife.survivor.data.model.StudentProfile
import com.unilife.survivor.ui.theme.AccentGold
import com.unilife.survivor.ui.theme.DangerCrimson
import com.unilife.survivor.ui.theme.PrimaryGreen

/**
 * Authentication Modes: Sign In (existing user) or Register (new student)
 */
enum class AuthMode {
    SIGN_IN,
    REGISTER
}

/**
 * 3 Student Archetypes adjusting initial Energy and Sanity points
 */
enum class StudentArchetype(
    val title: String,
    val description: String,
    val energy: Int,
    val sanity: Int,
    val icon: ImageVector,
    val accentColor: Color
) {
    ACTIVE(
        title = "นิสิตไฟแรง",
        description = "พร้อมลุยกิจกรรม เน้นใช้พลังงาน ทำงานและกิจกรรมเต็มที่",
        energy = 120,
        sanity = 80,
        icon = Icons.Default.Bolt,
        accentColor = Color(0xFFF59E0B) // Amber
    ),
    NORMAL(
        title = "นิสิตสายกลาง",
        description = "สมดุลระหว่างการเรียน การใช้ชีวิต และการพักผ่อน",
        energy = 100,
        sanity = 100,
        icon = Icons.Default.Spa,
        accentColor = Color(0xFF10B981) // Emerald
    ),
    CHILL(
        title = "นิสิตสายชิล",
        description = "เน้นดูแลสุขภาพจิตใจ ไม่เครียด สบายๆ สไตล์คนชิล",
        energy = 80,
        sanity = 120,
        icon = Icons.Default.Weekend,
        accentColor = Color(0xFF3B82F6) // Blue
    )
}

/**
 * Screen 1: Dual-Mode Authentication & Student Character Creation
 * Mode 1: Sign In (enter registered name & ID to directly access dashboard)
 * Mode 2: Register (4-step character creation wizard: Identity, GPA, Budget, Playstyle Archetype)
 * Includes duplicate registration check with Thai popup and Thai field labels.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun LoginScreen(
    savedStudent: StudentProfile? = null,
    onSignIn: (name: String, studentId: String, onResult: (Boolean) -> Unit) -> Unit,
    onCheckRegistration: (studentId: String, onResult: (isRegistered: Boolean, existingStudent: StudentProfile?) -> Unit) -> Unit = { _, _ -> },
    onRegister: (
        nickname: String,
        studentId: String,
        startingMoney: Int,
        startingGpa: Double,
        startingEnergy: Int,
        startingSanity: Int,
        maxEnergy: Int,
        maxSanity: Int,
        onResult: (success: Boolean, errorMessage: String?, existingStudent: StudentProfile?) -> Unit
    ) -> Unit
) {
    // Default to SIGN_IN if an existing profile is found; otherwise start at REGISTER
    var authMode by remember(savedStudent) {
        mutableStateOf(if (savedStudent != null) AuthMode.SIGN_IN else AuthMode.REGISTER)
    }

    // --- Sign In Form States ---
    var signInName by remember { mutableStateOf("") }
    var signInStudentId by remember { mutableStateOf("") }
    var signInError by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    // --- Register 4-Step Form States ---
    var currentRegisterStep by remember { mutableIntStateOf(1) }
    var regNickname by remember { mutableStateOf("") }
    var regStudentId by remember { mutableStateOf("") }
    var regGpaText by remember { mutableStateOf("3.00") }
    var regMoneyText by remember { mutableStateOf("3000") }
    var selectedArchetype by remember { mutableStateOf(StudentArchetype.NORMAL) }

    // Register Validation Errors & Loading
    var regNicknameError by remember { mutableStateOf<String?>(null) }
    var regStudentIdError by remember { mutableStateOf<String?>(null) }
    var regGpaError by remember { mutableStateOf<String?>(null) }
    var regMoneyError by remember { mutableStateOf<String?>(null) }
    var isCheckingRegId by remember { mutableStateOf(false) }
    var isRegistering by remember { mutableStateOf(false) }

    // Duplicate Registration Alert States
    var showDuplicateAlertDialog by remember { mutableStateOf(false) }
    var duplicateAlertStudent by remember { mutableStateOf<StudentProfile?>(null) }
    var duplicateStudentId by remember { mutableStateOf("") }

    fun validateRegStep1AndProceed() {
        var valid = true
        if (regNickname.trim().isEmpty()) {
            regNicknameError = "กรุณากรอกชื่อของคุณ (ภาษาไทย)"
            valid = false
        } else {
            regNicknameError = null
        }

        if (regStudentId.trim().isEmpty()) {
            regStudentIdError = "กรุณากรอกรหัสนิสิต"
            valid = false
        } else if (regStudentId.trim().length != 10) {
            regStudentIdError = "รหัสนิสิตต้องกรอก 10 ตัวเท่านั้น"
            valid = false
        } else {
            regStudentIdError = null
        }

        if (!valid) return

        // Check if student ID already registered in database
        isCheckingRegId = true
        onCheckRegistration(regStudentId.trim()) { isRegistered, existingStudent ->
            isCheckingRegId = false
            if (isRegistered) {
                regStudentIdError = "รหัสนิสิตนี้เคยสมัครสมาชิกแล้ว กรุณาเข้าสู่ระบบ"
                duplicateAlertStudent = existingStudent
                duplicateStudentId = regStudentId.trim()
                showDuplicateAlertDialog = true
            } else {
                regStudentIdError = null
                currentRegisterStep = 2
            }
        }
    }

    fun validateRegStep2(): Boolean {
        val gpaValue = regGpaText.toDoubleOrNull()
        return if (gpaValue == null || gpaValue < 0.0 || gpaValue > 4.0) {
            regGpaError = "เกรดเฉลี่ยสะสม (GPA) ต้องอยู่ระหว่าง 0.00 ถึง 4.00"
            false
        } else {
            regGpaError = null
            true
        }
    }

    fun validateRegStep3(): Boolean {
        val moneyValue = regMoneyText.toIntOrNull()
        return if (moneyValue == null || moneyValue < 0) {
            regMoneyError = "กรุณากรอกจำนวนเงินเริ่มต้นที่ถูกต้อง (บาท)"
            false
        } else {
            regMoneyError = null
            true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.12f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // University Emblem
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Emblem",
                        tint = AccentGold,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "UniLife: นิสิตผู้รอดชีวิต",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )

                Text(
                    text = "ระบบจำลองการใช้ชีวิตและเอาชีวิตรอดในมหาวิทยาลัย",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Mode Selector Tab (Sign In vs Register)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PrimaryGreen.copy(alpha = 0.08f))
                        .padding(4.dp)
                ) {
                    // Sign In Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (authMode == AuthMode.SIGN_IN) PrimaryGreen else Color.Transparent)
                            .clickable {
                                authMode = AuthMode.SIGN_IN
                                signInError = null
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Login,
                                contentDescription = null,
                                tint = if (authMode == AuthMode.SIGN_IN) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "เข้าสู่ระบบ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (authMode == AuthMode.SIGN_IN) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Register Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (authMode == AuthMode.REGISTER) PrimaryGreen else Color.Transparent)
                            .clickable {
                                authMode = AuthMode.REGISTER
                                signInError = null
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = if (authMode == AuthMode.REGISTER) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ลงทะเบียน",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (authMode == AuthMode.REGISTER) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedContent(
                    targetState = authMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "AuthModeTransition"
                ) { mode ->
                    when (mode) {
                        AuthMode.SIGN_IN -> {
                            // ==========================================
                            // SIGN IN FORM (Direct access with credentials)
                            // ==========================================
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "เข้าสู่ระบบนิสิต",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "กรอกชื่อและรหัสนิสิตที่ลงทะเบียนไว้เพื่อเข้าใช้งาน",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                OutlinedTextField(
                                    value = signInName,
                                    onValueChange = {
                                        signInName = it
                                        signInError = null
                                    },
                                    label = { Text("ชื่อเล่น / ชื่อผู้ใช้ (ภาษาไทย)") },
                                    placeholder = { Text("กรอกชื่อของคุณ เช่น สมชาย") },
                                    supportingText = {
                                        Text(
                                            text = "กรอกชื่อที่คุณใช้ตอนลงทะเบียน",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Name",
                                            tint = PrimaryGreen
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = signInStudentId,
                                    onValueChange = {
                                        // Restrict input: digits only and max 10 characters
                                        if (it.length <= 10 && it.all { ch -> ch.isDigit() }) {
                                            signInStudentId = it
                                            signInError = null
                                        }
                                    },
                                    label = { Text("รหัสนิสิต (10 หลัก)") },
                                    placeholder = { Text("กรอกรหัสนิสิต 10 หลัก เช่น 6601234567") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.AccountBox,
                                            contentDescription = "Student ID",
                                            tint = PrimaryGreen
                                        )
                                    },
                                    supportingText = {
                                        Text(
                                            text = "${signInStudentId.length}/10 หลัก (เฉพาะตัวเลข 10 หลัก)",
                                            color = if (signInStudentId.isNotEmpty() && signInStudentId.length != 10) DangerCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                // Error Banner
                                if (signInError != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = DangerCrimson.copy(alpha = 0.08f)),
                                        border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.3f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = signInError!!,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DangerCrimson,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            TextButton(
                                                onClick = {
                                                    regNickname = signInName
                                                    regStudentId = signInStudentId
                                                    authMode = AuthMode.REGISTER
                                                    signInError = null
                                                },
                                                modifier = Modifier.align(Alignment.End)
                                            ) {
                                                Text(
                                                    text = "ลงทะเบียนด้วยข้อมูลนี้",
                                                    color = PrimaryGreen,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = {
                                        if (signInName.trim().isEmpty()) {
                                            signInError = "กรุณากรอกชื่อของคุณ"
                                            return@Button
                                        }
                                        if (signInStudentId.trim().isEmpty()) {
                                            signInError = "กรุณากรอกรหัสนิสิต"
                                            return@Button
                                        }
                                        if (signInStudentId.trim().length != 10) {
                                            signInError = "รหัสนิสิตต้องกรอก 10 ตัวเท่านั้น"
                                            return@Button
                                        }
                                        signInError = null
                                        isSigningIn = true
                                        onSignIn(signInName.trim(), signInStudentId.trim()) { success ->
                                            isSigningIn = false
                                            if (!success) {
                                                signInError = "ไม่พบบัญชีที่ตรงกับชื่อและรหัสนิสิตนี้ กรุณาตรวจสอบข้อมูลหรือไปที่หน้าลงทะเบียน"
                                            }
                                        }
                                    },
                                    enabled = !isSigningIn,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                ) {
                                    if (isSigningIn) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "กำลังเข้าสู่ระบบ...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Text(
                                            text = "เข้าสู่ระบบ",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Login,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ยังไม่มีบัญชีใช่หรือไม่?",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = { authMode = AuthMode.REGISTER }) {
                                        Text(
                                            text = "ลงทะเบียนที่นี่",
                                            color = PrimaryGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        AuthMode.REGISTER -> {
                            // ==========================================
                            // REGISTER 4-STEP WIZARD
                            // ==========================================
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // 4-Step Progress Indicator Bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (step in 1..4) {
                                        val isPassed = step <= currentRegisterStep
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(
                                                    if (isPassed) PrimaryGreen else PrimaryGreen.copy(alpha = 0.15f)
                                                )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "ขั้นตอนที่ $currentRegisterStep จาก 4",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                AnimatedContent(
                                    targetState = currentRegisterStep,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "RegisterStepTransition"
                                ) { step ->
                                    when (step) {
                                        1 -> Step1Identity(
                                            nickname = regNickname,
                                            onNicknameChange = {
                                                regNickname = it
                                                if (regNicknameError != null) regNicknameError = null
                                            },
                                            studentId = regStudentId,
                                            onStudentIdChange = {
                                                // Restrict input: digits only and max 10 characters
                                                if (it.length <= 10 && it.all { ch -> ch.isDigit() }) {
                                                    regStudentId = it
                                                    if (regStudentIdError != null) regStudentIdError = null
                                                }
                                            },
                                            nicknameError = regNicknameError,
                                            studentIdError = regStudentIdError,
                                            isCheckingId = isCheckingRegId,
                                            onNext = {
                                                validateRegStep1AndProceed()
                                            },
                                            onSwitchToSignIn = {
                                                signInStudentId = regStudentId
                                                signInName = duplicateAlertStudent?.nickname ?: regNickname
                                                authMode = AuthMode.SIGN_IN
                                                signInError = null
                                            }
                                        )
                                        2 -> Step2Gpa(
                                            gpaText = regGpaText,
                                            onGpaChange = {
                                                regGpaText = it
                                                if (regGpaError != null) regGpaError = null
                                            },
                                            gpaError = regGpaError,
                                            onBack = { currentRegisterStep = 1 },
                                            onNext = {
                                                if (validateRegStep2()) {
                                                    currentRegisterStep = 3
                                                }
                                            }
                                        )
                                        3 -> Step3Budget(
                                            moneyText = regMoneyText,
                                            onMoneyChange = {
                                                regMoneyText = it
                                                if (regMoneyError != null) regMoneyError = null
                                            },
                                            moneyError = regMoneyError,
                                            onBack = { currentRegisterStep = 2 },
                                            onNext = {
                                                if (validateRegStep3()) {
                                                    currentRegisterStep = 4
                                                }
                                            }
                                        )
                                        4 -> Step4Archetype(
                                            selected = selectedArchetype,
                                            isRegistering = isRegistering,
                                            onSelect = { selectedArchetype = it },
                                            onBack = { currentRegisterStep = 3 },
                                            onConfirm = {
                                                val moneyVal = regMoneyText.toIntOrNull() ?: 3000
                                                val gpaVal = regGpaText.toDoubleOrNull() ?: 3.00
                                                isRegistering = true
                                                onRegister(
                                                    regNickname.trim(),
                                                    regStudentId.trim(),
                                                    moneyVal,
                                                    gpaVal,
                                                    selectedArchetype.energy,
                                                    selectedArchetype.sanity,
                                                    selectedArchetype.energy,
                                                    selectedArchetype.sanity
                                                ) { success, errorMsg, existingStudent ->
                                                    isRegistering = false
                                                    if (!success) {
                                                        if (existingStudent != null || errorMsg?.contains("เคยสมัครสมาชิกแล้ว") == true) {
                                                            duplicateAlertStudent = existingStudent
                                                            duplicateStudentId = regStudentId.trim()
                                                            showDuplicateAlertDialog = true
                                                        }
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Alert Dialog: แจ้งเตือนว่าเคยสมัครสมาชิกแล้ว
    if (showDuplicateAlertDialog) {
        AlertDialog(
            onDismissRequest = { showDuplicateAlertDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "แจ้งเตือน",
                    tint = AccentGold,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "เคยสมัครสมาชิกแล้ว",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "รหัสนิสิต '$duplicateStudentId' เคยลงทะเบียนในระบบเรียบร้อยแล้ว${
                            if (duplicateAlertStudent?.nickname?.isNotBlank() == true) " ในชื่อคุณ '${duplicateAlertStudent?.nickname}'" else ""
                        }",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ต้องการเข้าสู่ระบบด้วยบัญชีนี้ทันที หรือเปลี่ยนไปใช้รหัสนิสิตอื่น?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDuplicateAlertDialog = false
                        signInStudentId = duplicateStudentId
                        signInName = duplicateAlertStudent?.nickname ?: regNickname
                        authMode = AuthMode.SIGN_IN
                        signInError = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("เข้าสู่ระบบทันที", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDuplicateAlertDialog = false }) {
                    Text("เปลี่ยนรหัสนิสิต")
                }
            }
        )
    }
}

// -------------------------------------------------------------
// STEP 1: Student Identity
// -------------------------------------------------------------
@Composable
private fun Step1Identity(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    studentId: String,
    onStudentIdChange: (String) -> Unit,
    nicknameError: String?,
    studentIdError: String?,
    isCheckingId: Boolean,
    onNext: () -> Unit,
    onSwitchToSignIn: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "ข้อมูลนิสิต",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "กรอกชื่อและรหัสนิสิต 10 หลักของคุณ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = nickname,
            onValueChange = onNicknameChange,
            label = { Text("ชื่อของคุณ / ชื่อเล่น (ภาษาไทย)") },
            placeholder = { Text("กรอกชื่อของคุณ เช่น สมชาย, นัท") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Name",
                    tint = PrimaryGreen
                )
            },
            isError = nicknameError != null,
            supportingText = {
                if (nicknameError != null) {
                    Text(text = nicknameError, color = MaterialTheme.colorScheme.error)
                } else {
                    Text(
                        text = "ชื่อนี้จะใช้แสดงในเกมและบันทึกประวัติกิจกรรม",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = studentId,
            onValueChange = onStudentIdChange,
            label = { Text("รหัสนิสิต (10 หลัก)") },
            placeholder = { Text("กรอกรหัสนิสิต 10 หลัก เช่น 6601234567") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.AccountBox,
                    contentDescription = "Student ID",
                    tint = PrimaryGreen
                )
            },
            isError = studentIdError != null,
            supportingText = {
                if (studentIdError != null) {
                    Text(text = studentIdError, color = MaterialTheme.colorScheme.error)
                } else {
                    Text(
                        text = "${studentId.length}/10 หลัก (เฉพาะตัวเลข 10 หลัก)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        // Quick switch card if student is already registered
        if (studentIdError?.contains("เคยสมัครสมาชิกแล้ว") == true) {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSwitchToSignIn() },
                colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Login,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "รหัสนี้เคยลงทะเบียนแล้ว 👉 คลิกที่นี่เพื่อเข้าสู่ระบบ",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNext,
            enabled = !isCheckingId,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
        ) {
            if (isCheckingId) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "กำลังตรวจสอบรหัสนิสิต...",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = "ถัดไป: ผลการเรียน (GPA)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "มีบัญชีอยู่แล้ว?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onSwitchToSignIn) {
                Text(
                    text = "เข้าสู่ระบบที่นี่",
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 2: Cumulative GPA
// -------------------------------------------------------------
@Composable
private fun Step2Gpa(
    gpaText: String,
    onGpaChange: (String) -> Unit,
    gpaError: String?,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "ผลการเรียนสะสม",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "กรอกเกรดเฉลี่ยสะสมปัจจุบัน (0.00 – 4.00)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = gpaText,
            onValueChange = onGpaChange,
            label = { Text("เกรดเฉลี่ยสะสมปัจจุบัน (GPA)") },
            placeholder = { Text("กรอกเกรดเฉลี่ย เช่น 3.00 (0.00 – 4.00)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Grade,
                    contentDescription = "GPA",
                    tint = PrimaryGreen
                )
            },
            isError = gpaError != null,
            supportingText = {
                if (gpaError != null) {
                    Text(text = gpaError, color = MaterialTheme.colorScheme.error)
                } else {
                    Text(
                        text = "กำหนดผลการเรียนเริ่มต้นของคุณ (0.00 ถึง 4.00)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Preset Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("2.50", "3.00", "3.50", "3.80").forEach { preset ->
                val isSelected = gpaText == preset
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) PrimaryGreen else PrimaryGreen.copy(alpha = 0.08f)
                        )
                        .clickable { onGpaChange(preset) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else PrimaryGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f))
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "ย้อนกลับ", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onNext,
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(text = "ถัดไป: งบประมาณ", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 3: Starting Budget
// -------------------------------------------------------------
@Composable
private fun Step3Budget(
    moneyText: String,
    onMoneyChange: (String) -> Unit,
    moneyError: String?,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "งบประมาณเริ่มต้น",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "กำหนดเงินทุนเริ่มต้นสำหรับภาคการศึกษานี้ (บาท)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = moneyText,
            onValueChange = onMoneyChange,
            label = { Text("เงินทุนเริ่มต้น (บาท)") },
            placeholder = { Text("กรอกจำนวนเงิน เช่น 3000 บาท") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = "Money",
                    tint = PrimaryGreen
                )
            },
            isError = moneyError != null,
            supportingText = {
                if (moneyError != null) {
                    Text(text = moneyError, color = MaterialTheme.colorScheme.error)
                } else {
                    Text(
                        text = "กำหนดงบประมาณตั้งต้นสำหรับใช้ชีวิตในมหาวิทยาลัย",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Preset Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("1500", "3000", "5000", "8000").forEach { preset ->
                val isSelected = moneyText == preset
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) PrimaryGreen else PrimaryGreen.copy(alpha = 0.08f)
                        )
                        .clickable { onMoneyChange(preset) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$preset บาท",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else PrimaryGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f))
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "ย้อนกลับ", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onNext,
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(text = "ถัดไป: สไตล์นิสิต", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 4: Choose Playstyle Archetype
// -------------------------------------------------------------
@Composable
private fun Step4Archetype(
    selected: StudentArchetype,
    isRegistering: Boolean,
    onSelect: (StudentArchetype) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "เลือกสไตล์นิสิต",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "เลือกรูปแบบการใช้ชีวิตที่ตรงกับตัวคุณ เพื่อกำหนดค่าพลังเริ่มต้น",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 3 Selectable Archetype Cards
        StudentArchetype.values().forEach { archetype ->
            val isSelected = selected == archetype

            val cardBg = if (isSelected) {
                when (archetype) {
                    StudentArchetype.ACTIVE -> Color(0xFFFFFBEB) // Solid light amber
                    StudentArchetype.NORMAL -> Color(0xFFF0FDF4) // Solid light mint
                    StudentArchetype.CHILL -> Color(0xFFEFF6FF)  // Solid light blue
                }
            } else {
                Color.White
            }

            val cardBorderColor = if (isSelected) archetype.accentColor else Color(0xFFE2E8F0)
            val cardBorderWidth = if (isSelected) 2.dp else 1.dp

            Card(
                onClick = { onSelect(archetype) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(width = cardBorderWidth, color = cardBorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(archetype.accentColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = archetype.icon,
                            contentDescription = archetype.title,
                            tint = archetype.accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = archetype.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) archetype.accentColor else MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = archetype.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Stats Pill Tag: Energy and Sanity points
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(archetype.accentColor.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "พลังงาน: ${archetype.energy}  |  สุขภาพจิต: ${archetype.sanity}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = archetype.accentColor,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = archetype.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                enabled = !isRegistering,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f))
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "ย้อนกลับ", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onConfirm,
                enabled = !isRegistering,
                modifier = Modifier
                    .weight(1.6f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                if (isRegistering) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "กำลังบันทึก...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        text = "เริ่มต้นภาคการศึกษา",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
