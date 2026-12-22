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
import com.example.petcare1.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun ProviderSignUpScreen(
    onBackToLogin: () -> Unit,
    onSignUpDone: () -> Unit,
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
                "Provider Sign Up",
                fontSize = 20.sp,
                color = Color.DarkGray
            )

            Spacer(Modifier.height(20.dp))

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Email") },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFECFAFB)),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Password") },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFECFAFB)),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )

            Spacer(Modifier.height(20.dp))

            Button(
                enabled = !loading,
                onClick = {
                    if (email.isBlank() || password.length < 6) {
                        Toast.makeText(ctx, "Password must be 6+ chars", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    loading = true
                    FirebaseAuth.getInstance()
                        .createUserWithEmailAndPassword(email.trim(), password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val firebaseUser = task.result?.user
                                if (firebaseUser != null) {
                                    UserSession.uid = firebaseUser.uid
                                    UserSession.isProvider = true

                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            val userData = buildJsonObject {
                                                put("userid", firebaseUser.uid)
                                                put("email", email)
                                                put("is_provider", true)
                                            }

                                            SupabaseService.client.postgrest["users"].insert(userData)

                                            withContext(Dispatchers.Main) {
                                                loading = false
                                                Toast.makeText(ctx, "Provider account created!", Toast.LENGTH_SHORT).show()
                                                onSignUpDone()
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                loading = false
                                                val errorMsg = e.message ?: "Unknown error"
                                                Toast.makeText(ctx, "Database error: $errorMsg", Toast.LENGTH_LONG).show()
                                                println("Supabase insert error: $errorMsg")
                                                e.printStackTrace()
                                            }
                                        }
                                    }
                                } else {
                                    loading = false
                                    Toast.makeText(ctx, "Sign up failed", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                loading = false
                                Toast.makeText(
                                    ctx,
                                    task.exception?.localizedMessage ?: "Sign Up failed",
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
                Text(if (loading) "Creating..." else "Sign Up")
            }

            Spacer(Modifier.height(12.dp))

            TextButton(onClick = onBackToLogin) {
                Text("Already have an account? Login", color = Color.Gray)
            }
            TextButton(onClick = onBackToRoleSelection) {
                Text("Back to Role Selection", color = Color(0xFF5A5A5A))
            }
        }
    }
}