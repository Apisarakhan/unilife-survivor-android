package com.unilife.survivor.data.model

/**
 * Data class tracking history logs and consequences of performed actions in Firebase.
 */
data class ActivityLog(
    val logId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val activityTitle: String = "",
    val resultSummary: String = "",
    val category: String = "ทั่วไป",
    val timestamp: Long = System.currentTimeMillis()
)
