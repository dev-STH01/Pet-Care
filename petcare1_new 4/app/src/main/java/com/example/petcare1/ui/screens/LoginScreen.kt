package com.example.petcare1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petcare1.R
import com.example.petcare1.SupabaseService
import com.example.petcare1.model.UserData
import com.example.petcare1.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToSignUp: () -> Unit,
    onBackToRoleSelection: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp)
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(100.dp))
            Image(
                painter = painterResource(id = R.drawable.logo1),
                contentDescription = "PetCare Logo",
                modifier = Modifier
                    .size(300.dp)
                    .padding(top = 20.dp)
                    .offset(y = (-20).dp)
            )

            Spacer(Modifier.height(60.dp))
            Text(
                text = "Welcome Back!",
                fontSize = 20.sp,
                color = Color.DarkGray
            )
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Email") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFECFAFB))
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFECFAFB))
            )

            Spacer(Modifier.height(20.dp))

            Button(
                enabled = !loading,
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(ctx, "Please enter email and password", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    loading = true

                    FirebaseAuth.getInstance()
                        .signInWithEmailAndPassword(email.trim(), password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val firebaseUser = task.result?.user
                                if (firebaseUser != null) {
                                    // جلب بيانات المستخدم من Supabase
                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            val userData = SupabaseService.client.postgrest["users"]
                                                .select {
                                                    filter {
                                                        eq("userid", firebaseUser.uid)
                                                    }
                                                }
                                                .decodeSingle<UserData>()

                                            if (userData.is_provider) {
                                                withContext(Dispatchers.Main) {
                                                    loading = false
                                                    Toast.makeText(
                                                        ctx,
                                                        "Please use Provider login",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                    FirebaseAuth.getInstance().signOut()
                                                }
                                                return@launch
                                            }

                                            UserSession.uid = firebaseUser.uid

                                            withContext(Dispatchers.Main) {
                                                loading = false
                                                onLoginSuccess()
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                loading = false
                                                Toast.makeText(
                                                    ctx,
                                                    "Error loading user data: ${e.message}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }
                                } else {
                                    loading = false
                                }
                            } else {
                                loading = false
                                Toast.makeText(
                                    ctx,
                                    task.exception?.localizedMessage ?: "Login failed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFC9D9),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(if (loading) "Logging in..." else "Login")
            }

            Spacer(Modifier.height(12.dp))

            TextButton(onClick = onGoToSignUp) {
                Text("Don't have an account? Sign Up", color = Color.Gray)
            }

            TextButton(onClick = onBackToRoleSelection) {
                Text("Back to Role Selection", color = Color(0xFF5A5A5A))
            }
        }
    }
}