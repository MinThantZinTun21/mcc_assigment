package uk.ncc.wellfitness.data.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uk.ncc.wellfitness.domain.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val _currentUser = MutableStateFlow(readUserFromPrefs())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun setCurrentUser(user: User) {
        _currentUser.value = user
        sharedPreferences.edit()
            .putInt(KEY_ID, user.id)
            .putString(KEY_NAME, user.name)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_GENDER, user.gender)
            .putInt(KEY_AGE, user.age)
            .putFloat(KEY_WEIGHT, user.weight.toFloat())
            .putFloat(KEY_HEIGHT, user.height.toFloat())
            .putString(KEY_GOAL, user.goal)
            .apply()
    }

    fun clearCurrentUser() {
        _currentUser.value = null
        sharedPreferences.edit().clear().apply()
    }

    private fun readUserFromPrefs(): User? {
        if (!sharedPreferences.contains(KEY_ID)) return null
        return User(
            id = sharedPreferences.getInt(KEY_ID, 0),
            name = sharedPreferences.getString(KEY_NAME, "").orEmpty(),
            email = sharedPreferences.getString(KEY_EMAIL, "").orEmpty(),
            gender = sharedPreferences.getString(KEY_GENDER, "").orEmpty(),
            age = sharedPreferences.getInt(KEY_AGE, 0),
            weight = sharedPreferences.getFloat(KEY_WEIGHT, 0f).toDouble(),
            height = sharedPreferences.getFloat(KEY_HEIGHT, 0f).toDouble(),
            goal = sharedPreferences.getString(KEY_GOAL, "").orEmpty()
        )
    }

    private companion object {
        const val PREF_NAME = "wellfitness_session"
        const val KEY_ID = "id"
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
        const val KEY_GENDER = "gender"
        const val KEY_AGE = "age"
        const val KEY_WEIGHT = "weight"
        const val KEY_HEIGHT = "height"
        const val KEY_GOAL = "goal"
    }
}
