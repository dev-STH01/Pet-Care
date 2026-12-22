package com.example.petcare1.ui.screens

import android.preference.PreferenceManager
import android.view.MotionEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun PickLocationScreen(navController: NavController) {
    val context = LocalContext.current

    remember {
        Configuration.getInstance().load(
            context,
            PreferenceManager.getDefaultSharedPreferences(context)
        )
        Configuration.getInstance().userAgentValue = context.packageName
        true
    }

    var selectedPoint by remember { mutableStateOf<GeoPoint?>(null) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.0)
            controller.setCenter(GeoPoint(24.4686, 39.6142))
        }
    }

    val marker = remember {
        Marker(mapView).apply {
            mapView.overlays.add(this)
        }
    }

    DisposableEffect(Unit) {
        val tapOverlay = object : Overlay() {
            override fun onSingleTapConfirmed(e: MotionEvent, mapView: MapView): Boolean {
                val proj = mapView.projection
                val geo = proj.fromPixels(e.x.toInt(), e.y.toInt()) as GeoPoint
                selectedPoint = geo
                marker.position = geo
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                mapView.invalidate()
                return true
            }
        }
        mapView.overlays.add(tapOverlay)

        onDispose {
            mapView.overlays.remove(tapOverlay)
            mapView.onDetach()
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(
                    onClick = { navController.popBackStack() },
                    containerColor = Color.White,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Pick Location")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {

            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            ) { it.onResume() }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xCCFFFFFF))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = selectedPoint?.let {
                        "Lat: ${"%.5f".format(it.latitude)}, Lon: ${"%.5f".format(it.longitude)}"
                    } ?: "Tap on the map to choose a location"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    enabled = selectedPoint != null,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCFE8FF)),
                    onClick = {
                        val point = selectedPoint ?: return@Button

                        val name = "Lat ${"%.5f".format(point.latitude)}, Lon ${"%.5f".format(point.longitude)}"

                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("picked_lat", point.latitude)

                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("picked_lon", point.longitude)

                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("picked_location_name", name)

                        navController.popBackStack()
                    }
                ) {
                    Text("Confirm Location", color = Color.Black)
                }
            }
        }
    }
}
