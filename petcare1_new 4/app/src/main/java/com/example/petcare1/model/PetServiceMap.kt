package com.example.petcare1.model

import org.osmdroid.util.GeoPoint

enum class ServiceType {
    GROOMING,
    VET_CLINIC,
    PET_BOARDING,
    PET_WALKING
}

data class PetServiceMap(
    val id: String,
    val name: String,
    val type: ServiceType,
    val location: GeoPoint,
    val address: String,
    val phone: String,
    val rating: Float,
    val openingHours: String,
    val description: String,
    val priceRange: String
)