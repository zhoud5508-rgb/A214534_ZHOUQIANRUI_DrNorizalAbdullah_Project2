package com.example.a214534_project1

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

@Composable
fun ReceiptScannerScreen(
    navController: NavController,
    onSaveTransaction: (String, Double, Boolean) -> Unit
) {

    val context = LocalContext.current

    var transactionName by remember {
        mutableStateOf("")
    }

    var amount by remember {
        mutableStateOf("")
    }

    var statusMessage by remember {
        mutableStateOf("No receipt selected.")
    }

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var receiptBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }

    val purple = Color(0xFF6B4CAF)

    // OCR recognition function
    fun recognizeText(image: InputImage) {

        isProcessing = true
        statusMessage = "Recognizing receipt..."

        val recognizer = TextRecognition.getClient(
            TextRecognizerOptions.DEFAULT_OPTIONS
        )

        recognizer.process(image)

            .addOnSuccessListener { visionText ->

                val recognizedText = visionText.text

                if (recognizedText.isNotBlank()) {

                    // Extract transaction name
                    val firstLine = recognizedText
                        .lines()
                        .firstOrNull { it.isNotBlank() }
                        ?.trim()

                    if (firstLine != null) {
                        transactionName = firstLine
                    }

                    // Extract possible monetary amounts
                    val amountRegex = Regex(
                        """(?i)(?:RM\s*)?(\d{1,6}(?:,\d{3})*(?:\.\d{2}))"""
                    )

                    val matchedAmounts =
                        amountRegex.findAll(recognizedText).toList()

                    if (matchedAmounts.isNotEmpty()) {

                        amount = matchedAmounts.last()
                            .groupValues[1]
                            .replace(",", "")
                    }

                    statusMessage =
                        "Receipt text recognized successfully."

                } else {

                    statusMessage =
                        "No readable text found. Please try again."
                }

                isProcessing = false
                recognizer.close()
            }

            .addOnFailureListener { exception ->

                statusMessage =
                    "Recognition failed: ${exception.localizedMessage}"

                isProcessing = false
                recognizer.close()
            }
    }

    // Gallery image picker
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        if (uri != null) {

            try {

                val image = InputImage.fromFilePath(
                    context,
                    uri
                )

                recognizeText(image)

            } catch (e: Exception) {

                statusMessage =
                    "Unable to open image: ${e.localizedMessage}"

                isProcessing = false
            }
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->

        if (bitmap != null) {

            receiptBitmap = bitmap

            val image = InputImage.fromBitmap(
                bitmap,
                0
            )

            recognizeText(image)

        } else {

            statusMessage = "Camera capture cancelled."
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                cameraLauncher.launch(null)

            } else {

                statusMessage =
                    "Camera permission denied."
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Back button
        TextButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text(
                text = "← Back",
                color = purple,
                fontSize = 16.sp
            )
        }

        // Page title
        Text(
            text = "Receipt Scanner",
            fontSize = 26.sp,
            color = Color.Black
        )

        Text(
            text = "Scan your receipt to automatically recognize transaction details.",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        // Camera button
        Button(
            onClick = {

                val permissionStatus =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    )

                if (permissionStatus ==
                    PackageManager.PERMISSION_GRANTED
                ) {

                    cameraLauncher.launch(null)

                } else {

                    cameraPermissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                }
            },

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = purple
            )
        ) {

            Text("Take Photo")
        }

        // Gallery button
        OutlinedButton(
            onClick = {
                imagePicker.launch("image/*")
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Choose Receipt Image")
        }

        // Display captured image
        receiptBitmap?.let { bitmap ->

            Text(
                text = "Captured Receipt",
                fontSize = 16.sp,
                color = Color.Black
            )

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Receipt Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
            )
        }

        HorizontalDivider()

        // Transaction name
        OutlinedTextField(
            value = transactionName,

            onValueChange = {
                transactionName = it
            },

            label = {
                Text("Transaction Name")
            },

            modifier = Modifier.fillMaxWidth(),

            singleLine = true
        )

        // Amount
        OutlinedTextField(
            value = amount,

            onValueChange = {
                amount = it
            },

            label = {
                Text("Amount (RM)")
            },

            modifier = Modifier.fillMaxWidth(),

            singleLine = true
        )

        // Recognition status
        Text(
            text = statusMessage,
            fontSize = 13.sp,
            color = Color.Gray
        )

        if (isProcessing) {

            CircularProgressIndicator(
                color = purple
            )

            Text(
                text = "Please wait while processing...",
                color = purple
            )
        }

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        // Save expense
        Button(
            onClick = {

                val transactionAmount =
                    amount.toDoubleOrNull()

                if (
                    transactionName.isNotBlank() &&
                    transactionAmount != null &&
                    transactionAmount > 0
                ) {

                    onSaveTransaction(
                        transactionName.trim(),
                        transactionAmount,
                        false
                    )

                } else {

                    statusMessage =
                        "Please enter a valid transaction name and amount."
                }
            },

            modifier = Modifier.fillMaxWidth(),

            enabled = !isProcessing &&
                    transactionName.isNotBlank() &&
                    (amount.toDoubleOrNull() ?: 0.0) > 0,

            colors = ButtonDefaults.buttonColors(
                containerColor = purple
            )
        ) {

            Text("Save Expense")
        }
    }
}