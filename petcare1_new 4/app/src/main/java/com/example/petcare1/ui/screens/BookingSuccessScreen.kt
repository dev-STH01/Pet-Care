package com.example.petcare1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.ui.Routes

@Composable
fun BookingSuccessScreen(navController: NavController) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {

            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(100.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Booking Confirmed!",
                fontSize = 28.sp,
                color = Color.Black
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Your booking has been successfully added",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = { navController.navigate(Routes.BOOKINGS) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(Color(0xFFFFC9D9))
            ) {
                Text("View My Bookings", color = Color.White)
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { navController.navigate("rating") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(Color(0xFFB3E5FC))
            ) {
                Text("Rate This Service", color = Color.Black)
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.navigate(Routes.HOME) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.Black)
            ) {
                Text("Back to Home")
            }
        }
    }

    println("Success Screen Loaded!")
}