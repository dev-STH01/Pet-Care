package com.example.petcare1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.petcare1.model.UserSession
import com.example.petcare1.ui.AppNavigation
import com.google.firebase.auth.FirebaseAuth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage


val supabase = createSupabaseClient(
    supabaseUrl = "https://lewayppawfuucrdkjgfs.supabase.co",
    supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imxld2F5cHBhd2Z1dWNyZGtqZ2ZzIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjMxMjkyODMsImV4cCI6MjA3ODcwNTI4M30.b_vMuhNRTBnOuoQ00xo16RMqvQ_W3171InsVuvoAjsg"
) {
    install(Postgrest)
    install(Auth)
    install(Storage)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val user = FirebaseAuth.getInstance().currentUser
        UserSession.uid = user?.uid
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigation()
        }
    }
}


