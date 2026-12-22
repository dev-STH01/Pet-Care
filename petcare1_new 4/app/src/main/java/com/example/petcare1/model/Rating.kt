package com.example.petcare1.model

import com.google.firebase.Timestamp

data class Rating(
    val id: String = "",
    val rating: Int = 0,
    val reviewText: String = "",
    val tags: List<String> = emptyList(),
    val userName: String = "",
    val userId: String = "",
    val providerId: String = "",
    val timestamp: Timestamp? = null
)