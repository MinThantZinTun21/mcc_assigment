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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import kotlin.math.roundToInt

data class HomeUiState(
    val recentLogs: List<ActivityLog> = emptyList(),
    val weeklyCaloriesByActivity: Map<String, Int> = emptyMap()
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
                _uiState.value = HomeUiState(
                    recentLogs = logs.take(2),
                    weeklyCaloriesByActivity = calculateWeeklyCaloriesByActivity(logs)
                )
            }
        }
    }

    private fun calculateWeeklyCaloriesByActivity(logs: List<ActivityLog>): Map<String, Int> {
        val today = LocalDate.now()
        val weekStart = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        val totals = DEFAULT_ACTIVITY_TYPES.associateWith { 0 }.toMutableMap()

        logs.forEach { log ->
            val activityType = normalizeActivityType(log.activityType) ?: return@forEach
            val createdDate = parseCreatedDate(log.createdTime) ?: return@forEach
            if (createdDate.isBefore(weekStart) || createdDate.isAfter(weekEnd)) return@forEach

            val updated = (totals[activityType] ?: 0) + log.burnCalories.roundToInt()
            totals[activityType] = updated
        }
        return totals
    }

    private fun parseCreatedDate(value: String): LocalDate? {
        if (value.isBlank()) return null

        return try {
            OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
        } catch (_: DateTimeParseException) {
            parseWithKnownFormatters(value)
        }
    }

    private fun parseWithKnownFormatters(value: String): LocalDate? {
        KNOWN_LOCAL_DATE_TIME_FORMATS.forEach { formatter ->
            try {
                return LocalDateTime.parse(value, formatter).toLocalDate()
            } catch (_: DateTimeParseException) {
                // Continue trying other formats.
            }
        }
        KNOWN_LOCAL_DATE_FORMATS.forEach { formatter ->
            try {
                return LocalDate.parse(value, formatter)
            } catch (_: DateTimeParseException) {
                // Continue trying other formats.
            }
        }
        return null
    }

    private fun normalizeActivityType(raw: String): String? {
        val normalized = raw.trim().lowercase()
        return DEFAULT_ACTIVITY_TYPES.firstOrNull { it.lowercase() == normalized }
    }

    private companion object {
        private val DEFAULT_ACTIVITY_TYPES = listOf(
            "Running",
            "Cycling",
            "Weightlifting",
            "Yoga",
            "Boxing"
        )

        private val KNOWN_LOCAL_DATE_TIME_FORMATS = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        )

        private val KNOWN_LOCAL_DATE_FORMATS = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE
        )
    }
}
