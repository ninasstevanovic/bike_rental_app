package com.example.bikerentalapp.ui.rental

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.ui.components.CustomSnackbar
import com.example.bikerentalapp.utils.qr.QrScanner
import com.example.bikerentalapp.viewmodel.RentalViewModel
import kotlinx.coroutines.launch

@Composable
fun QrScanScreen(
    expectedBikeId: String,
    rentalViewModel: RentalViewModel,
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
            status = "Camera returned no image. Try again."
            return@rememberLauncherForActivityResult
        }

        captured.value = bitmap
        status = null
        isProcessing = true

        QrScanner.scanQrFromBitmap(bitmap) { scanned ->
            isProcessing = false

            if (scanned.isNullOrBlank()) {
                status = "QR not detected. Move closer / increase light and try again."
                return@scanQrFromBitmap
            }

            if (scanned != expectedBikeId) {
                status = "Wrong QR.\nScanned: $scanned\nExpected: $expectedBikeId"
                return@scanQrFromBitmap
            }

            val ok = rentalViewModel.startRentalFromQr(scanned)
            if (ok) {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Rental started successfully"
                    )
                    onRentalStarted()
                }
            } else {
                status = rentalViewModel.startError.value ?: "Cannot start rental."
            }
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
    ){ padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Scan QR for bike: $expectedBikeId",
                style = MaterialTheme.typography.titleLarge
            )

            if (isProcessing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Button(
                onClick = { cameraLauncher.launch() },
                enabled = !isProcessing
            ) {
                Text("Open camera")
            }

            captured.value?.let { img ->
                Image(
                    bitmap = img.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            status?.let { Text(it) }

            OutlinedButton(onClick = onBack, enabled = !isProcessing) {
                Text("Back")
            }
        }
    }
}


