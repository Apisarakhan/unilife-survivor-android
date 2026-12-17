package com.unilife.survivor.data.model

/**
 * Entity 1: PlantProfile representing the student's bonsai companion in MindTree Survivor.
 * Directly corresponds to the student's daily status:
 * - Energy (Trunk vitality & branch posture)
 * - Sanity (Atmosphere & weather aura)
 * - Money (Banknote leaves & golden coins)
 * - GPA (Flowers & ripe golden fruits)
 */
data class PlantProfile(
    val id: String = "plant_current",
    val ownerName: String,
    val plantSpecies: String = "Money Tree Bonsai (Pachira Aquatica)",
    val growthStage: Int = 1,
    val energyLevel: Int = 100,      // Trunk health & posture (0-100)
    val sanityLevel: Int = 100,      // Weather & atmosphere aura (0-100)
    val moneyLevel: Int = 3000,      // Money-leaves & coin density
    val gpaValue: Double = 3.00,     // Blossoms & golden fruits (0.00-4.00)
    val dayCount: Int = 1,           // Days survived in semester
    val isDead: Boolean = false      // Game over state
)

/**
 * Convert StudentProfile to PlantProfile for MindTree simulator visualization
 */
fun StudentProfile.toPlantProfile(): PlantProfile {
    return PlantProfile(
        id = this.id,
        ownerName = this.nickname,
        plantSpecies = "Money Tree Bonsai",
        growthStage = (this.dayCount / 7) + 1,
        energyLevel = this.energy,
        sanityLevel = this.sanity,
        moneyLevel = this.money,
        gpaValue = this.gpa,
        dayCount = this.dayCount,
        isDead = this.energy <= 0 || this.sanity <= 0
    )
}
