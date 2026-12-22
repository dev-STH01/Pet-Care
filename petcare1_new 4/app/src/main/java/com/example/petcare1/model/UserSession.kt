package com.example.petcare1.model

import kotlinx.serialization.Serializable

object UserSession {
    var uid: String? = null
    var isProvider: Boolean = false

    fun clear() {
        uid = null
        isProvider = false
    }
}
// Data class for Supabase Users table
@Serializable
data class UserData(
    val userid: String,
    val email: String,
    val imageurl: String? = null,
    val is_provider: Boolean
)