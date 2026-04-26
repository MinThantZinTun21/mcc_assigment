package uk.ncc.wellfitness.domain.model

data class ActivityLog(
    val id: Int,
    val userId: Int,
    val expectedGoalCalories: Double,
    val durationTime: String,
    val distance: Double,
    val burnCalories: Double,
    val activityType: String,
    val activityTitle: String,
    val createdTime: String
)
