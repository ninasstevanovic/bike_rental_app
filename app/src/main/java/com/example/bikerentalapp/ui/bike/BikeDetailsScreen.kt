package com.example.bikerentalapp.ui.bike

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.viewmodel.MapViewModel
import com.example.bikerentalapp.utils.distanceMeters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BikeDetailsScreen(
    bikeId: String,
    mapViewModel: MapViewModel,
    onStartScan: () -> Unit,
    onReportProblem: () -> Unit,
    onBack: () -> Unit
) {
    // ✅ uzmi liste iz StateFlow
    val bikes by mapViewModel.bikes.collectAsState()
    val parkings by mapViewModel.parkings.collectAsState()

    // ✅ nađi bike iz liste
    val bike = bikes.firstOrNull { it.id == bikeId }

    // ✅ najbliži parking (računa se kad se promeni bikeId/bike/parkings)
    val nearest = remember(bikeId, bike, parkings) {
        bike?.let { b ->
            parkings
                .map { p ->
                    val d = distanceMeters(b.latitude, b.longitude, p.latitude, p.longitude)
                    p to d
                }
                .minByOrNull { it.second }
        }
    }

    val nearestText = nearest?.let { (p, d) ->
        "Nearest parking: ${p.id} • ${d.toInt()} m"
    } ?: "No parking found."

    Scaffold(
        topBar = { TopAppBar(title = { Text("Bike details") }) }
    ) { padding ->

        if (bike == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Bike not found.", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onBack) { Text("Back") }
            }
            return@Scaffold
        }

        val statusText = if (bike.isAvailable) "Available" else "In use"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Bike ${bike.id}", style = MaterialTheme.typography.headlineSmall)

                    AssistChip(
                        onClick = {},
                        label = { Text(statusText) }
                    )

                    Divider()

                    Text("Type: ${bike.type}", style = MaterialTheme.typography.bodyLarge)
                    Text("Price: ${bike.pricePerHour} RSD / hour", style = MaterialTheme.typography.bodyLarge)
                }
            }

            ElevatedCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Location", style = MaterialTheme.typography.titleMedium)
                    Text("${bike.latitude}, ${bike.longitude}")
                    Text(nearestText)
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onStartScan,
                enabled = bike.isAvailable
            ) { Text("Start rental (scan QR)") }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onReportProblem
            ) { Text("Report a problem") }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack
            ) { Text("Back") }
        }
    }
}
