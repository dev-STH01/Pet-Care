package com.example.petcare1.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Money
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.petcare1.model.ServiceItem
import com.example.petcare1.ui.Routes
import com.example.petcare1.ui.SBottomNavigationBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddServiceScreen(navController: NavController, modifier: Modifier = Modifier, viewModel: AddServiceViewModel = viewModel()) {
    val services = viewModel.services
    var showDialog by remember { mutableStateOf(false) }
    var editingService by remember { mutableStateOf<ServiceItem?>(null) }


    LaunchedEffect(
        navController.currentBackStackEntry?.savedStateHandle?.get<String>("picked_location_name")
    ) {
        val picked = navController.currentBackStackEntry?.savedStateHandle?.get<String>("picked_location_name")
        if (picked != null) {
            showDialog = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Services") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF0F4F8))
            )
        },
        bottomBar = { SBottomNavigationBar(navController) }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                itemsIndexed(services) { index, service ->
                    ServiceCard(
                        service = service,
                        index = index,
                        onEdit = {
                            editingService = service
                            showDialog = true
                        },
                        onDelete = { viewModel.deleteService(service) }
                    )
                }
            }

            Button(
                onClick = {
                    editingService = null
                    showDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0F7FA)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Service")
            }
        }
    }

    if (showDialog) {
        AddServiceDialog(
            navController = navController,
            existingService = editingService,
            onDismiss = {
                showDialog = false
                editingService = null
            },
            onServiceSaved = { service ->
                if (service.id.isBlank()) {
                    viewModel.addService(service) {
                        showDialog = false
                        editingService = null
                    }
                } else {
                    viewModel.updateService(service) {
                        showDialog = false
                        editingService = null
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddServiceDialog(
    navController: NavController,
    existingService: ServiceItem? = null,
    onDismiss: () -> Unit,
    onServiceSaved: (ServiceItem) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(existingService?.name ?: "") }
    var description by rememberSaveable { mutableStateOf(existingService?.description ?: "") }
    var price by rememberSaveable { mutableStateOf(existingService?.price ?: "") }
    var location by rememberSaveable { mutableStateOf(existingService?.location ?: "") }
    var latitude by rememberSaveable { mutableStateOf(existingService?.latitude) }
    var longitude by rememberSaveable { mutableStateOf(existingService?.longitude) }
    var imageUri by rememberSaveable { mutableStateOf(existingService?.imageUri) }

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

    val pickedLat by savedStateHandle?.getStateFlow("picked_lat", latitude ?: 0.0)
        ?.collectAsStateWithLifecycle()
        ?: rememberSaveable { mutableStateOf(latitude ?: 0.0) }

    val pickedLon by savedStateHandle?.getStateFlow("picked_lon", longitude ?: 0.0)
        ?.collectAsStateWithLifecycle()
        ?: rememberSaveable { mutableStateOf(longitude ?: 0.0) }

    val pickedLocationName by savedStateHandle?.getStateFlow("picked_location_name", location)
        ?.collectAsStateWithLifecycle()
        ?: rememberSaveable { mutableStateOf(location) }

    LaunchedEffect(pickedLocationName) {
        if (!pickedLocationName.isNullOrBlank()) {


            location = pickedLocationName
            latitude = pickedLat
            longitude = pickedLon


            savedStateHandle?.set("picked_location_name", null)
            savedStateHandle?.set("picked_lat", null)
            savedStateHandle?.set("picked_lon", null)
        }
    }


    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        imageUri = it
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Service", fontSize = 20.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name") })

                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })

                OutlinedTextField(
                    value = price,
                    onValueChange = { newValue ->
                        if (newValue.matches(Regex("^\\d*\\.?\\d*\$"))) price = newValue
                    },
                    label = { Text("Price") },
                    leadingIcon = { Icon(Icons.Default.Money, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                )

                Button(
                    onClick = { navController.navigate(Routes.PICK_LOCATION) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCFE8FF))
                ) { Text("Pick Location From Map", color = Color.Black) }

                Button(
                    onClick = { launcher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF644E9E))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Add Image")
                }

                imageUri?.let {
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = null,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && description.isNotBlank() && price.isNotBlank() && location.isNotBlank()) {

                        onServiceSaved(
                            ServiceItem(
                                id = existingService?.id ?: "",
                                providerId = existingService?.providerId ?: "",
                                name = name,
                                description = description,
                                price = price,
                                location = location,
                                latitude = latitude,
                                longitude = longitude,
                                imageUri = imageUri
                            )
                        )

                        onDismiss()
                    }
                }
            ) {
                Text(if (existingService == null) "Add" else "Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ServiceCard(
    service: ServiceItem,
    index: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val bgColor = if (index % 2 == 0) Color(0xFFE0F7FA) else Color(0xFFFFE0E0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            service.imageUri?.let {
                Image(
                    painter = rememberAsyncImagePainter(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } ?: Box(
                Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.Gray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Build, contentDescription = null, tint = Color.White)
            }

            Column(Modifier.weight(1f)) {
                Text("• Name: ${service.name}", fontWeight = FontWeight.Bold)
                Text("• Description: ${service.description}")
                Text("• Price: ${service.price}")
                Text("• Location: ${service.location}")
            }

            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Delete", color = Color.Red) }
            }
        }
    }
}
