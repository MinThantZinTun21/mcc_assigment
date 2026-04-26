package uk.ncc.wellfitness.domain.usecase

import uk.ncc.wellfitness.domain.repository.ActivityRepository
import javax.inject.Inject

class ObserveLogsUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(userId: Int) = repository.observeLogsByUser(userId)
}
