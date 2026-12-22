package com.example.petcare1.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.collections.filter
import kotlin.collections.forEachIndexed
import kotlin.collections.map
import com.example.petcare1.R
data class ProviderBooking(
    val petName: String,
    val petImageResId: Int,
    val service: String,
    val customerName: String,
    val dateTime: String,
    var status: BookingStatus = BookingStatus.PENDING
)

enum class BookingStatus {
    PENDING, ACCEPTED, REJECTED
}

@Composable
fun ServiceProviderBookingsScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    var bookings by remember {
        mutableStateOf(
            listOf(
                ProviderBooking(
                    "Max",
                    R.drawable.ic_launcher_foreground,
                    "Vet Clinic",
                    "John Doe",
                    "25-10-2025 10:00AM"
                ),
                ProviderBooking(
                    "Luna",
                    R.drawable.ic_launcher_foreground,
                    "Grooming",
                    "Alice Smith",
                    "19-12-2025 12:00PM"
                ),
                ProviderBooking(
                    "Buddy",
                    R.drawable.ic_launcher_foreground,
                    "Vaccination",
                    "Bob Brown",
                    "15-09-2025 09:00AM",
                    BookingStatus.ACCEPTED
                ),
                ProviderBooking(
                    "Charlie",
                    R.drawable.ic_launcher_foreground,
                    "Training",
                    "Mary Johnson",
                    "10-08-2025 11:00AM",
                    BookingStatus.REJECTED
                )
            )
        )
    }
    var selectedBooking by remember { mutableStateOf<ProviderBooking?>(null) }
    var showDetailsDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Pending", "Accept", "Reject")
            tabs.forEachIndexed { index, title ->
                Button(
                    onClick = { selectedTab = index },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == index) Color(0xFFFFB6C1) else Color(0xFFE8E8E8)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(title, color = if (selectedTab == index) Color.White else Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        val bookingsToShow = when (selectedTab) {
            0 -> bookings.filter { it.status == BookingStatus.PENDING }
            1 -> bookings.filter { it.status == BookingStatus.ACCEPTED }
            else -> bookings.filter { it.status == BookingStatus.REJECTED }
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(bookingsToShow) { booking ->
                ProviderBookingCard(
                    booking = booking,
                    onAccept = { bookings = bookings.map { if (it == booking) it.copy(status = BookingStatus.ACCEPTED) else it } },
                    onReject = { bookings = bookings.map { if (it == booking) it.copy(status = BookingStatus.REJECTED) else it } },
                    onClick = { selectedBooking = booking; showDetailsDialog = true }
                )
            }
        }

        if (showDetailsDialog && selectedBooking != null) {
            AlertDialog(
                onDismissRequest = { showDetailsDialog = false },
                confirmButton = { TextButton(onClick = { showDetailsDialog = false }) { Text("Close") } },
                title = { Text("Booking Details", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Pet Name: ${selectedBooking!!.petName}", fontSize = 12.sp)
                        Text("Service: ${selectedBooking!!.service}", fontSize = 11.sp)
                        Text("Customer: ${selectedBooking!!.customerName}", fontSize = 11.sp)
                        Text("Date & Time: ${selectedBooking!!.dateTime}", fontSize = 11.sp)
                        Text("Status: ${selectedBooking!!.status.name}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    }
}

@Composable
fun ProviderBookingCard(booking: ProviderBooking, onAccept: () -> Unit, onReject: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = when (booking.status) {
            BookingStatus.PENDING -> Color(0xFFFFD6E0)
            BookingStatus.ACCEPTED -> Color(0xFFC8F7C5)
            BookingStatus.REJECTED -> Color(0xFFFFCBCB)
        })
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Image(
                painter = painterResource(id = booking.petImageResId),
                contentDescription = "Pet image",
                modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.White),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("Pet Name: ${booking.petName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Service: ${booking.service}", fontSize = 11.sp)
                Text("Customer: ${booking.customerName}", fontSize = 11.sp)
                Text("Date: ${booking.dateTime}", fontSize = 11.sp)
                Text("Status: ${booking.status.name}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            if (booking.status == BookingStatus.PENDING) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(onClick = onAccept, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA8E6A2)), shape = RoundedCornerShape(8.dp)) {
                        Text("Accept", color = Color.White, fontSize = 12.sp)
                    }
                    Button(onClick = onReject, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA5A5)), shape = RoundedCornerShape(8.dp)) {
                        Text("Reject", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
