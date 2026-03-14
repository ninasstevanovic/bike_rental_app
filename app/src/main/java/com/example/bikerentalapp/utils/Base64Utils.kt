package com.example.bikerentalapp.utils

import android.content.Context
import android.net.Uri
import android.util.Base64

fun uriToBase64(context: Context, uri: Uri): String {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: error("Cannot open uri: $uri")

    return Base64.encodeToString(bytes, Base64.NO_WRAP)
}
