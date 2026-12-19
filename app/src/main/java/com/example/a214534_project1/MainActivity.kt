package com.example.a214534_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.util.Locale
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.painterResource
import com.example.a214534_project1.ui.theme.A214534_project1Theme

import com.example.a214534_project1.ui.theme.ForestGreen
import com.example.a214534_project1.ui.theme.LeafGreen
import com.example.a214534_project1.ui.theme.LightGreen
import com.example.a214534_project1.ui.theme.PageBackground
import com.example.a214534_project1.ui.theme.TextGreen
import com.example.a214534_project1.ui.theme.ExpenseRed

private object AppRoutes {
    const val HOME = "home"
    const val ADD = "add"
    const val SUMMARY = "summary"
    const val DETAIL = "detail"
    const val TRANSACTIONS = "transactions"

    const val RECEIPT_SCANNER = "receipt_scanner"

    const val CURRENCY_CONVERTER = "currency_converter"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()

        if (auth.currentUser == null) {
            auth.signInAnonymously()
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        println("Firebase Anonymous Login Successful")
                    } else {
                        println("Firebase Login Failed: ${task.exception?.message}")
                    }
                }
        }

        setContent {
            A214534_project1Theme {
                ChengBookkeepingApp()
            }
        }
    }
}

@Composable
fun ChengBookkeepingApp() {
    val navController = rememberNavController()
    val viewModel: BookkeepingViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(viewModel, navController)
        }

        composable(AppRoutes.ADD) {
            AddTransactionScreen(viewModel, navController)
        }

        composable(AppRoutes.SUMMARY) {
            MonthlySummaryScreen(viewModel, navController)
        }

        composable(AppRoutes.DETAIL) {
            TransactionDetailScreen(viewModel, navController)
        }

        composable(AppRoutes.TRANSACTIONS) {
            TransactionsScreen(viewModel, navController)
        }
        composable(AppRoutes.RECEIPT_SCANNER) {
            ReceiptScannerScreen(
                navController = navController,
                onSaveTransaction = { name, amount, isIncome ->
                    viewModel.addTransaction(name, amount, isIncome)
                    navController.popBackStack()
                }
            )
        }
        composable(route = AppRoutes.CURRENCY_CONVERTER) {
            CurrencyConverterScreen(navController)
        }
    }
}

