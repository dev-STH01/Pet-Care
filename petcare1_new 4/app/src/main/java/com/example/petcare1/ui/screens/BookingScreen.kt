package com.example.petcare1.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.R
import com.example.petcare1.SupabaseService
import com.example.petcare1.model.UserSession
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Serializable
data class BookingData(
    val id: String? = null,
    val userid: String,
    val serviceid: String,
    val servicename: String,
    val petid: String,
    val petname: String,
    val booking_date: String,
    val status: String = "pending",
    val created_at: String? = null
)

data class DisplayBooking(
    val id: String,
    val petName: String,
    val serviceName: String,
    val dateTime: String,
    val status: String,
    val bookingDate: Calendar
)

@Composable
fun BookingsScreen(navController: NavController, modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(0) }
    var bookings by remember { mutableStateOf<List<DisplayBooking>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val currentUserId = UserSession.uid
        if (currentUserId == null) {
            errorMessage = "User not logged in"
            isLoading = false
            return@LaunchedEffect
        }

        scope.launch(Dispatchers.IO) {
            try {
                val result = SupabaseService.client.postgrest["Bookings"]
                    .select {
                        filter {
                            eq("userid", currentUserId)
                        }
                    }
                    .decodeList<BookingData>()

                val displayBookings = result.map { booking ->
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                    val date = try {
                        dateFormat.parse(booking.booking_date) ?: Calendar.getInstance().time
                    } catch (e: Exception) {
                        Calendar.getInstance().time
                    }
                    val calendar = Calendar.getInstance().apply { time = date }

                    DisplayBooking(
                        id = booking.id ?: "",
                        petName = booking.petname,
                        serviceName = booking.servicename,
                        dateTime = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault()).format(date),
                        status = booking.status.replaceFirstChar { it.uppercase() },
                        bookingDate = calendar
                    )
                }

                withContext(Dispatchers.Main) {
                    bookings = displayBookings.sortedByDescending { it.bookingDate.timeInMillis }
                    isLoading = false
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage = "Error loading bookings: ${e.message}"
                    isLoading = false
                }
                println("Error fetching bookings: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    val startOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val (currentBookings, previousBookings) = bookings.partition {
        !it.bookingDate.before(startOfToday)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TabButtons(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color.Red
                    )
                }
            }

            else -> {
                val bookingsToShow = if (selectedTab == 0) currentBookings else previousBookings

                if (bookingsToShow.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (selectedTab == 0)
                                "You have no current bookings."
                            else
                                "You have no previous bookings."
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(bookingsToShow) { index, booking ->
                            val cardColor = if (index % 2 == 0) Color(0xFFFFD6E8) else Color(0xFFCFE8FF)
                            BookingCard(booking, cardColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TabButtons(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { onTabSelected(0) },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedTab == 0) Color(0xFFFFB6C1) else Color(0xFFE8E8E8)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "My Current Bookings",
                color = if (selectedTab == 0) Color.White else Color.Black,
                fontSize = 12.sp
            )
        }

        Button(
            onClick = { onTabSelected(1) },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedTab == 1) Color(0xFFFFB6C1) else Color(0xFFE8E8E8)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "My Previous Bookings",
                color = if (selectedTab == 1) Color.White else Color.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BookingCard(booking: DisplayBooking, cardColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Pet image",
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Pet Name: ${booking.petName}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Service: ${booking.serviceName}",
                    fontSize = 13.sp,
                    color = Color.Black
                )
                Text(
                    text = "Date and Time: ${booking.dateTime}",
                    fontSize = 13.sp,
                    color = Color.Black
                )
                Text(
                    text = "Status: ${booking.status}",
                    fontSize = 13.sp,
                    color = Color.Black
                )
            }
        }
    }
}