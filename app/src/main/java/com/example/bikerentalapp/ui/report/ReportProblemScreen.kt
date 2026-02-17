package com.example.bikerentalapp.ui.report

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.data.model.ProblemReport
import com.example.bikerentalapp.data.repository.ProblemRepository
import com.example.bikerentalapp.ui.components.CustomSnackbar
import kotlinx.coroutines.launch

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

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri?.toString()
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
    )
    { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Report problem for $bikeId", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(onClick = { pickImageLauncher.launch("image/*") }) {
                Text(if (imageUri == null) "Add photo" else "Change photo")
            }

            Button(
                enabled = description.isNotBlank(),
                onClick = {
                    ProblemRepository.add(
                        ProblemReport(
                            id = "PR-${System.currentTimeMillis()}",
                            bikeId = bikeId,
                            description = description.trim(),
                            imageUri = imageUri
                        )
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Problem submitted"
                        )
                        onSubmitted()
                    }

                }
            ) {
                Text("Submit")
            }

            OutlinedButton(onClick = onBack) { Text("Back") }
        }
    }
}


