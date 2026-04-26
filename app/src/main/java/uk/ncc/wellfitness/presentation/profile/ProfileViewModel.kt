package uk.ncc.wellfitness.presentation.profile

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import uk.ncc.wellfitness.data.session.SessionManager
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    val sessionManager: SessionManager
) : ViewModel() {
    fun logout() {
        sessionManager.clearCurrentUser()
    }
}
