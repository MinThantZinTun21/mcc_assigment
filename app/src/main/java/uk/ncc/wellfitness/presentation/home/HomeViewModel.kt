package uk.ncc.wellfitness.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.data.session.SessionManager
import uk.ncc.wellfitness.domain.model.ActivityLog
import uk.ncc.wellfitness.domain.usecase.ObserveLogsUseCase
import javax.inject.Inject

data class HomeUiState(
    val recentLogs: List<ActivityLog> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    sessionManager: SessionManager,
    observeLogsUseCase: ObserveLogsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        val userId = sessionManager.currentUser.value?.id ?: 0
        viewModelScope.launch {
            observeLogsUseCase(userId).collect { logs ->
                _uiState.value = HomeUiState(recentLogs = logs.take(2))
            }
        }
    }
}
