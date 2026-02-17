package com.example.bikerentalapp.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CustomSnackbar(
    snackbarData: SnackbarData
) {
    val message = snackbarData.visuals.message

    val backgroundColor = when {
        message.contains("success", true) -> Color(0xFF2E7D32)   // zelena
        message.contains("saved", true) -> Color(0xFF2E7D32)
        message.contains("error", true) -> Color(0xFFC62828)     // crvena
        message.contains("wrong", true) -> Color(0xFFC62828)
        else -> Color(0xFFEF6C00)                                // narandžasta
    }

    Snackbar(
        modifier = Modifier.padding(12.dp),
        containerColor = backgroundColor,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
