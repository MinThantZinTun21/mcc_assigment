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
import uk.ncc.wellfitness.domain.usecase.RegisterUseCase
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState<User>())
    val uiState: StateFlow<UiState<User>> = _uiState.asStateFlow()

    fun register(
        name: String,
        email: String,
        password: String,
        gender: String,
        age: Int,
        weight: Double,
        height: Double,
        goal: String
    ) = viewModelScope.launch {
        _uiState.value = UiState(isLoading = true)
        when (val result = registerUseCase(name, email, password, gender, age, weight, height, goal)) {
            is Resource.Success -> {
                sessionManager.setCurrentUser(result.data)
                _uiState.value = UiState(data = result.data)
            }
            is Resource.Error -> _uiState.value = UiState(error = result.message)
            Resource.Loading -> Unit
        }
    }
}
