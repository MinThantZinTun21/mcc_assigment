package uk.ncc.wellfitness.data.tracking

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.domain.model.TrackerSnapshot
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class LiveTrackerEngine @Inject constructor(
    @ApplicationContext context: Context
) {
    companion object {
        private const val MET_RUNNING = 9.8
        private const val MET_CYCLING = 7.5
        private const val MET_WEIGHTLIFTING = 6.0
        private const val MET_YOGA = 3.0
        private const val MET_BOXING = 8.0
        private const val DEFAULT_MOCK_LATITUDE = 16.776459
        private const val DEFAULT_MOCK_LONGITUDE = 96.15855
    }

    private val locationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _snapshot = MutableStateFlow(TrackerSnapshot())
    val snapshot: StateFlow<TrackerSnapshot> = _snapshot.asStateFlow()

    private var startMs = 0L
    private var latestLocation: Location? = null
    private var currentActivityType: String = "Running"
    private var tickerJob: Job? = null
    private val trackingScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val callback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            val point = locationResult.lastLocation ?: return
            val current = _snapshot.value
            val previous = latestLocation
            val addedDistanceM = if (previous == null) 0f else previous.distanceTo(point)
            latestLocation = point

            val elapsed = System.currentTimeMillis() - startMs
            val distanceKm = current.distanceKm + (addedDistanceM / 1000.0)
            val durationHours = elapsed / (1000.0 * 60.0 * 60.0)
            val speed = if (durationHours <= 0.0) 0.0 else distanceKm / durationHours
            val calories = (currentMet() * currentWeightKg * durationHours).roundToInt()
            _snapshot.value = current.copy(
                distanceKm = distanceKm,
                speedKmh = speed,
                caloriesKcal = calories,
                elapsedMillis = elapsed,
                routePoints = current.routePoints + (point.latitude to point.longitude)
            )
        }
    }

    private var currentWeightKg: Double = 65.0

    @SuppressLint("MissingPermission")
    fun start(weightKg: Double, activityType: String) {
        currentWeightKg = weightKg
        currentActivityType = activityType
        startMs = System.currentTimeMillis()
        latestLocation = null
        val initialRoutePoints = if (isLocationBased(activityType)) {
            listOf(DEFAULT_MOCK_LATITUDE to DEFAULT_MOCK_LONGITUDE)
        } else {
            emptyList()
        }
        _snapshot.value = TrackerSnapshot(routePoints = initialRoutePoints)
        tickerJob?.cancel()
        tickerJob = trackingScope.launch {
            while (isActive) {
                val current = _snapshot.value
                val elapsed = System.currentTimeMillis() - startMs
                val durationHours = elapsed / (1000.0 * 60.0 * 60.0)
                val calories = (currentMet() * currentWeightKg * durationHours).roundToInt()
                _snapshot.value = current.copy(
                    caloriesKcal = calories,
                    elapsedMillis = elapsed
                )
                delay(1000L)
            }
        }
        if (isLocationBased(activityType)) {
            val request = LocationRequest.Builder(2000L)
                .setMinUpdateIntervalMillis(1000L)
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .build()
            locationClient.requestLocationUpdates(request, callback, null)
        }
    }

    fun stop(): TrackerSnapshot {
        locationClient.removeLocationUpdates(callback)
        tickerJob?.cancel()
        return _snapshot.value
    }

    fun needsLocation(activityType: String): Boolean = isLocationBased(activityType)

    private fun isLocationBased(activityType: String): Boolean {
        return activityType.equals("running", ignoreCase = true) ||
            activityType.equals("cycling", ignoreCase = true)
    }

    private fun currentMet(): Double {
        return when {
            currentActivityType.equals("cycling", ignoreCase = true) -> MET_CYCLING
            currentActivityType.equals("weightlifting", ignoreCase = true) -> MET_WEIGHTLIFTING
            currentActivityType.equals("yoga", ignoreCase = true) -> MET_YOGA
            currentActivityType.equals("boxing", ignoreCase = true) -> MET_BOXING
            else -> MET_RUNNING
        }
    }
}
