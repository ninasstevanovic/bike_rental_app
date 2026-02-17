package com.example.bikerentalapp.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bikerentalapp.data.repository.LocalRepository
import com.example.bikerentalapp.ui.components.CustomSnackbar
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onFinish: () -> Unit
) {
    val user = LocalRepository.loggedUser ?: return

    var firstName by remember { mutableStateOf(user.firstName) }
    var lastName by remember { mutableStateOf(user.lastName) }
    var phone by remember { mutableStateOf(user.phone) }
    var email by remember { mutableStateOf(user.email) }
    var password by remember { mutableStateOf(user.password) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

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

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("My Profile", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(firstName, { firstName = it }, label = { Text("First name") })
            OutlinedTextField(lastName, { lastName = it }, label = { Text("Last name") })
            OutlinedTextField(phone, { phone = it }, label = { Text("Phone") })
            OutlinedTextField(email, { email = it }, label = { Text("Email") })
            OutlinedTextField(password, { password = it }, label = { Text("Password") })

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    user.firstName = firstName
                    user.lastName = lastName
                    user.phone = phone
                    user.email = email
                    user.password = password

                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Success: Changes saved"
                        )
                        onFinish()
                    }
                }
            ) {
                Text("Save changes")
            }
        }
    }
}

