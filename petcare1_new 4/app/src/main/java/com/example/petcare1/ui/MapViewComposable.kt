package com.example.petcare1.ui.components

import android.content.Context
import android.preference.PreferenceManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun OSMMapView(
    modifier: Modifier = Modifier,
    initialCenter: GeoPoint = GeoPoint(24.4686, 39.6142),
    zoom: Double = 20.0,
    markers: List<MapMarkerData> = emptyList(),
    onMarkerClick: (MapMarkerData) -> Unit = {},
    enableMyLocation: Boolean = true
) {
    val context = LocalContext.current

    remember {
        Configuration.getInstance().load(
            context,
            PreferenceManager.getDefaultSharedPreferences(context)
        )
        Configuration.getInstance().userAgentValue = context.packageName
        true
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(zoom)
            controller.setCenter(initialCenter)
        }
    }

    LaunchedEffect(initialCenter) {
        mapView.controller.animateTo(initialCenter)
    }

    DisposableEffect(enableMyLocation) {
        if (enableMyLocation) {
            val myLocationOverlay = MyLocationNewOverlay(
                GpsMyLocationProvider(context),
                mapView
            )
            myLocationOverlay.enableMyLocation()
            mapView.overlays.add(myLocationOverlay)
        }

        onDispose {
            mapView.onDetach()
        }
    }

    DisposableEffect(markers) {
        mapView.overlays.removeAll { it is Marker }

        markers.forEach { markerData ->
            val marker = Marker(mapView).apply {
                position = markerData.position
                title = markerData.title
                snippet = markerData.snippet

                setOnMarkerClickListener { _, _ ->
                    onMarkerClick(markerData)
                    true
                }
            }
            mapView.overlays.add(marker)
        }

        mapView.invalidate()

        onDispose { }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    ) { view ->
        view.onResume()
    }
}

data class MapMarkerData(
    val id: String,
    val position: GeoPoint,
    val title: String,
    val snippet: String,
    val data: Any? = null
)
