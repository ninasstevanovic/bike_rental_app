package com.example.bikerentalapp.ui.report

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.ui.components.CustomSnackbar
import com.example.bikerentalapp.utils.saveBitmapToCache
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import com.example.bikerentalapp.data.remote.ApiClient
import com.example.bikerentalapp.data.remote.ProblemReq
import com.example.bikerentalapp.data.remote.Session
import com.example.bikerentalapp.utils.uriToBase64

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportProblemScreen(
    bikeId: String,
    onSubmitted: () -> Unit,
    onBack: () -> Unit
) {
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val uri = saveBitmapToCache(context, bitmap)
            imageUri = uri.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report problem") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Bike: $bikeId", style = MaterialTheme.typography.titleMedium)
                    Text("Describe the issue and optionally add a photo.")
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { cameraLauncher.launch() }
            ) {
                Text(if (imageUri == null) "Add photo" else "Change photo")
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = description.isNotBlank(),
                onClick = {
                    keyboard?.hide()

                    scope.launch {
                        try {
                            val base64 = imageUri?.let { uriToBase64(context, Uri.parse(it)) }

                            ApiClient.api.reportProblem(
                                Session.authHeader(),
                                ProblemReq(
                                    bikeId = bikeId,
                                    description = description.trim(),
                                    photoBase64 = base64
                                )
                            )

                            snackbarHostState.showSnackbar("Success: Problem submitted")
                            onSubmitted()
                        } catch (e: Exception) {
                            e.printStackTrace()
                            snackbarHostState.showSnackbar("Error: ${e.message ?: "Cannot submit"}")
                        }
                    }

//                    ProblemRepository.add(
//                        ProblemReport(
//                            id = "PR-${System.currentTimeMillis()}",
//                            bikeId = bikeId,
//                            description = description.trim(),
//                            imageUri = imageUri
//                        )
//                    )
//
//                    scope.launch {
//                        snackbarHostState.showSnackbar(
//                            message = "Success: Problem submitted",
//                            duration = SnackbarDuration.Short
//                        )
//                        onSubmitted()
//                    }
                }
            ) { Text("Submit") }
        }
    }
}