@Composable
fun HomeScreen(
    vm: BookkeepingViewModel,
    nav: NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Cheng Bookkeeping",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = ForestGreen
            )
        ) {
            Column(Modifier.padding(22.dp)) {
                Text(
                    "MONTHLY OVERVIEW",
                    color = Color.White
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    "RM ${money(vm.balance)}",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Remaining Balance",
                    color = LightGreen
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "SDG 1 • NO POVERTY",
                    color = LightGreen
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryCard(
                title = "Income",
                amount = vm.totalIncome,
                modifier = Modifier.weight(1f),
                amountColor = LeafGreen
            )

            SummaryCard(
                title = "Expense",
                amount = vm.totalExpense,
                modifier = Modifier.weight(1f),
                amountColor = ExpenseRed
            )
        }

        Text(
            text = "Recent Transactions",
            color = ForestGreen,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        vm.transactions.take(3).forEach { transaction ->
            TransactionRow(transaction) {
                vm.selectTransaction(transaction)
                nav.navigate(AppRoutes.DETAIL)
            }
        }

        Button(
            onClick = {
                nav.navigate(AppRoutes.ADD)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            )
        ) {
            Text("Add Transaction")
        }

        // Receipt Scanner
        OutlinedButton(
            onClick = {
                nav.navigate(AppRoutes.RECEIPT_SCANNER)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Receipt Scanner")
        }
        OutlinedButton(
            onClick = {
                nav.navigate(AppRoutes.CURRENCY_CONVERTER)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Currency Converter")
        }

        OutlinedButton(
            onClick = {
                nav.navigate(AppRoutes.SUMMARY)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Monthly Summary")
        }

        OutlinedButton(
            onClick = {
                nav.navigate(AppRoutes.TRANSACTIONS)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View All Transactions")
        }
    }
}

@Composable
fun AddTransactionScreen(
    vm: BookkeepingViewModel,
    nav: NavHostController
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageTitle("Add Transaction")

        Text("Transaction Type", color = ForestGreen)

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = !isIncome,
                onClick = { isIncome = false }
            )
            Text("Expense")

            Spacer(Modifier.width(20.dp))

            RadioButton(
                selected = isIncome,
                onClick = { isIncome = true }
            )
            Text("Income")
        }

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                errorMessage = ""
            },
            label = { Text("Transaction Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = amount,
            onValueChange = {
                amount = it
                errorMessage = ""
            },
            label = { Text("Amount (RM)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = ExpenseRed
            )
        }

        Button(
            onClick = {
                val value = amount.toDoubleOrNull()

                when {
                    name.isBlank() -> {
                        errorMessage = "Please enter a transaction name"
                    }

                    value == null || value <= 0 -> {
                        errorMessage = "Please enter a valid amount"
                    }

                    else -> {
                        vm.addTransaction(
                            name = name.trim(),
                            amount = value,
                            isIncome = isIncome
                        )
                        nav.popBackStack()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            )
        ) {
            Text("Save Transaction")
        }

        OutlinedButton(
            onClick = { nav.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}

@Composable
fun MonthlySummaryScreen(
    vm: BookkeepingViewModel,
    nav: NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageTitle("Monthly Summary")

        SummaryCard(
            title = "Total Income",
            amount = vm.totalIncome,
            modifier = Modifier.fillMaxWidth(),
            amountColor = LeafGreen
        )

        SummaryCard(
            title = "Total Expense",
            amount = vm.totalExpense,
            modifier = Modifier.fillMaxWidth(),
            amountColor = ExpenseRed
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = ForestGreen
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    "Remaining Balance",
                    color = Color.White
                )

                Text(
                    "RM ${money(vm.balance)}",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            "Number of Transactions: ${vm.transactions.size}",
            color = ForestGreen
        )

        Button(
            onClick = { nav.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}

@Composable
fun TransactionDetailScreen(
    vm: BookkeepingViewModel,
    nav: NavHostController
) {
    val transaction = vm.selectedTransaction
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageTitle("Transaction Detail")

        if (transaction != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        transaction.name,
                        color = ForestGreen,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("Amount: RM ${money(transaction.amount)}")

                    Text(
                        "Type: ${
                            if (transaction.isIncome) "Income" else "Expense"
                        }"
                    )

                    Text("Date: ${transaction.date}")
                }
            }

            // Delete Transaction Button
            Button(
                onClick = {
                    showDeleteDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                )
            ) {
                Text("Delete Transaction")
            }

        } else {
            Text("No transaction selected")
        }

        Button(
            onClick = {
                nav.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            )
        ) {
            Text("Back")
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && transaction != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Delete Transaction?")
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${transaction.name}\"? " +
                            "This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        vm.deleteTransaction(transaction)
                        nav.popBackStack()
                    }
                ) {
                    Text(
                        "Delete",
                        color = Color.Red
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TransactionsScreen(
    vm: BookkeepingViewModel,
    nav: NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .padding(20.dp)
    ) {
        PageTitle("All Transactions")

        Spacer(Modifier.height(12.dp))

        Text(
            "Total Expense: RM ${money(vm.totalExpense)}",
            color = LeafGreen,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(12.dp))

        if (vm.transactions.isEmpty()) {
            Text("No transactions yet")
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                vm.transactions.forEach { transaction ->
                    TransactionRow(transaction) {
                        vm.selectTransaction(transaction)
                        nav.navigate(AppRoutes.DETAIL)
                    }
                }
            }
        }

        Button(
            onClick = { nav.popBackStack() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen
            )
        ) {
            Text("Back to Home")
        }
    }
}

@Composable
fun PageTitle(title: String) {
    Text(
        text = title,
        color = ForestGreen,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun SummaryCard(
    title: String,
    amount: Double,
    modifier: Modifier = Modifier,
    amountColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                color = ForestGreen
            )

            Text(
                text = "RM ${money(amount)}",
                color = amountColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TransactionRow(
    transaction: Transaction,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = transaction.name,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Text(
                    text = if (transaction.isIncome) "Income" else "Expense",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            Text(
                text = (if (transaction.isIncome) "+ " else "- ") +
                        "RM ${money(transaction.amount)}",
                color = if (transaction.isIncome) {
                    LeafGreen
                } else {
                    ExpenseRed
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun money(value: Double): String {
    return String.format(Locale.US, "%.2f", value)
}