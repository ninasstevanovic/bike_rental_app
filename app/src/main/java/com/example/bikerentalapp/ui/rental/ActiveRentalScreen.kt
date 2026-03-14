package com.example.bikerentalapp.ui.rental

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.data.model.Parking
import com.example.bikerentalapp.ui.components.CustomSnackbar
import com.example.bikerentalapp.utils.saveBitmapToCache
import com.example.bikerentalapp.viewmodel.MapViewModel
import com.example.bikerentalapp.viewmodel.RentalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveRentalScreen(
    viewModel: RentalViewModel,
    mapViewModel: MapViewModel,
    onFinish: () -> Unit,
    onReportProblem: (String) -> Unit,
    onBackToMap: () -> Unit,
    onViewParkingOnMap: (String) -> Unit
) {
    val rental by viewModel.activeRental.collectAsState()

    // ✅ parkings sada dolaze iz StateFlow
    val parkings by mapViewModel.parkings.collectAsState()

    var elapsedTime by remember { mutableStateOf(0L) }
    var imageUri by remember { mutableStateOf<String?>(null) }

    // ✅ selectedParking mora da se resetuje kad stignu parkings
    var selectedParking by remember { mutableStateOf<Parking?>(null) }
    LaunchedEffect(parkings) {
        if (selectedParking == null) {
            selectedParking = parkings.firstOrNull()
        }
    }

    var dropdownExpanded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val uri = saveBitmapToCache(context, bitmap)
            imageUri = uri.toString()
        }
    }

    LaunchedEffect(rental) {
        while (rental != null) {
            elapsedTime = System.currentTimeMillis() - rental!!.startTime
            delay(1000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Active rental") },
                actions = { TextButton(onClick = onBackToMap) { Text("Map") } }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState, snackbar = { CustomSnackbar(it) })
        }
    ) { padding ->
        rental?.let { r ->
            val hours = elapsedTime / 3_600_000.0
            val price = hours * r.pricePerHour

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ElevatedCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Bike: ${r.bikeId}", style = MaterialTheme.typography.titleLarge)
                        Text("Time: ${elapsedTime / 1000} sec")
                        Text("Price: ${"%.2f".format(price)} RSD")
                    }
                }

                ElevatedCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Return to parking", style = MaterialTheme.typography.titleMedium)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { dropdownExpanded = true },
                                enabled = parkings.isNotEmpty()
                            ) {
                                Text(selectedParking?.id ?: "Select parking")
                            }

                            TextButton(
                                enabled = selectedParking != null,
                                onClick = { onViewParkingOnMap(selectedParking!!.id) }
                            ) { Text("View on map") }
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
                }

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { cameraLauncher.launch() }
                ) {
                    Text(if (imageUri == null) "Take bike photo" else "Retake photo")
                }

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onReportProblem(r.bikeId) }
                ) { Text("Report a problem") }

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = imageUri != null && selectedParking != null,
                    onClick = {
                        // ✅ endRental mora ići async (network + base64)
                        viewModel.endRental(
                            returnedParking = selectedParking!!,
                            photoUri = imageUri!!,
                            context = context,
                            onResult = { ok ->
                                scope.launch {
                                    if (ok) {
                                        mapViewModel.refresh()
                                        snackbarHostState.showSnackbar("Success: Rental finished")
                                        onFinish()
                                    } else {
                                        snackbarHostState.showSnackbar("Error: Cannot finish rental")
                                    }
                                }
                            }
                        )
                    }
                ) { Text("Finish rental") }
            }
        }
    }
}
