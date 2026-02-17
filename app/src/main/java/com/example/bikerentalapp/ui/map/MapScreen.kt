package com.example.bikerentalapp.ui.map

import android.preference.PreferenceManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.bikerentalapp.viewmodel.MapViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import com.example.bikerentalapp.R


@Composable
fun MapScreen(
    viewModel: MapViewModel,
    onBikeSelected: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {

        // MAPA
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                val conf = Configuration.getInstance()
                conf.load(context, PreferenceManager.getDefaultSharedPreferences(context))
                conf.userAgentValue = context.packageName

                MapView(context).apply {
                    setMultiTouchControls(true)
                    controller.setZoom(15.0)
                    controller.setCenter(GeoPoint(44.7866, 20.4489))

                    // Parking mesta
                    viewModel.parkings.forEach { parking ->
                        val marker = Marker(this)
                        marker.position = GeoPoint(parking.latitude, parking.longitude)
                        marker.title = "Parking ${parking.id}"
                        marker.icon = ContextCompat.getDrawable(context, R.drawable.parking2)

                        overlays.add(marker)
                    }

                    // Bicikli
                    viewModel.bikes.forEach { bike ->
                        val marker = Marker(this)
                        marker.position = GeoPoint(bike.latitude, bike.longitude)
                        marker.title =
                            "Bike ${bike.id}\n${bike.type}\n${bike.pricePerHour} RSD/h"
                        marker.icon = ContextCompat.getDrawable(context, R.drawable.bike)

                        marker.setOnMarkerClickListener { _, _ ->
                            onBikeSelected(bike.id)
                            true
                        }

                        overlays.add(marker)
                    }
                }
            }
        )

        // DUGME PREKO MAPE
        Button(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            onClick = { onOpenHistory() }
        ) {
            Text("Rental history")
        }

        Button(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            onClick = { onOpenProfile() }
        ) {
            Text("Profile")
        }
    }
}
