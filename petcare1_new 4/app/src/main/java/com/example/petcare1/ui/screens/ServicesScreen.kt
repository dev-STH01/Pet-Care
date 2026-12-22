package com.example.petcare1.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.R
import com.example.petcare1.ui.Routes

@Composable
fun ServicesScreen(navController: NavController) {
    var search by remember { mutableStateOf("") }
    val services = listOf("Grooming", "Vet Clinic", "Pet Boarding", "Pet Walking")
    val filteredServices = services.filter { it.contains(search, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SearchBar(search, onSearchChange = { search = it })

        //map button
        Button(
            onClick = { navController.navigate(Routes.MAP_SERVICES) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCFE8FF))
        ) {
            Text("View Services on Map", color = Color.Black)
        }

        ServicesGrid(filteredServices, navController)

    }
}

@Composable
fun SearchBar(search: String, onSearchChange: (String) -> Unit) {
    OutlinedTextField(
        value = search,
        onValueChange = onSearchChange,
        placeholder = { Text("Your Services", color = Color.Gray) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.Gray
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(25.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFF3AFBD),
            focusedBorderColor = Color(0xFFF3AFBD)
        )
    )
}

@Composable
fun ServicesGrid(serviceList: List<String>, navController: NavController) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if ("Grooming" in serviceList) {
                ServiceCard(
                    imageResId = R.drawable.ic_launcher_foreground,
                    title = "Grooming",
                    modifier = Modifier.weight(1f)
                ) { navController.navigate("${Routes.PLACES}/grooming") }
            }

            if ("Vet Clinic" in serviceList) {
                ServiceCard(
                    imageResId = R.drawable.ic_launcher_foreground,
                    title = "Vet Clinic",
                    modifier = Modifier.weight(1f)
                ) { navController.navigate("${Routes.PLACES}/vet") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if ("Pet Boarding" in serviceList) {
                ServiceCard(
                    imageResId = R.drawable.ic_launcher_foreground,
                    title = "Pet Boarding",
                    modifier = Modifier.weight(1f)
                ) { navController.navigate("${Routes.PLACES}/boarding") }
            }

            if ("Pet Walking" in serviceList) {
                ServiceCard(
                    imageResId = R.drawable.ic_launcher_foreground,
                    title = "Pet Walking",
                    modifier = Modifier.weight(1f)
                ) { navController.navigate("${Routes.PLACES}/walking") }
            }
        }
    }
}

@Composable
fun ServiceCard(imageResId: Int, title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color(0xC8FDA0B9)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = title,
                modifier = Modifier.size(50.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4A4A4A)
            )
        }
    }
}