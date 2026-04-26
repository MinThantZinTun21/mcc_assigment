package uk.ncc.wellfitness.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.core.common.Resource
import uk.ncc.wellfitness.core.common.UiState
import uk.ncc.wellfitness.data.session.SessionManager
import uk.ncc.wellfitness.domain.model.User
import uk.ncc.wellfitness.domain.usecase.LoginUseCase
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState<User>())
    val uiState: StateFlow<UiState<User>> = _uiState.asStateFlow()

    fun login(email: String, password: String) = viewModelScope.launch {
        _uiState.value = UiState(isLoading = true)
        when (val result = loginUseCase(email, password)) {
            is Resource.Success -> {
                sessionManager.setCurrentUser(result.data)
                _uiState.value = UiState(data = result.data)
            }
            is Resource.Error -> _uiState.value = UiState(error = result.message)
            Resource.Loading -> Unit
        }
    }
}
