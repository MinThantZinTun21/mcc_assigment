package uk.ncc.wellfitness.presentation.logs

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

@HiltViewModel
class ActivityLogsViewModel @Inject constructor(
    sessionManager: SessionManager,
    observeLogsUseCase: ObserveLogsUseCase
) : ViewModel() {
    private val _logs = MutableStateFlow<List<ActivityLog>>(emptyList())
    val logs: StateFlow<List<ActivityLog>> = _logs.asStateFlow()

    init {
        val userId = sessionManager.currentUser.value?.id ?: 0
        viewModelScope.launch {
            observeLogsUseCase(userId).collect { _logs.value = it }
        }
    }
}
