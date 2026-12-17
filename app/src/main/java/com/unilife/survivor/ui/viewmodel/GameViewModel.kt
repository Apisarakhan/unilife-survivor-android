package com.unilife.survivor.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unilife.survivor.data.model.ActivityLog
import com.unilife.survivor.data.model.LifeActivity
import com.unilife.survivor.data.model.PlantProfile
import com.unilife.survivor.data.model.StudentProfile
import com.unilife.survivor.data.model.toPlantProfile
import com.unilife.survivor.data.repository.UniLifeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

/**
 * ViewModel managing student life game operations.
 * Follows ViewModel patterns taught in Slide 3 (Shared ViewModel),
 * Slide 4 (Room Step 6), and Slide 5 (Firebase Step 9).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModel(
    private val repository: UniLifeRepository
) : ViewModel() {

    // Expose repository Flows directly as taught in Slide 4 (page 16) & Slide 5 (page 15)
    val studentProfile: Flow<StudentProfile?> = repository.studentProfile
    val plantProfile: Flow<PlantProfile?> = repository.studentProfile.map { it?.toPlantProfile() }
    val activities: Flow<List<LifeActivity>> = repository.activities

    // Isolate activity logs strictly per student account (บัญชีใครบัญชีมัน)
    val activityLogs: Flow<List<ActivityLog>> = repository.studentProfile.flatMapLatest { student ->
        if (student != null && student.studentId.isNotBlank()) {
            repository.getLogsForStudent(student.studentId)
        } else {
            flowOf(emptyList())
        }
    }

    // Reactive State using mutableStateOf as taught in Slide 3 (Shared ViewModel, page 8)
    private val _feedbackMessage = mutableStateOf<String?>(null)
    val feedbackMessage: State<String?> = _feedbackMessage

    private val _savedProfile = mutableStateOf<StudentProfile?>(null)
    val savedProfile: State<StudentProfile?> = _savedProfile

    init {
        viewModelScope.launch {
            repository.checkAndSeedActivitiesIfNeeded()
            _savedProfile.value = repository.getAnyExistingStudent()
        }
    }

    /**
     * Check if a student ID is already registered in the system
     */
    fun checkStudentRegistration(studentId: String, onResult: (isRegistered: Boolean, existingStudent: StudentProfile?) -> Unit) {
        viewModelScope.launch {
            val trimmed = studentId.trim()
            if (trimmed.length != 10) {
                onResult(false, null)
                return@launch
            }
            val existing = repository.checkStudentExists(trimmed)
            onResult(existing != null, existing)
        }
    }

    /**
     * Register a new student profile with custom starting money, GPA, and archetype stats.
     * Prevents duplicate registration if the student ID already exists.
     */
    fun register(
        nickname: String,
        studentId: String,
        startingMoney: Int = 3000,
        startingGpa: Double = 3.00,
        startingEnergy: Int = 100,
        startingSanity: Int = 100,
        maxEnergy: Int = startingEnergy,
        maxSanity: Int = startingSanity,
        onResult: ((success: Boolean, errorMessage: String?, existingStudent: StudentProfile?) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val trimmedId = studentId.trim()
            val existing = repository.checkStudentExists(trimmedId)
            if (existing != null) {
                val errorMsg = "รหัสนิสิต '$trimmedId' เคยสมัครสมาชิกแล้ว (คุณ${existing.nickname}) กรุณาเข้าสู่ระบบ"
                _feedbackMessage.value = errorMsg
                onResult?.invoke(false, errorMsg, existing)
                return@launch
            }
            val now = System.currentTimeMillis()
            val student = StudentProfile(
                studentId = trimmedId,
                nickname = nickname.trim(),
                energy = startingEnergy,
                sanity = startingSanity,
                maxEnergy = maxEnergy,
                maxSanity = maxSanity,
                money = startingMoney,
                gpa = startingGpa,
                startingMoney = startingMoney,
                startingGpa = startingGpa,
                dayCount = 1,
                startDateMillis = now,
                isActiveSession = true
            )
            repository.registerStudent(student)
            _feedbackMessage.value = "ลงทะเบียนสำเร็จ! ยินดีต้อนรับสู่รั้วมหาวิทยาลัย คุณ${student.nickname}"
            onResult?.invoke(true, null, null)
        }
    }

    /**
     * Legacy login wrapper for compatibility
     */
    fun login(
        nickname: String,
        studentId: String,
        startingMoney: Int = 3000,
        startingGpa: Double = 3.00,
        startingEnergy: Int = 100,
        startingSanity: Int = 100
    ) {
        register(
            nickname = nickname,
            studentId = studentId,
            startingMoney = startingMoney,
            startingGpa = startingGpa,
            startingEnergy = startingEnergy,
            startingSanity = startingSanity,
            maxEnergy = startingEnergy,
            maxSanity = startingSanity
        )
    }

    /**
     * Sign in with existing credentials
     */
    suspend fun signIn(nickname: String, studentId: String): Boolean {
        val student = repository.signIn(studentId.trim(), nickname.trim())
        return if (student != null) {
            _feedbackMessage.value = "ยินดีต้อนรับกลับมา คุณ${student.nickname}!"
            true
        } else {
            false
        }
    }

    /**
     * Check if any saved profile exists on device
     */
    suspend fun getSavedProfile(): StudentProfile? {
        return repository.getAnyExistingStudent()
    }

    fun refreshSavedProfile() {
        viewModelScope.launch {
            _savedProfile.value = repository.getAnyExistingStudent()
        }
    }

    fun signInUser(nickname: String, studentId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = signIn(nickname, studentId)
            if (success) {
                _savedProfile.value = repository.getAnyExistingStudent()
            }
            onResult(success)
        }
    }

    /**
     * Calculate current day by real calendar time passed since initial login
     */
    fun getRealCurrentDay(student: StudentProfile): Int {
        if (student.startDateMillis <= 0L) return student.dayCount
        val diffMillis = System.currentTimeMillis() - student.startDateMillis
        val daysPassed = (diffMillis / (1000L * 60 * 60 * 24)).toInt()
        return maxOf(1, daysPassed + 1)
    }

    /**
     * Execute user-created custom activity (e.g. "กินข้าวเที่ยง", "ชาบูกับเพื่อน", "อ่านหนังสือ", "ทำงานพิเศษ")
     */
    fun performCustomActivity(
        title: String,
        category: String,
        amount: Int,
        isIncome: Boolean,
        currentStudent: StudentProfile
    ) {
        viewModelScope.launch {
            val realDay = getRealCurrentDay(currentStudent)

            // Normalize category to standard Thai tag
            val normTag = when (category) {
                "Study", "การเรียน" -> "การเรียน"
                "Food", "อาหาร" -> "อาหาร"
                "Relax", "พักผ่อน" -> "พักผ่อน"
                "Work", "ทำงาน" -> "ทำงาน"
                "Social", "สังคม" -> "สังคม"
                "Expense", "ค่าใช้จ่าย" -> "ค่าใช้จ่าย"
                else -> category.ifEmpty { "ทั่วไป" }
            }

            // Determine effects based on user-chosen category tag
            val (energyEffect, sanityEffect, gpaBonus) = when (normTag) {
                "การเรียน" -> Triple(-15, -10, 0.05)   // การเรียน: เพิ่ม GPA, ใช้พลังงานและสมาธิ
                "อาหาร" -> Triple(20, 15, 0.00)       // อาหาร: ฟื้นฟูพลังงานและสุขภาพจิต
                "พักผ่อน" -> Triple(30, 20, -0.02)    // พักผ่อน: ฟื้นฟูพลังงานและสุขภาพจิตเต็มที่
                "ทำงาน" -> Triple(-20, -10, 0.00)     // ทำงาน: ได้เงิน, ใช้พลังงาน
                "สังคม" -> Triple(-10, 25, 0.00)      // สังคม: เพิ่มสภาพจิตใจ
                "ค่าใช้จ่าย" -> Triple(0, 5, 0.00)    // ค่าใช้จ่ายทั่วไป: ผ่อนคลายอารมณ์เล็กน้อย
                else -> Triple(0, 0, 0.00)
            }

            // Calculate money change
            val moneyChange = if (isIncome) amount else -amount
            val newMoney = currentStudent.money + moneyChange
            val newEnergy = (currentStudent.energy + energyEffect).coerceIn(0, currentStudent.maxEnergy)
            val newSanity = (currentStudent.sanity + sanityEffect).coerceIn(0, currentStudent.maxSanity)
            val rawGpa = currentStudent.gpa + gpaBonus
            val newGpa = (Math.round(rawGpa * 100.0) / 100.0).coerceIn(0.00, 4.00)

            // Build Thai human-readable summary
            val moneyText = if (amount > 0) {
                if (isIncome) "+$amount บาท" else "-$amount บาท"
            } else ""

            val energyText = if (energyEffect != 0) {
                if (energyEffect > 0) "+$energyEffect พลังงาน" else "$energyEffect พลังงาน"
            } else ""

            val sanityText = if (sanityEffect != 0) {
                if (sanityEffect > 0) "+$sanityEffect สภาพจิตใจ" else "$sanityEffect สภาพจิตใจ"
            } else ""

            val gpaText = if (gpaBonus != 0.0) {
                if (gpaBonus > 0) "+${String.format(Locale.US, "%.2f", gpaBonus)} GPA" else "${String.format(Locale.US, "%.2f", gpaBonus)} GPA"
            } else ""

            val impacts = listOf(moneyText, energyText, sanityText, gpaText).filter { it.isNotEmpty() }.joinToString(" | ")
            val summary = "วันที่ $realDay: $title" + if (impacts.isNotEmpty()) " ($impacts)" else ""

            val log = ActivityLog(
                logId = UUID.randomUUID().toString(),
                studentId = currentStudent.studentId,
                studentName = currentStudent.nickname,
                activityTitle = title,
                resultSummary = summary,
                category = normTag,
                timestamp = System.currentTimeMillis()
            )

            val updatedStudent = currentStudent.copy(
                energy = newEnergy,
                sanity = newSanity,
                money = newMoney,
                gpa = newGpa,
                dayCount = realDay
            )

            repository.performActivityTransaction(updatedStudent, log)
            _feedbackMessage.value = "บันทึก '$title' สำเร็จแล้ว! ($summary)"
        }
    }

    /**
     * Execute a preset activity from the database
     */
    fun performActivity(activity: LifeActivity, currentStudent: StudentProfile) {
        viewModelScope.launch {
            val realDay = getRealCurrentDay(currentStudent)
            val newEnergy = (currentStudent.energy - activity.energyCost).coerceIn(0, currentStudent.maxEnergy)
            val newSanity = (currentStudent.sanity + activity.sanityEffect).coerceIn(0, currentStudent.maxSanity)
            val newMoney = currentStudent.money - activity.moneyCost
            val rawGpa = currentStudent.gpa + activity.gpaBonus
            val newGpa = (Math.round(rawGpa * 100.0) / 100.0).coerceIn(0.00, 4.00)

            val energyTxt = if (activity.energyCost > 0) "-${activity.energyCost} พลังงาน" else "+${-activity.energyCost} พลังงาน"
            val sanityTxt = if (activity.sanityEffect >= 0) "+${activity.sanityEffect} สภาพจิตใจ" else "${activity.sanityEffect} สภาพจิตใจ"
            val moneyTxt = if (activity.moneyCost > 0) "-${activity.moneyCost} บาท" else "+${-activity.moneyCost} บาท"
            val gpaTxt = if (activity.gpaBonus >= 0) "+${String.format(Locale.US, "%.2f", activity.gpaBonus)} GPA" else "${String.format(Locale.US, "%.2f", activity.gpaBonus)} GPA"

            val summary = "วันที่ $realDay: $energyTxt | $sanityTxt | $moneyTxt | $gpaTxt"

            val log = ActivityLog(
                logId = UUID.randomUUID().toString(),
                studentId = currentStudent.studentId,
                studentName = currentStudent.nickname,
                activityTitle = activity.title,
                resultSummary = summary,
                category = activity.category.ifEmpty { "ทั่วไป" },
                timestamp = System.currentTimeMillis()
            )

            val updatedStudent = currentStudent.copy(
                energy = newEnergy,
                sanity = newSanity,
                money = newMoney,
                gpa = newGpa,
                dayCount = realDay
            )

            repository.performActivityTransaction(updatedStudent, log)
            _feedbackMessage.value = "ทำกิจกรรม '${activity.title}' สำเร็จแล้ว! ($summary)"
        }
    }

    /**
     * Logout and end current session
     */
    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _savedProfile.value = repository.getAnyExistingStudent()
            _feedbackMessage.value = null
        }
    }

    /**
     * Reset the game back to Day 1 with fresh baseline stats
     */
    fun resetGame(currentStudent: StudentProfile?) {
        viewModelScope.launch {
            repository.resetGame(currentStudent)
            _feedbackMessage.value = "เริ่มต้นใหม่เรียบร้อยแล้ว ค่าสถานะถูกรีเซ็ตกลับเป็นค่าเริ่มต้นของคุณ"
        }
    }

    fun dismissFeedback() {
        _feedbackMessage.value = null
    }

    /**
     * Check Game Over conditions for the MindTree
     */
    fun checkGameOverConditions(student: StudentProfile): Boolean {
        return student.energy <= 0 || student.sanity <= 0
    }

    fun clearMyLogs(studentId: String) {
        viewModelScope.launch {
            repository.clearLogsForStudent(studentId)
            _feedbackMessage.value = "ล้างประวัติกิจกรรมของบัญชีคุณเรียบร้อยแล้ว"
        }
    }

    /**
     * Query all historical logs for feed display
     */
    fun getLogs(): Flow<List<ActivityLog>> = activityLogs
}
