package uk.ncc.wellfitness.domain.repository

import kotlinx.coroutines.flow.Flow
import uk.ncc.wellfitness.core.common.Resource
import uk.ncc.wellfitness.domain.model.ActivityLog

interface ActivityRepository {
    suspend fun saveHealthInfo(
        userId: Int,
        expectedGoalCalories: Double,
        durationTime: String,
        distance: Double?,
        burnCalories: Double,
        activityType: String,
        activityTitle: String
    ): Resource<ActivityLog>

    fun observeLogsByUser(userId: Int): Flow<List<ActivityLog>>
}
