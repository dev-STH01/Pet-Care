package com.example.petcare1.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.R
import com.example.petcare1.ui.Routes

data class SelectionPet(
    val id: Int,
    val name: String,
    val age: String,
    val breed: String,
    val imageRes: Int,
    val backgroundColor: Color
)

@Composable
fun PetSelectionScreen(navController: NavController, serviceType: String) {
    var selectedPetId by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val pets = listOf(
        SelectionPet(1, "Max", "2 years", "Golden Retriever", R.drawable.ic_launcher_foreground, Color(0xFFE3F2FD)),
        SelectionPet(2, "Bella", "4 months", "Tuxedo", R.drawable.ic_launcher_foreground, Color(0xFFFCE4EC)),
        SelectionPet(3, "Luna", "1 year", "Siamese", R.drawable.ic_launcher_foreground, Color(0xFFE3F2FD)),
        SelectionPet(4, "Garfield", "3 years", "Persian", R.drawable.ic_launcher_foreground, Color(0xFFFCE4EC))
    )

    val filteredPets = pets.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.breed.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF5F5F5), Color.White)))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "Select your pet",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        PetSearchBar(searchQuery) { searchQuery = it }

        Spacer(modifier = Modifier.height(20.dp))

        filteredPets.forEach { pet ->
            PetCardSelection(
                pet = pet,
                isSelected = selectedPetId == pet.id,
                onClick = {
                    selectedPetId = pet.id
                    navController.navigate("${Routes.BOOKING_CONFIRM}/$serviceType")
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
        AddPetButton {
            navController.navigate("${Routes.PETS}/add_for_booking/$serviceType")
        }
    }
}

@Composable
fun PetSearchBar(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search your pets", color = Color.Gray) },
        trailingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFF48FB1),
            unfocusedBorderColor = Color(0xFFF48FB1),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        singleLine = true
    )
}

@Composable
fun PetCardSelection(pet: SelectionPet, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (isSelected) 1.02f else 1f, tween(200), label = "")
    val borderColor by animateColorAsState(if (isSelected) Color(0xFFF48FB1) else Color.Transparent, tween(200), label = "")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable { onClick() }
            .border(if (isSelected) 3.dp else 0.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = pet.backgroundColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(90.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(3.dp, if (isSelected) Color(0xFFF48FB1) else Color(0xFF81D4FA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(pet.imageRes), contentDescription = pet.name, modifier = Modifier.size(60.dp))
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("Name: ${pet.name}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Age: ${pet.age}", fontSize = 14.sp, color = Color.DarkGray)
                Text("Breed: ${pet.breed}", fontSize = 14.sp, color = Color.DarkGray)
            }

            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color(0xFFF48FB1))
            }
        }
    }
}

@Composable
fun AddPetButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3E5FC))
    ) {
        Icon(painterResource(id = android.R.drawable.ic_input_add), contentDescription = "Add", tint = Color(0xFF424242))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Add Pet", fontWeight = FontWeight.Bold, color = Color(0xFF424242))
    }
}
