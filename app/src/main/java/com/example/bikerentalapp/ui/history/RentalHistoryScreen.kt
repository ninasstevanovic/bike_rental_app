package com.example.bikerentalapp.ui.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.bikerentalapp.data.model.Rental
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikerentalapp.viewmodel.HistoryViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalHistoryScreen(onBack: () -> Unit) {
    val vm: HistoryViewModel = viewModel()
    val rentals by vm.rentals.collectAsState()

    LaunchedEffect(Unit) {
        vm.refresh()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rental History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (rentals.isEmpty()) {
            EmptyHistoryState(
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(rentals) { rental ->
                    RentalHistoryCard(rental)
                }
            }
        }
    }
}

@Composable
private fun RentalHistoryCard(rental: Rental) {
    val durationMillis = (rental.endTime ?: rental.startTime) - rental.startTime
    val totalMinutes = durationMillis / 1000 / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val finalPrice = (durationMillis / 3_600_000.0) * rental.pricePerHour

    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val startDate = dateFormat.format(Date(rental.startTime))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (rental.imageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(rental.imageUri),
                    contentDescription = "Bike ${rental.bikeId}",
                    modifier = Modifier
                        .size(72.dp)
                        .padding(end = 12.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.DirectionsBike,
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp)
                        .padding(end = 12.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bike ${rental.bikeId}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Date: $startDate",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Duration: ${hours}h ${minutes}min",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "${"%.2f".format(finalPrice)} RSD",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmptyHistoryState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No rentals yet",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
