package com.example.bikerentalapp.ui.rental

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.data.model.Parking
import com.example.bikerentalapp.ui.components.CustomSnackbar
import com.example.bikerentalapp.viewmodel.MapViewModel
import com.example.bikerentalapp.viewmodel.RentalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ActiveRentalScreen(
    viewModel: RentalViewModel,
    mapViewModel: MapViewModel,
    onFinish: () -> Unit,
    onReportProblem: (String) -> Unit
) {
    val rental by viewModel.activeRental.collectAsState()
    var elapsedTime by remember { mutableStateOf(0L) }
    var imageUri by remember { mutableStateOf<String?>(null) }
    val parkings = mapViewModel.parkings

    var selectedParking by remember { mutableStateOf<Parking?>(parkings.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri?.toString()
    }

    LaunchedEffect(rental) {
        while (rental != null) {
            elapsedTime = System.currentTimeMillis() - rental!!.startTime
            delay(1000)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                snackbar = { data ->
                    CustomSnackbar(data)
                }
            )
        }
    ) { padding ->

        rental?.let {
            val hours = elapsedTime / 3_600_000.0
            val price = hours * it.pricePerHour

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Active rental", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(16.dp))

                Text("Bike ID: ${it.bikeId}")
                Text("Time: ${elapsedTime / 1000} seconds")
                Text("Price: ${"%.2f".format(price)} RSD")

                Spacer(modifier = Modifier.height(24.dp))

                // ✅ Parking selection
                Text("Return to parking:")
                Box {
                    OutlinedButton(onClick = { dropdownExpanded = true }) {
                        Text(selectedParking?.id ?: "Select parking")
                    }
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        parkings.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.id} (${p.latitude}, ${p.longitude})") },
                                onClick = {
                                    selectedParking = p
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = { launcher.launch("image/*") }) {
                    Text("Take bike photo")
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { onReportProblem(it.bikeId) }
                ) {
                    Text("Report a problem")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    enabled = imageUri != null && selectedParking != null,
                    onClick = {
                        val ok = viewModel.endRental(selectedParking!!, imageUri)
                        if (ok) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Rental finished successfully"
                                )
                                onFinish()
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    viewModel.startError.value ?: "Cannot finish rental"
                                )
                            }
                        }
                    }
                ) {
                    Text("Finish rental")
                }
            }
        }
    }
}
