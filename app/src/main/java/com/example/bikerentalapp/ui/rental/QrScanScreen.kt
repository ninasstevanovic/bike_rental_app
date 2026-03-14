package com.example.bikerentalapp.ui.rental

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.ui.components.CustomSnackbar
import com.example.bikerentalapp.utils.qr.QrScanner
import com.example.bikerentalapp.viewmodel.RentalViewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import com.example.bikerentalapp.viewmodel.MapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScanScreen(
    expectedBikeId: String,
    rentalViewModel: RentalViewModel,
    mapViewModel: MapViewModel,
    onRentalStarted: () -> Unit,
    onBack: () -> Unit
) {
    val captured = remember { mutableStateOf<Bitmap?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap == null) {
            status = "Error: Camera returned no image."
            return@rememberLauncherForActivityResult
        }

        captured.value = bitmap
        status = null
        isProcessing = true

        QrScanner.scanQrFromBitmap(bitmap) { scanned ->
            isProcessing = false

            when {
                scanned.isNullOrBlank() -> status = "Error: QR not detected. Try again."
                scanned != expectedBikeId -> status = "Error: Wrong QR (scanned $scanned)"
                else -> {
                    isProcessing = true

                    rentalViewModel.startRentalFromQr(scanned) { ok, err ->
                        scope.launch {
                            isProcessing = false

                            if (ok) {
                                mapViewModel.refresh() // ✅ ovde
                                snackbarHostState.showSnackbar("Success: Rental started")
                                onRentalStarted()
                            } else {
                                status = "Error: ${err ?: "Cannot start rental"}"
                            }
                        }
                    }
                }

            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan QR") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isProcessing) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState, snackbar = { CustomSnackbar(it) })
        }
    ) { padding ->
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
                    Text("Expected bike: $expectedBikeId", style = MaterialTheme.typography.titleMedium)
                    Text("Tap the button below to open the camera and scan the QR code.")
                }
            }

            if (isProcessing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { cameraLauncher.launch() },
                enabled = !isProcessing
            ) {
                Text("Open camera")
            }

            captured.value?.let { img ->
                ElevatedCard {
                    Image(
                        bitmap = img.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            status?.let { msg ->
                ElevatedCard {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}



