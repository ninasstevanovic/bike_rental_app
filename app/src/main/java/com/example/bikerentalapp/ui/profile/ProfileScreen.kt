package com.example.bikerentalapp.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikerentalapp.ui.components.CustomSnackbar
import com.example.bikerentalapp.viewmodel.AuthViewModel
import com.example.bikerentalapp.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onLogoutToLogin: () -> Unit
) {
    val vm: ProfileViewModel = viewModel()

    val profile by vm.profile.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { vm.load() }

    // popuni polja kad profil stigne (jednom po username)
    LaunchedEffect(profile?.username) {
        profile?.let {
            firstName = it.firstName
            lastName = it.lastName
            phone = it.phone
            email = it.email
            newPassword = ""
        }
    }

    val isDirty = profile?.let {
        firstName != it.firstName ||
                lastName != it.lastName ||
                phone != it.phone ||
                email != it.email ||
                newPassword.isNotBlank()
    } ?: false

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My profile") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isLoading) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        enabled = !isLoading,
                        onClick = {
                            authViewModel.logout()
                            onLogoutToLogin()
                        }
                    ) { Text("Logout") }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState, snackbar = { CustomSnackbar(it) }) }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            item {
                error?.let { msg ->
                    ElevatedCard { Text(msg, modifier = Modifier.padding(16.dp)) }
                }
            }

            item {
                profile?.let { p ->
                    ElevatedCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Username: ${p.username}", style = MaterialTheme.typography.titleMedium)

                            OutlinedTextField(firstName, { firstName = it }, label = { Text("First name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(lastName, { lastName = it }, label = { Text("Last name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("New password (optional)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { showPassword = !showPassword }) {
                                        Text(if (showPassword) "Hide" else "Show")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isDirty && !isLoading && profile != null,
                    onClick = {
                        vm.save(firstName, lastName, phone, email, newPassword) { ok, err ->
                            scope.launch {
                                if (ok) snackbarHostState.showSnackbar("Success: Changes saved")
                                else snackbarHostState.showSnackbar("Error: ${err ?: "Cannot save"}")
                            }
                        }
                    }
                ) { Text("Save changes") }
            }
        }
    }
}
