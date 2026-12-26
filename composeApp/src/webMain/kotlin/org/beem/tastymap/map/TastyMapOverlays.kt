package org.beem.tastymap.map

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsName

@OptIn(ExperimentalWasmJsInterop::class)
@JsName("TastyMapOverlays")
external object TastyMapOverlays {
    fun showCompactPreview(
        name: String,
        category: String,
        address: String,
        lat: Double,
        lng: Double,
        onDismiss: () -> Unit
    )

    fun hideCompactPreview()

    fun updateSearchChip(
        stateName: String,
        label: String,
        onClick: () -> Unit
    )


    fun hideSearchChip()
}