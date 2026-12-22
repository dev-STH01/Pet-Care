package com.example.petcare1.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.model.PetServiceMap
import com.example.petcare1.model.ServiceType
import com.example.petcare1.ui.Routes
import com.example.petcare1.ui.components.MapMarkerData
import com.example.petcare1.ui.components.OSMMapView
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.LocationServices
import org.osmdroid.util.GeoPoint

private val Pink = Color(0xFFFFD6E8)
private val Blue = Color(0xFFCFE8FF)

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MapServicesScreen(navController: NavController) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedService by remember { mutableStateOf<PetServiceMap?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var center by remember { mutableStateOf(GeoPoint(37.7749, -122.4194)) }

    var showGrooming by remember { mutableStateOf(true) }
    var showVet by remember { mutableStateOf(true) }
    var showBoarding by remember { mutableStateOf(true) }
    var showWalking by remember { mutableStateOf(true) }

    val allServices = remember { getSampleServices() }

    //filtered services
    val filteredServices = remember(searchQuery, showGrooming, showVet, showBoarding, showWalking) {
        allServices.filter { service ->
            val matchesSearch = searchQuery.isEmpty() ||
                    service.name.contains(searchQuery, ignoreCase = true) ||
                    service.address.contains(searchQuery, ignoreCase = true)

            val matchesType = when (service.type) {
                ServiceType.GROOMING -> showGrooming
                ServiceType.VET_CLINIC -> showVet
                ServiceType.PET_BOARDING -> showBoarding
                ServiceType.PET_WALKING -> showWalking
            }

            matchesSearch && matchesType
        }
    }

    val markers = filteredServices.map { service ->
        MapMarkerData(
            id = service.id,
            position = service.location,
            title = service.name,
            snippet = service.type.name.replace("_", " "),
            data = service
        )
    }

    //location permissions
    val locationPermissions = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(locationPermissions.allPermissionsGranted) {
        if (locationPermissions.allPermissionsGranted) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        center = GeoPoint(location.latitude, location.longitude)
                    }
                }
            } catch (e: SecurityException) {
                //handle exception
            }
        } else {
            locationPermissions.launchMultiplePermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        //map
        OSMMapView(
            modifier = Modifier.fillMaxSize(),
            initialCenter = center,
            zoom = 13.0,
            markers = markers,
            onMarkerClick = { markerData ->
                selectedService = markerData.data as? PetServiceMap
                showBottomSheet = true
            },
            enableMyLocation = locationPermissions.allPermissionsGranted
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            //back button and search
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(
                    onClick = { navController.popBackStack() },
                    containerColor = Color.White,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search services...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            //filters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipCustom("🐕 Grooming", showGrooming, modifier = Modifier.weight(1f)) { showGrooming = it }
                FilterChipCustom("🏥 Vet", showVet, modifier = Modifier.weight(1f)) { showVet = it }
                FilterChipCustom("🏠 Boarding", showBoarding, modifier = Modifier.weight(1f)) { showBoarding = it }
                FilterChipCustom("🚶 Walking", showWalking, modifier = Modifier.weight(1f)) { showWalking = it }
            }
        }

        //location
        FloatingActionButton(
            onClick = { },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .padding(bottom = if (showBottomSheet) 250.dp else 0.dp),
            containerColor = Pink
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = "My Location")
        }

        if (showBottomSheet && selectedService != null) {
            ServiceBottomSheet(
                service = selectedService!!,
                onDismiss = { showBottomSheet = false },
                onCall = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${selectedService!!.phone}"))
                    context.startActivity(intent)
                },
                onDirections = {
                    val uri = Uri.parse(
                        "geo:0,0?q=${selectedService!!.location.latitude},${selectedService!!.location.longitude}(${selectedService!!.name})"
                    )
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    context.startActivity(intent)
                },
                onBook = {
                    navController.navigate("${Routes.BOOKING_CONFIRM}/${selectedService!!.type}")
                }
            )
        }
    }
}

@Composable
fun FilterChipCustom(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onSelectedChange: (Boolean) -> Unit
) {
    FilterChip(
        modifier = modifier,
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        label = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(label, fontSize = 12.sp)
            }
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Pink,
            containerColor = Color.White
        )
    )
}

