package uk.ncc.wellfitness.data.mapper

import uk.ncc.wellfitness.data.local.entity.ActivityLogEntity
import uk.ncc.wellfitness.data.remote.dto.HealthInfoDto
import uk.ncc.wellfitness.data.remote.dto.UserDto
import uk.ncc.wellfitness.domain.model.ActivityLog
import uk.ncc.wellfitness.domain.model.User

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    gender = gender,
    age = age,
    weight = weight.toDoubleOrNull() ?: 0.0,
    height = height.toDoubleOrNull() ?: 0.0,
    goal = goal
)

fun HealthInfoDto.toDomain(): ActivityLog = ActivityLog(
    id = id,
    userId = userId,
    expectedGoalCalories = expectedGoalCalories.toDoubleOrNull() ?: 0.0,
    durationTime = durationTime,
    distance = distance?.toDoubleOrNull() ?: 0.0,
    burnCalories = burnCalories.toDoubleOrNull() ?: 0.0,
    activityType = activityType,
    activityTitle = activityTitle,
    createdTime = createdTime
)

fun ActivityLog.toEntity(): ActivityLogEntity = ActivityLogEntity(
    id = id,
    userId = userId,
    expectedGoalCalories = expectedGoalCalories,
    durationTime = durationTime,
    distance = distance,
    burnCalories = burnCalories,
    activityType = activityType,
    activityTitle = activityTitle,
    createdTime = createdTime
)

fun ActivityLogEntity.toDomain(): ActivityLog = ActivityLog(
    id = id,
    userId = userId,
    expectedGoalCalories = expectedGoalCalories,
    durationTime = durationTime,
    distance = distance,
    burnCalories = burnCalories,
    activityType = activityType,
    activityTitle = activityTitle,
    createdTime = createdTime
)
