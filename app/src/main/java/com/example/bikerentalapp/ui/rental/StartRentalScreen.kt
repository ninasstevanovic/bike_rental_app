package com.example.bikerentalapp.ui.rental

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikerentalapp.utils.qr.QrScanner.scanQrFromBitmap
import com.example.bikerentalapp.viewmodel.RentalViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun StartRentalScreen(
    onRentalStartedNavigate: () -> Unit = {},
    viewModel: RentalViewModel = viewModel()
) {
    val activeRental = viewModel.activeRental.collectAsState().value
    val startError = viewModel.startError.collectAsState().value

    // ako je rental startovan, idi na active ekran
    if (activeRental != null) {
        onRentalStartedNavigate()
    }

    val capturedImage = remember { mutableStateOf<Bitmap?>(null) }
    val scanResult = remember { mutableStateOf<String?>(null) }
    val error = remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            capturedImage.value = it
            error.value = null
            scanResult.value = null

            // probaj da pročitaš QR iz slike
            scanQrFromBitmap(it) { value ->
                if (value.isNullOrBlank()) {
//                    startError?.let { Text(it) }
                    error.value = "Nije pronađen QR kod. Probaj ponovo ili unesi ID ručno."
                } else {
                    viewModel.startRentalFromQr(value)                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { cameraLauncher.launch() }) {
            Text("Skeniraj QR (kamera)")
        }

        capturedImage.value?.let { image ->
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = "Captured Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }

        scanResult.value?.let { qr ->
            Text("QR rezultat: $qr")
            Button(onClick = {
                val ok = viewModel.startRentalFromQr(qr)
                if (ok) onRentalStartedNavigate()
            }) {
                Text("Započni iznajmljivanje")
            }
        }

        error.value?.let { msg ->
            Text(msg)
            Button(onClick = {
                val ok = viewModel.startRentalFromQr("BIKE-001")
                if (ok) onRentalStartedNavigate()
            }) {
                Text("Simuliraj (BIKE-001)")
            }
        }
    }
}
