package com.example.petcare1.ui.screens

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavController
import java.io.File
import androidx.compose.ui.graphics.Color

@Composable
fun CameraCaptureScreen(navController: NavController) {

    val context = LocalContext.current
    val pinkColor = Color(0xFFF3AFBD)

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("profileImage", it.toString())
            navController.popBackStack()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            val uri = saveBitmapToCache(context, it)
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("profileImage", uri.toString())
            navController.popBackStack()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Button(
                onClick = { cameraLauncher.launch(null) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = pinkColor,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(42.dp)
            ) {
                Text("Take Photo")
            }

            Button(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = pinkColor,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(42.dp)
            ) {
                Text("Gallery")
            }

            TextButton(
                onClick = { navController.popBackStack() }
            ) {
                Text(
                    text = "Cancel",
                    color = Color.Black
                )
            }
        }
    }
}

fun saveBitmapToCache(context: Context, bitmap: Bitmap): android.net.Uri {
    val file = File(context.cacheDir, "captured_image.png")
    file.outputStream().use {
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
    }
    return file.toUri()
}

