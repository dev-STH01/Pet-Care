package com.example.petcare1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.SupabaseService
import com.example.petcare1.model.BookingData
import com.example.petcare1.model.PetData
import com.example.petcare1.model.UserSession
import com.example.petcare1.ui.Routes
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Pink = Color(0xFFFFD6E8)
private val Blue = Color(0xFFCFE8FF)
private val LightPink = Color(0xFFFFB6C1)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmScreen(navController: NavController, serviceType: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val availableTimes = listOf("10:00 AM", "12:00 PM", "03:00 PM", "06:00 PM")

    var selectedDate by remember { mutableStateOf<Calendar?>(null) }
    var selectedTime by remember { mutableStateOf<String?>(null) }
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var isSubmitting by remember { mutableStateOf(false) }

    val selectedPetId = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<String>("selected_pet_id")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Confirm your booking",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Service: $serviceType",
            fontSize = 16.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // DATE CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Select Date",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                CalendarView(
                    currentMonth = currentMonth,
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it },
                    onMonthChanged = { currentMonth = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // TIME CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Select Time",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                var expandTime by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandTime,
                    onExpandedChange = { expandTime = it }
                ) {
                    OutlinedTextField(
                        value = selectedTime ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Choose a time") },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Blue,
                            unfocusedBorderColor = Blue
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandTime,
                        onDismissRequest = { expandTime = false }
                    ) {
                        availableTimes.forEach { time ->
                            DropdownMenuItem(
                                text = { Text(time) },
                                onClick = {
                                    selectedTime = time
                                    expandTime = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SUMMARY
        if (selectedDate != null || selectedTime != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Pink),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Your Selection:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    selectedDate?.let {
                        val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
                        Text(
                            text = "Date: ${dateFormat.format(it.time)}",
                            fontSize = 13.sp
                        )
                    }
                    selectedTime?.let {
                        Text(
                            text = "Time: $it",
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // CONFIRM BUTTON
        Button(
            onClick = {
                if (selectedDate == null || selectedTime == null) {
                    Toast.makeText(context, "Please select date and time", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val currentUserId = UserSession.uid
                if (currentUserId == null) {
                    Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (selectedPetId == null) {
                    Toast.makeText(context, "No pet selected", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                isSubmitting = true

                val bookingDate = selectedDate!!.clone() as Calendar

                val timeParts = selectedTime!!.split(" ")
                val hourMin = timeParts[0].split(":")
                var hour = hourMin[0].toInt()
                val minute = hourMin[1].toInt()

                if (timeParts[1] == "PM" && hour != 12) hour += 12
                else if (timeParts[1] == "AM" && hour == 12) hour = 0

                bookingDate.set(Calendar.HOUR_OF_DAY, hour)
                bookingDate.set(Calendar.MINUTE, minute)
                bookingDate.set(Calendar.SECOND, 0)

                // ISO format
                val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                val bookingDateString = isoFormat.format(bookingDate.time)

                scope.launch(Dispatchers.IO) {
                    try {
                        val pet = SupabaseService.client.postgrest["Pets"]
                            .select {
                                filter {
                                    eq("id", selectedPetId)
                                }
                            }
                            .decodeSingle<PetData>()

                        SupabaseService.client.postgrest["Bookings"].insert(
                            BookingData(
                                userid = currentUserId,
                                serviceid = "service_${serviceType.replace(" ", "_")}",
                                servicename = serviceType,
                                petid = selectedPetId,
                                petname = pet.name,
                                booking_date = bookingDateString,
                                status = "pending"
                            )
                        )

                        withContext(Dispatchers.Main) {
                            isSubmitting = false
                            Toast.makeText(context, "Booking confirmed successfully!", Toast.LENGTH_LONG).show()
                            navController.navigate("booking_success") {
                                popUpTo(Routes.HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            isSubmitting = false
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            println("Booking error: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = LightPink),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !isSubmitting
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White
                )
            } else {
                Text("Confirm Booking", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun CalendarView(
    currentMonth: Calendar,
    selectedDate: Calendar?,
    onDateSelected: (Calendar) -> Unit,
    onMonthChanged: (Calendar) -> Unit
) {
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val today = Calendar.getInstance()

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                val newMonth = currentMonth.clone() as Calendar
                newMonth.add(Calendar.MONTH, -1)
                onMonthChanged(newMonth)
            }) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Previous Month")
            }

            Text(
                text = monthFormat.format(currentMonth.time),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = {
                val newMonth = currentMonth.clone() as Calendar
                newMonth.add(Calendar.MONTH, 1)
                onMonthChanged(newMonth)
            }) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next Month")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val daysInMonth = getDaysInMonth(currentMonth)

        FlowRow(
            maxItemsInEachRow = 7,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            daysInMonth.forEach { day ->
                if (day != null) {
                    DayCell(
                        day = day,
                        isSelected = selectedDate?.let {
                            it.get(Calendar.YEAR) == day.get(Calendar.YEAR) &&
                                    it.get(Calendar.MONTH) == day.get(Calendar.MONTH) &&
                                    it.get(Calendar.DAY_OF_MONTH) == day.get(Calendar.DAY_OF_MONTH)
                        } ?: false,
                        isToday = today.get(Calendar.YEAR) == day.get(Calendar.YEAR) &&
                                today.get(Calendar.MONTH) == day.get(Calendar.MONTH) &&
                                today.get(Calendar.DAY_OF_MONTH) == day.get(Calendar.DAY_OF_MONTH),
                        isPast = day.before(today),
                        onClick = {
                            if (!day.before(today) && !isWeekend(day))
                                onDateSelected(day)
                        }
                    )
                } else {
                    Spacer(modifier = Modifier.size(40.dp))
                }
            }
        }
    }
}

fun isWeekend(day: Calendar): Boolean {
    val dow = day.get(Calendar.DAY_OF_WEEK)
    return dow == Calendar.THURSDAY || dow == Calendar.FRIDAY
}

@Composable
fun DayCell(
    day: Calendar,
    isSelected: Boolean,
    isToday: Boolean,
    isPast: Boolean,
    onClick: () -> Unit
) {
    val isWeekend = isWeekend(day)
    val isDisabled = isPast || isWeekend

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                when {
                    isSelected -> LightPink
                    isToday -> Blue
                    else -> Color.Transparent
                }
            )
            .then(
                if (isToday && !isSelected) Modifier.border(1.dp, LightPink, CircleShape)
                else Modifier
            )
            .clickable(enabled = !isDisabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.get(Calendar.DAY_OF_MONTH).toString(),
            fontSize = 14.sp,
            color = when {
                isDisabled -> Color.LightGray
                isSelected -> Color.White
                else -> Color.Black
            },
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
        )
    }
}

fun getDaysInMonth(month: Calendar): List<Calendar?> {
    val days = mutableListOf<Calendar?>()
    val calendar = month.clone() as Calendar

    calendar.set(Calendar.DAY_OF_MONTH, 1)

    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1

    repeat(firstDayOfWeek) {
        days.add(null)
    }

    val maxDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (day in 1..maxDay) {
        val d = calendar.clone() as Calendar
        d.set(Calendar.DAY_OF_MONTH, day)
        days.add(d)
    }

    return days
}