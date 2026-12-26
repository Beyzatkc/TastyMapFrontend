package org.beem.tastymap.map

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.beem.tastymap.core.util.await
import org.beem.tastymap.core.util.log.AppLogger
import org.beem.tastymap.data.model.Restaurant
import org.w3c.dom.HTMLElement
import kotlin.js.ExperimentalWasmJsInterop

class WebMapController : MapController {

    private val jsonFormatter = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    suspend fun init(container: HTMLElement, mapUrl: String): Result<Unit> {
        return try {
            TastyMapBridge.initializeMap(container, mapUrl).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    fun destroy() {
        TastyMapBridge.destroyMap()
    }

    fun resize() {
        TastyMapBridge.resize()
    }

    override fun jumpTo(lat: Double, lng: Double, zoom: Float) {
        TastyMapBridge.jumpTo(lat, lng, zoom.toDouble())
    }

    override fun animateTo(lat: Double, lng: Double, zoom: Float?) {
        TastyMapBridge.flyTo(lat, lng, zoom?.toDouble() ?: -1.0)
    }

    override fun addMarker(lat: Double, lng: Double, title: String) {
        // GeoJSON kaynağı üzerinden yönetiliyor
    }

    override fun userMarker(lat: Double, lng: Double, title: String, bearing: Float) {
        TastyMapBridge.updateUserMarker(lat, lng, bearing)
    }

    override fun updateMapData(geoJson: String) {
        TastyMapBridge.updateGeoJson("restaurant-source", geoJson)
    }

    override fun setupRestaurantMarkerClickListener(
        onRestaurantSelected: (restaurant: Restaurant) -> Unit
    ) {
        TastyMapBridge.onMarkerClick("restaurant-layer") { jsonString ->
            AppLogger.d("WebMapController", "Restoran tıklandı: $jsonString")
            parseAndSelectRestaurant(jsonString)?.let(onRestaurantSelected)
        }
    }

    override fun drawRoute(
        mainRoute: List<List<Double>>,
        startConnector: List<List<Double>>,
        endConnector: List<List<Double>>,
        targetPlaceId: String?
    ) {
        if (mainRoute.isEmpty()) return
        TastyMapBridge.drawRoute(
            mainJson = jsonFormatter.encodeToString(mainRoute),
            startJson = jsonFormatter.encodeToString(startConnector),
            endJson = jsonFormatter.encodeToString(endConnector),
            targetPlaceId = targetPlaceId.orEmpty()
        )
    }

    override fun clearRoute() {
        TastyMapBridge.clearRoute()
    }

    override fun setOnCameraIdleListener(
        onCameraIdle: (centerLat: Double, centerLng: Double, zoom: Double) -> Unit
    ) {
        TastyMapBridge.setOnCameraIdleListener(onCameraIdle)
    }

    override fun showSelectedPin(placeId: String, lat: Double, lng: Double) {
        TastyMapBridge.showSelectedPin(placeId, lat, lng)
    }

    override fun clearSelectedPin() {
        TastyMapBridge.clearSelectedPin()
    }

    override fun setOnZoomChangedListener(onZoomChanged: () -> Unit) {
        TastyMapBridge.setOnZoomChangedListener(onZoomChanged)
    }

    override fun setOnMapClickListener(onMapClick: () -> Unit) {
        TastyMapBridge.setOnMapClickListener(onMapClick)
    }

    private fun parseAndSelectRestaurant(jsonProperties: String): Restaurant? {
        return runCatching {
            val properties = jsonFormatter.decodeFromString<JsonObject>(jsonProperties)
            Restaurant(
                id = properties["id"]?.jsonPrimitive?.content.orEmpty(),
                name = properties["name"]?.jsonPrimitive?.content.orEmpty(),
                longitude = properties["longitude"]?.jsonPrimitive?.doubleOrNull
                    ?: properties["longitude"]?.jsonPrimitive?.content?.toDoubleOrNull()
                    ?: 0.0,
                latitude = properties["latitude"]?.jsonPrimitive?.doubleOrNull
                    ?: properties["latitude"]?.jsonPrimitive?.content?.toDoubleOrNull()
                    ?: 0.0,
                rating = properties["rating"]?.jsonPrimitive?.doubleOrNull
                    ?: properties["rating"]?.jsonPrimitive?.content?.toDoubleOrNull()
                    ?: 0.0,
                status = properties["status"]?.jsonPrimitive?.content.orEmpty(),
                category = properties["category"]?.jsonPrimitive?.content.orEmpty(),
                address = properties["address"]?.jsonPrimitive?.content.orEmpty()
            )
        }.getOrNull()
    }
}