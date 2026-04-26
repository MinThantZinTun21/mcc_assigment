package uk.ncc.wellfitness.presentation.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.core.common.Resource
import uk.ncc.wellfitness.core.common.UiState
import uk.ncc.wellfitness.data.session.SessionManager
import uk.ncc.wellfitness.data.tracking.LiveTrackerEngine
import uk.ncc.wellfitness.domain.model.ActivityLog
import uk.ncc.wellfitness.domain.model.TrackerSnapshot
import uk.ncc.wellfitness.domain.usecase.SaveHealthInfoUseCase
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class LiveTrackingViewModel @Inject constructor(
    private val trackerEngine: LiveTrackerEngine,
    private val sessionManager: SessionManager,
    private val saveHealthInfoUseCase: SaveHealthInfoUseCase
) : ViewModel() {
    private val _snapshot = MutableStateFlow(TrackerSnapshot())
    val snapshot: StateFlow<TrackerSnapshot> = _snapshot.asStateFlow()

    private val _saveState = MutableStateFlow(UiState<ActivityLog>())
    val saveState: StateFlow<UiState<ActivityLog>> = _saveState.asStateFlow()

    init {
        viewModelScope.launch {
            trackerEngine.snapshot.collectLatest { _snapshot.value = it }
        }
    }

    fun startTracking(activityType: String) {
        val weight = sessionManager.currentUser.value?.weight ?: 65.0
        trackerEngine.start(weight, activityType)
    }

    fun requiresLocation(activityType: String): Boolean = trackerEngine.needsLocation(activityType)

    fun stopAndSave(
        title: String,
        activityType: String,
        expectedGoalCalories: Double
    ) = viewModelScope.launch {
        val user = sessionManager.currentUser.value ?: return@launch
        val final = trackerEngine.stop()
        val elapsedMinutes = TimeUnit.MILLISECONDS.toMinutes(final.elapsedMillis)
        _saveState.value = UiState(isLoading = true)
        when (
            val result = saveHealthInfoUseCase(
                userId = user.id,
                expectedGoalCalories = expectedGoalCalories,
                durationTime = "$elapsedMinutes min",
                distance = final.distanceKm,
                burnCalories = final.caloriesKcal.toDouble(),
                activityType = activityType,
                activityTitle = title
            )
        ) {
            is Resource.Success -> _saveState.value = UiState(data = result.data)
            is Resource.Error -> _saveState.value = UiState(error = result.message)
            Resource.Loading -> Unit
        }
    }
}
