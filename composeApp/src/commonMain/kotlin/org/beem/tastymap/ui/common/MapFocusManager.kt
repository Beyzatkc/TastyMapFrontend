package org.beem.tastymap.ui.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.beem.tastymap.data.model.Restaurant

class MapFocusManager {
    private val _pendingRestaurant = MutableStateFlow<Restaurant?>(null)
    val pendingRestaurant: StateFlow<Restaurant?> = _pendingRestaurant.asStateFlow()

    fun requestFocus(restaurant: Restaurant) {
        _pendingRestaurant.value = restaurant
    }

    fun clear() {
        _pendingRestaurant.value = null
    }
}