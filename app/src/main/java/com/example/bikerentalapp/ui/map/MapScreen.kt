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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import com.example.bikerentalapp.data.model.Rental

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel,
    activeRental: Rental?,
    onBikeSelected: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenActiveRental: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bike Rental") },
                actions = {
                    IconButton(onClick = onOpenHistory) {
                        Icon(Icons.Default.History, contentDescription = "History")
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {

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

                        // Parking first
                        viewModel.parkings.forEach { parking ->
                            Marker(this).apply {
                                position = GeoPoint(parking.latitude, parking.longitude)
                                title = "Parking ${parking.id}"
                                icon = ContextCompat.getDrawable(context, R.drawable.parking2)
                                overlays.add(this)
                            }
                        }

                        // Bikes after (above)
                        viewModel.bikes.forEach { bike ->
                            Marker(this).apply {
                                position = GeoPoint(bike.latitude, bike.longitude)
                                title = "Bike ${bike.id}\n${bike.type}\n${bike.pricePerHour} RSD/h"
                                icon = ContextCompat.getDrawable(context, R.drawable.bike)
                                setOnMarkerClickListener { _, _ ->
                                    onBikeSelected(bike.id); true
                                }
                                overlays.add(this)
                            }
                        }
                    }
                }
            )

            // ✅ Active rental mini card
            if (activeRental != null) {
                ElevatedCard(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    onClick = onOpenActiveRental
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active rental", style = MaterialTheme.typography.titleMedium)
                        Text("Bike: ${activeRental.bikeId}")
                        Text("Tap to view details")
                    }
                }
            }
        }
    }
}

