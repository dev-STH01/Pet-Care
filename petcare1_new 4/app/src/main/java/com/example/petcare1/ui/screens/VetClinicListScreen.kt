package com.example.petcare1.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petcare1.R

private val PinkCard = Color(0xFFFFD6E0)
private val BlueCard = Color(0xFFD6ECFF)
private val PageBackground = Color.White

data class ClinicItem(
    val name: String,
    val services: String,
    val distance: String
)

@Composable
fun VetClinicListScreen() {
    val clinics = listOf(
        ClinicItem("Paws & Care Veterinary Clinic", "Vaccination, general check-up", "1.5 km"),
        ClinicItem("Pet Wellness Center", "Emergency care, X-ray & ultrasound, surgery", "2.3 km"),
        ClinicItem("Happy Tails Animal Clinic", "Dental cleaning, tick treatment, pet nutrition advice", "2.7 km"),
        ClinicItem("Golden Vet Clinic", "Spaying & neutering, lab tests, pharmacy for pets", "3.4 km"),
        ClinicItem("Green Paw Vet Clinic", "Lab tests, pharmacy, spaying & neutering", "3.9 km"),
        ClinicItem("BlueBerry Pet Health Center", "Lab tests, shampoo, spaying & neutering", "4.5 km")
    )

    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .padding(top = 16.dp)
    ) {
        Text(
            text = "Please select a veterinary clinic from the options below:",
            fontSize = 15.sp,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(clinics) { index, clinic ->
                val bg = if (index % 2 == 0) BlueCard else PinkCard
                val isSelected = selectedIndex == index
                ClinicCard(
                    clinic = clinic,
                    background = bg,
                    isSelected = isSelected,
                    onClick = { selectedIndex = index }
                )
            }
        }
    }
}

@Composable
private fun ClinicCard(
    clinic: ClinicItem,
    background: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()

    val scaled = if (isPressed) 0.98f else 1f
    val cardElevation = if (isPressed) 2.dp else 6.dp

    Card(
        onClick = onClick,
        interactionSource = interaction,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) background.copy(alpha = 0.92f) else background
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(
                scaleX = scaled,
                scaleY = scaled
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = clinic.name,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = clinic.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    DistanceBadge(distance = clinic.distance)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = clinic.services,
                    fontSize = 13.sp,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))
            RadioButton(
                selected = isSelected,
                onClick = onClick
            )
        }
    }
}

@Composable
private fun DistanceBadge(distance: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = distance,
            fontSize = 12.sp,
            color = Color.Black
        )
    }
}