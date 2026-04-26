package uk.ncc.wellfitness.domain.usecase

import uk.ncc.wellfitness.domain.repository.ActivityRepository
import javax.inject.Inject

class SaveHealthInfoUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(
        userId: Int,
        expectedGoalCalories: Double,
        durationTime: String,
        distance: Double?,
        burnCalories: Double,
        activityType: String,
        activityTitle: String
    ) = repository.saveHealthInfo(
        userId = userId,
        expectedGoalCalories = expectedGoalCalories,
        durationTime = durationTime,
        distance = distance,
        burnCalories = burnCalories,
        activityType = activityType,
        activityTitle = activityTitle
    )
}
