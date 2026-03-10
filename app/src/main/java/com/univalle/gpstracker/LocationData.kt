package com.univalle.gpstracker

data class LocationData(
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null,
    val speed: Float? = null,
    val altitude: Double? = null
)

data class ApiResponse(
    val success: Boolean,
    val data: LocationData? = null,
    val error: String? = null
)