package uk.ncc.wellfitness.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import uk.ncc.wellfitness.core.common.Resource
import uk.ncc.wellfitness.data.local.dao.ActivityLogDao
import uk.ncc.wellfitness.data.mapper.toDomain
import uk.ncc.wellfitness.data.mapper.toEntity
import uk.ncc.wellfitness.data.remote.api.WellFitnessApiService
import uk.ncc.wellfitness.data.remote.dto.SaveHealthInfoDataDto
import uk.ncc.wellfitness.data.remote.dto.SaveHealthInfoRequestDto
import uk.ncc.wellfitness.data.remote.dto.parseDataOrNull
import uk.ncc.wellfitness.domain.model.ActivityLog
import uk.ncc.wellfitness.domain.repository.ActivityRepository
import javax.inject.Inject

class ActivityRepositoryImpl @Inject constructor(
    private val api: WellFitnessApiService,
    private val dao: ActivityLogDao
) : ActivityRepository {
    override suspend fun saveHealthInfo(
        userId: Int,
        expectedGoalCalories: Double,
        durationTime: String,
        distance: Double?,
        burnCalories: Double,
        activityType: String,
        activityTitle: String
    ): Resource<ActivityLog> = runCatching {
        val response = api.saveHealthInfo(
            SaveHealthInfoRequestDto(
                userId = userId,
                expectedGoalCalories = expectedGoalCalories,
                durationTime = durationTime,
                distance = distance,
                burnCalories = burnCalories,
                activityType = activityType,
                activityTitle = activityTitle
            )
        )
        val data = response.parseDataOrNull<SaveHealthInfoDataDto>()
        if (response.status && data?.healthInfo != null) {
            val log = data.healthInfo.toDomain()
            dao.insert(log.toEntity())
            Resource.Success(log)
        } else {
            Resource.Error(response.message)
        }
    }.getOrElse { Resource.Error(it.message ?: "Failed to save activity") }

    override fun observeLogsByUser(userId: Int): Flow<List<ActivityLog>> =
        dao.observeLogsByUser(userId).map { logs -> logs.map { it.toDomain() } }
}
