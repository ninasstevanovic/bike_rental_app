package com.example.bikerentalapp.ui.bike

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
    val bike = mapViewModel.bikes.firstOrNull { it.id == bikeId }

    // najbliži parking
    val nearest = remember(bikeId) {
        bike?.let { b ->
            mapViewModel.parkings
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
        topBar = {
            TopAppBar(
                title = { Text("Bike details") }
            )
        }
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
        val statusPrefix = if (bike.isAvailable) "Success:" else "Error:" // za tvoje bojenje u CustomSnackbar ako zatreba

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header card
            ElevatedCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Bike ${bike.id}", style = MaterialTheme.typography.headlineSmall)

                    // status badge
                    AssistChip(
                        onClick = {},
                        label = { Text(statusText) }
                    )

                    Divider()

                    Text("Type: ${bike.type}", style = MaterialTheme.typography.bodyLarge)
                    Text("Price: ${bike.pricePerHour} RSD / hour", style = MaterialTheme.typography.bodyLarge)
                }
            }

            // Location / parking card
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

            // Actions
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onStartScan,
                enabled = bike.isAvailable
            ) {
                Text("Start rental (scan QR)")
            }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onReportProblem
            ) {
                Text("Report a problem")
            }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack
            ) {
                Text("Back")
            }
        }
    }
}

