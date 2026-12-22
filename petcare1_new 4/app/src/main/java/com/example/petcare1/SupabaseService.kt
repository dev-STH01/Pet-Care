package com.example.petcare1

import android.content.Context
import android.net.Uri
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

object SupabaseService {

    val client = createSupabaseClient(
        supabaseUrl = "https://lewayppawfuucrdkjgfs.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imxld2F5cHBhd2Z1dWNyZGtqZ2ZzIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjMxMjkyODMsImV4cCI6MjA3ODcwNTI4M30.b_vMuhNRTBnOuoQ00xo16RMqvQ_W3171InsVuvoAjsg"
    ) {
        install(Postgrest)
        install(Auth)
        install(Storage)
    }
}


suspend fun uploadProfileImage(context: Context, uri: Uri, userId: String): String {
    val storage = SupabaseService.client.storage
    val bucket = storage["profile_pics"]

    val input = context.contentResolver.openInputStream(uri)
        ?: throw Exception("Cannot open image")
    val bytes = input.readBytes()

    val fileName = "profile_${userId}_${UUID.randomUUID()}.png"

    withContext(Dispatchers.IO) {
        bucket.upload(
            path = fileName,
            data = bytes,
            upsert = true
        )
    }

    return bucket.publicUrl(fileName)
}