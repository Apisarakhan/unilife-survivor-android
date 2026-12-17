package com.unilife.survivor.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.unilife.survivor.data.DefaultActivities
import com.unilife.survivor.data.model.ActivityLog
import com.unilife.survivor.data.model.LifeActivity
import com.unilife.survivor.data.model.StudentProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Cloud Firestore Data Source implementing real-time NoSQL cloud database and Authentication.
 * Exactly follows Course Slide 5 (Kotlin with Firebase, Page 13: Firestore DataSource).
 */
class FirestoreDataSource {

    private val db = Firebase.firestore
    private val auth = Firebase.auth
    private val studentsCollection = db.collection("students")
    private val activitiesCollection = db.collection("activities")
    private val logsCollection = db.collection("activity_logs")

    companion object {
        private const val TAG = "FirestoreDataSource"
    }

    // ==========================================
    // 0. Firebase Authentication Integration
    // ==========================================

    /**
     * Authenticate or register the student with Firebase Authentication.
     * Supports both Anonymous auth and Email/Password auth seamlessly.
     */
    suspend fun authenticateWithFirebase(studentId: String): String? {
        return try {
            if (auth.currentUser != null) {
                Log.d(TAG, "Already authenticated in Firebase Auth: ${auth.currentUser?.uid}")
                return auth.currentUser?.uid
            }

            // Method 1: Try Anonymous Authentication (if enabled in Console)
            try {
                val anonResult = auth.signInAnonymously().await()
                Log.d(TAG, "Firebase Anonymous Auth success! UID: ${anonResult.user?.uid}")
                return anonResult.user?.uid
            } catch (anonEx: Exception) {
                Log.d(TAG, "Anonymous Auth not active, attempting Email/Password fallback: ${anonEx.message}")
            }

            // Method 2: Try Email/Password Authentication (if enabled in Console)
            val cleanId = studentId.filter { it.isLetterOrDigit() }.ifEmpty { "student" }
            val email = "student_${cleanId.lowercase()}@unilife.edu"
            val password = "pwd_${cleanId}_123"

            try {
                val signInResult = auth.signInWithEmailAndPassword(email, password).await()
                Log.d(TAG, "Firebase Email Auth sign-in success! UID: ${signInResult.user?.uid}")
                signInResult.user?.uid
            } catch (signInEx: Exception) {
                // If user doesn't exist yet, create a new user account in Firebase Auth
                try {
                    val createResult = auth.createUserWithEmailAndPassword(email, password).await()
                    Log.d(TAG, "Firebase Email Auth create success! UID: ${createResult.user?.uid}")
                    createResult.user?.uid
                } catch (createEx: Exception) {
                    Log.w(TAG, "Firebase create user notice: ${createEx.message}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Auth error: ${e.message}")
            null
        }
    }

    /**
     * Sign out from Firebase Authentication
     */
    fun signOutAuth() {
        try {
            auth.signOut()
            Log.d(TAG, "Signed out from Firebase Auth")
        } catch (e: Exception) {
            Log.e(TAG, "Error signing out: ${e.message}")
        }
    }

    // ==========================================
    // 1. Student Profile Cloud Operations
    // ==========================================



    /**
     * Real-time Flow of a specific student by their unique student ID (eliminates session collisions)
     */
    fun getStudentByIdFlow(studentId: String): Flow<StudentProfile?> = callbackFlow {
        if (studentId.isBlank()) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val listener = studentsCollection.document(studentId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Error listening to student $studentId: ${error.message}")
                trySend(null)
                return@addSnapshotListener
            }
            val student = snapshot?.toObject(StudentProfile::class.java)
            trySend(student)
        }
        awaitClose { listener.remove() }
    }

    /**
     * Save or register a new student profile in Firestore and Firebase Auth
     */
    suspend fun saveStudent(student: StudentProfile) {
        try {
            authenticateWithFirebase(student.studentId)
            studentsCollection.document(student.studentId).set(student).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save student: ${e.message}", e)
        }
    }

    /**
     * Update existing student data
     */
    suspend fun updateStudent(student: StudentProfile) {
        try {
            authenticateWithFirebase(student.studentId)
            studentsCollection.document(student.studentId).set(student).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update student: ${e.message}", e)
        }
    }

    /**
     * Find student by ID and/or Nickname in Cloud Firestore
     */
    suspend fun findStudent(studentId: String, nickname: String): StudentProfile? {
        return try {
            val trimmedId = studentId.trim()
            val trimmedName = nickname.trim()

            // Ensure auth before querying Firestore
            authenticateWithFirebase(trimmedId.ifEmpty { "student" })

            var foundStudent: StudentProfile? = null

            // 1. First look up directly by document ID (studentId)
            if (trimmedId.isNotEmpty()) {
                val doc = studentsCollection.document(trimmedId).get().await()
                if (doc.exists()) {
                    val candidate = doc.toObject(StudentProfile::class.java)
                    if (candidate != null) {
                        // If nickname is provided, ensure it matches
                        if (trimmedName.isEmpty() || candidate.nickname.trim().equals(trimmedName, ignoreCase = true)) {
                            foundStudent = candidate
                        }
                    }
                }
            }

            // 2. Fallback: Search by nickname if not found by ID yet
            if (foundStudent == null && trimmedName.isNotEmpty()) {
                val query = studentsCollection
                    .whereEqualTo("nickname", trimmedName)
                    .limit(1)
                    .get()
                    .await()
                val candidate = query.documents.firstOrNull()?.toObject(StudentProfile::class.java)
                if (candidate != null) {
                    if (trimmedId.isEmpty() || candidate.studentId.trim() == trimmedId) {
                        foundStudent = candidate
                    }
                }
            }

            if (foundStudent != null) {
                authenticateWithFirebase(foundStudent.studentId)
            }

            foundStudent
        } catch (e: Exception) {
            Log.e(TAG, "Error finding student: ${e.message}", e)
            null
        }
    }

    /**
     * Check if a student ID is already registered in Firestore
     */
    suspend fun checkStudentExists(studentId: String): StudentProfile? {
        return try {
            val trimmedId = studentId.trim()
            if (trimmedId.isEmpty()) return null
            authenticateWithFirebase(trimmedId)
            val doc = studentsCollection.document(trimmedId).get().await()
            if (doc.exists()) {
                doc.toObject(StudentProfile::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking student exists: ${e.message}", e)
            null
        }
    }

    /**
     * Get any saved student from Firestore for quick sign in
     */
    suspend fun getAnyExistingStudent(): StudentProfile? {
        return try {
            authenticateWithFirebase("student")
            val query = studentsCollection.limit(1).get().await()
            query.documents.firstOrNull()?.toObject(StudentProfile::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting existing student: ${e.message}", e)
            null
        }
    }

    /**
     * Deactivate all student sessions (for logout or before new login)
     * NOTE: Does NOT call signOutAuth() so ongoing login/register stays authenticated!
     */
    suspend fun deactivateAllSessions() {
        try {
            val activeDocs = studentsCollection
                .whereEqualTo("activeSession", true)
                .get()
                .await()
            for (doc in activeDocs.documents) {
                doc.reference.update("activeSession", false).await()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deactivating sessions: ${e.message}", e)
        }
    }

    // ==========================================
    // 2. Life Activities Operations
    // ==========================================

    /**
     * Real-time Flow of all available campus activities
     */
    fun getAllActivitiesFlow(): Flow<List<LifeActivity>> = callbackFlow {
        val listener = activitiesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Error listening to activities: ${error.message}")
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(LifeActivity::class.java)
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    suspend fun checkAndSeedActivitiesIfNeeded() {
        try {
            authenticateWithFirebase("student")
            for (activity in DefaultActivities.initialActivities) {
                activitiesCollection.document(activity.id).set(activity).await()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error seeding activities: ${e.message}", e)
        }
    }

    // ==========================================
    // 3. Activity Logs Operations (Per-Account & General)
    // ==========================================

    /**
     * Real-time Flow of activity history logs for a SPECIFIC student account (บัญชีใครบัญชีมัน)
     * Sorted by timestamp DESC in memory to prevent missing composite index errors in Firestore.
     */
    fun getLogsForStudentFlow(studentId: String): Flow<List<ActivityLog>> = callbackFlow {
        if (studentId.isBlank()) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val listener = logsCollection
            .whereEqualTo("studentId", studentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening to student logs: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ActivityLog::class.java)
                }?.sortedByDescending { it.timestamp } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Insert a new activity log entry into Firestore
     */
    suspend fun insertLog(log: ActivityLog) {
        try {
            logsCollection.document(log.logId).set(log).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error inserting log: ${e.message}", e)
        }
    }

    /**
     * Clear logs only for a specific student account (บัญชีใครบัญชีมัน)
     */
    suspend fun clearLogsForStudent(studentId: String) {
        try {
            if (studentId.isBlank()) return
            val studentLogs = logsCollection
                .whereEqualTo("studentId", studentId)
                .get()
                .await()
            for (doc in studentLogs.documents) {
                doc.reference.delete().await()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing logs for student: ${e.message}", e)
        }
    }
}
