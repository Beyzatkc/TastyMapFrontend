package org.beem.tastymap.map

import org.w3c.dom.HTMLElement
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.JsName
import kotlin.js.Promise

@OptIn(ExperimentalWasmJsInterop::class)
@JsName("TastyMapBridge")
external object TastyMapBridge {
    val isMapLibreLoaded: Boolean

    fun loadMapLibreSdk(): Promise<JsAny?>
    fun setTheme(isDark: Boolean, textColor: String, haloColor: String, haloWidth: Double)
    fun initializeMap(container: HTMLElement, mapUrl: String): Promise<JsAny?>
    fun destroyMap()
    fun resize()

    fun jumpTo(lat: Double, lng: Double, zoom: Double)
    fun flyTo(lat: Double, lng: Double, zoom: Double)
    fun updateGeoJson(sourceId: String, data: String)
    fun updateUserMarker(lat: Double, lng: Double, bearing: Float)

    fun drawRoute(mainJson: String, startJson: String, endJson: String, targetPlaceId: String)
    fun clearRoute()
    fun showSelectedPin(placeId: String, lat: Double, lng: Double)
    fun clearSelectedPin()

    fun onMarkerClick(layerId: String, callback: (String) -> Unit)
    fun setOnCameraIdleListener(callback: (Double, Double, Double) -> Unit)
    fun setOnZoomChangedListener(callback: () -> Unit)
    fun setOnMapClickListener(callback: () -> Unit)
}