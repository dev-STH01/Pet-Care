package com.example.petcare1.model

import androidx.annotation.DrawableRes

data class Pet(
    val name: String,
    val age: String,
    val breed: String,
    @DrawableRes val image: Int
)