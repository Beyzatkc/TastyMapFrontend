package org.beem.tastymap.ui.detailsheet

sealed interface RestaurantDetailEvent {
    data object StartDirections : RestaurantDetailEvent
    data object DismissMainSheet : RestaurantDetailEvent
    data class ShowToast(val message: String) : RestaurantDetailEvent
}