package com.example.petcare1.model

import android.net.Uri

data class ServiceItem(
    val id: String = "",
    val providerId: String = "",
    val name: String = "",
    val description: String = "",
    val price: String = "",
    val location: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val imageUri: Uri? = null
)
