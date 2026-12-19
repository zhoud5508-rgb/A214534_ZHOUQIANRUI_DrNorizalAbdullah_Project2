package com.example.a214534_project1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import androidx.navigation.NavController


@Composable
fun CurrencyConverterScreen(
    navController: NavController
) {

    var amount by remember { mutableStateOf("100") }
    var targetCurrency by remember { mutableStateOf("USD") }
    var result by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    val currencies = listOf("USD", "CNY", "SGD", "EUR", "JPY", "GBP")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Button
        TextButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text(
                text = "← Back",
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = "Currency Converter",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Convert Malaysian Ringgit (MYR)",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount (MYR)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Select Target Currency")

        var expanded by remember { mutableStateOf(false) }

        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(targetCurrency)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                currencies.forEach { currency ->
                    DropdownMenuItem(
                        text = { Text(currency) },
                        onClick = {
                            targetCurrency = currency
                            expanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                val inputAmount = amount.toDoubleOrNull()

                if (inputAmount == null || inputAmount <= 0) {
                    errorMessage = "Please enter a valid amount."
                    result = ""
                    return@Button
                }

                scope.launch {
                    loading = true
                    errorMessage = ""
                    result = ""

                    try {
                        val rate = withContext(Dispatchers.IO) {
                            val url = URL(
                                "https://api.frankfurter.dev/v2/rate/MYR/$targetCurrency"
                            )

                            val connection = url.openConnection()
                            connection.connectTimeout = 10000
                            connection.readTimeout = 10000

                            val response = connection
                                .getInputStream()
                                .bufferedReader()
                                .use { it.readText() }

                            JSONObject(response).getDouble("rate")
                        }

                        val convertedAmount = inputAmount * rate

                        result = String.format(
                            java.util.Locale.US,
                            "%.2f MYR = %.2f %s\nExchange Rate: 1 MYR = %.4f %s",
                            inputAmount,
                            convertedAmount,
                            targetCurrency,
                            rate,
                            targetCurrency
                        )

                    } catch (e: Exception) {
                        errorMessage =
                            "Unable to retrieve exchange rate. Please try again."
                    }

                    loading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Text(if (loading) "Loading..." else "Convert")
        }

        if (loading) {
            CircularProgressIndicator()
        }

        if (result.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result,
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        Text(
            text = "Exchange rates provided by Frankfurter API.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
