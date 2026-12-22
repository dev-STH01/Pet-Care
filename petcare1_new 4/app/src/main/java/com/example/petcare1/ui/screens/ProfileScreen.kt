package com.example.petcare1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.petcare1.SupabaseService
import com.example.petcare1.ui.Routes
import com.google.firebase.auth.FirebaseAuth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.util.UUID

private val Pink = Color(0xFFF3AFBD)
private val LightBlue = Color(0xFFEAF7FD)

@Serializable
data class UserProfile(
    val userid: String,
    val username: String,
    val phone: String,
    val email: String? = null,
    val password: String? = null,
    val imageurl: String? = null
)

@Composable
fun ProfileScreen(navController: NavController) {

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val firebaseUser = FirebaseAuth.getInstance().currentUser
    if (firebaseUser == null) {
        navController.navigate(Routes.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
        return
    }

    val firebaseId = firebaseUser.uid
    val userUUID = UUID.nameUUIDFromBytes(firebaseId.toByteArray()).toString()

    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(firebaseUser.email ?: "") }
    var password by remember { mutableStateOf("") }
    var profileImage by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    fun loadUserProfile() {
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val users = SupabaseService.client.postgrest["Users"]
                    .select()
                    .decodeList<UserProfile>()

                val user = users.find { it.userid == userUUID }

                withContext(Dispatchers.Main) {
                    if (user != null) {
                        username = user.username
                        phone = user.phone
                        email = user.email ?: ""
                        password = user.password ?: ""
                        profileImage = user.imageurl
                        errorMessage = null
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage = "Error loading profile: ${e.message}"
                }
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(Unit) { loadUserProfile() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(85.dp)
                .background(LightBlue),
            contentAlignment = Alignment.TopStart
        ) {
            Icon(
                Icons.Default.Menu,
                contentDescription = "Menu",
                tint = Pink,
                modifier = Modifier.padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // الحقول القابلة للتحرير
        ProfileFieldEditable(Icons.Default.Person, username, { username = it }, "Username")
        ProfileFieldEditable(Icons.Default.Email, email, { email = it }, "Email")
        ProfileFieldEditable(Icons.Default.Lock, password, { password = it }, "Password")

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                isLoading = true
                coroutineScope.launch(Dispatchers.IO) {
                    try {
                        val users = SupabaseService.client.postgrest["Users"]
                            .select()
                            .decodeList<UserProfile>()

                        val existingUser = users.find { it.userid == userUUID }

                        if (existingUser == null) {
                            SupabaseService.client.postgrest["Users"].insert(
                                UserProfile(
                                    userid = userUUID,
                                    username = username,
                                    phone = phone,
                                    email = email,
                                    password = password,
                                    imageurl = profileImage
                                )
                            )
                        } else {
                            SupabaseService.client.postgrest["Users"]
                                .update(
                                    mapOf(
                                        "username" to username,
                                        "phone" to phone,
                                        "email" to email,
                                        "password" to password,
                                        "imageurl" to profileImage
                                    )
                                ) {
                                    filter { eq("userid", userUUID) }
                                }
                        }

                        withContext(Dispatchers.Main) {
                            isLoading = false
                            showDialog = false
                            Toast.makeText(context, "Profile saved!", Toast.LENGTH_SHORT).show()
                        }

                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            isLoading = false
                            errorMessage = "Error saving profile: ${e.message}"
                        }
                        e.printStackTrace()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Pink),
            shape = RoundedCornerShape(20.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
            } else {
                Text("Save", color = Color.White)
            }
        }
    }
}

@Composable
fun ProfileFieldEditable(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        leadingIcon = { Icon(icon, contentDescription = null, tint = Pink) },
        label = { Text(label) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Pink,
            unfocusedBorderColor = LightBlue,
            cursorColor = Pink,
            focusedContainerColor = LightBlue,
            unfocusedContainerColor = LightBlue
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 6.dp)
            .background(LightBlue, shape = RoundedCornerShape(25.dp))
    )
}