package uk.ncc.wellfitness.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SaveHealthInfoRequestDto(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("expected_goal_calories") val expectedGoalCalories: Double,
    @SerializedName("duration_time") val durationTime: String,
    val distance: Double?,
    @SerializedName("burn_calories") val burnCalories: Double,
    @SerializedName("activity_type") val activityType: String,
    @SerializedName("activity_title") val activityTitle: String
)

data class SaveHealthInfoDataDto(
    @SerializedName("health_info") val healthInfo: HealthInfoDto?
)

data class HealthInfoDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("expected_goal_calories") val expectedGoalCalories: String,
    @SerializedName("duration_time") val durationTime: String,
    val distance: String?,
    @SerializedName("burn_calories") val burnCalories: String,
    @SerializedName("activity_type") val activityType: String,
    @SerializedName("activity_title") val activityTitle: String,
    @SerializedName("created_time") val createdTime: String
)
