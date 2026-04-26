package uk.ncc.wellfitness.domain.model

data class TrackerSnapshot(
    val distanceKm: Double = 0.0,
    val speedKmh: Double = 0.0,
    val caloriesKcal: Int = 0,
    val elapsedMillis: Long = 0L,
    val routePoints: List<Pair<Double, Double>> = emptyList()
)
