package org.beem.tastymap.map

sealed interface PendingCameraAction {
    data class Jump(val lat: Double, val lng: Double, val zoom: Float) : PendingCameraAction
    data class Animate(val lat: Double, val lng: Double, val zoom: Float?) : PendingCameraAction
}