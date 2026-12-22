package com.example.petcare1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.R
import com.example.petcare1.SupabaseService
import com.example.petcare1.model.PetData
import com.example.petcare1.model.UserSession
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val PinkCard = Color(0xFFFFD6E8)
private val BlueCard = Color(0xFFCFE8FF)

data class PetSimple(
    val id: String,
    val name: String,
    val type: String?,
    val age: Int?,
    val imageRes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetScreen(navController: NavController, returnAfterAdd: Boolean) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var editingPet by remember { mutableStateOf<PetSimple?>(null) }
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pets = remember { mutableStateListOf<PetSimple>() }
    val coroutineScope = rememberCoroutineScope()

    fun loadPets() {
        val currentUserId = UserSession.uid
        if (currentUserId == null) {
            errorMessage = "User not logged in"
            return
        }

        isLoading = true
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val result = SupabaseService.client.postgrest["Pets"]
                    .select {
                        filter {
                            eq("ownerid", currentUserId)
                        }
                    }
                    .decodeList<PetData>()

                withContext(Dispatchers.Main) {
                    pets.clear()
                    pets.addAll(result.map { pet ->
                        PetSimple(
                            id = pet.id ?: "",
                            name = pet.name,
                            type = pet.type,
                            age = pet.age,
                            imageRes = R.drawable.ic_launcher_foreground
                        )
                    })
                    isLoading = false
                    errorMessage = null
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isLoading = false
                    errorMessage = "Error loading pets: ${e.message}"
                }
                println("Error fetching pets: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun deletePet(petId: String) {
        coroutineScope.launch(Dispatchers.IO) {
            try {
                SupabaseService.client.postgrest["Pets"].delete {
                    filter {
                        eq("id", petId)
                    }
                }

                withContext(Dispatchers.Main) {
                    loadPets()
                    Toast.makeText(context, "Pet deleted successfully", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error deleting pet: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                println("Error deleting pet: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun updatePet(petId: String, petName: String, petType: String, petAge: String) {
        val currentUserId = UserSession.uid
        if (currentUserId == null) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        isLoading = true
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val petData = PetData(
                    name = petName,
                    type = petType.ifBlank { null },
                    age = petAge.toIntOrNull(),
                    ownerid = currentUserId
                )

                SupabaseService.client.postgrest["Pets"].update(petData) {
                    filter {
                        eq("id", petId)
                    }
                }

                withContext(Dispatchers.Main) {
                    loadPets()
                    isLoading = false
                    showDialog = false
                    editingPet = null
                    name = ""
                    type = ""
                    age = ""
                    Toast.makeText(context, "Pet updated successfully", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isLoading = false
                    Toast.makeText(context, "Error updating pet: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                println("Error updating pet: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(Unit) {
        loadPets()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Pets") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF0F4F8)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color.White)
                .padding(20.dp)
        ) {
            errorMessage?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(Color(0xFFFFCDD2))
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(12.dp),
                        color = Color(0xFFC62828)
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (pets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "No pets added yet",
                            fontSize = 18.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Add your first pet!",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(pets) { pet ->
                        val bg = if (pet.id.hashCode() % 2 == 0) BlueCard else PinkCard

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = CardDefaults.cardColors(bg),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(3.dp, BlueCard, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = pet.imageRes),
                                        contentDescription = pet.name,
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(45.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Name: ${pet.name}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        "Type: ${pet.type ?: "Unknown"}",
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        "Age: ${pet.age ?: 0}",
                                        fontSize = 13.sp
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            editingPet = pet
                                            name = pet.name
                                            type = pet.type ?: ""
                                            age = pet.age?.toString() ?: ""
                                            showDialog = true
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = Color(0xFF2196F3)
                                        )
                                    }

                                    IconButton(
                                        onClick = { deletePet(pet.id) }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFF44336)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    editingPet = null
                    name = ""
                    type = ""
                    age = ""
                    showDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3E5FC)),
                enabled = !isLoading
            ) {
                Text("Add Pet", fontSize = 16.sp, color = Color.Black)
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                editingPet = null
                name = ""
                type = ""
                age = ""
                if (returnAfterAdd) navController.popBackStack()
            },
            confirmButton = {},
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (editingPet == null) "Add New Pet" else "Edit Pet",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = {
                                showDialog = false
                                editingPet = null
                                name = ""
                                type = ""
                                age = ""
                                if (returnAfterAdd) navController.popBackStack()
                            },
                            enabled = !isLoading
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Pet Name") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PinkCard,
                            unfocusedBorderColor = PinkCard
                        )
                    )

                    OutlinedTextField(
                        value = type,
                        onValueChange = { type = it },
                        label = { Text("Pet Type") },
                        placeholder = { Text("Dog, Cat, Bird, etc.") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PinkCard,
                            unfocusedBorderColor = PinkCard
                        )
                    )

                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Pet Age") },
                        placeholder = { Text("Age in years") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PinkCard,
                            unfocusedBorderColor = PinkCard
                        )
                    )

                    Button(
                        onClick = {
                            val currentUserId = UserSession.uid
                            if (currentUserId == null) {
                                errorMessage = "User not logged in"
                                return@Button
                            }

                            if (name.isNotBlank()) {
                                if (editingPet != null) {
                                    updatePet(editingPet!!.id, name, type, age)
                                } else {
                                    isLoading = true
                                    coroutineScope.launch(Dispatchers.IO) {
                                        try {
                                            val petData = PetData(
                                                name = name,
                                                type = type.ifBlank { null },
                                                age = age.toIntOrNull(),
                                                ownerid = currentUserId
                                            )

                                            SupabaseService.client.postgrest["Pets"].insert(petData)

                                            withContext(Dispatchers.Main) {
                                                loadPets()
                                                name = ""
                                                type = ""
                                                age = ""
                                                isLoading = false
                                                showDialog = false
                                                errorMessage = null
                                                Toast.makeText(
                                                    context,
                                                    "Pet added successfully",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                errorMessage = "Error adding pet: ${e.message}"
                                                isLoading = false
                                            }
                                            println("Error inserting pet: ${e.message}")
                                            e.printStackTrace()
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(PinkCard),
                        shape = RoundedCornerShape(20.dp),
                        enabled = !isLoading && name.isNotBlank()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.Black
                            )
                        } else {
                            Text(
                                if (editingPet == null) "Save Pet" else "Update Pet",
                                color = Color.Black
                            )
                        }
                    }
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}