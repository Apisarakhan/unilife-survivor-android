package com.unilife.survivor.data.model

import com.google.firebase.firestore.PropertyName

/**
 * Data class representing the student's status, stats, and semester progression in Firebase.
 */
data class StudentProfile(
    val studentId: String = "",                            // Unique student ID number (10 digits)
    val id: String = "student_current",                    // Legacy identifier compatibility
    val nickname: String = "",                             // Student name
    val energy: Int = 100,                                 // Current energy
    val sanity: Int = 100,                                 // Current mental health / sanity
    val maxEnergy: Int = 100,                              // Maximum energy capacity
    val maxSanity: Int = 100,                              // Maximum sanity capacity
    val money: Int = 3000,                                 // Baht (Available wallet balance)
    val gpa: Double = 3.00,                                // 0.00 - 4.00
    val startingMoney: Int = 3000,                         // Starting money chosen at registration/login
    val startingGpa: Double = 3.00,                        // Starting GPA chosen at registration/login
    val dayCount: Int = 1,                                 // Current day of semester
    val startDateMillis: Long = System.currentTimeMillis(), // Initial registration timestamp
    @get:PropertyName("activeSession")
    @set:PropertyName("activeSession")
    var isActiveSession: Boolean = true                    // Currently signed in
)
