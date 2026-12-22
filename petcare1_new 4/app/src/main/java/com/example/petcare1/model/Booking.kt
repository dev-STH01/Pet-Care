package com.example.petcare1.model

import kotlinx.serialization.Serializable

// Booking data for Supabase
@Serializable
data class BookingData(
    val id: String? = null,
    val userid: String,
    val serviceid: String,
    val servicename: String,
    val petid: String,
    val petname: String,
    val booking_date: String, // ISO format: "2025-01-15T10:00:00Z"
    val status: String = "pending",
    val created_at: String? = null
)

// Pet data for Supabase
@Serializable
data class PetData(
    val id: String? = null,
    val name: String,
    val type: String? = null,
    val age: Int? = null,
    val ownerid: String,
    val imageurl: String? = null
)

// Service data for Supabase (already exists in ServiceItem but adding for clarity)
@Serializable
data class ServiceData(
    val id: String? = null,
    val name: String,
    val description: String? = null,
    val price: String? = null,
    val image_url: String? = null
)