package com.example.petcare1.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.petcare1.R
import com.example.petcare1.SupabaseService
import com.example.petcare1.model.UserData
import com.example.petcare1.model.UserSession
import com.example.petcare1.ui.SBottomNavigationBar
import com.example.petcare1.ui.Routes
import com.example.petcare1.ui.theme.Pink80
import com.google.firebase.auth.FirebaseAuth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceProviderProfileScreen(navController: NavController) {
    var profileImageUri by remember { mutableStateOf<String?>(null) }
    var email by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("") }
    var passwordState by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val currentUserId = UserSession.uid
        if (currentUserId != null) {
            scope.launch {
                try {
                    val users = SupabaseService.client.postgrest["users"]
                        .select {
                            filter {
                                eq("userid", currentUserId)
                                eq("is_provider", true)
                            }
                        }
                        .decodeList<UserData>()

                    if (users.isNotEmpty()) {
                        val user = users[0]
                        email = user.email ?: ""
                        profileImageUri = user.imageurl
                    }
                    isLoading = false
                } catch (e: Exception) {
                    isLoading = false
                    println("Error loading provider profile: ${e.message}")
                }
            }
        } else {
            isLoading = false
        }
    }

    // تحديث الصورة من Navigation
    LaunchedEffect(navController) {
        navController.currentBackStackEntry?.savedStateHandle
            ?.getLiveData<String>("profileImage")
            ?.observeForever { uriString ->
                profileImageUri = uriString
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF0F4F8)),
                navigationIcon = {
                    IconButton(onClick = { isEditing = !isEditing }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color(0xFFFF8A80)
                        )
                    }
                }
            )
        },
        bottomBar = {
            SBottomNavigationBar(navController = navController, containerColor = Color.White)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(Color(0xFFF0F4F8)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Box {
                if (profileImageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(Uri.parse(profileImageUri)),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.service_provider_icon),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                FloatingActionButton(
                    onClick = { navController.navigate(Routes.CAMERA) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(40.dp),
                    shape = CircleShape,
                    containerColor = Color(0xFFFF8A80)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Edit Profile Picture", tint = Color.White)
                }
            }

            Text(
                text = if (isEditing) "Edit Profile" else "Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(modifier = Modifier.weight(1f)) {
                    if (isEditing) {

                        ProviderProfileFieldEditable(
                            icon = Icons.Default.AddBusiness,
                            value = serviceType,
                            onValueChange = { serviceType = it },
                            label = "Service Type"
                        )
                        ProviderProfileFieldEditable(
                            icon = Icons.Default.Lock,
                            value = passwordState,
                            onValueChange = { passwordState = it },
                            label = "New Password (optional)"
                        )
                    } else {
                        ProviderProfileInfoItem(icon = Icons.Default.AddBusiness, text = serviceType.ifBlank { "Service Type" })
                    }
                }

                if (isEditing) {
                    Button(
                        onClick = {
                            val currentUserId = UserSession.uid
                            if (currentUserId != null) {
                                isSaving = true
                                scope.launch {
                                    try {
                                        val updateData = buildJsonObject {
                                            if (profileImageUri != null) {
                                                put("imageurl", profileImageUri)
                                            }
                                        }

                                        SupabaseService.client.postgrest["Users"].update(updateData) {
                                            filter {
                                                eq("userid", currentUserId)
                                            }
                                        }

                                        if (passwordState.length >= 6) {
                                            FirebaseAuth.getInstance().currentUser?.updatePassword(passwordState)
                                        }

                                        isSaving = false
                                        isEditing = false
                                    } catch (e: Exception) {
                                        isSaving = false
                                        println("Error updating provider profile: ${e.message}")
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "Save Changes",
                                color = Color.White,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Button(
                onClick = {
                    UserSession.clear()
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Pink80)
            ) {
                Text(
                    text = "Sign Out",
                    color = Color.White,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ProviderProfileInfoItem(icon: ImageVector, text: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFDDEBFA),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFFF8A80),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = text, fontSize = 16.sp, color = Color.DarkGray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderProfileFieldEditable(
    icon: ImageVector,
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        leadingIcon = { Icon(icon, contentDescription = null, tint = Color(0xFFFF8A80)) },
        label = { Text(label) },
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = Color.Black),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFFF8A80),
            unfocusedBorderColor = Color(0xFFDDEBFA),
            cursorColor = Color(0xFFFF8A80),
            focusedContainerColor = Color(0xFFDDEBFA),
            unfocusedContainerColor = Color(0xFFDDEBFA)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 6.dp)
            .background(Color(0xFFDDEBFA), shape = RoundedCornerShape(25.dp))
    )
}