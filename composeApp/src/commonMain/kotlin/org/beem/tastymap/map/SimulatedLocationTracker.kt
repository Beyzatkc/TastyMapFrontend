package org.beem.tastymap.map

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.beem.tastymap.core.util.log.AppLogger
import org.beem.tastymap.data.model.LocationData
import kotlin.time.Duration.Companion.milliseconds

class SimulatedLocationTracker(
    private val startLat: Double = 37.946978,
    private val startLng: Double = 32.519940,
    private val intervalMs: Long = 2000L,
    private val stepDelta: Double = 0.0001,
    private val maxSteps: Int = 6
) : LocationTracker {

    private val _locationState = MutableStateFlow(LocationData(0.0, 0.0))
    override val locationState: StateFlow<LocationData> = _locationState.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var simulationJob: Job? = null

    override fun startTracking() {
        if (simulationJob?.isActive == true) return

        simulationJob = scope.launch {
            var step = 0
            var direction = 1 // 1: ileri (başlangıçtan uzaklaş), -1: geri (başlangıca dön)

            while (isActive) {
                val currentLat = startLat + (step * stepDelta)
                val currentLng = startLng + (step * stepDelta)
                val bearing = if (direction == 1) 45f else 225f
                val phase = if (direction == 1) "İLERİ" else "GERİ"

                AppLogger.d(
                    "LocationSimulation",
                    "[$phase adım $step/$maxSteps] Yön: $bearing° (Lat: $currentLat, Lng: $currentLng)"
                )

                _locationState.value = LocationData(
                    latitude = currentLat,
                    longitude = currentLng,
                    accuracy = 3f,
                    isAvailable = true,
                    bearing = bearing
                )

                delay(intervalMs.milliseconds)

                if (direction == 1) {
                    if (step >= maxSteps) {
                        direction = -1
                        step--
                    } else {
                        step++
                    }
                } else {
                    if (step <= 0) {
                        direction = 1
                        step++
                    } else {
                        step--
                    }
                }
            }
        }
    }

    override fun stopTracking() {
        simulationJob?.cancel()
        simulationJob = null
    }
}