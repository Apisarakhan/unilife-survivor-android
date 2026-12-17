package com.unilife.survivor.data.model

/**
 * Data class representing an activity or event that a student can perform in university life.
 */
data class LifeActivity(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val energyCost: Int = 0,        // Energy spent when doing this activity
    val sanityEffect: Int = 0,      // Can be positive (stress relief) or negative (brain drain)
    val moneyCost: Int = 0,         // Positive = cost money, Negative = earns money (e.g. part-time job)
    val gpaBonus: Double = 0.0,     // Academic impact
    val category: String = "Study"  // "Study", "Relax", "Social", "Work"
)