@Composable
fun ServiceBottomSheet(
    service: PetServiceMap,
    onDismiss: () -> Unit,
    onCall: () -> Unit,
    onDirections: () -> Unit,
    onBook: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            //drag handle
            Box(
                modifier = Modifier
                    .size(40.dp, 4.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), CircleShape)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = service.name,
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = service.type.name.replace("_", " "),
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            //Rating-->not finished
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⭐ ${service.rating}", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(service.priceRange, fontSize = 14.sp, color = Color(0xFF4CAF50))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row {
                Text("📍 ", fontSize = 16.sp)
                Text(service.address, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Text("📞 ", fontSize = 16.sp)
                Text(service.phone, fontSize = 14.sp, color = Blue)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Text("🕒 ", fontSize = 16.sp)
                Text(service.openingHours, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(service.description, fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(20.dp))

            //action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue)
                ) {
                    Text("Call", color = Color.Black)
                }

                Button(
                    onClick = onDirections,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Pink)
                ) {
                    Text("Directions", color = Color.Black)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onBook,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text("Book Appointment", color = Color.White)
            }
        }
    }
}

//services data for Al Madinah Al Munawwarah
fun getSampleServices(): List<PetServiceMap> {
    return listOf(
        // VETERINARY CLINICS
        PetServiceMap(
            id = "vet_1",
            name = "Oasis Pets Co.",
            type = ServiceType.VET_CLINIC,
            location = GeoPoint(24.4850, 39.5980),
            address = "Shwran District, Al Madinah Al Munawwarah",
            phone = "+966 14 826 1234",
            rating = 4.5f,
            openingHours = "Sat-Thu: 9AM-9PM, Fri: 4PM-10PM",
            description = "Professional veterinary clinic offering vaccinations, general check-ups, and emergency care",
            priceRange = "$$"
        ),
        PetServiceMap(
            id = "vet_2",
            name = "Al Anaam Veterinary Clinic",
            type = ServiceType.VET_CLINIC,
            location = GeoPoint(24.4616, 39.5807),
            address = "Khalid Bin Qays Street, Al Madinah",
            phone = "+966 55 049 1847",
            rating = 4.3f,
            openingHours = "Sat-Thu: 8AM-8PM, Fri: 4PM-9PM",
            description = "Full-service veterinary clinic providing a wide range of medical services for pets.",
            priceRange = "$$$"
        ),

        // PET GROOMING
        PetServiceMap(
            id = "grooming_1",
            name = "Petz Deluxe Grooming",
            type = ServiceType.GROOMING,
            location = GeoPoint(24.4750, 39.6100),
            address = "Sultana Street, Al Madinah Al Munawwarah",
            phone = "+966 14 845 5555",
            rating = 4.8f,
            openingHours = "Mon-Sat: 10AM-8PM",
            description = "Luxury grooming services, including styling, spa treatments, and special care for sensitive skin.",
            priceRange = "$$$"
        ),
        PetServiceMap(
            id = "grooming_2",
            name = "Happy Paws Groomers",
            type = ServiceType.GROOMING,
            location = GeoPoint(24.4900, 39.6200),
            address = "Quba Road, Al Madinah Al Munawwarah",
            phone = "+966 50 123 4567",
            rating = 4.6f,
            openingHours = "Tue-Sun: 9AM-7PM",
            description = "Friendly and affordable grooming for all types of pets, from basic baths to full haircuts.",
            priceRange = "$$"
        ),

        // PET BOARDING
        PetServiceMap(
            id = "boarding_1",
            name = "Pet's Paradise Hotel",
            type = ServiceType.PET_BOARDING,
            location = GeoPoint(24.5000, 39.5900),
            address = "Airport Road, Al Madinah Al Munawwarah",
            phone = "+966 14 848 8888",
            rating = 4.9f,
            openingHours = "24/7",
            description = "A five-star hotel for your pets, with spacious rooms, play areas, and 24/7 supervision.",
            priceRange = "$$$$"
        ),
        PetServiceMap(
            id = "boarding_2",
            name = "The Kennel Club",
            type = ServiceType.PET_BOARDING,
            location = GeoPoint(24.4500, 39.5700),
            address = "Al Hijra Road, Al Madinah Al Munawwarah",
            phone = "+966 53 987 6543",
            rating = 4.4f,
            openingHours = "Sat-Thu: 8AM-10PM",
            description = "Comfortable and safe boarding with daily walks and playtime. Long-term stays available.",
            priceRange = "$$"
        ),

        // PET WALKING
        PetServiceMap(
            id = "walking_1",
            name = "Madinah Pet Walkers",
            type = ServiceType.PET_WALKING,
            location = GeoPoint(24.4800, 39.6050),
            address = "Service covers most of Al Madinah city",
            phone = "+966 58 111 2222",
            rating = 4.7f,
            openingHours = "Mon-Sun: 7AM-9PM",
            description = "Reliable and experienced dog walkers available for daily walks, either solo or in groups.",
            priceRange = "$"
        )
    )
}
