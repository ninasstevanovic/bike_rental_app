package com.example.bikerentalapp.ui.bike

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.viewmodel.MapViewModel
import com.example.bikerentalapp.utils.distanceMeters

@Composable
fun BikeDetailsScreen(
    bikeId: String,
    mapViewModel: MapViewModel,
    onStartScan: () -> Unit,
    onReportProblem: () -> Unit,
    onBack: () -> Unit
) {
    val bike = mapViewModel.bikes.firstOrNull { it.id == bikeId }

    if (bike == null) {
        Column(Modifier.padding(16.dp)) {
            Text("Bike not found.")
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    val nearest = remember(bikeId) {
        mapViewModel.parkings
            .map { p ->
                val d = distanceMeters(bike.latitude, bike.longitude, p.latitude, p.longitude)
                p to d
            }
            .minByOrNull { it.second }
    }

    val nearestText = nearest?.let { (p, d) ->
        "Nearest parking: ${p.id} (${d.toInt()} m)"
    } ?: "No parking found."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Bike ${bike.id}", style = MaterialTheme.typography.headlineSmall)
        Text("Type: ${bike.type}")
        Text("Price: ${bike.pricePerHour} RSD/h")
        Text("Location: ${bike.latitude}, ${bike.longitude}")
        Text(nearestText)

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onStartScan,
            enabled = bike.isAvailable
        ) {
            Text("Start rental (scan QR)")
        }

        OutlinedButton(onClick = onReportProblem) {
            Text("Report a problem")
        }

        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}
