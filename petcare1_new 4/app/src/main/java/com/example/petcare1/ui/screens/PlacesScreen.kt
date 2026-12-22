package com.example.petcare1.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.ui.Routes

private val PinkCard = Color(0xFFFFD6E8)
private val BlueCard = Color(0xFFCFE8FF)

data class Place(
    val name: String,
    val description: String,
    val distanceKm: Double
)

@Composable
fun PlacesScreen(navController: NavController, serviceType: String) {
    val places = when (serviceType) {
        "grooming" -> groomingPlaces()
        "vet" -> vetPlaces()
        "boarding" -> boardingPlaces()
        "walking" -> walkingPlaces()
        else -> groomingPlaces()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        }

        Text(
            text = titleFor(serviceType),
            fontSize = 22.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(places.size) { index ->
                val bg = if (index % 2 == 0) PinkCard else BlueCard
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clickable {
                            navController.navigate("${Routes.PET_SELECT}/$serviceType")
                        },
                    colors = CardDefaults.cardColors(bg)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(places[index].name, style = MaterialTheme.typography.titleMedium)
                        Text(places[index].description, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = String.format("%.1f km away", places[index].distanceKm),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

private fun titleFor(type: String): String =
    when (type) {
        "grooming" -> "Select a grooming center"
        "vet" -> "Select a vet clinic"
        "boarding" -> "Select a boarding place"
        "walking" -> "Select a walking service"
        else -> "Select a service place"
    }


//places in Al Madinah Al Munawwarah
private fun groomingPlaces() = listOf(
    Place("Paws & Claws Grooming Madinah", "Full grooming services - all breeds", 2.3),
    Place("Royal Pet Spa Madinah", "Luxury grooming with organic products", 1.8),
    Place("Fluffy Friends Salon", "Cat and small dog specialists", 3.1),
    Place("Quick Paws Mobile Grooming", "Mobile service - we come to you", 0.5),
    Place("Cat Corner Grooming", "Feline grooming experts", 2.8)
)

private fun vetPlaces() = listOf(
    Place("Oasis Pets Co.", "Professional vet clinic - Shwran District", 2.5),
    Place("Al Anaam Veterinary Clinic", "Full veterinary services", 1.2),
    Place("Madinah Animal Care Center", "24/7 emergency care available", 3.2),
    Place("Ministry Agriculture Veterinary", "Affordable government clinic", 2.0),
    Place("Al Thamad Veterinary Pharmacy", "Vet pharmacy and treatments", 4.1),
    Place("Bird & Exotic Pet Clinic", "Specialists in exotic animals", 2.7)
)

private fun boardingPlaces() = listOf(
    Place("Madinah Pet Hotel", "Premium boarding with climate control", 3.5),
    Place("Safe Paws Boarding", "Comfortable individual rooms", 1.6),
    Place("Cozy Pet Lodge Madinah", "Affordable boarding facility", 2.4),
    Place("Paradise Pet Resort", "5-star luxury resort with pool", 4.2)
)

private fun walkingPlaces() = listOf(
    Place("Happy Paws Dog Walking", "GPS tracking - flexible scheduling", 1.1),
    Place("Active Pets Walking Service", "Daily walks and pet sitting", 1.9),
    Place("Madinah Pet Adventures", "Adventure walks in parks", 2.5),
    Place("Quick Walk Pet Services", "Affordable and reliable", 1.5)
)
