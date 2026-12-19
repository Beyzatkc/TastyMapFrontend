package org.beem.tastymap.map

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.beem.tastymap.data.model.LocationData
import org.beem.tastymap.map.cache.MapStyleCacheManager
import org.beem.tastymap.map.mapstylelayers.setupRestaurantLayer
import org.beem.tastymap.map.mapstylelayers.setupUserLocationLayer
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.map_center_on_user

@Composable
actual fun TastyMapComponent(
    modifier: Modifier,
    mapUrl: String,
    userLocation: LocationData,
    state: TastyMapState,
    isVisible: Boolean,
    onFabClicked: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val styleCacheManager: MapStyleCacheManager = koinInject()
    val customColors = LocalCustomColors.current

    var resolvedStyleJson by remember(mapUrl) { mutableStateOf<String?>(null) }
    var styleFetchFailed by remember(mapUrl) { mutableStateOf(false) }

    LaunchedEffect(mapUrl) {
        styleCacheManager.getStyleJson(mapUrl)
            .onSuccess { json -> resolvedStyleJson = json }
            .onFailure { styleFetchFailed = true }
    }

    val mapView = remember {
        val options = MapLibreMapOptions.createFromAttributes(context).apply {
            textureMode(true)
        }
        MapView(context, options)
    }

    //val mapView = remember { MapView(context) }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            state.controller = null
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    Box(modifier = modifier) {
        if (resolvedStyleJson != null || styleFetchFailed) {
            AndroidView(
                factory = {
                    mapView.apply {
                        getMapAsync { mapLibreMap ->
                            mapLibreMap.setStyle(Style.Builder().fromUri(mapUrl)) { style ->
                                style.setupRestaurantLayer(context, customColors)
                                style.setupUserLocationLayer(context = context)

                                val controller = MapControllerImp(mapView, style)
                                state.controller = controller
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        FloatingActionButton(
            onClick = onFabClicked,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 16.dp)
                .size(48.dp)
                .pointerHoverIcon(PointerIcon.Hand)
                .border(1.dp, customColors.borderLight, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            containerColor = customColors.surface,
            contentColor = customColors.gourmetOrange,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = if (customColors.isDark) 2.dp else 6.dp,
                pressedElevation = 2.dp
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.NearMe,
                contentDescription = stringResource(Res.string.map_center_on_user),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

