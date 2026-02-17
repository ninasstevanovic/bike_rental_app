package com.example.bikerentalapp.utils.qr

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

object QrScanner {

    fun scanQrFromBitmap(
        bitmap: Bitmap,
        onResult: (String?) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)

        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        val scanner = BarcodeScanning.getClient(options)

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                val qrValue = barcodes.firstOrNull()?.rawValue
                onResult(qrValue)
            }
            .addOnFailureListener { e ->
                Log.e("QR", "Scan failed", e)
                onResult(null)
            }
    }
}
