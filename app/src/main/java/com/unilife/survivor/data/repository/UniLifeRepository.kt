package com.unilife.survivor.data.repository

import android.content.Context
import com.unilife.survivor.data.firebase.FirestoreDataSource
import com.unilife.survivor.data.model.ActivityLog
import com.unilife.survivor.data.model.LifeActivity
import com.unilife.survivor.data.model.StudentProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * Repository layer connecting Firebase Cloud Firestore to ViewModel.
 * Uses local Android SharedPreferences to isolate user sessions per device,
 * preventing account collisions in shared Cloud Firestore.
 */
class UniLifeRepository(
    private val context: Context? = null,
    private val firestore: FirestoreDataSource = FirestoreDataSource()
) {

    private val prefs = context?.getSharedPreferences("unilife_session_prefs", Context.MODE_PRIVATE)

    private val _activeStudentIdFlow = MutableStateFlow<String?>(
        prefs?.getString("active_student_id", null)
    )

    fun getLocalStudentId(): String? = _activeStudentIdFlow.value

    fun setLocalStudentId(studentId: String?) {
        _activeStudentIdFlow.value = studentId
        if (studentId != null) {
            prefs?.edit()?.putString("active_student_id", studentId)?.apply()
        } else {
            prefs?.edit()?.remove("active_student_id")?.apply()
        }
    }

    // Real-time student profile strictly isolated by student ID
    @OptIn(ExperimentalCoroutinesApi::class)
    val studentProfile: Flow<StudentProfile?> = _activeStudentIdFlow.flatMapLatest { id ->
        if (!id.isNullOrBlank()) {
            firestore.getStudentByIdFlow(id)
        } else {
            flowOf(null)
        }
    }

    val activities: Flow<List<LifeActivity>> = firestore.getAllActivitiesFlow()

    fun getLogsForStudent(studentId: String): Flow<List<ActivityLog>> {
        return firestore.getLogsForStudentFlow(studentId)
    }

    suspend fun findStudentByCredential(studentId: String, nickname: String): StudentProfile? {
        return firestore.findStudent(studentId.trim(), nickname.trim())
    }

    suspend fun checkStudentExists(studentId: String): StudentProfile? {
        return firestore.checkStudentExists(studentId.trim())
    }

    suspend fun getAnyExistingStudent(): StudentProfile? {
        val localId = getLocalStudentId()
        if (!localId.isNullOrBlank()) {
            val localStudent = firestore.findStudent(localId, "")
            if (localStudent != null) return localStudent
        }
        return firestore.getAnyExistingStudent()
    }

    suspend fun checkAndSeedActivitiesIfNeeded() {
        firestore.checkAndSeedActivitiesIfNeeded()
    }

    suspend fun signIn(studentId: String, nickname: String): StudentProfile? {
        val student = firestore.findStudent(studentId.trim(), nickname.trim())
        if (student != null) {
            firestore.deactivateAllSessions()
            val active = student.copy(isActiveSession = true)
            firestore.updateStudent(active)
            setLocalStudentId(active.studentId)
            return active
        }
        return null
    }

    suspend fun registerStudent(student: StudentProfile) {
        val active = student.copy(isActiveSession = true)
        firestore.deactivateAllSessions()
        firestore.saveStudent(active)
        setLocalStudentId(active.studentId)
    }

    suspend fun saveStudentProfile(student: StudentProfile) {
        firestore.updateStudent(student)
    }

    suspend fun logout() {
        setLocalStudentId(null)
        firestore.deactivateAllSessions()
        firestore.signOutAuth()
    }

    suspend fun performActivityTransaction(
        updatedStudent: StudentProfile,
        log: ActivityLog
    ) {
        firestore.updateStudent(updatedStudent)
        firestore.insertLog(log)
    }

    suspend fun resetGame(currentStudent: StudentProfile?) {
        if (currentStudent != null) {
            firestore.clearLogsForStudent(currentStudent.studentId)
            val resetMoney = if (currentStudent.startingMoney > 0) currentStudent.startingMoney else 3000
            val resetGpa = if (currentStudent.startingGpa > 0.0) currentStudent.startingGpa else 3.00
            val freshStudent = currentStudent.copy(
                energy = currentStudent.maxEnergy,
                sanity = currentStudent.maxSanity,
                money = resetMoney,
                gpa = resetGpa,
                startingMoney = resetMoney,
                startingGpa = resetGpa,
                dayCount = 1,
                startDateMillis = System.currentTimeMillis(),
                isActiveSession = true
            )
            firestore.updateStudent(freshStudent)
        }
    }

    suspend fun clearLogsForStudent(studentId: String) {
        firestore.clearLogsForStudent(studentId)
    }
}
