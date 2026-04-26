package uk.ncc.wellfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val expectedGoalCalories: Double,
    val durationTime: String,
    val distance: Double,
    val burnCalories: Double,
    val activityType: String,
    val activityTitle: String,
    val createdTime: String
)
