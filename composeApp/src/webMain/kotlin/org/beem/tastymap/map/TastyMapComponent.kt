package org.beem.tastymap.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.WebElementView
import kotlinx.browser.document
import org.beem.tastymap.core.util.log.AppLogger
import org.beem.tastymap.core.util.toCssHex
import org.beem.tastymap.data.model.LocationData
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.jetbrains.compose.resources.stringResource
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLDivElement
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.map_center_on_user

@OptIn(ExperimentalComposeUiApi::class)
@Composable
actual fun TastyMapComponent(
    modifier: Modifier,
    mapUrl: String,
    userLocation: LocationData,
    state: TastyMapState,
    isVisible: Boolean,
    onFabClicked: () -> Unit
) {
    val customColors = LocalCustomColors.current
    val centerLabel = stringResource(Res.string.map_center_on_user)
    val latestOnFabClicked = rememberUpdatedState(onFabClicked)

    val mapContainerId = remember { "tastymap-web-canvas" }
    val fabId = remember { "tastymap-web-center-fab" }
    val controller = remember { WebMapController() }

    var mapElement by remember { mutableStateOf<HTMLDivElement?>(null) }

    val labelTextColor = if (customColors.isDark) {
        customColors.textPrimary
    } else {
        customColors.navy
    }

    LaunchedEffect(mapUrl, mapElement) {
        val container = mapElement ?: return@LaunchedEffect
        controller.init(container, mapUrl)
            .onSuccess {
                state.controller = controller
                AppLogger.d("WebMapComponent", "MapLibre GL JS başarıyla başlatıldı.")
            }
            .onFailure { error ->
                AppLogger.e("WebMapComponent", "Harita başlatılamadı: ${error.message}", error)
            }
    }

    LaunchedEffect(customColors.isDark, labelTextColor, customColors.backgroundBlue) {
        TastyMapBridge.setTheme(
            isDark = customColors.isDark,
            textColor = labelTextColor.toCssHex(),
            haloColor = customColors.backgroundBlue.toCssHex(),
            haloWidth = if (customColors.isDark) 2.0 else 1.75
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            state.controller = null
            controller.destroy()
        }
    }

    WebElementView(
        factory = {
            val wrapper = (document.createElement("div") as HTMLDivElement).apply {
                style.position = "relative"
                style.width = "100%"
                style.height = "100%"
                style.overflowX = "hidden"
                style.overflowY = "hidden"
            }

            val mapDiv = (document.createElement("div") as HTMLDivElement).apply {
                id = mapContainerId
                style.width = "100%"
                style.height = "100%"
            }

            val fabButton = (document.createElement("button") as HTMLButtonElement).apply {
                id = fabId
                type = "button"
                title = centerLabel
                setAttribute("aria-label", centerLabel)
                innerHTML = """
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M21 3L3 10.53v.98l6.84 2.65L12.48 21h.98L21 3z"/>
                    </svg>
                """.trimIndent()
                style.apply {
                    position = "absolute"
                    right = "16px"
                    bottom = "24px"
                    zIndex = "10"
                    width = "48px"
                    height = "48px"
                    borderRadius = "16px"
                    display = "flex"
                    alignItems = "center"
                    justifyContent = "center"
                    cursor = "pointer"
                    outline = "none"
                }
                onclick = { latestOnFabClicked.value.invoke() }
            }

            wrapper.appendChild(mapDiv)
            wrapper.appendChild(fabButton)
            mapElement = mapDiv
            wrapper
        },
        modifier = modifier.fillMaxSize(),
        update = { wrapper ->
            val fab = wrapper.querySelector("#$fabId") as? HTMLButtonElement
            fab?.apply {
                title = centerLabel
                setAttribute("aria-label", centerLabel)
                style.backgroundColor = customColors.surface.toCssHex()
                style.color = customColors.gourmetOrange.toCssHex()
                style.border = "1px solid ${customColors.borderLight.toCssHex()}"
                style.boxShadow = if (customColors.isDark) {
                    "0 2px 6px rgba(0,0,0,0.45)"
                } else {
                    "0 4px 12px rgba(0,0,0,0.15)"
                }
            }
            wrapper.style.visibility = if (isVisible) "visible" else "hidden"
            wrapper.style.setProperty("pointer-events", if (isVisible) "auto" else "none")

            controller.resize()
        }
    )
}