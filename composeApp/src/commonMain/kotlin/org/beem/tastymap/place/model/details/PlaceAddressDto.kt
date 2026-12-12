package org.beem.tastymap.place.model.details

import kotlinx.serialization.Serializable

@Serializable
data class PlaceAddressDto(
    val countryCode: String? = null,
    val country: String? = null,
    val city: String? = null,
    val district: String? = null,
    val neighborhood: String? = null,
    val street: String? = null,
    val streetNumber: String? = null,
    val postalCode: String? = null
) {
    fun shortLocation(): String? = listOfNotNull(
        district?.takeIf { it.isNotBlank() },
        city?.takeIf { it.isNotBlank() }
    )
        .distinctBy { it.lowercase() }
        .joinToString(", ")
        .ifBlank { null }

    fun neighborhoodOrShortLocation(): String? = listOfNotNull(
        neighborhood?.takeIf { it.isNotBlank() },
        district?.takeIf { it.isNotBlank() }
    )
        .distinctBy { it.lowercase() }
        .joinToString(", ")
        .ifBlank { shortLocation() }

    override fun toString(): String {
        return buildString {
            appendLine("PlaceAddressDto {")
            appendLine("  countryCode  = $countryCode")
            appendLine("  country      = $country")
            appendLine("  city         = $city")
            appendLine("  district     = $district")
            appendLine("  neighborhood = $neighborhood")
            appendLine("  street       = $street")
            appendLine("  streetNumber = $streetNumber")
            appendLine("  postalCode   = $postalCode")
            append("}")
        }
    }
}